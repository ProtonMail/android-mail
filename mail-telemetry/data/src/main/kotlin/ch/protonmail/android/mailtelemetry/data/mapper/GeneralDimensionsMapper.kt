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

package ch.protonmail.android.mailtelemetry.data.mapper

import ch.protonmail.android.mailcommon.data.mapper.LocalGeneralDimensions
import ch.protonmail.android.mailcommon.data.mapper.LocalUpsellEntryPoint
import ch.protonmail.android.mailcommon.data.mapper.LocalUpsellExperimentFlag
import ch.protonmail.android.mailcommon.data.mapper.LocalUpsellModalVariant
import ch.protonmail.android.mailtelemetry.domain.model.GeneralDimensions
import ch.protonmail.android.mailtelemetry.domain.model.UpsellEntryPoint
import ch.protonmail.android.mailtelemetry.domain.model.UpsellExperimentFlag
import ch.protonmail.android.mailtelemetry.domain.model.UpsellModalVariant

fun GeneralDimensions.toLocal() = LocalGeneralDimensions(
    upsellEntryPoint = this.upsellEntryPoint.toLocal(),
    planBeforeUpgrade = this.planBeforeUpgrade,
    modalVariant = this.modalVariant.toLocal(),
    upsellExperimentFlag = this.upsellExperimentFlag.toLocal(),
    promoCampaign = this.promoCampaign
)

fun UpsellEntryPoint.toLocal() = when (this) {
    UpsellEntryPoint.AUTO_DELETE_MESSAGES -> LocalUpsellEntryPoint.AUTO_DELETE_MESSAGES
    UpsellEntryPoint.AUTO_TRIGGER -> LocalUpsellEntryPoint.AUTO_TRIGGER
    UpsellEntryPoint.CONTACT_GROUPS -> LocalUpsellEntryPoint.CONTACT_GROUPS
    UpsellEntryPoint.DOLLAR_PROMO -> LocalUpsellEntryPoint.DOLLAR_PROMO
    UpsellEntryPoint.FOLDERS_CREATION -> LocalUpsellEntryPoint.FOLDERS_CREATION
    UpsellEntryPoint.LABELS_CREATION -> LocalUpsellEntryPoint.LABELS_CREATION
    UpsellEntryPoint.MAILBOX_TOP_BAR -> LocalUpsellEntryPoint.MAILBOX_TOP_BAR
    UpsellEntryPoint.NAVBAR_UPSELL -> LocalUpsellEntryPoint.NAVBAR_UPSELL
    UpsellEntryPoint.MOBILE_SIGNATURE_EDIT -> LocalUpsellEntryPoint.MOBILE_SIGNATURE_EDIT
    UpsellEntryPoint.POST_ONBOARDING -> LocalUpsellEntryPoint.POST_ONBOARDING
    UpsellEntryPoint.SCHEDULE_SEND -> LocalUpsellEntryPoint.SCHEDULE_SEND
    UpsellEntryPoint.SNOOZE -> LocalUpsellEntryPoint.SNOOZE
    UpsellEntryPoint.SETTINGS_UPSELL -> LocalUpsellEntryPoint.SETTINGS_UPSELL
}

fun UpsellModalVariant.toLocal() = when (this) {
    UpsellModalVariant.COMPARISON_PLUS -> LocalUpsellModalVariant.COMPARISON_PLUS
    UpsellModalVariant.COMPARISON_UNLIMITED -> LocalUpsellModalVariant.COMPARISON_UNLIMITED
    UpsellModalVariant.MONTHLY_TO_YEARLY_PLUS -> LocalUpsellModalVariant.MONTHLY_TO_YEARLY_PLUS
    UpsellModalVariant.MONTHLY_TO_YEARLY_UNLIMITED -> LocalUpsellModalVariant.MONTHLY_TO_YEARLY_UNLIMITED
    UpsellModalVariant.PLUS_TO_UNLIMITED_GENERIC -> LocalUpsellModalVariant.GENERIC
    UpsellModalVariant.PLUS_TO_UNLIMITED_INBOX_THREAT_PROTECTION -> LocalUpsellModalVariant.INBOX_THREAT_PROTECTION
    UpsellModalVariant.PLUS_TO_UNLIMITED_INBOX_UNLIMITED_ALIASES -> LocalUpsellModalVariant.INBOX_UNLIMITED_ALIASES
    UpsellModalVariant.PLUS_TO_UNLIMITED_DRIVE -> LocalUpsellModalVariant.DRIVE
    UpsellModalVariant.PLUS_TO_UNLIMITED_VPN_BROWSE_SECURELY -> LocalUpsellModalVariant.VPN_BROWSE_SECURELY
    UpsellModalVariant.PLUS_TO_UNLIMITED_VPN_UNBLOCK_STREAMING -> LocalUpsellModalVariant.VPN_UNBLOCK_STREAMING
    UpsellModalVariant.PLUS_TO_UNLIMITED_PASS -> LocalUpsellModalVariant.PASS
}

fun UpsellExperimentFlag.toLocal() = LocalUpsellExperimentFlag(
    flagName = this.flagName
)
