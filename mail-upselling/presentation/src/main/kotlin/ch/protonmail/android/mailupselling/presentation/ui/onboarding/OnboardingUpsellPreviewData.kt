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

package ch.protonmail.android.mailupselling.presentation.ui.onboarding

import ch.protonmail.android.mailcommon.presentation.model.TextUiModel
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradeCycle
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradePlanType
import ch.protonmail.android.mailupselling.domain.model.YearlySaving
import ch.protonmail.android.mailupselling.presentation.R
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradeUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradesListUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellLayout
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellState
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeEntitlementListUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeInstanceUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradePriceUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeVariant
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PromoKind
import java.math.BigDecimal
import me.proton.android.core.payment.domain.model.ProductDetailHeader
import me.proton.android.core.payment.domain.model.ProductOfferToken
import me.proton.android.core.payment.presentation.model.Product

internal object OnboardingUpsellPreviewData {

    private val mailPlusIntroInstance = PlanUpgradeInstanceUiModel.Promotional(
        promoKind = PromoKind.IntroPrice,
        params = PlanUpgradeInstanceUiModel.Promotional.Params(
            name = "Mail Plus",
            pricePerCycle = price("5.99"),
            promotionalPrice = price("1"),
            renewalPrice = price("5.99"),
            yearlySaving = null,
            discountRate = null,
            cycle = PlanUpgradeCycle.Monthly,
            product = product("Mail Plus", PlanUpgradeCycle.Monthly)
        )
    )

    private val mailPlusYearlyInstance = yearly("Mail Plus", "3.99", "47.90", "23.98", discountRate = 33)

    private val mailPlusEntitlements = entitlements(
        "15 GB storage" to R.drawable.ic_storage,
        "10 email addresses" to R.drawable.ic_proton_envelope,
        "Support for 1 custom email domain" to R.drawable.ic_proton_envelope
    )

    private val unlimitedEntitlements = entitlements(
        "500 GB storage" to R.drawable.ic_storage,
        "15 email addresses" to R.drawable.ic_proton_envelope,
        "Support for 3 custom email domains" to R.drawable.ic_proton_envelope
    )

    val mailPlusMonthlyIntro = OnboardingPlanUpgradeUiModel.Paid(
        PlanUpgradePlanType.MailPlus,
        variant = PlanUpgradeVariant.IntroductoryPrice,
        entitlements = mailPlusEntitlements,
        cycle = PlanUpgradeCycle.Monthly,
        mailPlusIntroInstance
    )

    val mailPlusYearly = OnboardingPlanUpgradeUiModel.Paid(
        PlanUpgradePlanType.MailPlus,
        variant = PlanUpgradeVariant.Normal.MailPlus,
        entitlements = mailPlusEntitlements,
        cycle = PlanUpgradeCycle.Yearly,
        mailPlusYearlyInstance
    )

    val unlimitedMonthly = OnboardingPlanUpgradeUiModel.Paid(
        PlanUpgradePlanType.Unlimited,
        variant = PlanUpgradeVariant.Normal.Unlimited,
        entitlements = unlimitedEntitlements,
        cycle = PlanUpgradeCycle.Monthly,
        monthly("Proton Unlimited", "14.99")
    )

    val unlimitedYearly = OnboardingPlanUpgradeUiModel.Paid(
        PlanUpgradePlanType.Unlimited,
        variant = PlanUpgradeVariant.Normal.Unlimited,
        entitlements = unlimitedEntitlements,
        cycle = PlanUpgradeCycle.Yearly,
        yearly("Proton Unlimited", "9.92", "119.00", "60.88", discountRate = 34)
    )

    val freePlan = OnboardingPlanUpgradeUiModel.Free(
        planName = TextUiModel("Proton Free"),
        entitlements = entitlements(
            "1 GB storage" to R.drawable.ic_storage,
            "1 email address" to R.drawable.ic_proton_envelope
        ),
        currency = CURRENCY
    )

    val freeVisibleLayout = OnboardingUpsellLayout.PlanPicker(
        defaultCycle = PlanUpgradeCycle.Yearly,
        preselectedPlan = PlanUpgradePlanType.Free,
        recommendedPlan = null
    )

    val freeVisibleIntroLayout = OnboardingUpsellLayout.PlanPicker(
        defaultCycle = PlanUpgradeCycle.Monthly,
        preselectedPlan = PlanUpgradePlanType.MailPlus,
        recommendedPlan = PlanUpgradePlanType.MailPlus
    )

    fun dataState(layout: OnboardingUpsellLayout): OnboardingUpsellState.Data {
        val mailPlusFirst = layout is OnboardingUpsellLayout.PlanPicker && layout.recommendedPlan != null
        val monthlyPlans = if (mailPlusFirst) {
            listOf(mailPlusMonthlyIntro, unlimitedMonthly, freePlan)
        } else {
            listOf(unlimitedMonthly, mailPlusMonthlyIntro, freePlan)
        }
        val yearlyPlans = if (mailPlusFirst) {
            listOf(mailPlusYearly, unlimitedYearly, freePlan)
        } else {
            listOf(unlimitedYearly, mailPlusYearly, freePlan)
        }
        return OnboardingUpsellState.Data(OnboardingPlanUpgradesListUiModel(monthlyPlans, yearlyPlans), layout)
    }
}

private const val CURRENCY = "USD"

private fun price(amount: String) = PlanUpgradePriceUiModel(rawAmount = BigDecimal(amount), currencyCode = CURRENCY)

private fun product(title: String, cycle: PlanUpgradeCycle) = Product(
    planName = title,
    productId = "$title-${cycle.months}",
    accountId = "account",
    cycle = cycle.months,
    header = ProductDetailHeader(title, "Description", "", "", false),
    offerToken = ProductOfferToken(""),
    entitlements = emptyList(),
    amount = 0L,
    currency = CURRENCY
)

private fun monthly(name: String, amount: String) = PlanUpgradeInstanceUiModel.Standard(
    name = name,
    pricePerCycle = price(amount),
    totalPrice = price(amount),
    yearlySaving = null,
    discountRate = null,
    cycle = PlanUpgradeCycle.Monthly,
    product = product(name, PlanUpgradeCycle.Monthly)
)

private fun yearly(
    name: String,
    perMonth: String,
    total: String,
    saving: String,
    discountRate: Int
) = PlanUpgradeInstanceUiModel.Standard(
    name = name,
    pricePerCycle = price(perMonth),
    totalPrice = price(total),
    yearlySaving = YearlySaving(CURRENCY, BigDecimal(saving)),
    discountRate = discountRate,
    cycle = PlanUpgradeCycle.Yearly,
    product = product(name, PlanUpgradeCycle.Yearly)
)

private fun entitlements(vararg items: Pair<String, Int>) = items.map { (text, icon) ->
    PlanUpgradeEntitlementListUiModel.Local(TextUiModel(text), icon)
}
