package io.github.gitgeshizzle.karoob54

import android.content.Context
import io.github.gitgeshizzle.karoob54.data.LightMode
import io.github.gitgeshizzle.karoob54.data.LightModeState
import io.github.gitgeshizzle.karoob54.data.LightReadingsState
import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.models.InRideAlert
import io.hammerhead.karooext.models.PlayBeepPattern
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Shows a single in-ride alert (with a short beep) when the light switches itself into
 * reserve mode near empty. Reserve can last for hours, so there is deliberately no repeat or
 * blinking: one alert on entry, then the fields stay calm.
 *
 * Also logs every beam-mode change together with the battery %, so the light's reserve
 * threshold can be read from the file log after a ride.
 */
class ReserveAlert(
    private val context: Context,
    private val karooSystem: KarooSystemService,
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val tracker = ReserveTracker()

    fun start() {
        scope.launch {
            LightModeState.code.collect { code ->
                if (code != null) {
                    Timber.i("Beam mode -> %s at battery %s", code, LightReadingsState.battery.value?.let { "%.1f%%".format(it) } ?: "?")
                }
                if (tracker.onBeam(code)) alert()
            }
        }
    }

    fun stop() {
        scope.cancel()
    }

    private fun alert() {
        Timber.i("Reserve mode entered — alerting")
        karooSystem.dispatch(
            InRideAlert(
                // Unique per occurrence: the Karoo shows a given alert id only once, so a fixed
                // id would stay silent the next time reserve is entered (e.g. on a later ride).
                id = "$ALERT_ID_PREFIX-${System.currentTimeMillis()}",
                icon = R.drawable.ic_b54,
                title = context.getString(R.string.reserve_alert_title),
                detail = context.getString(R.string.reserve_alert_detail),
                autoDismissMs = AUTO_DISMISS_MS,
                backgroundColor = R.color.alert_reserve_background,
                textColor = R.color.alert_reserve_text,
            ),
        )
        karooSystem.dispatch(
            PlayBeepPattern(
                listOf(
                    PlayBeepPattern.Tone(frequency = 3000, durationMs = 150),
                    PlayBeepPattern.Tone(frequency = null, durationMs = 100),
                    PlayBeepPattern.Tone(frequency = 3000, durationMs = 150),
                ),
            ),
        )
    }

    private companion object {
        const val ALERT_ID_PREFIX = "b54-reserve"
        const val AUTO_DISMISS_MS = 30_000L
    }
}

/**
 * Decides when to alert: on entering reserve from any other known mode, and once if the light
 * is already in reserve when first seen. Disconnects (null) are ignored, so a reconnect while
 * still in reserve does not alert again. Pure logic — see ReserveTrackerTest.
 */
class ReserveTracker {
    private var lastKnown: String? = null

    /** Feed each beam-mode update; returns true when the alert should be shown. */
    fun onBeam(code: String?): Boolean {
        if (code == null) return false
        val enter = code == LightMode.RESERVE && lastKnown != LightMode.RESERVE
        lastKnown = code
        return enter
    }
}
