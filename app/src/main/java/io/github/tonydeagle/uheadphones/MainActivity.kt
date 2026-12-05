package io.github.tonydeagle.uheadphones

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import io.github.tonydeagle.uheadphones.ui.HeadphoneScreen
import io.github.tonydeagle.uheadphones.ui.HeadphoneUiState
import io.github.tonydeagle.uheadphones.ui.theme.AppThemePalette
import io.github.tonydeagle.uheadphones.ui.theme.UHeadphonesTheme
import io.github.tonydeagle.uheadphones.ui.theme.glassPaletteFor
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val PREFS_NAME = "u_headphones_prefs"
private const val KEY_THEME_PALETTE = "theme_palette"
private const val KEY_SELECTED_DEVICE_ADDRESS = "selected_device_address"

private data class PendingHeadsetAction(
    val requestedMode: ListeningMode? = null,
    val requestedSpeakToChat: Boolean? = null,
    val requestedAmbientLevel: Int? = null,
    val requestedFocusOnVoice: Boolean? = null,
)

class MainActivity : ComponentActivity() {
    private var uiState by mutableStateOf(HeadphoneUiState())
    private var themePalette by mutableStateOf(AppThemePalette.CrimsonBlack)
    private var pendingAction: PendingHeadsetAction? = null
    private var reconnectSyncJob: Job? = null

