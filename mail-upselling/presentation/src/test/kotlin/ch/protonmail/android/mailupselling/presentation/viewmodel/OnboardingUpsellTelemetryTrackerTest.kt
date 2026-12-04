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

import ch.protonmail.android.mailfeatureflags.domain.model.FeatureFlag
import ch.protonmail.android.mailsession.domain.usecase.ObservePrimaryUserId
import ch.protonmail.android.mailtelemetry.domain.model.GeneralDimensions
import ch.protonmail.android.mailtelemetry.domain.model.PlanSpecificDimensions
import ch.protonmail.android.mailtelemetry.domain.model.PurchaseFlow
import ch.protonmail.android.mailtelemetry.domain.model.UpsellEntryPoint
import ch.protonmail.android.mailtelemetry.domain.model.UpsellExperimentFlag
import ch.protonmail.android.mailtelemetry.domain.model.UpsellModalVariant
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeAttempt
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpgradeSuccess
import ch.protonmail.android.mailtelemetry.domain.usecase.RecordUpsellShown
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.domain.usecase.ResolvePlanBeforeUpgrade
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradeUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradesListUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellLayout
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellState
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeVariant
import ch.protonmail.android.testdata.user.UserTestData
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

internal class OnboardingUpsellTelemetryTrackerTest {

    private val recordUpsellShown = mockk<RecordUpsellShown>(relaxUnitFun = true)
    private val recordUpgradeAttempt = mockk<RecordUpgradeAttempt>(relaxUnitFun = true)
    private val recordUpgradeSuccess = mockk<RecordUpgradeSuccess>(relaxUnitFun = true)
    private val resolvePlanBeforeUpgrade = mockk<ResolvePlanBeforeUpgrade> {
        coEvery { this@mockk() } returns "free"
    }
    private val sdkPurchaseEnabled = mockk<FeatureFlag<Boolean>> {
        coEvery { get() } returns true
    }
    private val observePrimaryUserId = mockk<ObservePrimaryUserId> {
        coEvery { this@mockk() } returns flowOf(UserTestData.Primary.userId)
    }

    private val tracker = OnboardingUpsellTelemetryTracker(
        recordUpsellShown,
        recordUpgradeAttempt,
        recordUpgradeSuccess,
        resolvePlanBeforeUpgrade,
        sdkPurchaseEnabled,
        observePrimaryUserId,
        CoroutineScope(UnconfinedTestDispatcher())
    )

    @Test
    fun `should record one shown upsell and the attempt with the tapped plan's campaign`() = runTest {
        // Given
        val unlimitedYearly = mockk<OnboardingPlanUpgradeUiModel.Paid> {
            every { variant } returns PlanUpgradeVariant.IntroductoryPrice
            every { planInstance } returns mockk<PlanUpgradeInstanceUiModel.Standard> {
                every { product.planName } returns "bundle2022"
                every { cycle } returns PlanUpgradeCycle.Yearly
            }
        }
        val mailPlusYearly = mockk<OnboardingPlanUpgradeUiModel.Paid> {
            every { variant } returns PlanUpgradeVariant.Normal.MailPlus
            every { planInstance } returns mockk<PlanUpgradeInstanceUiModel.Standard> {
                every { product.planName } returns "mail2022"
                every { cycle } returns PlanUpgradeCycle.Yearly
            }
        }
        val data = OnboardingUpsellState.Data(
            OnboardingPlanUpgradesListUiModel(
                monthlyPlans = emptyList(),
                yearlyPlans = listOf(unlimitedYearly, mailPlusYearly)
            ),
            OnboardingUpsellLayout.PlanCards
        )

        // When
        tracker.recordShown(data)
        tracker.recordShown(data)
        tracker.recordUpgradeAttempt(mailPlusYearly)

        // Then
        coVerify(exactly = 1) {
            recordUpsellShown(
                UserTestData.Primary.userId,
                generalDimensions(UpsellModalVariant.COMPARISON_PLUS, "intro_price")
            )
            recordUpgradeAttempt(
                UserTestData.Primary.userId,
                generalDimensions(UpsellModalVariant.COMPARISON_PLUS, promoCampaign = null),
                PlanSpecificDimensions(
                    selectedPlan = "mail2022",
                    selectedCycle = "Yearly",
                    upsellIsPromotional = false,
                    purchaseFlow = PurchaseFlow.SDK
                )
            )
        }
    }

    private fun generalDimensions(modalVariant: UpsellModalVariant, promoCampaign: String?) = GeneralDimensions(
        upsellEntryPoint = UpsellEntryPoint.POST_ONBOARDING,
        planBeforeUpgrade = "free",
        modalVariant = modalVariant,
        upsellExperimentFlag = UpsellExperimentFlag(flagName = "MailMobileOnboardingUpsellExperiment"),
        promoCampaign = promoCampaign
    )
}
