package io.github.tonydeagle.uheadphones.ui

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tonydeagle.uheadphones.AmbientSettings
import io.github.tonydeagle.uheadphones.ListeningMode
import io.github.tonydeagle.uheadphones.PairedHeadphone
import io.github.tonydeagle.uheadphones.R
import io.github.tonydeagle.uheadphones.ui.theme.AppThemePalette
import io.github.tonydeagle.uheadphones.ui.theme.UHeadphonesTheme
import kotlin.math.roundToInt

@Composable
internal fun HeadphoneScreen(
    state: HeadphoneUiState,
    palette: AppThemePalette,
    onCyclePalette: () -> Unit,
    onSelectHeadphone: (PairedHeadphone) -> Unit,
    onRefresh: () -> Unit,
    onModeSelect: (ListeningMode) -> Unit,
    onSpeakToChatChange: (Boolean) -> Unit,
    onAmbientLevelChange: (Int) -> Unit,
    onFocusOnVoiceChange: (Boolean) -> Unit,
) {
    var showHeadsetPicker by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AtmosphericGlassCanvas(
            status = state.status,
            activeMode = state.reportedMode,
            requestedMode = state.requestedMode,
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                TopHeaderBar(
                    headphoneName = state.selectedHeadphone?.name,
                    canSwitchHeadset = state.pairedHeadphones.size > 1 && !state.busy,
                    status = state.status,
                    batteryPercent = state.batteryPercent,
                    busy = state.busy,
                    palette = palette,
                    onOpenPicker = { showHeadsetPicker = true },
                    onCyclePalette = onCyclePalette,
                    onRefresh = onRefresh,
                )

                AcousticStage(
                    state = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                )

                ControlWorkspace(
                    state = state,
                    onModeSelect = onModeSelect,
                    onSpeakToChatChange = onSpeakToChatChange,
                    onAmbientLevelChange = onAmbientLevelChange,
                    onFocusOnVoiceChange = onFocusOnVoiceChange,
                    onRefresh = onRefresh,
                )
            }
        }
    }

    if (showHeadsetPicker && state.pairedHeadphones.size > 1) {
        HeadsetPickerDialog(
            headphones = state.pairedHeadphones,
            selected = state.selectedHeadphone,
            onSelect = { chosen ->
                showHeadsetPicker = false
                onSelectHeadphone(chosen)
            },
            onDismiss = { showHeadsetPicker = false },
        )
    }
}

@Composable
private fun TopHeaderBar(
    headphoneName: String?,
    canSwitchHeadset: Boolean,
    status: ScreenStatus,
    batteryPercent: Int?,
    busy: Boolean,
    palette: AppThemePalette,
    onOpenPicker: () -> Unit,
    onCyclePalette: () -> Unit,
    onRefresh: () -> Unit,
) {
    val glass = UHeadphonesTheme.glass
    val view = LocalView.current
    val switchActionLabel = stringResource(R.string.switch_headset_action)

    val statusText = when (status) {
        ScreenStatus.Connected -> stringResource(R.string.status_connected)
        ScreenStatus.Waiting -> stringResource(R.string.status_waiting)
        ScreenStatus.Error -> stringResource(R.string.status_error)
        ScreenStatus.Disconnected -> stringResource(R.string.status_disconnected)
    }

    val statusColor by animateColorAsState(
        targetValue = when (status) {
            ScreenStatus.Connected -> glass.textSecondary
            ScreenStatus.Waiting -> glass.accent
            ScreenStatus.Error -> glass.error
            ScreenStatus.Disconnected -> glass.textTertiary
        },
        animationSpec = tween(220, easing = GlassEasing),
        label = "statusTextColor",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val titleModifier = if (canSwitchHeadset) {
            Modifier
                .weight(1f)
                .padding(end = 12.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    onOpenPicker()
                }
                .semantics {
                    role = Role.Button
                    onClick(label = switchActionLabel, action = null)
                }
                .padding(vertical = 2.dp)
        } else {
            Modifier
                .weight(1f)
                .padding(end = 12.dp)
        }

        Column(
            modifier = titleModifier,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = headphoneName ?: stringResource(R.string.headset_default_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        shadow = if (glass.isDark) Shadow(glass.textShadow, Offset(0f, 2f), 4f) else null,
                    ),
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (canSwitchHeadset) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = glass.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = statusColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TwoToneThemeButton(
                palette = palette,
                onClick = onCyclePalette,
            )
            BatteryGlassPill(
                batteryPercent = batteryPercent,
                busy = busy,
                onClick = onRefresh,
            )
        }
    }
}

