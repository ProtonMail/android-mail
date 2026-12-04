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

package ch.protonmail.android.mailupselling.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.protonmail.android.design.compose.theme.isNightMode

object UpsellingLayoutValues {

    val titleColor = Color.White
    val subtitleColor = Color.White
    val closeButtonSize = 32.dp
    val closeButtonColor = Color.White
    val closeButtonBackgroundColor = Color.White.copy(alpha = 0.08f)
    val closeButtonLightBackgroundColor = Color.Black.copy(alpha = 0.08f)

    val imageHeight = 140.dp

    // clamp for tablets on landscape to make it still readable
    val contentMaxWidth = 600.dp

    val BlueInteractionNorm = Color(0xFF6D4AFF)

    val backgroundGradient = Brush.verticalGradient(
        listOf(
            Color(0xFF1D121D),
            Color(0xFF6D4AFF)
        )
    )

    val autoRenewText = Color.White
    val autoRenewTextSize = 12.sp

    const val topSpacingWeight = 0.25f
    const val bottomSpacingWeight = 0.4f

    object SocialProof {

        val height = 76.dp
    }

    object ProtonApps {

        val dividerColor = Color.White.copy(alpha = 0.12f)
    }

    object ComparisonTable {

        val highlightBarColor = Color.White.copy(alpha = 0.08f)
        val highlightBarShape = RoundedCornerShape(8.dp)
        val spacerHeight = 1.dp

        val titleColumnSize = 16.sp
        val itemTextSize = 14.sp
    }

    object EntitlementsList {

        val textColor = Color.White
        val iconColor = Color.White

        val rowDivider = Color.White.copy(alpha = 0.08f)
        val imageSize = 20.dp
    }

    object UpsellingPlanButtonsFooter {

        val backgroundColor = Color.White.copy(alpha = 0.08f)
        val spacerHeight = 1.dp
        val spacerColor = Color.White.copy(alpha = 0.24f)
    }

    object UpsellingPromoButton {

        val backgroundGradient = Brush.radialGradient(
            listOf(
                Color(0xFFC084FC),
                Color(0xFF7C3AED)
            )
        )
    }

    object PaymentButtons {

        val discountTagBackground = Color.White.copy(alpha = 0.12f)
        val discountBadgeShape = RoundedCornerShape(8.dp)

        val discountTagTextColor = Color.White

        val choosePlanColor = Color.White
        val planNameColor = Color.White

        val outlinedCardContainerColor = Color.Black.copy(alpha = 0.2f)
        val outlinedCardContainerSelectedColor = Color.Black.copy(alpha = 0.4f)

        val outlinedCardSelectedBorderStroke = BorderStroke(2.dp, coloredBorderBrush)
    }

    object UpsellOnboarding {

        val bestValueShape = RoundedCornerShape(10.dp)
        val tabIndicatorWidth = 36.dp
        val tabIndicatorHeight = 3.dp

        val tabIndicatorHeightOffset = 1.dp

        val selectedCardBorderWidth = 2.dp
    }

    object UpsellCards {

        val outlineBorderStoke = BorderStroke(1.dp, coloredBorderBrush)
        val outlineUpsellingBorderStoke = BorderStroke(2.dp, onboardingColoredBrush)
    }

    val coloredBorderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF00FF88),
            Color(0xFF0088FF),
            Color(0xFF8800FF),
            Color(0xFFFF0088)
        )
    )

    object SpringPromo {

        val mainColor = Color(0xFFFF4C81)
        val borderBrush = Brush.linearGradient(colors = listOf(mainColor, mainColor))

        @Composable
        @Suppress("MagicNumber")
        fun backgroundGradient(): Brush = if (isNightMode()) {
            Brush.verticalGradient(listOf(Color(0xFF2A0073), Color(0xFF000000)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFE5F0FA), Color(0xFFBADEF9)))
        }
    }

    object SummerCampaign {

        val accentColor = Color(0xFFFF4C81)
        val borderBrush = Brush.linearGradient(colors = listOf(accentColor, accentColor))

        @Composable
        @Suppress("MagicNumber")
        fun backgroundGradient(): Brush = if (isNightMode()) {
            val dark = Color(0xFF191927)
            Brush.verticalGradient(listOf(dark, dark))
        } else {
            Brush.verticalGradient(listOf(Color.White, Color.White))
        }
    }

    object PlusUnlimited {

        val highlightBarShape = RoundedCornerShape(16.dp)

        private val separatorColor = BlueInteractionNorm.copy(alpha = 0.8f)

        val separatorBrush = Brush.horizontalGradient(
            listOf(separatorColor.copy(alpha = 0f), separatorColor, separatorColor.copy(alpha = 0f))
        )
    }

    object MonthlyToYearly {

        val illustrationHeight = 110.dp
        val priceRowHeight = 68.dp
        const val maxBadgeFontScale = 1.5f
        val dragHandleColor = Color.White.copy(alpha = 0.3f)
        val pricingDividerColor = Color.White.copy(alpha = 0.12f)
        val secondaryTextColor = Color.White.copy(alpha = 0.7f)
    }

    object FallPromo {

        val accentColor = Color(0xFFFF4C81)
        val borderBrush = Brush.linearGradient(colors = listOf(accentColor, accentColor))

        @Composable
        @Suppress("MagicNumber")
        fun backgroundColor(): Color = if (isNightMode()) Color(0xFF191927) else Color.White

        @Composable
        fun backgroundGradient(): Brush = backgroundColor().let { Brush.verticalGradient(listOf(it, it)) }
    }

    object BlackFriday {

        @Suppress("MagicNumber")
        val accentBrush = Brush.linearGradient(
            0f to Color(0xFFFFFAD7),
            0.587f to Color(0xFFFFC283),
            1f to Color(0xFFFF8383)
        )
        val discountBadgeTextColor = Color(0xFF1B1340)
        val closeButtonColor = Color.Black
        val closeButtonBackgroundColor = Color.White.copy(alpha = 0.8f)

        @Composable
        fun backgroundColor(): Color = if (isNightMode()) Color.Black else Color.White

        @Composable
        fun backgroundGradient(): Brush = backgroundColor().let { Brush.verticalGradient(listOf(it, it)) }
    }

    private val onboardingColoredBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF00FF96),
            Color(0xFF00D9FF),
            Color(0xFF2A7FFF),
            Color(0xFFB114F8),
            Color(0xFFFF4FD8)
        )
    )
}
