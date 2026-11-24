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

import java.util.Locale

/**
 * The web locale for [locale], the language the app is shown in, so the Gmail connection page matches the app.
 * The page runs in the browser, which only knows the device languages.
 *
 * English when the app has no translation for [locale], as the app is then shown in English.
 */
internal fun webLanguage(locale: Locale?): String {
    if (locale == null) return ENGLISH
    val region = locale.country
    return when (locale.language) {
        "es" -> if (region.isEmpty() || region == "ES") "es_ES" else "es_LA"
        "pt" -> if (region == "BR") "pt_BR" else "pt_PT"
        "zh" -> if (locale.isTraditionalChinese()) "zh_TW" else "zh_CN"
        // Android still reports Indonesian with its legacy code.
        "in", "id" -> "id_ID"
        "nb", "no" -> "nb_NO"
        else -> WebLanguages[locale.language] ?: ENGLISH
    }
}

private fun Locale.isTraditionalChinese() = when (script) {
    "Hant" -> true
    "Hans" -> false
    else -> country in TraditionalChineseRegions
}

private const val ENGLISH = "en_US"

private val TraditionalChineseRegions = setOf("TW", "HK", "MO")

private val WebLanguages = mapOf(
    "be" to "be_BY",
    "ca" to "ca_ES",
    "cs" to "cs_CZ",
    "da" to "da_DK",
    "de" to "de_DE",
    "el" to "el_GR",
    "en" to "en_US",
    "fi" to "fi_FI",
    "fr" to "fr_FR",
    "hu" to "hu_HU",
    "it" to "it_IT",
    "ja" to "ja_JP",
    "ko" to "ko_KR",
    "nl" to "nl_NL",
    "pl" to "pl_PL",
    "ro" to "ro_RO",
    "ru" to "ru_RU",
    "sk" to "sk_SK",
    "sl" to "sl_SI",
    "sv" to "sv_SE",
    "th" to "th_TH",
    "tr" to "tr_TR",
    "uk" to "uk_UA",
    "vi" to "vi_VN"
)
