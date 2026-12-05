package io.github.tonydeagle.uheadphones

import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SonyMdrProtocolTest {

    @Test
    fun matchesSupportedWhModelsAndRejectsUnrelatedNames() {
        val xm3 = matchSonyHeadphoneProfile("WH-1000XM3")
        val xm4 = matchSonyHeadphoneProfile("WH-1000XM4")
        val xm5 = matchSonyHeadphoneProfile("WH-1000XM5")
        val xm6 = matchSonyHeadphoneProfile("WH-1000XM6")
        val ch720 = matchSonyHeadphoneProfile("WH-CH720N")
        val ultWear = matchSonyHeadphoneProfile("ULT WEAR")
        val ultModel = matchSonyHeadphoneProfile("WH-ULT900N")

        assertNotNull(xm3)
        assertEquals(ProtocolVersion.V1, xm3!!.protocol)
        assertFalse(xm3.supportsSpeakToChat)

        assertNotNull(xm4)
        assertEquals(ProtocolVersion.V1, xm4!!.protocol)
        assertTrue(xm4.supportsSpeakToChat)

        assertNotNull(xm5)
        assertEquals(ProtocolVersion.V2, xm5!!.protocol)
        assertEquals(V2NoiseControlLayout.Standard, xm5.v2NoiseControlLayout)
        assertTrue(xm5.supportsSpeakToChat)

        assertNotNull(xm6)
        assertEquals(ProtocolVersion.V2, xm6!!.protocol)
        assertEquals(V2NoiseControlLayout.Wh1000Xm6, xm6.v2NoiseControlLayout)
        assertTrue(xm6.supportsSpeakToChat)

        assertNotNull(ch720)
        assertEquals(ProtocolVersion.V2, ch720!!.protocol)
        assertFalse(ch720.supportsSpeakToChat)

        assertNotNull(ultWear)
        assertNotNull(ultModel)
        assertEquals(ProtocolVersion.V2, ultWear!!.protocol)
        assertEquals(ultWear.displayName, ultModel!!.displayName)

        assertNull(matchSonyHeadphoneProfile("Pixel Buds Pro"))
        assertNull(matchSonyHeadphoneProfile(null))
    }

    @Test
    fun v1BatteryNeverUsesPowerOffOpcode0x22() {
        val v1Query = SonyMdrCodec.batteryQuery(ProtocolVersion.V1)
        assertEquals(listOf(0x10, 0x00), v1Query.command)
        assertNotEquals(0x22, v1Query.command.first())
        assertEquals(0x11, v1Query.response)

        val v2Query = SonyMdrCodec.batteryQuery(ProtocolVersion.V2)
        assertEquals(listOf(0x22, 0x00), v2Query.command)
        assertEquals(0x23, v2Query.response)
    }

    @Test
    fun v1NoiseControlRoundTripAndModeSwitchFlags() {
        val xm4 = matchSonyHeadphoneProfile("WH-1000XM4")!!

        val nc = SonyMdrCodec.decodeNoiseControl(xm4, listOf(0x67, 0x02, 0x01, 0x02, 0x02, 0x01, 0x00, 0x00))
        assertEquals(ListeningMode.NoiseCancelling, nc.mode)
        assertNull(nc.ambient)

        val ambient = SonyMdrCodec.decodeNoiseControl(xm4, listOf(0x67, 0x02, 0x01, 0x02, 0x00, 0x01, 0x01, 0x0e))
        assertEquals(ListeningMode.Ambient, ambient.mode)
        assertEquals(AmbientSettings(level = 14, focusOnVoice = true), ambient.ambient)

        val wind = SonyMdrCodec.decodeNoiseControl(xm4, listOf(0x67, 0x02, 0x01, 0x02, 0x01, 0x01, 0x00, 0x00))
        assertEquals(ListeningMode.WindReduction, wind.mode)

        // Switching to NC uses effect=0x01 (ON) and clears focusOnVoice=0.
        assertEquals(
            listOf(0x68, 0x02, 0x01, 0x02, 0x02, 0x01, 0x00, 0x00),
            SonyMdrCodec.encodeNoiseControlSet(xm4, ListeningMode.NoiseCancelling, ambient, isAdjustment = false),
        )

        // Inline ambient slider adjustment uses effect=0x11 (ADJUSTMENT_COMPLETION).
        assertEquals(
            listOf(0x68, 0x02, 0x11, 0x02, 0x00, 0x01, 0x01, 0x0e),
            SonyMdrCodec.encodeNoiseControlSet(xm4, ListeningMode.Ambient, ambient, isAdjustment = true),
        )

        // Off uses effect=0x00.
        assertEquals(
            listOf(0x68, 0x02, 0x00, 0x02, 0x00, 0x01, 0x00, 0x00),
            SonyMdrCodec.encodeNoiseControlSet(xm4, ListeningMode.Off, nc, isAdjustment = false),
        )
    }

    @Test
    fun v2NoiseControlSupportsXm5AndXm6Layouts() {
        val xm5 = matchSonyHeadphoneProfile("WH-1000XM5")!!
        val xm6 = matchSonyHeadphoneProfile("WH-1000XM6")!!

        assertEquals(listOf(0x66, 0x17), SonyMdrCodec.noiseControlQuery(xm5).command)
        assertEquals(listOf(0x66, 0x19), SonyMdrCodec.noiseControlQuery(xm6).command)

        val xm5Nc = SonyMdrCodec.decodeNoiseControl(xm5, listOf(0x67, 0x17, 0x01, 0x01, 0x00, 0x00, 0x01))
        assertEquals(ListeningMode.NoiseCancelling, xm5Nc.mode)

        val xm6Ambient = SonyMdrCodec.decodeNoiseControl(xm6, listOf(0x67, 0x19, 0x01, 0x01, 0x01, 0x01, 0x10))
        assertEquals(ListeningMode.Ambient, xm6Ambient.mode)
        assertEquals(AmbientSettings(level = 16, focusOnVoice = true), xm6Ambient.ambient)

        val xm5Off = SonyMdrCodec.decodeNoiseControl(xm5, listOf(0x67, 0x17, 0x01, 0x00, 0x00, 0x00, 0x01))
        assertEquals(ListeningMode.Off, xm5Off.mode)

        assertEquals(
            listOf(0x68, 0x17, 0x01, 0x01, 0x00, 0x00, 0x01),
            SonyMdrCodec.encodeNoiseControlSet(xm5, ListeningMode.NoiseCancelling, xm6Ambient),
        )
        assertEquals(
            listOf(0x68, 0x17, 0x01, 0x01, 0x01, 0x01, 0x10),
            SonyMdrCodec.encodeNoiseControlSet(xm6, ListeningMode.Ambient, xm6Ambient),
        )
        assertEquals(
            listOf(0x68, 0x17, 0x01, 0x00, 0x00, 0x00, 0x01),
            SonyMdrCodec.encodeNoiseControlSet(xm5, ListeningMode.Off, xm6Ambient),
        )
    }

    @Test
    fun speakToChatV1AndV2InvertedSemantics() {
        // V1: 0xf6 0x05 -> 0xf7 0x05 <session> <enabled>
        assertEquals(true, SonyMdrCodec.decodeSpeakToChat(ProtocolVersion.V1, listOf(0xf7, 0x05, 0x01, 0x01)))
        assertEquals(false, SonyMdrCodec.decodeSpeakToChat(ProtocolVersion.V1, listOf(0xf7, 0x05, 0x01, 0x00)))
        assertEquals(true, SonyMdrCodec.decodeSpeakToChat(ProtocolVersion.V1, listOf(0xf7, 0x05, 0x02, 0x00)))
        assertEquals(listOf(0xf8, 0x05, 0x01, 0x01), SonyMdrCodec.encodeSpeakToChatSet(ProtocolVersion.V1, true))

        // V2: 0xf6 0x0c -> 0xf7 0x0c <inverted: 0=enabled, 1=disabled>
        assertEquals(true, SonyMdrCodec.decodeSpeakToChat(ProtocolVersion.V2, listOf(0xf7, 0x0c, 0x00)))
        assertEquals(false, SonyMdrCodec.decodeSpeakToChat(ProtocolVersion.V2, listOf(0xf7, 0x0c, 0x01)))
        assertEquals(listOf(0xf8, 0x0c, 0x00, 0x01), SonyMdrCodec.encodeSpeakToChatSet(ProtocolVersion.V2, true))
        assertEquals(listOf(0xf8, 0x0c, 0x01, 0x01), SonyMdrCodec.encodeSpeakToChatSet(ProtocolVersion.V2, false))
    }

    @Test
    fun mdrFrameEscapesSpecialMarkersAndRoundTrips() {
        val payload = listOf(0x68, 0x3c, 0x3d, 0x3e, 0x01)
        val encoded = mdrFrame(type = 0x0c, sequence = 1, payload = payload)
        val decoded = readMdrFrame(ByteArrayInputStream(encoded))
        assertEquals(0x0c, decoded[0])
        assertEquals(1, decoded[1])
        assertEquals(payload, decoded.subList(6, decoded.lastIndex))
    }
}
