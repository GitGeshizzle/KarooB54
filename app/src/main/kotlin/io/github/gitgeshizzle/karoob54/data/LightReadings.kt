package io.github.gitgeshizzle.karoob54.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.roundToInt

/**
 * App-wide holder for the latest light readings (battery %, active-mode runtime, voltage,
 * temperature, cycles), read by our graphical fields. Same reasoning as [LightModeState]: a graphical field has no device source, and only
 * one B54 is connected at a time. Written by the BLE layer; null until first read / on
 * disconnect.
 */
object LightReadingsState {
    private val _battery = MutableStateFlow<Double?>(null)
    val battery: StateFlow<Double?> = _battery.asStateFlow()

    private val _runtimeMinutes = MutableStateFlow<Int?>(null)
    val runtimeMinutes: StateFlow<Int?> = _runtimeMinutes.asStateFlow()

    private val _voltage = MutableStateFlow<Double?>(null)
    val voltage: StateFlow<Double?> = _voltage.asStateFlow()

    private val _temperature = MutableStateFlow<Int?>(null)
    val temperature: StateFlow<Int?> = _temperature.asStateFlow()

    private val _cycles = MutableStateFlow<Int?>(null)
    val cycles: StateFlow<Int?> = _cycles.asStateFlow()

    fun setVoltage(volts: Double?) {
        _voltage.value = volts
    }

    fun setTemperature(celsius: Int?) {
        _temperature.value = celsius
    }

    fun setCycles(count: Int?) {
        _cycles.value = count
    }

    fun setBattery(percent: Double?) {
        _battery.value = percent
    }

    fun setRuntime(minutes: Int?) {
        _runtimeMinutes.value = minutes
    }

    fun clear() {
        setBattery(null)
        setRuntime(null)
        setVoltage(null)
        setTemperature(null)
        setCycles(null)
    }
}

/** Text formatting for our graphical fields (pure, unit-tested). */
object LightReadingsFormat {
    /** Minutes -> "H:MM" (e.g. 135 -> "2:15"); null -> [LightMode.DASH]. */
    fun runtime(minutes: Int?): String {
        if (minutes == null || minutes < 0) return LightMode.DASH
        return "%d:%02d".format(minutes / 60, minutes % 60)
    }

    /** Volts -> "12.1"; null -> [LightMode.DASH]. */
    fun voltage(volts: Double?): String =
        if (volts == null) LightMode.DASH else "%.1f".format(java.util.Locale.US, volts)

    /** Percent -> "87%"; null -> [LightMode.DASH]. */
    fun battery(percent: Double?): String =
        if (percent == null) LightMode.DASH else "${percent.roundToInt()}%"
}
