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

package ch.protonmail.android.mailtelemetry.domain.model

data class GeneralDimensions(
    val upsellEntryPoint: UpsellEntryPoint,
    val planBeforeUpgrade: String,
    val modalVariant: UpsellModalVariant,
    val upsellExperimentFlag: UpsellExperimentFlag,
    val promoCampaign: String?
)

data class UpsellExperimentFlag(
    val flagName: String
)

enum class UpsellEntryPoint {

    AUTO_DELETE_MESSAGES,
    AUTO_TRIGGER,
    CONTACT_GROUPS,
    DOLLAR_PROMO,
    FOLDERS_CREATION,
    LABELS_CREATION,
    MAILBOX_TOP_BAR,
    NAVBAR_UPSELL,
    MOBILE_SIGNATURE_EDIT,
    POST_ONBOARDING,
    SCHEDULE_SEND,
    SNOOZE,
    SETTINGS_UPSELL
}

enum class UpsellModalVariant {

    COMPARISON_PLUS,
    COMPARISON_UNLIMITED,
    MONTHLY_TO_YEARLY_PLUS,
    MONTHLY_TO_YEARLY_UNLIMITED,
    PLUS_TO_UNLIMITED_GENERIC,
    PLUS_TO_UNLIMITED_INBOX_THREAT_PROTECTION,
    PLUS_TO_UNLIMITED_INBOX_UNLIMITED_ALIASES,
    PLUS_TO_UNLIMITED_DRIVE,
    PLUS_TO_UNLIMITED_VPN_BROWSE_SECURELY,
    PLUS_TO_UNLIMITED_VPN_UNBLOCK_STREAMING,
    PLUS_TO_UNLIMITED_PASS
}
