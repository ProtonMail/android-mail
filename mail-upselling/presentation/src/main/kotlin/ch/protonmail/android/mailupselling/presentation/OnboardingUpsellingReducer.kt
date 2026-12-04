/*
 * Copyright (c) 2025 Proton Technologies AG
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

package ch.protonmail.android.mailupselling.presentation

import arrow.core.getOrElse
import ch.protonmail.android.mailupselling.domain.model.OnboardingUpsellVariant
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradePlanType
import ch.protonmail.android.mailupselling.presentation.mapper.OnboardingPlanUpgradeUiMapper
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradeUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradesListUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellLayout
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellOperation
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellOperation.OnboardingUpsellEvent
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellState
import timber.log.Timber
import javax.inject.Inject

internal class OnboardingUpsellingReducer @Inject constructor(
    private val mapper: OnboardingPlanUpgradeUiMapper
) {

    suspend fun newStateFrom(operation: OnboardingUpsellOperation): OnboardingUpsellState {
        return when (operation) {
            is OnboardingUpsellEvent.DataLoaded -> reducePlansListToNewState(operation)
            is OnboardingUpsellEvent.LoadingError -> reduceErrorEvent(operation)
            is OnboardingUpsellEvent.UnsupportedFlow -> reduceUnsupportedFlow(operation)
        }
    }

    private suspend fun reducePlansListToNewState(operation: OnboardingUpsellEvent.DataLoaded): OnboardingUpsellState {
        val uiModel = mapper.toUiModel(operation.productDetails).getOrElse {
            return OnboardingUpsellState.Error
        }

        return when (operation.variant) {
            OnboardingUpsellVariant.Control -> OnboardingUpsellState.Data(uiModel, OnboardingUpsellLayout.PlanCards)
            OnboardingUpsellVariant.FreeVisible -> OnboardingUpsellState.Data(
                uiModel,
                OnboardingUpsellLayout.PlanPicker(
                    defaultCycle = PlanUpgradeCycle.Yearly,
                    preselectedPlan = PlanUpgradePlanType.Free,
                    recommendedPlan = null
                )
            )

            OnboardingUpsellVariant.FreeVisibleIntro -> OnboardingUpsellState.Data(
                uiModel.withPlanFirst(PlanUpgradePlanType.MailPlus),
                OnboardingUpsellLayout.PlanPicker(
                    defaultCycle = PlanUpgradeCycle.Monthly,
                    preselectedPlan = PlanUpgradePlanType.MailPlus,
                    recommendedPlan = PlanUpgradePlanType.MailPlus
                )
            )

            OnboardingUpsellVariant.SingleOffer ->
                OnboardingUpsellState.Data(uiModel, OnboardingUpsellLayout.SingleOffer)
        }
    }

    private fun OnboardingPlanUpgradesListUiModel.withPlanFirst(planType: PlanUpgradePlanType) = copy(
        monthlyPlans = monthlyPlans.withPlanFirst(planType),
        yearlyPlans = yearlyPlans.withPlanFirst(planType)
    )

    private fun List<OnboardingPlanUpgradeUiModel>.withPlanFirst(planType: PlanUpgradePlanType) =
        sortedByDescending { it is OnboardingPlanUpgradeUiModel.Paid && it.planType == planType }

    private fun reduceErrorEvent(event: OnboardingUpsellEvent.LoadingError) = when (event) {
        OnboardingUpsellEvent.LoadingError.NoUserId -> OnboardingUpsellState.Error
    }

    private fun reduceUnsupportedFlow(event: OnboardingUpsellEvent.UnsupportedFlow): OnboardingUpsellState {
        Timber.d("Unsupported upselling flow - $event")
        return OnboardingUpsellState.UnsupportedFlow
    }
}
