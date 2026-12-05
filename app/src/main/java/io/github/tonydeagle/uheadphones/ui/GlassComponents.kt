package io.github.tonydeagle.uheadphones.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.tonydeagle.uheadphones.ListeningMode
import io.github.tonydeagle.uheadphones.ui.theme.UHeadphonesTheme

internal val GlassEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Level 1 of the Atmospheric Glass stack:
 * Deep obsidian or alabaster canvas layered with GPU-blurred two-tone light fields
 * and a whisper-fine procedural grain layer so frosted lenses refract genuine depth.
 */
@Composable
internal fun AtmosphericGlassCanvas(
    status: ScreenStatus,
    activeMode: ListeningMode?,
    requestedMode: ListeningMode?,
    modifier: Modifier = Modifier,
) {
    val glass = UHeadphonesTheme.glass

    val targetPrimaryOrb = when (status) {
        ScreenStatus.Connected -> when (activeMode) {
            ListeningMode.Ambient -> glass.canvasOrbAmbient
            ListeningMode.Off -> glass.canvasOrbOff
            ListeningMode.NoiseCancelling, ListeningMode.WindReduction, null -> glass.canvasOrbPrimary
        }
        ScreenStatus.Waiting -> when (requestedMode) {
            ListeningMode.Ambient -> glass.canvasOrbAmbient
            ListeningMode.Off -> glass.canvasOrbOff
            else -> glass.canvasOrbPrimary
        }
        ScreenStatus.Error -> glass.error
        ScreenStatus.Disconnected -> glass.canvasOrbPrimary
    }

    val primaryOrbColor by animateColorAsState(
        targetValue = targetPrimaryOrb,
        animationSpec = tween(durationMillis = 480, easing = GlassEasing),
        label = "primaryOrbColor",
    )

    val secondaryOrbColor by animateColorAsState(
        targetValue = glass.canvasOrbSecondary,
        animationSpec = tween(durationMillis = 480, easing = GlassEasing),
        label = "secondaryOrbColor",
    )

    val canvasBaseColor by animateColorAsState(
        targetValue = glass.canvasBase,
        animationSpec = tween(durationMillis = 360, easing = GlassEasing),
        label = "canvasBaseColor",
    )

    val primaryAlpha = when {
        !glass.isDark && status == ScreenStatus.Disconnected -> 0.08f
        !glass.isDark -> 0.11f
        status == ScreenStatus.Connected && activeMode == ListeningMode.Off -> 0.24f
        status == ScreenStatus.Disconnected -> 0.28f
        else -> 0.42f
    }

    val secondaryAlpha = if (glass.isDark) 0.34f else 0.48f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasBaseColor),
    ) {
        // Blurred atmospheric light orbs (RenderEffect native blur on API 31+)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(76.dp),
        ) {
            val w = size.width
            val h = size.height

            // Focal upper acoustic light field
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryOrbColor.copy(alpha = primaryAlpha),
                        primaryOrbColor.copy(alpha = primaryAlpha * 0.32f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.50f, h * 0.27f),
                    radius = w * 0.72f,
                ),
                center = Offset(w * 0.50f, h * 0.27f),
                radius = w * 0.72f,
            )

            // Secondary lower depth anchor behind the glass control deck
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryOrbColor.copy(alpha = secondaryAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.85f, h * 0.78f),
                    radius = w * 0.68f,
                ),
                center = Offset(w * 0.85f, h * 0.78f),
                radius = w * 0.68f,
            )

            // Subtle counterweight left edge bloom for balanced glass refraction
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryOrbColor.copy(alpha = primaryAlpha * 0.30f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.10f, h * 0.88f),
                    radius = w * 0.52f,
                ),
                center = Offset(w * 0.10f, h * 0.88f),
                radius = w * 0.52f,
            )
        }

        // Whisper-subtle atmospheric micro-grain
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grainColor = if (glass.isDark) {
                Color.White.copy(alpha = 0.028f)
            } else {
                Color.Black.copy(alpha = 0.022f)
            }
            var seed = 0x5DEECE66DL
            val count = 180
            val radius = 0.9.dp.toPx()
            for (i in 0 until count) {
                seed = (seed * 0x5DEECE66DL + 0xBL) and ((1L shl 48) - 1)
                val rx = ((seed ushr 24).toFloat()) / (1L shl 24).toFloat()
                seed = (seed * 0x5DEECE66DL + 0xBL) and ((1L shl 48) - 1)
                val ry = ((seed ushr 24).toFloat()) / (1L shl 24).toFloat()
                drawCircle(
                    color = grainColor,
                    radius = radius,
                    center = Offset(rx * size.width, ry * size.height),
                )
            }
        }
    }
}

/**
 * Levels 2 & 3 of the Atmospheric Glass stack:
 * Translucent frosted lens with top-left light-refraction bevel border and subtle upper specular sheen.
 */
@Composable
internal fun GlassSurface(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    highlighted: Boolean = false,
    shape: Shape = RoundedCornerShape(if (elevated) 24.dp else 16.dp),
    borderWidth: Dp = 1.dp,
    fillColorOverride: Color? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = UHeadphonesTheme.glass

    val fillColor by animateColorAsState(
        targetValue = fillColorOverride ?: if (elevated) glass.glassElevatedFill else glass.glassStandardFill,
        animationSpec = tween(220, easing = GlassEasing),
        label = "glassFill",
    )

    val borderStart by animateColorAsState(
        targetValue = if (highlighted) glass.glassActiveBorderTopLeft else glass.glassBorderTopLeft,
        animationSpec = tween(220, easing = GlassEasing),
        label = "glassBorderStart",
    )

    val borderEnd by animateColorAsState(
        targetValue = if (highlighted) glass.glassActiveBorderBottomRight else glass.glassBorderBottomRight,
        animationSpec = tween(220, easing = GlassEasing),
        label = "glassBorderEnd",
    )

    val shineColor = glass.glassInnerShine

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(enabled = enabled, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(fillColor)
            .drawWithContent {
                drawContent()
                // Subtle top inner light-refraction highlight
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(shineColor, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.38f,
                    ),
                )
            }
            .border(
                border = BorderStroke(
                    width = borderWidth,
                    brush = Brush.linearGradient(
                        colors = listOf(borderStart, borderEnd),
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                    ),
                ),
                shape = shape,
            )
            .then(clickableModifier),
        content = content,
    )
}

@Composable
internal fun glassSwitchColors(): SwitchColors {
    val glass = UHeadphonesTheme.glass
    return SwitchDefaults.colors(
        checkedThumbColor = glass.onAccent,
        checkedTrackColor = glass.accent,
        checkedBorderColor = Color.Transparent,
        uncheckedThumbColor = glass.textSecondary,
        uncheckedTrackColor = glass.glassSubtleFill,
        uncheckedBorderColor = glass.glassBorderTopLeft,
        disabledCheckedThumbColor = glass.onAccent.copy(alpha = 0.6f),
        disabledCheckedTrackColor = glass.accent.copy(alpha = 0.4f),
        disabledUncheckedThumbColor = glass.textTertiary.copy(alpha = 0.5f),
        disabledUncheckedTrackColor = glass.glassSubtleFill,
        disabledUncheckedBorderColor = glass.glassDivider,
    )
}
