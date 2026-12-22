package com.novanex.novaui.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novanex.novaui.R
import com.novanex.novaui.domain.models.AppearanceMode
import com.novanex.novaui.domain.models.ClockFontStyle
import com.novanex.novaui.domain.models.GlassConfig
import com.novanex.novaui.domain.models.NovaWallpapers

// Core NOVANEX Brand Palette
val NovaGlassWhite = Color(0xD9FFFFFF)
val NovaGlassDark = Color(0xB31A1D24)
val NovaFrostedSurface = Color(0x80FFFFFF)
val NovaPrimaryTextLight = Color(0xFF20232A)
val NovaSecondaryText = Color(0xFF858B96)
val NovaAccentMist = Color(0xFF8B9FC4)
val NovaGlassBorder = Color(0x55FFFFFF)
val NovaAmoledVoid = Color(0xFF07090F)

// Locally bundled fonts (res/font/)
val SpaceGroteskFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val PlusJakartaSansFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val InterFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))
val JetBrainsMonoFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

fun ClockFontStyle.toFontFamily(): FontFamily = when (this) {
    ClockFontStyle.SPACE_GROTESK -> SpaceGroteskFamily
    ClockFontStyle.PLUS_JAKARTA -> PlusJakartaSansFamily
    ClockFontStyle.INTER -> InterFamily
    ClockFontStyle.JETBRAINS_MONO -> JetBrainsMonoFamily
}

@Immutable
data class NovaGlassTokens(
    val isDark: Boolean,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassHighlight: Color,
    val glassBorder: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val onAccent: Color,
    val danger: Color,
    val success: Color,
    val cornerRadius: Dp,
    val innerCornerRadius: Dp,
    val blurIntensity: Float,
    val backgroundDim: Float,
    val shadowAlpha: Float,
    val clockFont: FontFamily
)

val LocalNovaGlass = staticCompositionLocalOf {
    NovaGlassTokens(
        isDark = true,
        glassFill = NovaGlassDark,
        glassFillStrong = Color(0xD91A1D24),
        glassHighlight = Color(0x28FFFFFF),
        glassBorder = NovaGlassBorder,
        primaryText = Color(0xFFF3F5FA),
        secondaryText = Color(0xFFA0A7B4),
        accent = NovaAccentMist,
        onAccent = Color(0xFF10131A),
        danger = Color(0xFFEF6C75),
        success = Color(0xFF6BC49D),
        cornerRadius = 26.dp,
        innerCornerRadius = 18.dp,
        blurIntensity = 0.65f,
        backgroundDim = 0.22f,
        shadowAlpha = 0.45f,
        clockFont = SpaceGroteskFamily
    )
}

@Composable
fun NovaTheme(
    glassConfig: GlassConfig,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val wallpaper = NovaWallpapers.byId(glassConfig.wallpaperId)
    val isDark = when (glassConfig.appearanceMode) {
        AppearanceMode.LIGHT_GLASS -> false
        AppearanceMode.DARK_AMOLED_GLASS -> true
        AppearanceMode.ADAPTIVE -> {
            if (glassConfig.customWallpaperUri != null) systemDark else wallpaper.isDark
        }
    }

    val accent = Color(glassConfig.accentColorHex)
    val surfaceAlpha = (glassConfig.surfaceOpacity * glassConfig.glassTransparency).coerceIn(0.42f, 0.90f)
    val strongAlpha = (surfaceAlpha + 0.20f).coerceIn(0.68f, 0.96f)
    val borderAlpha = (glassConfig.borderIntensity * if (isDark) 0.28f else 0.55f).coerceIn(0.08f, 0.65f)

    val glassFill = if (isDark) {
        Color(0xFF1A1D24).copy(alpha = surfaceAlpha)
    } else {
        Color(0xFFFFFFFF).copy(alpha = (surfaceAlpha + 0.16f).coerceIn(0.66f, 0.92f))
    }

    val glassFillStrong = if (isDark) {
        Color(0xFF161921).copy(alpha = strongAlpha)
    } else {
        Color(0xFFF9FBFE).copy(alpha = (strongAlpha + 0.06f).coerceIn(0.80f, 0.96f))
    }

    val glassBorder = if (isDark) {
        Color.White.copy(alpha = borderAlpha)
    } else {
        Color(0xFF20232A).copy(alpha = (borderAlpha * 0.22f).coerceIn(0.06f, 0.20f))
    }

    val primaryText = if (isDark) Color(0xFFF4F6FA) else NovaPrimaryTextLight
    val secondaryText = if (isDark) Color(0xFFA7AFBD) else Color(0xFF5A6170)
    val onAccent = if (isDark) Color(0xFF0E1117) else Color(0xFF11151C)

    val radius = glassConfig.cornerRadiusDp.coerceIn(12f, 34f).dp
    val innerRadius = (glassConfig.cornerRadiusDp * 0.72f).coerceIn(10f, 24f).dp

    val tokens = NovaGlassTokens(
        isDark = isDark,
        glassFill = glassFill,
        glassFillStrong = glassFillStrong,
        glassHighlight = Color.White.copy(alpha = if (isDark) 0.10f else 0.55f),
        glassBorder = glassBorder,
        primaryText = primaryText,
        secondaryText = secondaryText,
        accent = accent,
        onAccent = onAccent,
        danger = if (isDark) Color(0xFFFF7A85) else Color(0xFFC93D48),
        success = if (isDark) Color(0xFF6CD3A8) else Color(0xFF247E5B),
        cornerRadius = radius,
        innerCornerRadius = innerRadius,
        blurIntensity = glassConfig.blurIntensity,
        backgroundDim = glassConfig.backgroundDim,
        shadowAlpha = glassConfig.shadowIntensity,
        clockFont = glassConfig.clockFontStyle.toFontFamily()
    )

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            secondary = NovaAccentMist,
            background = NovaAmoledVoid,
            surface = Color(0xFF141821),
            onBackground = primaryText,
            onSurface = primaryText,
            onSurfaceVariant = secondaryText,
            outline = glassBorder
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            secondary = Color(0xFF5B6E94),
            background = Color(0xFFEEF2F8),
            surface = Color(0xFFF8FAFD),
            onBackground = primaryText,
            onSurface = primaryText,
            onSurfaceVariant = secondaryText,
            outline = Color(0x3320232A)
        )
    }

    val typography = Typography(
        displayLarge = TextStyle(
            fontFamily = tokens.clockFont,
            fontWeight = FontWeight.Light,
            fontSize = 68.sp,
            lineHeight = 72.sp,
            letterSpacing = (-2).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            letterSpacing = (-0.3).sp
        ),
        titleLarge = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 20.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = InterFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 21.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = InterFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaSansFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.2.sp
        )
    )

    val shapes = Shapes(
        small = RoundedCornerShape(innerRadius / 2),
        medium = RoundedCornerShape(innerRadius),
        large = RoundedCornerShape(radius),
        extraLarge = RoundedCornerShape(radius + 6.dp)
    )

    CompositionLocalProvider(LocalNovaGlass provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
