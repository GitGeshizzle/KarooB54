package io.github.gitgeshizzle.karoob54.data

import android.content.Context
import android.view.Gravity
import android.widget.RemoteViews
import io.github.gitgeshizzle.karoob54.R
import io.hammerhead.karooext.extension.DataTypeImpl
import io.hammerhead.karooext.internal.Emitter
import io.hammerhead.karooext.internal.ViewEmitter
import io.hammerhead.karooext.models.DataPoint
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.StreamState
import io.hammerhead.karooext.models.UpdateGraphicConfig
import io.hammerhead.karooext.models.ViewConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Data-field definitions for the B54 extension.
 *
 * Every field is graphical so it can drop the Karoo header (the long names wrapped and ate
 * half a small field) and carry its unit instead — see [FieldStyle]. The recorded values still
 * come from the device stream (see B54Light); the views read the shared [LightReadingsState].
 */

/**
 * A single reading with its unit, e.g. "80%" or "12.1V", auto-sized to the field.
 */
abstract class ValueDataType(extension: String, typeId: String) : DataTypeImpl(extension, typeId) {

    /** The formatted value with unit, from the shared state. */
    protected abstract fun text(): Flow<CharSequence>

    /** Placeholder for the page editor preview. */
    protected abstract val preview: CharSequence

    override fun startView(context: Context, config: ViewConfig, emitter: ViewEmitter) {
        emitter.onNext(UpdateGraphicConfig(showHeader = false))
        val style = FieldStyle(context, config)
        val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
        scope.launch {
            val texts = if (config.preview) {
                flowOf(preview)
            } else {
                text().distinctUntilChanged { a, b -> a.toString() == b.toString() }
            }
            texts.collectThrottled { text ->
                val views = RemoteViews(context.packageName, R.layout.value_view)
                style.applyIcon(views)
                views.setInt(R.id.value_text, "setGravity", style.horizontal or Gravity.CENTER_VERTICAL)
                views.setTextViewText(R.id.value_text, text)
                views.setTextColor(R.id.value_text, style.textColor)
                emitter.updateView(views)
            }
        }
        emitter.setCancellable { scope.cancel() }
    }
}

class BatteryDataType(extension: String) : ValueDataType(extension, TYPE_ID) {
    override fun text() = LightReadingsState.battery.map {
        FieldStyle.withUnit(it?.roundToInt()?.toString(), "%")
    }

    override val preview = FieldStyle.withUnit("80", "%")

    companion object { const val TYPE_ID = "battery" }
}

/** Remaining runtime in the active mode, as H:MM with an "h" unit. */
class RuntimeDataType(extension: String) : ValueDataType(extension, TYPE_ID) {
    override fun text() = LightReadingsState.runtimeMinutes.map { FieldStyle.runtimeWithUnit(it) }

    override val preview = FieldStyle.runtimeWithUnit(300)

    companion object { const val TYPE_ID = "runtime" }
}

class VoltageDataType(extension: String) : ValueDataType(extension, TYPE_ID) {
    override fun text() = LightReadingsState.voltage.map {
        FieldStyle.withUnit(it?.let(LightReadingsFormat::voltage), "V")
    }

    override val preview = FieldStyle.withUnit("12.1", "V")

    companion object { const val TYPE_ID = "voltage" }
}

class TemperatureDataType(extension: String) : ValueDataType(extension, TYPE_ID) {
    override fun text() = LightReadingsState.temperature.map { FieldStyle.withUnit(it?.toString(), "°C") }

    override val preview = FieldStyle.withUnit("25", "°C")

    companion object { const val TYPE_ID = "temperature" }
}

class CyclesDataType(extension: String) : ValueDataType(extension, TYPE_ID) {
    override fun text() = LightReadingsState.cycles.map { FieldStyle.withUnit(it?.toString(), " cycles") }

    override val preview = FieldStyle.withUnit("12", " cycles")

    companion object { const val TYPE_ID = "cycles" }
}

/**
 * Active light mode, shown as a compact text label (e.g. "HI·PWR") via a custom RemoteViews
 * field — Karoo's numeric view can't render text.
 *
 * Both the stream and the view read [LightModeState], an app-wide flow the BLE layer updates
 * from the light's "$B" replies (not per-device DataPoint routing — the view config has no
 * source). Styled via [FieldStyle]: no header, small B54 icon, theme colour, user alignment.
 */
class LightModeDataType(extension: String) : DataTypeImpl(extension, TYPE_ID) {
    override fun startStream(emitter: Emitter<StreamState>) {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        scope.launch {
            LightModeState.code.collect { code ->
                emitter.onNext(
                    if (code == null) {
                        StreamState.Searching
                    } else {
                        StreamState.Streaming(
                            DataPoint(
                                dataTypeId = dataTypeId,
                                values = mapOf(DataType.Field.SINGLE to LightMode.index(code)),
                            ),
                        )
                    },
                )
            }
        }
        emitter.setCancellable { scope.cancel() }
    }

    override fun startView(context: Context, config: ViewConfig, emitter: ViewEmitter) {
        emitter.onNext(UpdateGraphicConfig(showHeader = false))
        val style = FieldStyle(context, config)
        val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
        scope.launch {
            val codes = if (config.preview) flowOf("2") else LightModeState.code
            codes.collectThrottled { code ->
                val views = RemoteViews(context.packageName, R.layout.light_mode_view)
                style.applyIcon(views)
                views.setInt(R.id.light_mode_text, "setGravity", style.horizontal or Gravity.CENTER_VERTICAL)
                views.setTextViewText(R.id.light_mode_text, LightMode.label(code))
                views.setTextColor(R.id.light_mode_text, style.textColor)
                emitter.updateView(views)
            }
        }
        emitter.setCancellable { scope.cancel() }
    }

    companion object { const val TYPE_ID = "lightmode" }
}