    private val bluetoothAclReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context, intent: Intent) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                return
            }
            val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
            }
            val profile = matchSonyHeadphoneProfile(device?.name) ?: return
            val address = device?.address ?: return

            when (intent.action) {
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    if (uiState.selectedHeadphone == null || uiState.selectedHeadphone?.address == address) {
                        reconnectSyncJob?.cancel()
                        uiState = HeadphoneUiState(
                            pairedHeadphones = uiState.pairedHeadphones,
                            selectedHeadphone = uiState.selectedHeadphone,
                        )
                    }
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    val paired = discoverPairedWhHeadphones(this@MainActivity)
                    val connectedHeadphone = paired.firstOrNull { it.address == address }
                        ?: PairedHeadphone(name = device.name ?: profile.displayName, address = address, profile = profile)
                    persistSelectedAddress(connectedHeadphone.address)
                    uiState = uiState.copy(
                        pairedHeadphones = paired,
                        selectedHeadphone = connectedHeadphone,
                    )
                    reconnectSyncJob?.cancel()
                    reconnectSyncJob = lifecycleScope.launch {
                        // Give the headset a moment to finish bringing up its RFCOMM MDR service.
                        delay(1_200)
                        updateHeadset()
                    }
                }
            }
        }
    }

    private val nearbyDevicesPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val action = pendingAction
        pendingAction = null
        if (granted && action != null) {
            refreshPairedDevices()
            updateHeadset(
                requestedMode = action.requestedMode,
                requestedSpeakToChat = action.requestedSpeakToChat,
                requestedAmbientLevel = action.requestedAmbientLevel,
                requestedFocusOnVoice = action.requestedFocusOnVoice,
            )
        } else if (!granted) {
            uiState = HeadphoneUiState(errorMessage = R.string.bluetooth_denied)
        }
    }

    private fun cycleThemePalette() {
        val next = themePalette.next()
        themePalette = next
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit {
            putString(KEY_THEME_PALETTE, next.storageKey)
        }
    }

    private fun persistSelectedAddress(address: String) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit {
            putString(KEY_SELECTED_DEVICE_ADDRESS, address)
        }
    }

    private fun refreshPairedDevices() {
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        val paired = discoverPairedWhHeadphones(this)
        val savedAddress = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getString(KEY_SELECTED_DEVICE_ADDRESS, null)
        val chosen = paired.firstOrNull { it.address == uiState.selectedHeadphone?.address }
            ?: paired.firstOrNull { it.address == savedAddress }
            ?: paired.firstOrNull()
        uiState = uiState.copy(
            pairedHeadphones = paired,
            selectedHeadphone = chosen,
        )
    }

    private fun selectHeadphone(headphone: PairedHeadphone) {
        if (uiState.busy) return
        persistSelectedAddress(headphone.address)
        uiState = HeadphoneUiState(
            pairedHeadphones = uiState.pairedHeadphones,
            selectedHeadphone = headphone,
        )
        updateHeadset()
    }

    private fun updateHeadset(
        requestedMode: ListeningMode? = null,
        requestedSpeakToChat: Boolean? = null,
        requestedAmbientLevel: Int? = null,
        requestedFocusOnVoice: Boolean? = null,
    ) {
        if (uiState.busy) return
        if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            pendingAction = PendingHeadsetAction(
                requestedMode = requestedMode,
                requestedSpeakToChat = requestedSpeakToChat,
                requestedAmbientLevel = requestedAmbientLevel,
                requestedFocusOnVoice = requestedFocusOnVoice,
            )
            nearbyDevicesPermission.launch(Manifest.permission.BLUETOOTH_CONNECT)
            return
        }

        refreshPairedDevices()
        val targetAddress = uiState.selectedHeadphone?.address

        val ambientChange = requestedAmbientLevel != null || requestedFocusOnVoice != null
        val fullSync = requestedMode == null && !ambientChange
        val isManualRefresh = fullSync && requestedSpeakToChat == null

        uiState = uiState.copy(
            batteryPercent = if (isManualRefresh) null else uiState.batteryPercent,
            busy = true,
            requestedMode = requestedMode,
            errorMessage = null,
        )

        lifecycleScope.launch {
            try {
                val status = readHeadphoneStatus(
                    this@MainActivity,
                    targetAddress,
                    requestedMode,
                    requestedSpeakToChat,
                    requestedAmbientLevel,
                    requestedFocusOnVoice,
                )
                persistSelectedAddress(status.headphone.address)
                uiState = uiState.copy(
                    selectedHeadphone = status.headphone,
                    batteryPercent = if (fullSync) status.batteryPercent else uiState.batteryPercent,
                    reportedMode = status.mode,
                    ambient = status.ambient,
                    speakToChat = if (fullSync) status.speakToChat else uiState.speakToChat,
                    busy = false,
                    requestedMode = null,
                    errorMessage = when {
                        requestedMode != null && status.mode != requestedMode -> R.string.mode_not_applied
                        requestedSpeakToChat != null && status.speakToChat != requestedSpeakToChat ->
                            R.string.speak_to_chat_not_applied
                        requestedAmbientLevel != null && status.ambient?.level != requestedAmbientLevel ->
                            R.string.ambient_not_applied
                        requestedFocusOnVoice != null && status.ambient?.focusOnVoice != requestedFocusOnVoice ->
                            R.string.ambient_not_applied
                        else -> null
                    },
                )
            } catch (error: Xm4Exception) {
                uiState = HeadphoneUiState(
                    pairedHeadphones = uiState.pairedHeadphones,
                    selectedHeadphone = uiState.selectedHeadphone,
                    errorMessage = error.messageId,
                )
            } catch (_: IOException) {
                uiState = HeadphoneUiState(
                    pairedHeadphones = uiState.pairedHeadphones,
                    selectedHeadphone = uiState.selectedHeadphone,
                    errorMessage = R.string.headset_request_failed,
                )
            } catch (_: SecurityException) {
                uiState = HeadphoneUiState(errorMessage = R.string.bluetooth_denied)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(bluetoothAclReceiver, filter, RECEIVER_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(bluetoothAclReceiver, filter)
        }
    }

    override fun onStop() {
        reconnectSyncJob?.cancel()
        runCatching { unregisterReceiver(bluetoothAclReceiver) }
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val savedKey = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            .getString(KEY_THEME_PALETTE, null)
        themePalette = AppThemePalette.fromKey(savedKey)

        if (savedInstanceState == null &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        ) {
            refreshPairedDevices()
            updateHeadset()
        }

        setContent {
            val isDark = glassPaletteFor(themePalette).isDark
            SideEffect {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }

            UHeadphonesTheme(palette = themePalette) {
                HeadphoneScreen(
                    state = uiState,
                    palette = themePalette,
                    onCyclePalette = ::cycleThemePalette,
                    onSelectHeadphone = ::selectHeadphone,
                    onRefresh = { updateHeadset() },
                    onModeSelect = { updateHeadset(requestedMode = it) },
                    onSpeakToChatChange = { updateHeadset(requestedSpeakToChat = it) },
                    onAmbientLevelChange = { updateHeadset(requestedAmbientLevel = it) },
                    onFocusOnVoiceChange = { updateHeadset(requestedFocusOnVoice = it) },
                )
            }
        }
    }
}
