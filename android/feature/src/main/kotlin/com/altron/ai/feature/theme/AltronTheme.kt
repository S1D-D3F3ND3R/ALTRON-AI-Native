package com.altron.ai.feature.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.altron.ai.core.AltronThemeTokens

object AltronColors {
    val MatteCarbon = Color(AltronThemeTokens.CANVAS)
    val FlatCharcoal = Color(AltronThemeTokens.ELEVATED)
    val ObsidianAsh = Color(AltronThemeTokens.MODAL)
    val HairlineZinc = Color(AltronThemeTokens.BORDER_HAIRLINE)
    val TrueBlack = Color(AltronThemeTokens.AMOLED_VOICE_BG)

    val SurgicalCrimson = Color(AltronThemeTokens.PRIMARY_ACCENT)
    val SoftCoralRed = Color(AltronThemeTokens.SECONDARY_ACCENT)
    val BoneWhite = Color(AltronThemeTokens.TEXT_PRIMARY)
    val NeutralAsh = Color(AltronThemeTokens.TEXT_MUTED)

    val DimZinc = Color(AltronThemeTokens.STATE_OFF)
    val VerifiedEmerald = Color(AltronThemeTokens.STATE_VERIFIED)
    val TacticalAmber = Color(AltronThemeTokens.STATE_SAFETY_GATE)
}

private val AltronColorScheme = darkColorScheme(
    primary = AltronColors.SurgicalCrimson,
    onPrimary = AltronColors.BoneWhite,
    secondary = AltronColors.SoftCoralRed,
    onSecondary = AltronColors.MatteCarbon,
    background = AltronColors.MatteCarbon,
    onBackground = AltronColors.BoneWhite,
    surface = AltronColors.FlatCharcoal,
    onSurface = AltronColors.BoneWhite,
    surfaceVariant = AltronColors.ObsidianAsh,
    onSurfaceVariant = AltronColors.NeutralAsh,
    outline = AltronColors.HairlineZinc,
    error = AltronColors.TacticalAmber
)

private val AltronTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = 3.sp,
        color = AltronColors.BoneWhite
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        letterSpacing = 0.6.sp,
        color = AltronColors.BoneWhite
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = AltronColors.BoneWhite
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 1.4.sp,
        color = AltronColors.NeutralAsh
    )
)

@Composable
fun AltronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AltronColorScheme,
        typography = AltronTypography,
        content = content
    )
}
