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

package ch.protonmail.android.mailtelemetry.data.local

import ch.protonmail.android.mailcommon.data.mapper.LocalGeneralDimensions
import ch.protonmail.android.mailcommon.data.mapper.LocalPlanSpecificDimensions
import ch.protonmail.android.mailsession.domain.wrapper.MailUserSessionWrapper

interface UpsellingTelemetryDataSource {

    suspend fun recordUpgradeAttempt(
        mailUserSession: MailUserSessionWrapper,
        general: LocalGeneralDimensions,
        planSpecific: LocalPlanSpecificDimensions
    )

    suspend fun recordUpgradeCancelledByUser(
        mailUserSession: MailUserSessionWrapper,
        general: LocalGeneralDimensions,
        planSpecific: LocalPlanSpecificDimensions
    )

    suspend fun recordUpgradeError(
        mailUserSession: MailUserSessionWrapper,
        general: LocalGeneralDimensions,
        planSpecific: LocalPlanSpecificDimensions
    )

    suspend fun recordUpgradeSuccess(
        mailUserSession: MailUserSessionWrapper,
        general: LocalGeneralDimensions,
        planSpecific: LocalPlanSpecificDimensions
    )

    suspend fun recordUpsellButtonTapped(mailUserSession: MailUserSessionWrapper, general: LocalGeneralDimensions)

    suspend fun recordUpsellShown(mailUserSession: MailUserSessionWrapper, general: LocalGeneralDimensions)
}
