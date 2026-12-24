package com.hatemgalaal.walletledger.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.hatemgalaal.walletledger.core.ui.R

/** IBM Plex Sans Arabic (SIL OFL 1.1): Arabic + Latin + Western digits in one family. */
val PlexSansArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

private val Base = Typography()

private fun TextStyle.plex() = copy(fontFamily = PlexSansArabic)

internal val AppTypography = Typography(
    displayLarge = Base.displayLarge.plex(),
    displayMedium = Base.displayMedium.plex(),
    displaySmall = Base.displaySmall.plex(),
    headlineLarge = Base.headlineLarge.plex(),
    headlineMedium = Base.headlineMedium.plex(),
    headlineSmall = Base.headlineSmall.plex(),
    titleLarge = Base.titleLarge.plex().copy(fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.plex().copy(fontWeight = FontWeight.SemiBold),
    titleSmall = Base.titleSmall.plex(),
    bodyLarge = Base.bodyLarge.plex(),
    bodyMedium = Base.bodyMedium.plex(),
    bodySmall = Base.bodySmall.plex(),
    labelLarge = Base.labelLarge.plex().copy(fontWeight = FontWeight.SemiBold),
    labelMedium = Base.labelMedium.plex(),
    labelSmall = Base.labelSmall.plex(),
)
