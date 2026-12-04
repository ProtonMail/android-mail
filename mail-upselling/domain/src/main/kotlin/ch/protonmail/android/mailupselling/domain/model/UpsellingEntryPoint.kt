/*
 * Copyright (c) 2022 Proton Technologies AG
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

package ch.protonmail.android.mailupselling.domain.model

import kotlinx.serialization.Serializable

sealed interface BlackFridaySupported
sealed interface SpringPromoSupported
sealed interface SummerCampaignSupported
sealed interface FallPromoSupported

@Serializable
sealed interface UpsellingEntryPoint {

    @Serializable
    sealed interface Feature : UpsellingEntryPoint {

        @Serializable
        data object Navbar :
            Feature,
            BlackFridaySupported,
            SpringPromoSupported,
            SummerCampaignSupported,
            FallPromoSupported

        @Serializable
        data object Sidebar :
            Feature,
            BlackFridaySupported,
            SpringPromoSupported,
            SummerCampaignSupported,
            FallPromoSupported

        @Serializable
        data object PlusUnlimited : Feature

        @Serializable
        data object ContactGroups : Feature

        @Serializable
        data object Labels : Feature

        @Serializable
        data object Folders : Feature

        @Serializable
        data object MobileSignature : Feature

        @Serializable
        data object AutoDelete : Feature

        @Serializable
        data object Snooze : Feature

        @Serializable
        data object ScheduleSend : Feature

        /** The mailbox banner shown while a Gmail import is paused because storage is full. */
        @Serializable
        data object ByoeStorage : Feature

        /** The Gmail connection page, when a free user at the connection limit taps "Upgrade to connect". */
        @Serializable
        data object ByoeConnectionLimit : Feature

        @Serializable
        data object PostOnboarding : Feature
    }
}
