package io.github.tonydeagle.uheadphones

import androidx.compose.runtime.Immutable

internal enum class ProtocolVersion {
    V1,
    V2,
}

internal enum class V2NoiseControlLayout(val inquiredType: Int) {
    Standard(0x17),
    Wh1000Xm6(0x19),
}

@Immutable
internal data class SonyHeadphoneProfile(
    val displayName: String,
    val matchTokens: List<String>,
    val protocol: ProtocolVersion,
    val v2NoiseControlLayout: V2NoiseControlLayout = V2NoiseControlLayout.Standard,
    val supportsSpeakToChat: Boolean = false,
)

@Immutable
internal data class PairedHeadphone(
    val name: String,
    val address: String,
    val profile: SonyHeadphoneProfile,
)

internal val SupportedWhProfiles: List<SonyHeadphoneProfile> = listOf(
    // MDR v1 models
    SonyHeadphoneProfile(
        displayName = "WH-1000XM4",
        matchTokens = listOf("WH-1000XM4", "WH1000XM4"),
        protocol = ProtocolVersion.V1,
        supportsSpeakToChat = true,
    ),
    SonyHeadphoneProfile(
        displayName = "WH-1000XM3",
        matchTokens = listOf("WH-1000XM3", "WH1000XM3"),
        protocol = ProtocolVersion.V1,
        supportsSpeakToChat = false,
    ),
    SonyHeadphoneProfile(
        displayName = "WH-XB910N",
        matchTokens = listOf("WH-XB910N", "WHXB910N"),
        protocol = ProtocolVersion.V1,
        supportsSpeakToChat = false,
    ),
    SonyHeadphoneProfile(
        displayName = "WH-XB900N",
        matchTokens = listOf("WH-XB900N", "WHXB900N"),
        protocol = ProtocolVersion.V1,
        supportsSpeakToChat = false,
    ),
    SonyHeadphoneProfile(
        displayName = "WH-H910N",
        matchTokens = listOf("WH-H910N", "WHH910N"),
        protocol = ProtocolVersion.V1,
        supportsSpeakToChat = false,
    ),
    SonyHeadphoneProfile(
        displayName = "WH-CH710N",
        matchTokens = listOf("WH-CH710N", "WHCH710N"),
        protocol = ProtocolVersion.V1,
        supportsSpeakToChat = false,
    ),
    // MDR v2 models
    SonyHeadphoneProfile(
        displayName = "WH-1000XM5",
        matchTokens = listOf("WH-1000XM5", "WH1000XM5"),
        protocol = ProtocolVersion.V2,
        v2NoiseControlLayout = V2NoiseControlLayout.Standard,
        supportsSpeakToChat = true,
    ),
    SonyHeadphoneProfile(
        displayName = "WH-1000XM6",
        matchTokens = listOf("WH-1000XM6", "WH1000XM6"),
        protocol = ProtocolVersion.V2,
        v2NoiseControlLayout = V2NoiseControlLayout.Wh1000Xm6,
        supportsSpeakToChat = true,
    ),
    SonyHeadphoneProfile(
        displayName = "WH-CH720N",
        matchTokens = listOf("WH-CH720N", "WHCH720N", "CH720N"),
        protocol = ProtocolVersion.V2,
        v2NoiseControlLayout = V2NoiseControlLayout.Standard,
        supportsSpeakToChat = false,
    ),
    SonyHeadphoneProfile(
        displayName = "ULT WEAR",
        matchTokens = listOf("ULT WEAR", "WH-ULT900N", "ULT900N"),
        protocol = ProtocolVersion.V2,
        v2NoiseControlLayout = V2NoiseControlLayout.Standard,
        supportsSpeakToChat = false,
    ),
)

internal fun matchSonyHeadphoneProfile(bluetoothName: String?): SonyHeadphoneProfile? {
    val normalized = bluetoothName?.trim()?.uppercase() ?: return null
    if (normalized.isEmpty()) return null
    return SupportedWhProfiles.firstOrNull { profile ->
        profile.matchTokens.any { token -> normalized.contains(token) }
    }
}
