package io.github.tonydeagle.uheadphones

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.annotation.StringRes
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val mdrServiceV1 = UUID.fromString("96cc203e-5068-46ad-b32d-e316f5e069ba")
private val mdrServiceV2 = UUID.fromString("956c7b26-d49a-4ba8-b03f-b17d393cb6e2")

internal class Xm4Exception(@get:StringRes val messageId: Int) : IOException()

internal enum class ListeningMode(@get:StringRes val label: Int) {
    NoiseCancelling(R.string.noise_cancelling),
    Ambient(R.string.ambient),
    Off(R.string.off),
    WindReduction(R.string.wind_reduction),
}

internal data class Xm4Status(
    val headphone: PairedHeadphone,
    val batteryPercent: Int?,
    val mode: ListeningMode,
    val speakToChat: Boolean? = null,
    val ambient: AmbientSettings? = null,
)

internal data class AmbientSettings(val level: Int, val focusOnVoice: Boolean)

// Caller must hold BLUETOOTH_CONNECT before reading bonded devices.
@SuppressLint("MissingPermission")
internal fun discoverPairedWhHeadphones(context: Context): List<PairedHeadphone> {
    val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return emptyList()
    if (!adapter.isEnabled) return emptyList()
    return adapter.bondedDevices
        .mapNotNull { device ->
            val rawName = device.name ?: return@mapNotNull null
            val profile = matchSonyHeadphoneProfile(rawName) ?: return@mapNotNull null
            PairedHeadphone(name = rawName, address = device.address, profile = profile)
        }
        .sortedBy { it.name.uppercase() }
}

// The caller must grant BLUETOOTH_CONNECT before opening a control session.
@SuppressLint("MissingPermission")
internal suspend fun readHeadphoneStatus(
    context: Context,
    targetAddress: String?,
    requestedMode: ListeningMode?,
    requestedSpeakToChat: Boolean?,
    requestedAmbientLevel: Int?,
    requestedFocusOnVoice: Boolean?,
): Xm4Status = withContext(Dispatchers.IO) {
    val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
    if (adapter?.isEnabled != true) throw Xm4Exception(R.string.bluetooth_off)

    val matched = adapter.bondedDevices.mapNotNull { device ->
        val rawName = device.name ?: return@mapNotNull null
        val profile = matchSonyHeadphoneProfile(rawName) ?: return@mapNotNull null
        device to PairedHeadphone(name = rawName, address = device.address, profile = profile)
    }
    if (matched.isEmpty()) throw Xm4Exception(R.string.headset_not_found)

    val (device, headphone) = matched.firstOrNull { it.second.address == targetAddress }
        ?: matched.sortedBy { it.second.name.uppercase() }.first()

    val profile = headphone.profile
    val uuids = when (profile.protocol) {
        ProtocolVersion.V1 -> listOf(mdrServiceV1, mdrServiceV2)
        ProtocolVersion.V2 -> listOf(mdrServiceV2, mdrServiceV1)
    }

    openMdrSocket(device, uuids).use { socket ->
        // Closing the socket interrupts a blocked read.
        val handler = Handler(Looper.getMainLooper())
        val closeOnTimeout = Runnable { runCatching { socket.close() } }
        handler.postDelayed(closeOnTimeout, 8_000)
        try {
            // Legacy V1 headsets (e.g. XM4) can miss the initial frame sent immediately after connect.
            delay(if (profile.protocol == ProtocolVersion.V1) 350 else 180)
            val session = MdrSession(socket.inputStream.buffered(), socket.outputStream)
            session.query(SonyMdrCodec.initQuery())

            val current = session.readNoiseControl(profile)
            val targetMode = requestedMode ?: current.mode
            val ambientChange = requestedAmbientLevel != null || requestedFocusOnVoice != null
            // An ambient adjustment must not switch modes if the headset changed externally.
            val applyAmbient = ambientChange && current.mode == ListeningMode.Ambient
            val noise = if (requestedMode != null || applyAmbient) {
                val settings = current.copy(
                    ambientLevel = requestedAmbientLevel ?: current.ambientLevel,
                    focusOnVoice = requestedFocusOnVoice?.let { if (it) 1 else 0 } ?: current.focusOnVoice,
                )
                session.setNoiseControl(profile, targetMode, settings, isAdjustment = applyAmbient)
                session.readNoiseControl(profile)
            } else {
                current
            }

            if (requestedMode == null && !ambientChange) {
                val batteryPayload = session.query(SonyMdrCodec.batteryQuery(profile.protocol))
                val percent = SonyMdrCodec.decodeBatteryPercent(batteryPayload)
                val speakToChat = if (profile.supportsSpeakToChat) {
                    if (requestedSpeakToChat != null) {
                        session.setSpeakToChat(profile.protocol, requestedSpeakToChat)
                    }
                    session.readSpeakToChat(profile.protocol)
                } else {
                    null
                }
                Xm4Status(headphone, percent, noise.mode, speakToChat, noise.ambient)
            } else {
                Xm4Status(headphone, null, noise.mode, ambient = noise.ambient)
            }
        } finally {
            handler.removeCallbacks(closeOnTimeout)
        }
    }
}

