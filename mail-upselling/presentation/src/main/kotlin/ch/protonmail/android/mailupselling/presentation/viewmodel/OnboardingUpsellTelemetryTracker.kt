/*
 * Copyright (c) 2026 Proton Technologies AG
 * This file is part of Proton Technologies AG and Proton Mail.
 *
 * Proton Mail is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Proton Mail is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Proton Mail. If not, see <https://www.gnu.org/licenses/>.
 */

package ch.protonmail.android.mailupselling.presentation.viewmodel

import ch.protonmail.android.mailcommon.domain.coroutines.AppScope
import ch.protonmail.android.mailfeatureflags.domain.annotation.IsSdkUpgradesPurchaseEnabled
import ch.protonmail.android.mailfeatureflags.domain.model.FeatureFlag
import ch.protonmail.android.mailfeatureflags.domain.model.OnboardingUpsellExperiment
import ch.protonmail.android.mailsession.domain.usecase.ObservePrimaryUserId
import ch.protonmail.android.mailtelemetry.domain.model.GeneralDimensions
import ch.protonmail.android.mailtelemetry.domain.model.PlanSpecificDimensions
import ch.protonmail.android.mailtelemetry.domain.model.PurchaseFlow
import ch.protonmail.android.mailtelemetry.domain.model.UpsellEntryPoint
import ch.protonmail.android.mailtelemetry.domain.model.UpsellExperimentFlag
import ch.protonmail.android.mailtelemetry.domain.model.UpsellModalVariant
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeAttempt
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeCancelledByUser
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeError
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeSuccess
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpsellShown
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.domain.usecase.ResolvePlanBeforeUpgrade
import ch.protonmail.android.mailupselling.presentation.extension.toOfferId
import ch.protonmail.android.mailupselling.presentation.extension.toUpsellModalVariant
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradeUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellLayout
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellState
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceUiModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import me.proton.core.domain.entity.UserId
import javax.inject.Inject

internal class OnboardingUpsellTelemetryTracker @Inject constructor(
    private val recordUpsellShown: RecordUpsellShown,
    private val recordUpgradeAttempt: RecordUpgradeAttempt,
    private val recordUpgradeSuccess: RecordUpgradeSuccess,
    private val recordUpgradeCancelledByUser: RecordUpgradeCancelledByUser,
    private val recordUpgradeError: RecordUpgradeError,
    resolvePlanBeforeUpgrade: ResolvePlanBeforeUpgrade,
    @IsSdkUpgradesPurchaseEnabled private val sdkPurchaseEnabled: FeatureFlag<Boolean>,
    observePrimaryUserId: ObservePrimaryUserId,
    @AppScope private val appScope: CoroutineScope
) {

    private val primaryUserId = observePrimaryUserId().filterNotNull()
    private val planBeforeUpgrade = appScope.async { resolvePlanBeforeUpgrade() }
    private var shownRecorded = false

    fun recordShown(data: OnboardingUpsellState.Data) {
        if (shownRecorded) return
        shownRecorded = true
        val defaultPlan = data.defaultPaidPlan() ?: return
        appScope.launch {
            recordUpsellShown(
                primaryUserId.first(),
                generalDimensions(defaultPlan.variant.toUpsellModalVariant(), defaultPlan.variant.toOfferId())
            )
        }
    }

    fun recordUpgradeAttempt(plan: OnboardingPlanUpgradeUiModel.Paid) =
        recordUpgradeEvent(plan, recordUpgradeAttempt::invoke)

    fun recordUpgradeSuccess(plan: OnboardingPlanUpgradeUiModel.Paid) =
        recordUpgradeEvent(plan, recordUpgradeSuccess::invoke)

    fun recordUpgradeCancelledByUser(plan: OnboardingPlanUpgradeUiModel.Paid) =
        recordUpgradeEvent(plan, recordUpgradeCancelledByUser::invoke)

    fun recordUpgradeError(plan: OnboardingPlanUpgradeUiModel.Paid) =
        recordUpgradeEvent(plan, recordUpgradeError::invoke)

    private fun recordUpgradeEvent(
        plan: OnboardingPlanUpgradeUiModel.Paid,
        record: suspend (UserId, GeneralDimensions, PlanSpecificDimensions) -> Unit
    ) = appScope.launch {
        record(
            primaryUserId.first(),
            generalDimensions(plan.variant.toUpsellModalVariant(), plan.variant.toOfferId()),
            PlanSpecificDimensions(
                selectedPlan = plan.planInstance.product.planName,
                selectedCycle = plan.planInstance.cycle.name,
                upsellIsPromotional = plan.planInstance is PlanUpgradeInstanceUiModel.Promotional,
                purchaseFlow = when (sdkPurchaseEnabled.get()) {
                    true -> PurchaseFlow.SDK
                    false -> PurchaseFlow.LEGACY
                }
            )
        )
    }

    private suspend fun generalDimensions(modalVariant: UpsellModalVariant, promoCampaign: String?) = GeneralDimensions(
        upsellEntryPoint = UpsellEntryPoint.POST_ONBOARDING,
        planBeforeUpgrade = planBeforeUpgrade.await(),
        modalVariant = modalVariant,
        upsellExperimentFlag = UpsellExperimentFlag(flagName = OnboardingUpsellExperiment.key),
        promoCampaign = promoCampaign
    )

    private fun OnboardingUpsellState.Data.defaultPaidPlan(): OnboardingPlanUpgradeUiModel.Paid? =
        when (val layout = layout) {
            is OnboardingUpsellLayout.PlanPicker -> {
                val paidPlans = paidPlans(layout.defaultCycle)
                paidPlans.firstOrNull { it.planType == layout.preselectedPlan } ?: paidPlans.firstOrNull()
            }

            is OnboardingUpsellLayout.PlanCards -> paidPlans(PlanUpgradeCycle.Yearly).firstOrNull()

            is OnboardingUpsellLayout.SingleOffer -> null
        }

    private fun OnboardingUpsellState.Data.paidPlans(cycle: PlanUpgradeCycle) =
        planUiModels.plansFor(cycle).filterIsInstance<OnboardingPlanUpgradeUiModel.Paid>()
}
