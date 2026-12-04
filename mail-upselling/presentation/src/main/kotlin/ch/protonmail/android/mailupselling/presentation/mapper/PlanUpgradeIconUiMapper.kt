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

package ch.protonmail.android.mailupselling.presentation.mapper

import ch.protonmail.android.mailupselling.domain.model.UpsellingEntryPoint
import ch.protonmail.android.mailupselling.presentation.R
import ch.protonmail.android.mailupselling.presentation.model.UpsellContentTheme
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeIconUiModel
import ch.protonmail.android.mailupselling.presentation.model.planupgrades.PlanUpgradeVariant
import javax.inject.Inject

internal class PlanUpgradeIconUiMapper @Inject constructor() {

    fun toUiModel(
        upsellingEntryPoint: UpsellingEntryPoint.Feature,
        variant: PlanUpgradeVariant,
        theme: UpsellContentTheme?
    ): PlanUpgradeIconUiModel {

        if (theme != null && variant !is PlanUpgradeVariant.BlackFriday) {
            return PlanUpgradeIconUiModel(theme.headerDrawable)
        }

        if (upsellingEntryPoint == UpsellingEntryPoint.Feature.ByoeStorage ||
            upsellingEntryPoint == UpsellingEntryPoint.Feature.ByoeConnectionLimit
        ) {
            return PlanUpgradeIconUiModel(R.drawable.illustration_upselling_byoe_storage)
        }

        val drawableRes = when (variant) {
            PlanUpgradeVariant.SocialProof -> R.drawable.ic_mail_social_proof
            PlanUpgradeVariant.BlackFriday.Wave1,
            PlanUpgradeVariant.BlackFriday.Wave2 -> R.drawable.black_friday_bg

            PlanUpgradeVariant.SpringPromo.Wave1,
            PlanUpgradeVariant.SpringPromo.Wave2 -> R.drawable.spring_promo_header

            PlanUpgradeVariant.SummerCampaign.Wave1,
            PlanUpgradeVariant.SummerCampaign.Wave2 -> R.drawable.summer_campaign_bg

            PlanUpgradeVariant.FallPromo.Wave1,
            PlanUpgradeVariant.FallPromo.Wave2 -> R.drawable.fall_promo_bg

            PlanUpgradeVariant.Normal.Unlimited -> R.drawable.illustration_upselling_unlimited

            else -> when (upsellingEntryPoint) {
                UpsellingEntryPoint.Feature.AutoDelete -> R.drawable.illustration_upselling_auto_delete
                UpsellingEntryPoint.Feature.ContactGroups -> R.drawable.illustration_upselling_contact_groups
                UpsellingEntryPoint.Feature.Folders -> R.drawable.illustration_upselling_labels
                UpsellingEntryPoint.Feature.Labels -> R.drawable.illustration_upselling_labels
                UpsellingEntryPoint.Feature.MobileSignature -> R.drawable.illustration_upselling_mobile_signature
                UpsellingEntryPoint.Feature.ScheduleSend -> R.drawable.illustration_upselling_schedule_send
                UpsellingEntryPoint.Feature.Snooze -> R.drawable.illustration_upselling_snooze
                UpsellingEntryPoint.Feature.ByoeStorage,
                UpsellingEntryPoint.Feature.ByoeConnectionLimit -> R.drawable.illustration_upselling_byoe_storage

                UpsellingEntryPoint.Feature.PostOnboarding,
                UpsellingEntryPoint.Feature.PlusUnlimited,
                UpsellingEntryPoint.Feature.Sidebar,
                UpsellingEntryPoint.Feature.Navbar -> R.drawable.illustration_upselling_mailbox
            }
        }

        return PlanUpgradeIconUiModel(drawableRes)
    }
}
