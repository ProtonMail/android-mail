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

package ch.protonmail.android.mailcontentsearch.data.repository

import arrow.core.Either
import arrow.core.flatten
import ch.protonmail.android.mailcommon.domain.coroutines.IODispatcher
import ch.protonmail.android.mailcommon.domain.model.DataError
import ch.protonmail.android.mailcontentsearch.data.mapper.toSearchChangeSource
import ch.protonmail.android.mailcontentsearch.domain.model.ContentSearchChangeSource
import ch.protonmail.android.mailcontentsearch.domain.repository.ContentSearchSettingsRepository
import ch.protonmail.android.mailsession.data.usecase.ExecuteWithUserSession
import ch.protonmail.android.mailsession.data.wrapper.SyncServiceWrapper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import me.proton.core.domain.entity.UserId
import javax.inject.Inject

class ContentSearchSettingsRepositoryImpl @Inject constructor(
    private val executeWithUserSession: ExecuteWithUserSession,
    private val syncService: SyncServiceWrapper,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher
) : ContentSearchSettingsRepository {

    private val enabledChanges = MutableSharedFlow<UserId>(extraBufferCapacity = 8)

    override suspend fun isFeatureEnabled(userId: UserId): Either<DataError, Boolean> =
        executeWithUserSession(userId) { wrapper ->
            wrapper.getRustUserSession().isContentSearchFfEnabled()
        }

    override suspend fun isEnabled(userId: UserId): Either<DataError, Boolean> =
        executeWithUserSession(userId) { wrapper ->
            syncService.isEnabled(wrapper)
        }.flatten()

    override fun observeIsEnabled(userId: UserId): Flow<Boolean> = enabledChanges
        .filter { it == userId }
        .onStart { emit(userId) }
        .map { isEnabled(userId).getOrNull() ?: false }
        .distinctUntilChanged()
        .flowOn(ioDispatcher)

    override suspend fun setEnabled(
        userId: UserId,
        enabled: Boolean,
        source: ContentSearchChangeSource
    ): Either<DataError, Unit> = executeWithUserSession(userId) { wrapper ->
        syncService.setEnabled(wrapper, enabled, source.toSearchChangeSource())
    }.flatten().also { result ->
        result.onRight { enabledChanges.tryEmit(userId) }
    }
}
