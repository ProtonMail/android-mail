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

package ch.protonmail.android.mailupselling.presentation.model.onboarding

import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceUiModel

internal data class OnboardingPlanUpgradesListUiModel(
    val monthlyPlans: List<OnboardingPlanUpgradeUiModel>,
    val yearlyPlans: List<OnboardingPlanUpgradeUiModel>
) {

    val yearlyDiscountRate: Int?
        get() = yearlyPlans
            .filterIsInstance<OnboardingPlanUpgradeUiModel.Paid>()
            .map { it.planInstance }
            .filterIsInstance<PlanUpgradeInstanceUiModel.Standard>()
            .mapNotNull { it.discountRate }
            .maxOrNull()

    fun plansFor(cycle: PlanUpgradeCycle): List<OnboardingPlanUpgradeUiModel> = when (cycle) {
        PlanUpgradeCycle.Yearly -> yearlyPlans
        PlanUpgradeCycle.Monthly -> monthlyPlans
    }
}
