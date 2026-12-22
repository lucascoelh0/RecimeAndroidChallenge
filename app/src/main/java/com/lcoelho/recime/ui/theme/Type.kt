package com.lcoelho.recime.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lcoelho.recime.R

/** Lexend, bundled as one variable font (SIL OFL, see licenses/Lexend-OFL.txt). */
private val Lexend = FontFamily(
    lexendFont(FontWeight.Normal),
    lexendFont(FontWeight.Medium),
    lexendFont(FontWeight.SemiBold),
    lexendFont(FontWeight.Bold),
)

private fun lexendFont(weight: FontWeight) = Font(
    resId = R.font.lexend,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

private val Default = Typography()

/**
 * Sets a style in Lexend. Letter-spacing goes to zero: the Material defaults are
 * tuned for Roboto, and Lexend is already a wide face.
 */
private fun TextStyle.inLexend(weight: FontWeight? = null) =
    copy(fontFamily = Lexend, fontWeight = weight ?: fontWeight, letterSpacing = 0.sp)

/** The Material type scale, set in Lexend; titles and labels are semibold. */
val Typography = Typography(
    displayLarge = Default.displayLarge.inLexend(),
    displayMedium = Default.displayMedium.inLexend(),
    displaySmall = Default.displaySmall.inLexend(),
    headlineLarge = Default.headlineLarge.inLexend(FontWeight.SemiBold),
    headlineMedium = Default.headlineMedium.inLexend(FontWeight.SemiBold),
    headlineSmall = Default.headlineSmall.inLexend(FontWeight.SemiBold),
    titleLarge = Default.titleLarge.inLexend(FontWeight.SemiBold),
    titleMedium = Default.titleMedium.inLexend(FontWeight.SemiBold),
    titleSmall = Default.titleSmall.inLexend(FontWeight.SemiBold),
    bodyLarge = Default.bodyLarge.inLexend(),
    bodyMedium = Default.bodyMedium.inLexend(),
    bodySmall = Default.bodySmall.inLexend(),
    labelLarge = Default.labelLarge.inLexend(FontWeight.SemiBold),
    labelMedium = Default.labelMedium.inLexend(FontWeight.SemiBold),
    labelSmall = Default.labelSmall.inLexend(FontWeight.Medium),
)
