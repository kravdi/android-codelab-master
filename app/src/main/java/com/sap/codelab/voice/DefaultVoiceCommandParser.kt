package com.sap.codelab.voice

internal class DefaultVoiceCommandParser : VoiceCommandParser {

    override fun parse(spokenText: String): VoiceCommand {
        val lower = spokenText.lowercase()
        return when {
            lower.contains("create memo") || lower.contains("new memo") || lower.contains("add memo") -> VoiceCommand.CreateMemo
            lower.contains("show all") -> VoiceCommand.ShowAll
            lower.contains("show open") -> VoiceCommand.ShowOpen
            else -> VoiceCommand.Unknown(spokenText)
        }
    }
}