@Composable
private fun TwoToneThemeButton(
    palette: AppThemePalette,
    onClick: () -> Unit,
) {
    val glass = UHeadphonesTheme.glass
    val view = LocalView.current
    val currentLabel = stringResource(palette.labelRes())
    val actionLabel = stringResource(R.string.theme_switch_action, currentLabel)

    GlassSurface(
        shape = CircleShape,
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            onClick()
        },
        modifier = Modifier
            .size(40.dp)
            .semantics {
                role = Role.Button
                contentDescription = actionLabel
            },
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val r = size.minDimension / 2f
                // Left/top half: primary tone
                drawArc(
                    color = glass.swatchPrimary,
                    startAngle = 135f,
                    sweepAngle = 180f,
                    useCenter = true,
                    size = size,
                )
                // Right/bottom half: secondary tone
                drawArc(
                    color = glass.swatchSecondary,
                    startAngle = -45f,
                    sweepAngle = 180f,
                    useCenter = true,
                    size = size,
                )
                // Crisp outer hairline
                drawCircle(
                    color = glass.glassBorderTopLeft,
                    radius = r,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }
        }
    }
}

@Composable
private fun BatteryGlassPill(
    batteryPercent: Int?,
    busy: Boolean,
    onClick: () -> Unit,
) {
    val glass = UHeadphonesTheme.glass
    val view = LocalView.current

    val gaugeColor by animateColorAsState(
        targetValue = when {
            batteryPercent == null -> glass.textTertiary
            batteryPercent <= 15 -> glass.batteryCritical
            batteryPercent <= 25 -> glass.batteryLow
            else -> glass.batteryHealthy
        },
        animationSpec = tween(260, easing = GlassEasing),
        label = "batteryGaugeColor",
    )

    val animatedFill by animateFloatAsState(
        targetValue = ((batteryPercent ?: 0).coerceIn(0, 100)) / 100f,
        animationSpec = tween(420, easing = GlassEasing),
        label = "batteryFillFraction",
    )

    val a11yDescription = if (batteryPercent != null) {
        stringResource(R.string.battery_percent, batteryPercent)
    } else {
        stringResource(R.string.battery_unknown)
    }
    val refreshActionLabel = stringResource(R.string.battery_refresh_action)

    GlassSurface(
        shape = CircleShape,
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            onClick()
        },
        enabled = !busy,
        modifier = Modifier
            .height(40.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = a11yDescription
                onClick(label = refreshActionLabel, action = null)
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (busy && batteryPercent == null) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    strokeCap = StrokeCap.Round,
                    color = glass.accent,
                    trackColor = glass.glassDivider,
                )
            } else {
                BatteryGaugeIcon(
                    fillFraction = animatedFill,
                    hasValue = batteryPercent != null,
                    fillColor = gaugeColor,
                    outlineColor = if (batteryPercent != null) {
                        gaugeColor.copy(alpha = 0.72f)
                    } else {
                        glass.textTertiary.copy(alpha = 0.55f)
                    },
                )
            }
            Text(
                text = if (batteryPercent != null) {
                    stringResource(R.string.battery_value_short, batteryPercent)
                } else {
                    stringResource(R.string.battery_value_unknown)
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = if (batteryPercent != null) glass.textPrimary else glass.textTertiary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun BatteryGaugeIcon(
    fillFraction: Float,
    hasValue: Boolean,
    fillColor: Color,
    outlineColor: Color,
) {
    Canvas(modifier = Modifier.size(width = 24.dp, height = 13.dp)) {
        val strokePx = 1.5.dp.toPx()
        val nubWidth = 2.dp.toPx()
        val nubGap = 1.4.dp.toPx()
        val bodyWidth = size.width - nubWidth - nubGap
        val bodyHeight = size.height
        val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())

        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(strokePx / 2f, strokePx / 2f),
            size = Size(bodyWidth - strokePx, bodyHeight - strokePx),
            cornerRadius = corner,
            style = Stroke(width = strokePx),
        )

        val nubHeight = bodyHeight * 0.44f
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(bodyWidth + nubGap, (bodyHeight - nubHeight) / 2f),
            size = Size(nubWidth, nubHeight),
            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
        )

        if (hasValue && fillFraction > 0f) {
            val inset = 2.4.dp.toPx()
            val maxFillWidth = (bodyWidth - inset * 2f).coerceAtLeast(0f)
            val currentFillWidth = (maxFillWidth * fillFraction).coerceAtLeast(2.dp.toPx())
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(inset, inset),
                size = Size(currentFillWidth, bodyHeight - inset * 2f),
                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            )
        }
    }
}

