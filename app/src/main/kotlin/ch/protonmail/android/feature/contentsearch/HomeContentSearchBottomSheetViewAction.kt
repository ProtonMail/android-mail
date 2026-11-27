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

package ch.protonmail.android.feature.contentsearch

import ch.protonmail.android.mailcontentsearch.domain.model.ContentSearchChangeSource

sealed interface HomeContentSearchBottomSheetViewAction {

    /** Open the sheet for an account that has content search off. The spotlight asks for this. */
    data object RequestToEnable : HomeContentSearchBottomSheetViewAction

    data object Dismiss : HomeContentSearchBottomSheetViewAction
    data class EnableForPrimaryUser(val source: ContentSearchChangeSource) : HomeContentSearchBottomSheetViewAction
    data class ToggleMobileData(val enabled: Boolean) : HomeContentSearchBottomSheetViewAction
}
