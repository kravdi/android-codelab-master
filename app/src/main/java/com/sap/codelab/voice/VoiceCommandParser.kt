package com.sap.codelab.voice

internal interface VoiceCommandParser {
    fun parse(spokenText: String): VoiceCommand
}
