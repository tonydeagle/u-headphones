package io.github.tonydeagle.uheadphones

import java.io.IOException
import java.io.InputStream

internal data class NoiseControl(
    val mode: ListeningMode,
    val focusOnVoice: Int,
    val ambientLevel: Int,
) {
    val ambient: AmbientSettings?
        get() = if (mode == ListeningMode.Ambient && ambientLevel in 1..20) {
            AmbientSettings(ambientLevel, focusOnVoice == 1)
        } else {
            null
        }
}

internal data class MdrQuerySpec(
    val command: List<Int>,
    val response: Int,
    val subtype: Int?,
)

internal object SonyMdrCodec {
    fun initQuery(): MdrQuerySpec = MdrQuerySpec(
        command = listOf(0x00, 0x00),
        response = 0x01,
        subtype = null,
    )

    // CRITICAL: Opcode 0x22 is POWER OFF on MDR v1 headsets.
    // V1 must only ever query 0x10 0x00; V2 uses 0x22 0x00.
    fun batteryQuery(protocol: ProtocolVersion): MdrQuerySpec = when (protocol) {
        ProtocolVersion.V1 -> MdrQuerySpec(
            command = listOf(0x10, 0x00),
            response = 0x11,
            subtype = 0x00,
        )
        ProtocolVersion.V2 -> MdrQuerySpec(
            command = listOf(0x22, 0x00),
            response = 0x23,
            subtype = 0x00,
        )
    }

    fun decodeBatteryPercent(payload: List<Int>): Int? =
        payload.getOrNull(2)?.takeIf { it in 0..100 }

    fun noiseControlQuery(profile: SonyHeadphoneProfile): MdrQuerySpec = when (profile.protocol) {
        ProtocolVersion.V1 -> MdrQuerySpec(
            command = listOf(0x66, 0x02),
            response = 0x67,
            subtype = 0x02,
        )
        ProtocolVersion.V2 -> MdrQuerySpec(
            command = listOf(0x66, profile.v2NoiseControlLayout.inquiredType),
            response = 0x67,
            subtype = profile.v2NoiseControlLayout.inquiredType,
        )
    }

    fun decodeNoiseControl(profile: SonyHeadphoneProfile, payload: List<Int>): NoiseControl =
        when (profile.protocol) {
            ProtocolVersion.V1 -> decodeNoiseControlV1(payload)
            ProtocolVersion.V2 -> decodeNoiseControlV2(profile.v2NoiseControlLayout, payload)
        }

    private fun decodeNoiseControlV1(payload: List<Int>): NoiseControl {
        if (payload.size < 8) throw IOException("Incomplete V1 noise control response")
        val mode = when {
            payload[2] == 0 -> ListeningMode.Off
            payload[4] == 0 -> ListeningMode.Ambient
            payload[3] == 2 && payload[4] == 1 -> ListeningMode.WindReduction
            else -> ListeningMode.NoiseCancelling
        }
        return NoiseControl(mode = mode, focusOnVoice = payload[6], ambientLevel = payload[7])
    }

    private fun decodeNoiseControlV2(
        layout: V2NoiseControlLayout,
        payload: List<Int>,
    ): NoiseControl {
        // V2 RET 67 <17|19> 01 <effect: 0=off, 1=on> <mode: 0=NC, 1=Ambient> <voice: 0|1> <level: 0..20>
        if (payload.size < 7 || payload[1] != layout.inquiredType || payload[2] != 0x01) {
            throw IOException("Incomplete V2 noise control response")
        }
        val on = payload[3] != 0
        val ambient = payload[4] != 0
        val mode = when {
            !on -> ListeningMode.Off
            ambient -> ListeningMode.Ambient
            else -> ListeningMode.NoiseCancelling
        }
        val voice = if (payload[5] != 0) 1 else 0
        val level = if (mode == ListeningMode.Ambient) payload[6].coerceIn(1, 20) else 0
        return NoiseControl(mode = mode, focusOnVoice = voice, ambientLevel = level)
    }

    fun encodeNoiseControlSet(
        profile: SonyHeadphoneProfile,
        mode: ListeningMode,
        current: NoiseControl,
        isAdjustment: Boolean = false,
    ): List<Int> = when (profile.protocol) {
        ProtocolVersion.V1 -> encodeNoiseControlSetV1(mode, current, isAdjustment)
        ProtocolVersion.V2 -> encodeNoiseControlSetV2(mode, current)
    }

