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

package ch.protonmail.android.mailcontentsearch.domain.usecase

import arrow.core.Either
import ch.protonmail.android.mailcommon.domain.model.DataError
import ch.protonmail.android.mailcontentsearch.domain.model.ContentSearchChangeSource
import ch.protonmail.android.mailcontentsearch.domain.repository.ContentSearchSettingsRepository
import me.proton.core.domain.entity.UserId
import javax.inject.Inject

class DisableContentSearch @Inject constructor(
    private val settingsRepository: ContentSearchSettingsRepository
) {

    // Rust persists the disabled flag per account, so this is the whole record of the user's choice.
    // The orchestrator observes the change, drops this account and moves on — there is no per-account
    // worker to cancel.
    suspend operator fun invoke(userId: UserId, source: ContentSearchChangeSource): Either<DataError, Unit> =
        settingsRepository.setEnabled(userId, false, source)
}
