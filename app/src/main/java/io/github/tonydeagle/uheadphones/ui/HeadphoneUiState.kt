package io.github.tonydeagle.uheadphones.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import io.github.tonydeagle.uheadphones.AmbientSettings
import io.github.tonydeagle.uheadphones.ListeningMode
import io.github.tonydeagle.uheadphones.PairedHeadphone
import io.github.tonydeagle.uheadphones.R
import io.github.tonydeagle.uheadphones.ui.theme.AppThemePalette

internal enum class ScreenStatus {
    Disconnected,
    Waiting,
    Connected,
    Error,
}

@Immutable
internal data class HeadphoneUiState(
    val pairedHeadphones: List<PairedHeadphone> = emptyList(),
    val selectedHeadphone: PairedHeadphone? = null,
    val batteryPercent: Int? = null,
    val reportedMode: ListeningMode? = null,
    val speakToChat: Boolean? = null,
    val ambient: AmbientSettings? = null,
    val busy: Boolean = false,
    val requestedMode: ListeningMode? = null,
    @get:StringRes val errorMessage: Int? = null,
) {
    val status: ScreenStatus
        get() = when {
            busy -> ScreenStatus.Waiting
            reportedMode != null -> ScreenStatus.Connected
            errorMessage != null -> ScreenStatus.Error
            else -> ScreenStatus.Disconnected
        }

    val isInlineError: Boolean
        get() = reportedMode != null && errorMessage != null

    val supportsSpeakToChat: Boolean
        get() = selectedHeadphone?.profile?.supportsSpeakToChat ?: true
}

internal val SelectableListeningModes: List<ListeningMode> = listOf(
    ListeningMode.NoiseCancelling,
    ListeningMode.Ambient,
    ListeningMode.Off,
)

@DrawableRes
internal fun ListeningMode.iconRes(): Int = when (this) {
    ListeningMode.NoiseCancelling -> R.drawable.ic_noise_cancelling
    ListeningMode.Ambient -> R.drawable.ic_ambient
    ListeningMode.Off -> R.drawable.ic_mode_off
    ListeningMode.WindReduction -> R.drawable.ic_wind_reduction
}

@StringRes
internal fun ListeningMode.heroSubtitleRes(): Int = when (this) {
    ListeningMode.NoiseCancelling -> R.string.noise_cancelling_subtitle
    ListeningMode.Ambient -> R.string.ambient_subtitle
    ListeningMode.Off -> R.string.off_subtitle
    ListeningMode.WindReduction -> R.string.wind_reduction_subtitle
}

@StringRes
internal fun AppThemePalette.labelRes(): Int = when (this) {
    AppThemePalette.CrimsonBlack -> R.string.theme_crimson_black
    AppThemePalette.MonochromeDark -> R.string.theme_monochrome_dark
    AppThemePalette.MonochromeLight -> R.string.theme_monochrome_light
}

@StringRes
internal fun errorHeadlineRes(@StringRes errorMessage: Int?): Int = when (errorMessage) {
    R.string.bluetooth_off -> R.string.error_bluetooth_off_title
    R.string.headset_not_found -> R.string.error_headset_not_found_title
    R.string.bluetooth_denied -> R.string.error_permission_title
    else -> R.string.error_connection_title
}

@DrawableRes
internal fun errorIconRes(@StringRes errorMessage: Int?): Int = when (errorMessage) {
    R.string.bluetooth_off -> R.drawable.ic_bluetooth_off
    else -> R.drawable.ic_error
}
