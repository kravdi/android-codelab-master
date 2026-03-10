package com.sap.codelab.voice

internal interface SpeechInputProvider {
    fun isAvailable(): Boolean
    fun startListening(
        onListening: () -> Unit,
        onResult: (VoiceCommand) -> Unit,
        onError: () -> Unit,
    )
}
