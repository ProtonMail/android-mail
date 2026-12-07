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
import kotlin.test.Test
import kotlin.test.assertEquals

internal class WebLanguageTest {

    @Test
    fun `given each language the app is translated to, when opening the page, then the page gets its web locale`() {
        // Given
        val appLanguages = mapOf(
            "be" to "be_BY", "ca" to "ca_ES", "cs" to "cs_CZ", "da" to "da_DK", "de" to "de_DE",
            "el" to "el_GR", "en" to "en_US", "es-ES" to "es_ES", "es-419" to "es_LA", "fi" to "fi_FI",
            "fr" to "fr_FR", "hu" to "hu_HU", "in" to "id_ID", "it" to "it_IT", "ja" to "ja_JP",
            "ko" to "ko_KR", "nb-NO" to "nb_NO", "nl" to "nl_NL", "pl" to "pl_PL", "pt-BR" to "pt_BR",
            "pt-PT" to "pt_PT", "ro" to "ro_RO", "ru" to "ru_RU", "sk" to "sk_SK", "sl" to "sl_SI",
            "sv-SE" to "sv_SE", "th" to "th_TH", "tr" to "tr_TR", "uk" to "uk_UA", "vi" to "vi_VN",
            "zh-CN" to "zh_CN", "zh-TW" to "zh_TW"
        )

        // When
        val webLanguages = appLanguages.mapValues { (tag, _) -> webLanguage(Locale.forLanguageTag(tag)) }

        // Then
        assertEquals(appLanguages, webLanguages)
    }

    @Test
    fun `given a language with another region, when opening the page, then the page gets the same language`() {
        assertEquals("de_DE", webLanguage(locale("de-AT")))
        assertEquals("fr_FR", webLanguage(locale("fr-CH")))
        assertEquals("es_LA", webLanguage(locale("es-MX")))
        assertEquals("pt_PT", webLanguage(locale("pt-AO")))
        assertEquals("id_ID", webLanguage(locale("id-ID")))
    }

    @Test
    fun `given traditional or simplified chinese, when opening the page, then the script decides before the region`() {
        assertEquals("zh_TW", webLanguage(locale("zh-HK")))
        assertEquals("zh_TW", webLanguage(locale("zh-Hant")))
        assertEquals("zh_TW", webLanguage(locale("zh-Hant-CN")))
        assertEquals("zh_CN", webLanguage(locale("zh-Hans-HK")))
        assertEquals("zh_CN", webLanguage(locale("zh-SG")))
    }

    @Test
    fun `given a language the app has no translation for, when opening the page, then the page is in english`() {
        assertEquals("en_US", webLanguage(locale("ur-IN")))
        assertEquals("en_US", webLanguage(locale("ar-EG")))
        assertEquals("en_US", webLanguage(locale("hr")))
    }

    @Test
    fun `given no app language, when opening the page, then the page is in english`() {
        assertEquals("en_US", webLanguage(null))
    }

    private fun locale(tag: String) = Locale.forLanguageTag(tag)
}
