package com.lcoelho.recime.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.lcoelho.recime.R

/** Lexend, bundled as one variable font (SIL OFL, see licenses/Lexend-OFL.txt). */
private val Lexend = FontFamily(
    lexend(FontWeight.Normal),
    lexend(FontWeight.Medium),
    lexend(FontWeight.SemiBold),
    lexend(FontWeight.Bold),
)

private fun lexend(weight: FontWeight) = Font(
    resId = R.font.lexend,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val Default = Typography()

private fun TextStyle.lexend(weight: FontWeight? = null) =
    copy(fontFamily = Lexend, fontWeight = weight ?: fontWeight)

/** The Material type scale, set in Lexend; titles and labels are semibold. */
val Typography = Typography(
    displayLarge = Default.displayLarge.lexend(),
    displayMedium = Default.displayMedium.lexend(),
    displaySmall = Default.displaySmall.lexend(),
    headlineLarge = Default.headlineLarge.lexend(FontWeight.SemiBold),
    headlineMedium = Default.headlineMedium.lexend(FontWeight.SemiBold),
    headlineSmall = Default.headlineSmall.lexend(FontWeight.SemiBold),
    titleLarge = Default.titleLarge.lexend(FontWeight.SemiBold),
    titleMedium = Default.titleMedium.lexend(FontWeight.SemiBold),
    titleSmall = Default.titleSmall.lexend(FontWeight.SemiBold),
    bodyLarge = Default.bodyLarge.lexend(),
    bodyMedium = Default.bodyMedium.lexend(),
    bodySmall = Default.bodySmall.lexend(),
    labelLarge = Default.labelLarge.lexend(FontWeight.SemiBold),
    labelMedium = Default.labelMedium.lexend(FontWeight.SemiBold),
    labelSmall = Default.labelSmall.lexend(FontWeight.Medium),
)