    private fun encodeNoiseControlSetV1(
        mode: ListeningMode,
        current: NoiseControl,
        isAdjustment: Boolean,
    ): List<Int> {
        val effect = when {
            mode == ListeningMode.Off -> 0x00
            isAdjustment -> 0x11
            else -> 0x01
        }
        val filter = when (mode) {
            ListeningMode.NoiseCancelling -> 2
            ListeningMode.WindReduction -> 1
            ListeningMode.Ambient, ListeningMode.Off -> 0
        }
        val focusOnVoice = if (mode == ListeningMode.Ambient) current.focusOnVoice else 0
        val level = when (mode) {
            ListeningMode.Ambient -> current.ambientLevel.takeIf { it in 1..20 } ?: 10
            ListeningMode.Off -> current.ambientLevel.coerceIn(0, 20)
            else -> 0
        }
        return listOf(0x68, 0x02, effect, 0x02, filter, 0x01, focusOnVoice, level)
    }

    private fun encodeNoiseControlSetV2(
        mode: ListeningMode,
        current: NoiseControl,
    ): List<Int> {
        val effect = if (mode == ListeningMode.Off) 0x00 else 0x01
        val settingType = if (mode == ListeningMode.Ambient) 0x01 else 0x00
        val voice = if (mode == ListeningMode.Ambient && current.focusOnVoice == 1) 0x01 else 0x00
        val level = if (mode == ListeningMode.Ambient) {
            current.ambientLevel.takeIf { it in 1..20 } ?: 10
        } else {
            1
        }
        return listOf(0x68, 0x17, 0x01, effect, settingType, voice, level)
    }

    fun speakToChatQuery(protocol: ProtocolVersion): MdrQuerySpec = when (protocol) {
        ProtocolVersion.V1 -> MdrQuerySpec(
            command = listOf(0xf6, 0x05),
            response = 0xf7,
            subtype = 0x05,
        )
        ProtocolVersion.V2 -> MdrQuerySpec(
            command = listOf(0xf6, 0x0c),
            response = 0xf7,
            subtype = 0x0c,
        )
    }

    fun decodeSpeakToChat(protocol: ProtocolVersion, payload: List<Int>): Boolean? {
        return when (protocol) {
            ProtocolVersion.V1 -> {
                if (payload.size < 4) return null
                // An active talking session also means Speak-to-Chat is enabled.
                if (payload[2] == 0x02) return true
                when (payload.getOrNull(3)) {
                    0 -> false
                    1 -> true
                    else -> null
                }
            }
            ProtocolVersion.V2 -> {
                // V2 RET f7 0c <inverted_enabled>: 0 = enabled, 1 = disabled.
                if (payload.size < 3) return null
                when (payload[2]) {
                    0 -> true
                    1 -> false
                    else -> null
                }
            }
        }
    }

    fun encodeSpeakToChatSet(protocol: ProtocolVersion, enabled: Boolean): List<Int> =
        when (protocol) {
            ProtocolVersion.V1 -> listOf(0xf8, 0x05, 0x01, if (enabled) 1 else 0)
            ProtocolVersion.V2 -> listOf(0xf8, 0x0c, if (enabled) 0 else 1, 0x01)
        }
}

internal fun mdrFrame(type: Int, sequence: Int, payload: List<Int>): ByteArray {
    val body = listOf(type, sequence, 0, 0, 0, payload.size) + payload
    return buildList {
        add(0x3e)
        for (byte in body + (body.sum() and 0xff)) {
            if (byte in 0x3c..0x3e) {
                add(0x3d)
                add(byte - 0x10)
            } else {
                add(byte)
            }
        }
        add(0x3c)
    }.map(Int::toByte).toByteArray()
}

internal fun readMdrFrame(input: InputStream): List<Int> {
    val body = mutableListOf<Int>()
    var started = false
    var escaped = false
    while (true) {
        val byte = input.read()
        when (byte) {
            -1 -> throw IOException("Headset closed the control connection")
            0x3e -> {
                body.clear()
                started = true
                escaped = false
            }
            0x3c -> {
                if (started && !escaped && body.size >= 7) {
                    val size = body.subList(2, 6).fold(0L) { length, part -> (length shl 8) + part }
                    if (size == (body.size - 7).toLong() &&
                        (body.dropLast(1).sum() and 0xff) == body.last()
                    ) return body
                }
                started = false
            }
            else -> if (started) {
                if (escaped) {
                    if (byte in 0x2c..0x2e) body.add(byte + 0x10) else started = false
                    escaped = false
                } else if (byte == 0x3d) {
                    escaped = true
                } else {
                    body.add(byte)
                }
                if (body.size > 1_024) started = false
            }
        }
    }
}
