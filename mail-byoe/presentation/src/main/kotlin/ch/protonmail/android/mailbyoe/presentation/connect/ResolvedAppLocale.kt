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

package ch.protonmail.android.mailbyoe.presentation.connect

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.ConfigurationCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject

/**
 * The language the app's resources are shown in: the language chosen in the app, or else the one Android resolved
 * from the device languages.
 *
 * Android resolves it against every language in the APK, the libraries' ones included, so it can be a language the
 * app has no translation for (its screens are then in English), even when a later device language has one.
 */
class ResolvedAppLocale @Inject constructor(
    @ApplicationContext private val context: Context
) {

    operator fun invoke(): Locale? = AppCompatDelegate.getApplicationLocales()[0]
        ?: ConfigurationCompat.getLocales(context.resources.configuration)[0]
}
