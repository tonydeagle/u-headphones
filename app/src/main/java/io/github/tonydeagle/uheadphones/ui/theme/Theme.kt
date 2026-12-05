package io.github.tonydeagle.uheadphones.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.tonydeagle.uheadphones.R

internal enum class AppThemePalette(val storageKey: String) {
    CrimsonBlack("crimson_black"),
    MonochromeDark("monochrome_dark"),
    MonochromeLight("monochrome_light"),
    ;

    fun next(): AppThemePalette = when (this) {
        CrimsonBlack -> MonochromeDark
        MonochromeDark -> MonochromeLight
        MonochromeLight -> CrimsonBlack
    }

    companion object {
        fun fromKey(key: String?): AppThemePalette =
            entries.firstOrNull { it.storageKey == key } ?: CrimsonBlack
    }
}

@Immutable
internal data class GlassPalette(
    val palette: AppThemePalette,
    val isDark: Boolean,
    val canvasBase: Color,
    val canvasOrbPrimary: Color,
    val canvasOrbSecondary: Color,
    val canvasOrbAmbient: Color,
    val canvasOrbOff: Color,
    val glassStandardFill: Color,
    val glassElevatedFill: Color,
    val glassSubtleFill: Color,
    val glassBorderTopLeft: Color,
    val glassBorderBottomRight: Color,
    val glassActiveBorderTopLeft: Color,
    val glassActiveBorderBottomRight: Color,
    val glassInnerShine: Color,
    val glassDivider: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoftFill: Color,
    val accentGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val textShadow: Color,
    val error: Color,
    val errorGlassFill: Color,
    val errorBorder: Color,
    val batteryHealthy: Color,
    val batteryLow: Color,
    val batteryCritical: Color,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
)

private val CrimsonBlackGlass = GlassPalette(
    palette = AppThemePalette.CrimsonBlack,
    isDark = true,
    canvasBase = Color(0xFF060608),
    canvasOrbPrimary = Color(0xFFD91E2A),
    canvasOrbSecondary = Color(0xFF6B0F1A),
    canvasOrbAmbient = Color(0xFFFF3B47),
    canvasOrbOff = Color(0xFF2B2B32),
    glassStandardFill = Color(0x14FFFFFF),
    glassElevatedFill = Color(0x21FFFFFF),
    glassSubtleFill = Color(0x0AFFFFFF),
    glassBorderTopLeft = Color(0x40FFFFFF),
    glassBorderBottomRight = Color(0x12FFFFFF),
    glassActiveBorderTopLeft = Color(0x88FF4250),
    glassActiveBorderBottomRight = Color(0x26D91E2A),
    glassInnerShine = Color(0x1CFFFFFF),
    glassDivider = Color(0x1CFFFFFF),
    accent = Color(0xFFEA2836),
    onAccent = Color(0xFFFFFFFF),
    accentSoftFill = Color(0x2EE6202E),
    accentGlow = Color(0x55EA2836),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFC8C8D0),
    textTertiary = Color(0xFF8E8E98),
    textShadow = Color(0x40000000),
    error = Color(0xFFFF6B74),
    errorGlassFill = Color(0x2CE6202E),
    errorBorder = Color(0x66FF5460),
    batteryHealthy = Color(0xFFFFFFFF),
    batteryLow = Color(0xFFFF9F43),
    batteryCritical = Color(0xFFFF4D58),
    swatchPrimary = Color(0xFFEA2836),
    swatchSecondary = Color(0xFF141418),
)

private val MonochromeDarkGlass = GlassPalette(
    palette = AppThemePalette.MonochromeDark,
    isDark = true,
    canvasBase = Color(0xFF050507),
    canvasOrbPrimary = Color(0xFFE4E4E8),
    canvasOrbSecondary = Color(0xFF3F3F46),
    canvasOrbAmbient = Color(0xFFFFFFFF),
    canvasOrbOff = Color(0xFF27272A),
    glassStandardFill = Color(0x14FFFFFF),
    glassElevatedFill = Color(0x24FFFFFF),
    glassSubtleFill = Color(0x0BFFFFFF),
    glassBorderTopLeft = Color(0x47FFFFFF),
    glassBorderBottomRight = Color(0x14FFFFFF),
    glassActiveBorderTopLeft = Color(0x99FFFFFF),
    glassActiveBorderBottomRight = Color(0x29FFFFFF),
    glassInnerShine = Color(0x20FFFFFF),
    glassDivider = Color(0x1EFFFFFF),
    accent = Color(0xFFFFFFFF),
    onAccent = Color(0xFF08080A),
    accentSoftFill = Color(0x24FFFFFF),
    accentGlow = Color(0x44FFFFFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFC4C4CC),
    textTertiary = Color(0xFF8B8B95),
    textShadow = Color(0x40000000),
    error = Color(0xFFFF7A82),
    errorGlassFill = Color(0x29EF4444),
    errorBorder = Color(0x66FF7A82),
    batteryHealthy = Color(0xFFFFFFFF),
    batteryLow = Color(0xFFD4D4D8),
    batteryCritical = Color(0xFFFF6B74),
    swatchPrimary = Color(0xFFFFFFFF),
    swatchSecondary = Color(0xFF121216),
)

