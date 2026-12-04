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

package ch.protonmail.android.mailupselling.presentation.model.onboarding

import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradePlanType
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeVariant
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class OnboardingPlanUpgradesListUiModelTest {

    @Test
    fun `yearly discount is the highest among the yearly paid plans`() {
        // Given
        val plans = listOf(
            paid(standard(discountRate = 33)),
            paid(standard(discountRate = 34)),
            free()
        )

        // When
        val actual = OnboardingPlanUpgradesListUiModel(emptyList(), plans).yearlyDiscountRate

        // Then
        assertEquals(34, actual)
    }

    @Test
    fun `yearly discount ignores promo priced yearly plans`() {
        // Given
        val plans = listOf(
            paid(standard(discountRate = 33)),
            paid(promo<PlanUpgradeInstanceUiModel.Promotional.IntroductoryPrice>(discountRate = 50)),
            paid(promo<PlanUpgradeInstanceUiModel.Promotional.BlackFriday>(discountRate = 60))
        )

        // When
        val actual = OnboardingPlanUpgradesListUiModel(emptyList(), plans).yearlyDiscountRate

        // Then
        assertEquals(33, actual)
    }

    @Test
    fun `yearly discount is null when no yearly plan has one`() {
        // Given
        val plans = listOf(paid(standard(discountRate = null)), free())

        // When
        val actual = OnboardingPlanUpgradesListUiModel(emptyList(), plans).yearlyDiscountRate

        // Then
        assertNull(actual)
    }

    private fun standard(discountRate: Int?) = mockk<PlanUpgradeInstanceUiModel.Standard> {
        every { this@mockk.discountRate } returns discountRate
    }

    private inline fun <reified T : PlanUpgradeInstanceUiModel.Promotional> promo(discountRate: Int?) = mockk<T> {
        every { this@mockk.discountRate } returns discountRate
    }

    private fun paid(instance: PlanUpgradeInstanceUiModel): OnboardingPlanUpgradeUiModel.Paid {
        return OnboardingPlanUpgradeUiModel.Paid(
            planType = PlanUpgradePlanType.MailPlus,
            variant = PlanUpgradeVariant.Normal.MailPlus,
            entitlements = emptyList(),
            cycle = PlanUpgradeCycle.Yearly,
            planInstance = instance
        )
    }

    private fun free() = OnboardingPlanUpgradeUiModel.Free(
        planName = mockk(),
        entitlements = emptyList(),
        currency = "USD"
    )
}
