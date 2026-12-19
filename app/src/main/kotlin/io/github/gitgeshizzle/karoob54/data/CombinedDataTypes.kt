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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Combined fields: remaining runtime large, plus a small secondary line — battery %
 * ([RuntimeBatteryDataType]) or the active light mode ([RuntimeModeDataType]).
 *
 * Like the light-mode field they read the app-wide state holders ([LightReadingsState],
 * [LightModeState]) rather than per-device DataPoints. Text auto-sizes to the field (see
 * combined_view.xml), so it fits any field size, header included. The stream carries the runtime (ms),
 * so the field is marked live and the recorded value is the runtime, as in the plain field.
 */
abstract class CombinedDataType(extension: String, typeId: String) : DataTypeImpl(extension, typeId) {

    /** The small secondary line, from the shared state. */
    protected abstract fun secondary(): Flow<String>

    /** Placeholder secondary text for the page editor preview. */
    protected abstract val previewSecondary: String

    override fun startStream(emitter: Emitter<StreamState>) {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        scope.launch {
            LightReadingsState.runtimeMinutes.collect { minutes ->
                emitter.onNext(
                    if (minutes == null) {
                        StreamState.Searching
                    } else {
                        StreamState.Streaming(
                            DataPoint(
                                dataTypeId = dataTypeId,
                                values = mapOf(DataType.Field.SINGLE to minutes * 60_000.0),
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
            val content: Flow<Pair<CharSequence, String>> = if (config.preview) {
                flowOf(FieldStyle.runtimeWithUnit(PREVIEW_RUNTIME_MIN) to previewSecondary)
            } else {
                combine(LightReadingsState.runtimeMinutes, secondary()) { minutes, second ->
                    FieldStyle.runtimeWithUnit(minutes) to second
                }.distinctUntilChanged { a, b -> a.first.toString() == b.first.toString() && a.second == b.second }
            }
            content.collectThrottled { (primary, second) ->
                val views = RemoteViews(context.packageName, R.layout.combined_view)
                style.applyIcon(views)
                views.setInt(R.id.combined_primary, "setGravity", style.horizontal or Gravity.BOTTOM)
                views.setInt(R.id.combined_secondary, "setGravity", style.horizontal or Gravity.TOP)
                views.setTextViewText(R.id.combined_primary, primary)
                views.setTextViewText(R.id.combined_secondary, second)
                views.setTextColor(R.id.combined_primary, style.textColor)
                views.setTextColor(R.id.combined_secondary, style.textColor)
                emitter.updateView(views)
            }
        }
        emitter.setCancellable { scope.cancel() }
    }

    private companion object {
        const val PREVIEW_RUNTIME_MIN = 135
    }
}

/** Runtime large, battery % small. */
class RuntimeBatteryDataType(extension: String) : CombinedDataType(extension, TYPE_ID) {
    override fun secondary(): Flow<String> =
        LightReadingsState.battery.map { LightReadingsFormat.battery(it) }

    override val previewSecondary = "87%"

    companion object { const val TYPE_ID = "runtime_battery" }
}

/** Runtime large, active light mode small. */
class RuntimeModeDataType(extension: String) : CombinedDataType(extension, TYPE_ID) {
    override fun secondary(): Flow<String> = LightModeState.code.map { LightMode.label(it) }

    override val previewSecondary = "LO·STD"

    companion object { const val TYPE_ID = "runtime_mode" }
}