private sealed interface StageCopyKey {
    data object Disconnected : StageCopyKey
    data class Waiting(val requestedMode: ListeningMode?) : StageCopyKey
    data class Connected(val mode: ListeningMode) : StageCopyKey
    data class Error(val errorMessage: Int?) : StageCopyKey
}

@Composable
private fun AcousticStage(
    state: HeadphoneUiState,
    modifier: Modifier = Modifier,
) {
    val copyKey = when (state.status) {
        ScreenStatus.Connected -> StageCopyKey.Connected(state.reportedMode!!)
        ScreenStatus.Waiting -> StageCopyKey.Waiting(state.requestedMode)
        ScreenStatus.Error -> StageCopyKey.Error(state.errorMessage)
        ScreenStatus.Disconnected -> StageCopyKey.Disconnected
    }

    Column(
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AcousticGlassMedallion(state = state)

        Spacer(modifier = Modifier.height(24.dp))

        AnimatedContent(
            targetState = copyKey,
            transitionSpec = {
                (fadeIn(tween(220, easing = GlassEasing)) +
                    scaleIn(initialScale = 0.97f, animationSpec = tween(220, easing = GlassEasing)))
                    .togetherWith(fadeOut(tween(140)))
            },
            label = "stageCopyTransition",
        ) { target ->
            StageCopy(target = target)
        }

        AnimatedVisibility(
            visible = state.isInlineError,
            enter = fadeIn(tween(200, easing = GlassEasing)) + expandVertically(tween(200, easing = GlassEasing)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(160)),
        ) {
            state.errorMessage?.let { messageRes ->
                GlassErrorNotice(
                    messageRes = messageRes,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun AcousticGlassMedallion(state: HeadphoneUiState) {
    val glass = UHeadphonesTheme.glass

    val isActiveAcoustic = state.status == ScreenStatus.Connected &&
        state.reportedMode != ListeningMode.Off

    val ringColor by animateColorAsState(
        targetValue = when {
            state.status == ScreenStatus.Error -> glass.error
            isActiveAcoustic || state.status == ScreenStatus.Waiting -> glass.accent
            else -> glass.textTertiary
        },
        animationSpec = tween(300, easing = GlassEasing),
        label = "medallionRingColor",
    )

    val ambientReach by animateFloatAsState(
        targetValue = if (state.reportedMode == ListeningMode.Ambient && state.ambient != null) {
            0.36f + (state.ambient.level.coerceIn(1, 20) / 20f) * 0.13f
        } else {
            0.44f
        },
        animationSpec = tween(320, easing = GlassEasing),
        label = "ambientReach",
    )

    val ringStrength by animateFloatAsState(
        targetValue = when {
            state.status == ScreenStatus.Connected && state.reportedMode != ListeningMode.Off -> 1f
            state.status == ScreenStatus.Connected -> 0.45f
            state.status == ScreenStatus.Error -> 0.65f
            else -> 0.30f
        },
        animationSpec = tween(320, easing = GlassEasing),
        label = "medallionRingStrength",
    )

    val iconRes = when (state.status) {
        ScreenStatus.Connected -> state.reportedMode!!.iconRes()
        ScreenStatus.Waiting -> state.requestedMode?.iconRes() ?: R.drawable.ic_headphones
        ScreenStatus.Error -> errorIconRes(state.errorMessage)
        ScreenStatus.Disconnected -> R.drawable.ic_headphones
    }

    val iconTint by animateColorAsState(
        targetValue = when {
            state.status == ScreenStatus.Error -> glass.error
            isActiveAcoustic -> glass.accent
            state.status == ScreenStatus.Waiting -> glass.accent
            else -> glass.textPrimary
        },
        animationSpec = tween(260, easing = GlassEasing),
        label = "medallionIconTint",
    )

    Box(
        modifier = Modifier.size(152.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Sculptural concentric acoustic rings responding to listening mode
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outerRadius = size.minDimension * ambientReach
            val midRadius = size.minDimension * 0.385f

            drawCircle(
                color = ringColor.copy(alpha = 0.16f * ringStrength),
                radius = outerRadius,
                style = Stroke(width = 1.dp.toPx()),
            )
            drawCircle(
                color = ringColor.copy(alpha = 0.32f * ringStrength),
                radius = midRadius,
                style = Stroke(width = 1.25.dp.toPx()),
            )
        }

        if (state.status == ScreenStatus.Waiting) {
            CircularProgressIndicator(
                modifier = Modifier.size(116.dp),
                color = glass.accent,
                trackColor = glass.glassDivider,
                strokeWidth = 2.5.dp,
                strokeCap = StrokeCap.Round,
            )
        }

        GlassSurface(
            elevated = true,
            highlighted = isActiveAcoustic,
            shape = CircleShape,
            borderWidth = if (isActiveAcoustic) 1.5.dp else 1.dp,
            fillColorOverride = when {
                state.status == ScreenStatus.Error -> glass.errorGlassFill
                isActiveAcoustic -> glass.glassElevatedFill
                else -> glass.glassStandardFill
            },
            modifier = Modifier.size(96.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                AnimatedContent(
                    targetState = iconRes,
                    transitionSpec = {
                        (fadeIn(tween(180, easing = GlassEasing)) +
                            scaleIn(initialScale = 0.88f, animationSpec = tween(180, easing = GlassEasing)))
                            .togetherWith(
                                fadeOut(tween(120)) +
                                    scaleOut(targetScale = 0.88f, animationSpec = tween(120)),
                            )
                    },
                    label = "medallionIconTransition",
                ) { targetIcon ->
                    Icon(
                        painter = painterResource(targetIcon),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StageCopy(target: StageCopyKey) {
    val glass = UHeadphonesTheme.glass
    val titleShadow = if (glass.isDark) Shadow(glass.textShadow, Offset(0f, 2f), 6f) else null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 320.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (target) {
            is StageCopyKey.Connected -> {
                Text(
                    text = stringResource(target.mode.label),
                    style = MaterialTheme.typography.displaySmall.copy(shadow = titleShadow),
                    color = glass.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(target.mode.heroSubtitleRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            is StageCopyKey.Waiting -> {
                Text(
                    text = stringResource(
                        if (target.requestedMode != null) {
                            R.string.waiting_mode_title
                        } else {
                            R.string.waiting_refresh_title
                        },
                    ),
                    style = MaterialTheme.typography.headlineMedium.copy(shadow = titleShadow),
                    color = glass.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (target.requestedMode != null) {
                        stringResource(
                            R.string.waiting_mode_subtitle,
                            stringResource(target.requestedMode.label),
                        )
                    } else {
                        stringResource(R.string.waiting_refresh_subtitle)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            StageCopyKey.Disconnected -> {
                Text(
                    text = stringResource(R.string.disconnected_title),
                    style = MaterialTheme.typography.headlineMedium.copy(shadow = titleShadow),
                    color = glass.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.disconnected_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            is StageCopyKey.Error -> {
                Text(
                    text = stringResource(errorHeadlineRes(target.errorMessage)),
                    style = MaterialTheme.typography.headlineMedium.copy(shadow = titleShadow),
                    color = glass.textPrimary,
                    textAlign = TextAlign.Center,
                )
                if (target.errorMessage != null) {
                    GlassErrorNotice(
                        messageRes = target.errorMessage,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassErrorNotice(
    messageRes: Int,
    modifier: Modifier = Modifier,
) {
    val glass = UHeadphonesTheme.glass
    GlassSurface(
        shape = RoundedCornerShape(16.dp),
        fillColorOverride = glass.errorGlassFill,
        modifier = modifier.border(
            border = BorderStroke(1.dp, glass.errorBorder),
            shape = RoundedCornerShape(16.dp),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_error),
                contentDescription = null,
                tint = glass.error,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodySmall,
                color = glass.textPrimary,
            )
        }
    }
}

@Composable
private fun ControlWorkspace(
    state: HeadphoneUiState,
    onModeSelect: (ListeningMode) -> Unit,
    onSpeakToChatChange: (Boolean) -> Unit,
    onAmbientLevelChange: (Int) -> Unit,
    onFocusOnVoiceChange: (Boolean) -> Unit,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        NoiseControlGlassDeck(
            state = state,
            onModeSelect = onModeSelect,
            onAmbientLevelChange = onAmbientLevelChange,
            onFocusOnVoiceChange = onFocusOnVoiceChange,
        )

        if (state.supportsSpeakToChat) {
            SpeakToChatGlassCard(
                enabled = state.speakToChat,
                busy = state.busy,
                onChange = onSpeakToChatChange,
            )
        }

        SyncActionButton(
            status = state.status,
            busy = state.busy,
            onRefresh = onRefresh,
        )
    }
}

@Composable
private fun NoiseControlGlassDeck(
    state: HeadphoneUiState,
    onModeSelect: (ListeningMode) -> Unit,
    onAmbientLevelChange: (Int) -> Unit,
    onFocusOnVoiceChange: (Boolean) -> Unit,
) {
    val glass = UHeadphonesTheme.glass

    GlassSurface(
        elevated = true,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.noise_control),
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
            )

            ConnectedModeSelector(
                reportedMode = state.reportedMode,
                requestedMode = state.requestedMode,
                busy = state.busy,
                onModeSelect = onModeSelect,
            )

            AnimatedVisibility(
                visible = state.reportedMode == ListeningMode.Ambient && state.ambient != null,
                enter = fadeIn(tween(220, easing = GlassEasing)) +
                    expandVertically(tween(240, easing = GlassEasing)),
                exit = fadeOut(tween(140)) +
                    shrinkVertically(tween(180, easing = GlassEasing)),
            ) {
                state.ambient?.let { ambientSettings ->
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = glass.glassDivider,
                        )
                        AmbientControlsInline(
                            settings = ambientSettings,
                            busy = state.busy,
                            onLevelChange = onAmbientLevelChange,
                            onFocusChange = onFocusOnVoiceChange,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectedModeSelector(
    reportedMode: ListeningMode?,
    requestedMode: ListeningMode?,
    busy: Boolean,
    onModeSelect: (ListeningMode) -> Unit,
) {
    val glass = UHeadphonesTheme.glass
    val view = LocalView.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(glass.glassSubtleFill)
            .border(1.dp, glass.glassDivider, RoundedCornerShape(20.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SelectableListeningModes.forEach { mode ->
            val isSelected = reportedMode == mode
            val isPending = busy && requestedMode == mode
            val stateLabel = when {
                isSelected -> stringResource(R.string.state_active)
                isPending -> stringResource(R.string.state_switching)
                else -> stringResource(R.string.state_inactive)
            }

            val segmentBg by animateColorAsState(
                targetValue = when {
                    isSelected -> glass.accent
                    isPending -> glass.accentSoftFill
                    else -> Color.Transparent
                },
                animationSpec = tween(200, easing = GlassEasing),
                label = "segmentBg",
            )

            val contentColor by animateColorAsState(
                targetValue = when {
                    isSelected -> glass.onAccent
                    isPending -> glass.accent
                    else -> glass.textSecondary
                },
                animationSpec = tween(200, easing = GlassEasing),
                label = "segmentContentColor",
            )

            val contentAlpha = if (busy && !isPending && !isSelected) 0.52f else 1f

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 76.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(segmentBg)
                    .clickable(
                        enabled = !busy,
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                            onModeSelect(mode)
                        },
                    )
                    .semantics(mergeDescendants = true) {
                        role = Role.RadioButton
                        selected = isSelected
                        stateDescription = stateLabel
                    }
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.alpha(contentAlpha),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isPending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = glass.accent,
                            trackColor = glass.glassDivider,
                            strokeWidth = 2.2.dp,
                            strokeCap = StrokeCap.Round,
                        )
                    } else {
                        Icon(
                            painter = painterResource(mode.iconRes()),
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = stringResource(mode.label),
                        style = MaterialTheme.typography.labelMedium.copy(
                            lineHeight = 15.sp,
                        ),
                        color = contentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun AmbientControlsInline(
    settings: AmbientSettings,
    busy: Boolean,
    onLevelChange: (Int) -> Unit,
    onFocusChange: (Boolean) -> Unit,
) {
    val glass = UHeadphonesTheme.glass
    val view = LocalView.current
    var draft by remember(settings.level, busy) { mutableIntStateOf(settings.level) }
    val levelLabel = stringResource(R.string.ambient_level)
    val focusLabel = stringResource(R.string.focus_on_voice)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = levelLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textPrimary,
                )
                Text(
                    text = stringResource(R.string.ambient_level_fraction, draft),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = glass.accent,
                )
            }

            Slider(
                value = draft.toFloat(),
                onValueChange = { raw ->
                    val next = raw.roundToInt()
                    if (next != draft) {
                        draft = next
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                },
                onValueChangeFinished = {
                    if (draft != settings.level) onLevelChange(draft)
                },
                valueRange = 1f..20f,
                steps = 18,
                enabled = !busy,
                colors = SliderDefaults.colors(
                    thumbColor = glass.accent,
                    activeTrackColor = glass.accent,
                    inactiveTrackColor = glass.glassDivider,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                    disabledThumbColor = glass.accent.copy(alpha = 0.45f),
                    disabledActiveTrackColor = glass.accent.copy(alpha = 0.45f),
                    disabledInactiveTrackColor = glass.glassDivider,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = levelLabel },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = focusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textPrimary,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = settings.focusOnVoice,
                onCheckedChange = { checked ->
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    onFocusChange(checked)
                },
                enabled = !busy,
                colors = glassSwitchColors(),
                modifier = Modifier.semantics { contentDescription = focusLabel },
            )
        }
    }
}

@Composable
private fun SpeakToChatGlassCard(
    enabled: Boolean?,
    busy: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val glass = UHeadphonesTheme.glass
    val view = LocalView.current
    val title = stringResource(R.string.speak_to_chat)

    GlassSurface(
        elevated = false,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                )
                Text(
                    text = stringResource(
                        when {
                            busy && enabled == null -> R.string.status_waiting
                            enabled == null -> R.string.speak_to_chat_refresh
                            else -> R.string.speak_to_chat_summary
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                )
            }
            if (enabled != null) {
                Switch(
                    checked = enabled,
                    onCheckedChange = { next ->
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        onChange(next)
                    },
                    enabled = !busy,
                    colors = glassSwitchColors(),
                    modifier = Modifier.semantics { contentDescription = title },
                )
            }
        }
    }
}

@Composable
private fun SyncActionButton(
    status: ScreenStatus,
    busy: Boolean,
    onRefresh: () -> Unit,
) {
    val glass = UHeadphonesTheme.glass
    val view = LocalView.current

    val isPrimaryEmphasis = status == ScreenStatus.Disconnected || status == ScreenStatus.Error
    val label = when {
        busy -> stringResource(R.string.updating_headset)
        status == ScreenStatus.Error -> stringResource(R.string.try_again)
        status == ScreenStatus.Disconnected -> stringResource(R.string.sync_headset)
        else -> stringResource(R.string.refresh_headset)
    }

    val shape = RoundedCornerShape(24.dp)

    if (isPrimaryEmphasis) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(shape)
                .background(if (busy) glass.accent.copy(alpha = 0.55f) else glass.accent)
                .clickable(
                    enabled = !busy,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                        onRefresh()
                    },
                )
                .semantics { role = Role.Button },
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_refresh),
                    contentDescription = null,
                    tint = glass.onAccent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.onAccent,
                )
            }
        }
    } else {
        GlassSurface(
            elevated = false,
            shape = shape,
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                onRefresh()
            },
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .semantics { role = Role.Button },
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            strokeCap = StrokeCap.Round,
                            color = glass.accent,
                            trackColor = glass.glassDivider,
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_refresh),
                            contentDescription = null,
                            tint = glass.textPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (busy) glass.textSecondary else glass.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeadsetPickerDialog(
    headphones: List<PairedHeadphone>,
    selected: PairedHeadphone?,
    onSelect: (PairedHeadphone) -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = UHeadphonesTheme.glass
    val view = LocalView.current

    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(
            elevated = true,
            shape = RoundedCornerShape(24.dp),
            fillColorOverride = if (glass.isDark) Color(0xEB121216) else Color(0xF5FFFFFF),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.choose_headset),
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                )

                headphones.forEach { device ->
                    val isCurrent = device.address == selected?.address
                    val rowBg = if (isCurrent) glass.accent else glass.glassSubtleFill
                    val primaryText = if (isCurrent) glass.onAccent else glass.textPrimary
                    val secondaryText = if (isCurrent) {
                        glass.onAccent.copy(alpha = 0.78f)
                    } else {
                        glass.textSecondary
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(rowBg)
                            .border(
                                width = 1.dp,
                                color = if (isCurrent) Color.Transparent else glass.glassDivider,
                                shape = RoundedCornerShape(16.dp),
                            )
                            .clickable {
                                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                                onSelect(device)
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_headphones),
                            contentDescription = null,
                            tint = primaryText,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = device.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = device.profile.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryText,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
