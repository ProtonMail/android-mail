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

package ch.protonmail.android.mailupselling.presentation.reducer

import arrow.core.right
import ch.protonmail.android.mailupselling.domain.model.OnboardingUpsellVariant
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradePlanType
import ch.protonmail.android.mailupselling.presentation.OnboardingUpsellingReducer
import ch.protonmail.android.mailupselling.presentation.mapper.OnboardingPlanUpgradeUiMapper
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradeUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradesListUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellLayout
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellOperation.OnboardingUpsellEvent
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellState
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import me.proton.core.domain.entity.UserId
import kotlin.test.Test
import kotlin.test.assertEquals

internal class OnboardingUpsellingReducerLayoutTest {

    private val mapper = mockk<OnboardingPlanUpgradeUiMapper>()
    private val reducer = OnboardingUpsellingReducer(mapper)

    @Test
    fun `free visible intro puts mail plus first and preselects it on the monthly tab`() = runTest {
        // Given
        val unlimited = paidPlan(PlanUpgradePlanType.Unlimited)
        val mailPlus = paidPlan(PlanUpgradePlanType.MailPlus)
        val free = mockk<OnboardingPlanUpgradeUiModel.Free>()
        coEvery { mapper.toUiModel(any()) } returns OnboardingPlanUpgradesListUiModel(
            monthlyPlans = listOf(unlimited, mailPlus, free),
            yearlyPlans = listOf(unlimited, mailPlus, free)
        ).right()

        // When
        val state = reducer.newStateFrom(
            OnboardingUpsellEvent.DataLoaded(UserId("user-id"), emptyList(), OnboardingUpsellVariant.FreeVisibleIntro)
        )

        // Then
        val expected = OnboardingUpsellState.Data(
            planUiModels = OnboardingPlanUpgradesListUiModel(
                monthlyPlans = listOf(mailPlus, unlimited, free),
                yearlyPlans = listOf(mailPlus, unlimited, free)
            ),
            layout = OnboardingUpsellLayout.PlanPicker(
                defaultCycle = PlanUpgradeCycle.Monthly,
                preselectedPlan = PlanUpgradePlanType.MailPlus,
                recommendedPlan = PlanUpgradePlanType.MailPlus
            )
        )
        assertEquals(expected, state)
    }

    @Test
    fun `single offer hands over to the upsell screen`() = runTest {
        // Given
        val plans = mockk<OnboardingPlanUpgradesListUiModel>()
        coEvery { mapper.toUiModel(any()) } returns plans.right()

        // When
        val state = reducer.newStateFrom(
            OnboardingUpsellEvent.DataLoaded(UserId("user-id"), emptyList(), OnboardingUpsellVariant.SingleOffer)
        )

        // Then
        assertEquals(OnboardingUpsellState.Data(plans, OnboardingUpsellLayout.SingleOffer), state)
    }

    private fun paidPlan(planType: PlanUpgradePlanType) = mockk<OnboardingPlanUpgradeUiModel.Paid> {
        every { this@mockk.planType } returns planType
    }
}
