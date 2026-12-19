package io.github.gitgeshizzle.karoob54.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * App-wide holder for the latest light readings. Same reasoning as [LightModeState]: only one
 * B54 is connected at a time. Written by the BLE layer; null until first read / on disconnect.
 */
object LightReadingsState {
    private val _battery = MutableStateFlow<Double?>(null)
    val battery: StateFlow<Double?> = _battery.asStateFlow()

    fun setBattery(percent: Double?) {
        _battery.value = percent
    }

    fun clear() {
        setBattery(null)
    }
}