@SuppressLint("MissingPermission")
private fun openMdrSocket(device: BluetoothDevice, uuids: List<UUID>): BluetoothSocket {
    var lastError: IOException? = null
    for (uuid in uuids) {
        val socket = device.createRfcommSocketToServiceRecord(uuid)
        val handler = Handler(Looper.getMainLooper())
        val closeOnTimeout = Runnable { runCatching { socket.close() } }
        handler.postDelayed(closeOnTimeout, 6_000)
        try {
            socket.connect()
            handler.removeCallbacks(closeOnTimeout)
            return socket
        } catch (error: IOException) {
            handler.removeCallbacks(closeOnTimeout)
            runCatching { socket.close() }
            lastError = error
        }
    }
    throw lastError ?: IOException("Unable to open MDR RFCOMM socket")
}

private class MdrSession(private val input: InputStream, private val output: OutputStream) {
    private var sequence = 0

    fun query(spec: MdrQuerySpec): List<Int> {
        send(spec.command)
        while (true) {
            val frame = receive()
            if (frame[0] != 0x0c) continue
            val payload = frame.subList(6, frame.lastIndex)
            if (payload.firstOrNull() == spec.response &&
                (spec.subtype == null || payload.getOrNull(1) == spec.subtype)
            ) {
                return payload
            }
        }
    }

    fun readNoiseControl(profile: SonyHeadphoneProfile): NoiseControl {
        val payload = query(SonyMdrCodec.noiseControlQuery(profile))
        return SonyMdrCodec.decodeNoiseControl(profile, payload)
    }

    fun setNoiseControl(
        profile: SonyHeadphoneProfile,
        mode: ListeningMode,
        current: NoiseControl,
        isAdjustment: Boolean = false,
    ) {
        sendSetting(SonyMdrCodec.encodeNoiseControlSet(profile, mode, current, isAdjustment))
    }

    fun readSpeakToChat(protocol: ProtocolVersion): Boolean? {
        val payload = query(SonyMdrCodec.speakToChatQuery(protocol))
        return SonyMdrCodec.decodeSpeakToChat(protocol, payload)
    }

    fun setSpeakToChat(protocol: ProtocolVersion, enabled: Boolean) {
        sendSetting(SonyMdrCodec.encodeSpeakToChatSet(protocol, enabled))
    }

    private fun sendSetting(payload: List<Int>) {
        send(payload)
        // The ACK only confirms delivery. The following GET confirms the applied setting.
        while (true) {
            val frame = receive()
            if (frame[0] == 1 && frame[1] == sequence) return
        }
    }

    private fun send(payload: List<Int>) {
        output.write(mdrFrame(type = 0x0c, sequence = sequence, payload = payload))
        sequence = 1 - sequence
    }

    private fun receive(): List<Int> {
        val frame = readMdrFrame(input)
        if (frame[0] == 0x0c && frame[1] in 0..1) {
            output.write(mdrFrame(type = 1, sequence = 1 - frame[1], payload = emptyList()))
        }
        return frame
    }
}
