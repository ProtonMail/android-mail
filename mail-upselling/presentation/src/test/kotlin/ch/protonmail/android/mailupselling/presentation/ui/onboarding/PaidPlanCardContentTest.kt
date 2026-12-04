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

package ch.protonmail.android.mailupselling.presentation.ui.onboarding

import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradePlanType
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradeUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradePriceUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeVariant
import io.mockk.every
import io.mockk.mockk
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class PaidPlanCardContentTest {

    @Test
    fun `intro renewal price is the renewal price of a monthly intro plan`() {
        // Given
        val plan = paid(intro(), PlanUpgradeCycle.Monthly)

        // When
        val actual = plan.introRenewalPrice()

        // Then
        assertEquals("USD\u00A05.99", actual)
    }

    @Test
    fun `intro renewal price is null for a yearly intro plan`() {
        // Given
        val plan = paid(intro(), PlanUpgradeCycle.Yearly)

        // When
        val actual = plan.introRenewalPrice()

        // Then
        assertNull(actual)
    }

    @Test
    fun `intro renewal price is null for a standard plan`() {
        // Given
        val plan = paid(mockk<PlanUpgradeInstanceUiModel.Standard>(), PlanUpgradeCycle.Monthly)

        // When
        val actual = plan.introRenewalPrice()

        // Then
        assertNull(actual)
    }

    private fun intro() = mockk<PlanUpgradeInstanceUiModel.Promotional.IntroductoryPrice> {
        every { renewalPrice } returns PlanUpgradePriceUiModel(rawAmount = BigDecimal("5.99"), currencyCode = "USD")
    }

    private fun paid(instance: PlanUpgradeInstanceUiModel, cycle: PlanUpgradeCycle) = OnboardingPlanUpgradeUiModel.Paid(
        planType = PlanUpgradePlanType.MailPlus,
        variant = if (instance is PlanUpgradeInstanceUiModel.Promotional.IntroductoryPrice) {
            PlanUpgradeVariant.IntroductoryPrice
        } else {
            PlanUpgradeVariant.Normal.MailPlus
        },
        entitlements = emptyList(),
        cycle = cycle,
        planInstance = instance
    )
}
