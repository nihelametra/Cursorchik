package com.nihelametra.cursorchik.service

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

/** Process-local signals. The service remains the owner of lifecycle and overlays. */
internal object ServiceSignals {
    val isTriggersSettingsVisible = MutableStateFlow(false)
    val assistantRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val serviceEnabled = MutableStateFlow(false)
    val triggersUpdated = MutableStateFlow(false)
    val mockTriggersUpdated = MutableStateFlow(false)
}
