package com.sap.codelab.voice

internal sealed class VoiceCommand {
    data object CreateMemo : VoiceCommand()
    data object ShowAll : VoiceCommand()
    data object ShowOpen : VoiceCommand()
    data class Unknown(val rawText: String) : VoiceCommand()
}
