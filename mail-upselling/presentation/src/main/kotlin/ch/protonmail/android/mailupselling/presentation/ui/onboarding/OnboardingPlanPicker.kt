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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import ch.protonmail.android.design.compose.component.ProtonSolidButton
import ch.protonmail.android.design.compose.theme.ProtonDimens
import ch.protonmail.android.design.compose.theme.ProtonTheme
import ch.protonmail.android.mailcommon.presentation.compose.MailDimens
import ch.protonmail.android.mailupselling.domain.model.PlanUpgradePlanType
import ch.protonmail.android.mailupselling.presentation.R
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradeUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingPlanUpgradesListUiModel
import ch.protonmail.android.mailupselling.presentation.model.onboarding.OnboardingUpsellLayout
import ch.protonmail.android.mailupselling.presentation.ui.screen.footer.MailPurchaseButton
import ch.protonmail.android.mailupselling.presentation.ui.screen.footer.MailPurchaseButtonVariant
import ch.protonmail.android.uicomponents.BottomNavigationBarSpacer

@Composable
internal fun OnboardingPlanPicker(
    planUiModels: OnboardingPlanUpgradesListUiModel,
    layout: OnboardingUpsellLayout.PlanPicker,
    actions: PaidPlanCardContent.Actions
) {
    var selectedPlanType by rememberSaveable(stateSaver = PlanTypeSaver) { mutableStateOf(layout.preselectedPlan) }

    OnboardingPlansLayout(
        planUiModels = planUiModels,
        initialCycle = layout.defaultCycle,
        onDismiss = actions.onDismiss,
        bottomBar = { plans ->
            val selectedPlan = plans
                .filterIsInstance<OnboardingPlanUpgradeUiModel.Paid>()
                .firstOrNull { it.planType == selectedPlanType }
            OnboardingPlanPickerBar(selectedPlan, actions)
        }
    ) { plans ->
        Column(modifier = Modifier.selectableGroup()) {
            plans.forEach { plan ->
                when (plan) {
                    is OnboardingPlanUpgradeUiModel.Free -> SelectableFreePlanCard(
                        plan,
                        selected = selectedPlanType == PlanUpgradePlanType.Free,
                        onSelect = { selectedPlanType = PlanUpgradePlanType.Free }
                    )

                    is OnboardingPlanUpgradeUiModel.Paid -> SelectablePaidPlanCard(
                        plan = plan,
                        badgeText = plan.badgeText(layout.recommendedPlan),
                        selected = plan.planType == selectedPlanType,
                        onSelect = { selectedPlanType = plan.planType }
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPlanPickerBar(
    selectedPlan: OnboardingPlanUpgradeUiModel.Paid?,
    actions: PaidPlanCardContent.Actions
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProtonTheme.colors.backgroundInvertedNorm)
            .padding(horizontal = ProtonDimens.Spacing.Large, vertical = ProtonDimens.Spacing.Standard),
        verticalArrangement = Arrangement.spacedBy(ProtonDimens.Spacing.Standard)
    ) {
        if (selectedPlan != null) {
            MailPurchaseButton(
                selectedPlan.planInstance.product,
                ctaText = selectedPlan.ctaText(),
                variant = MailPurchaseButtonVariant.Inverted,
                onPurchaseClicked = { actions.onUpgradeAttempt(selectedPlan) },
                onSuccess = { _ -> actions.onSuccess(selectedPlan) },
                onErrorMessage = { errorMessage ->
                    actions.onUpgradeErrored(selectedPlan)
                    actions.onError(errorMessage)
                    actions.onDismiss()
                },
                onCanceled = { actions.onUpgradeCancelled(selectedPlan) },
                onFailed = { actions.onUpgradeErrored(selectedPlan) }
            )
        }

        ContinueWithFreeButton(onClick = actions.onDismiss)

        if (selectedPlan != null) {
            OnboardingAutoRenewNotice(planUiModel = selectedPlan.planInstance)
        }
        BottomNavigationBarSpacer()
    }
}

@Composable
private fun ContinueWithFreeButton(onClick: () -> Unit) {
    ProtonSolidButton(
        modifier = Modifier
            .height(MailDimens.onboardingBottomButtonHeight)
            .fillMaxWidth(),
        onClick = onClick,
        shape = ProtonTheme.shapes.huge,
        colors = ButtonDefaults.buttonColors(containerColor = ProtonTheme.colors.brandMinus30)
    ) {
        Text(
            text = stringResource(R.string.upselling_onboarding_button_continue_free),
            style = ProtonTheme.typography.titleMedium,
            color = ProtonTheme.colors.brandPlus30,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis
        )
    }
}

@Composable
private fun OnboardingPlanUpgradeUiModel.Paid.ctaText(): String = if (introRenewalPrice() != null) {
    stringResource(
        R.string.upselling_mailbox_plus_promo_cta,
        planInstance.primaryPrice.highlightedPrice.getShorthandFormat()
    )
} else {
    stringResource(
        me.proton.android.core.payment.presentation.R.string.payment_purchase_button_get,
        planInstance.product.header.title
    )
}

private val selectablePlanTypes = listOf(
    PlanUpgradePlanType.Free,
    PlanUpgradePlanType.MailPlus,
    PlanUpgradePlanType.Unlimited
)

private val PlanTypeSaver = Saver<PlanUpgradePlanType, Int>(
    save = { selectablePlanTypes.indexOf(it) },
    restore = { selectablePlanTypes[it] }
)