private val MonochromeLightGlass = GlassPalette(
    palette = AppThemePalette.MonochromeLight,
    isDark = false,
    canvasBase = Color(0xFFF3F3F6),
    canvasOrbPrimary = Color(0xFF18181D),
    canvasOrbSecondary = Color(0xFFD4D4DC),
    canvasOrbAmbient = Color(0xFF2E2E36),
    canvasOrbOff = Color(0xFFC8C8D2),
    glassStandardFill = Color(0xB8FFFFFF),
    glassElevatedFill = Color(0xE0FFFFFF),
    glassSubtleFill = Color(0x78FFFFFF),
    glassBorderTopLeft = Color(0xF5FFFFFF),
    glassBorderBottomRight = Color(0x1F09090B),
    glassActiveBorderTopLeft = Color(0x5509090B),
    glassActiveBorderBottomRight = Color(0x2209090B),
    glassInnerShine = Color(0x88FFFFFF),
    glassDivider = Color(0x1A09090B),
    accent = Color(0xFF0B0B0E),
    onAccent = Color(0xFFFFFFFF),
    accentSoftFill = Color(0x140B0B0E),
    accentGlow = Color(0x290B0B0E),
    textPrimary = Color(0xFF0B0B0E),
    textSecondary = Color(0xFF4A4A54),
    textTertiary = Color(0xFF6E6E7A),
    textShadow = Color(0x00000000),
    error = Color(0xFFC81E2B),
    errorGlassFill = Color(0x18C81E2B),
    errorBorder = Color(0x4DC81E2B),
    batteryHealthy = Color(0xFF0B0B0E),
    batteryLow = Color(0xFFB45309),
    batteryCritical = Color(0xFFC81E2B),
    swatchPrimary = Color(0xFF0B0B0E),
    swatchSecondary = Color(0xFFF4F4F6),
)

@OptIn(ExperimentalTextApi::class)
internal val InterFontFamily = FontFamily(
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
)

// Strict typography scale:
// - Display (hero title): 32sp Bold
// - 3 body steps: Heading (17sp SemiBold), Body (15sp Medium), Compact (13sp Medium)
// Weights are bumped one tier on frosted glass for crystalline legibility.
private val UHeadphonesTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.9).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.7).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.25).sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp,
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
)

private fun GlassPalette.toMaterialColorScheme() = if (isDark) {
    darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoftFill,
        onPrimaryContainer = textPrimary,
        secondary = textSecondary,
        onSecondary = canvasBase,
        background = canvasBase,
        onBackground = textPrimary,
        surface = canvasBase,
        onSurface = textPrimary,
        onSurfaceVariant = textSecondary,
        outline = glassBorderTopLeft,
        outlineVariant = glassDivider,
        error = error,
        onError = Color.White,
        errorContainer = errorGlassFill,
        onErrorContainer = textPrimary,
    )
} else {
    lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = accentSoftFill,
        onPrimaryContainer = textPrimary,
        secondary = textSecondary,
        onSecondary = Color.White,
        background = canvasBase,
        onBackground = textPrimary,
        surface = canvasBase,
        onSurface = textPrimary,
        onSurfaceVariant = textSecondary,
        outline = glassBorderBottomRight,
        outlineVariant = glassDivider,
        error = error,
        onError = Color.White,
        errorContainer = errorGlassFill,
        onErrorContainer = error,
    )
}

private val LocalGlassPalette = staticCompositionLocalOf { CrimsonBlackGlass }

internal object UHeadphonesTheme {
    val glass: GlassPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalGlassPalette.current
}

internal fun glassPaletteFor(palette: AppThemePalette): GlassPalette = when (palette) {
    AppThemePalette.CrimsonBlack -> CrimsonBlackGlass
    AppThemePalette.MonochromeDark -> MonochromeDarkGlass
    AppThemePalette.MonochromeLight -> MonochromeLightGlass
}

@Composable
internal fun UHeadphonesTheme(
    palette: AppThemePalette = AppThemePalette.CrimsonBlack,
    content: @Composable () -> Unit,
) {
    val glass = glassPaletteFor(palette)
    CompositionLocalProvider(LocalGlassPalette provides glass) {
        MaterialTheme(
            colorScheme = glass.toMaterialColorScheme(),
            typography = UHeadphonesTypography,
            content = content,
        )
    }
}
