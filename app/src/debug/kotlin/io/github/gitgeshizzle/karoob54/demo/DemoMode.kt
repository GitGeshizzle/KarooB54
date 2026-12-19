package io.github.gitgeshizzle.karoob54.demo

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import io.github.gitgeshizzle.karoob54.ble.B54BleManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Debug-only demo light (the release build has a no-op stub with the same API).
 *
 * Offers a "B54 Demo" device in the Sensors scan. Once paired, it emits the same protocol
 * messages a real light streams (~1/s), so the whole pipeline — decoder, Karoo device, every
 * field and the reserve alert — runs without a light. The state is switched over adb, which
 * is what tools/ui-snapshots.sh drives:
 *
 *   adb shell am broadcast -a io.github.gitgeshizzle.karoob54.DEMO --es state reserve
 *
 * States: see [DemoScenario], plus "auto" which cycles through them.
 */
object DemoMode {
    const val ENABLED = true
    const val ADDRESS = "DEMO"
    const val NAME = "Demo"
    const val ACTION = "io.github.gitgeshizzle.karoob54.DEMO"
    private const val EXTRA_STATE = "state"
    private const val AUTO = "auto"
    private const val AUTO_STEP_MS = 15_000L
    private const val STREAM_INTERVAL_MS = 1_000L

    private val scenario = MutableStateFlow(DemoScenario.NORMAL)
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var autoJob: Job? = null
    private var receiver: BroadcastReceiver? = null

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    fun install(context: Context) {
        if (receiver != null) return
        val r = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                select(intent.getStringExtra(EXTRA_STATE))
            }
        }
        val filter = IntentFilter(ACTION)
        // Exported so `adb shell am broadcast` can reach it; debug builds only.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(r, filter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(r, filter)
        }
        receiver = r
    }

    fun uninstall(context: Context) {
        receiver?.let { runCatching { context.unregisterReceiver(it) } }
        receiver = null
        autoJob?.cancel()
    }

    private fun select(id: String?) {
        autoJob?.cancel()
        if (id == AUTO) {
            Timber.i("Demo: auto cycle")
            autoJob = scope.launch {
                while (true) {
                    for (s in DemoScenario.entries) {
                        scenario.value = s
                        delay(AUTO_STEP_MS)
                    }
                }
            }
            return
        }
        val s = DemoScenario.byId(id)
        if (s == null) {
            Timber.w("Demo: unknown state '$id' (known: ${DemoScenario.entries.joinToString { it.id }}, $AUTO)")
            return
        }
        Timber.i("Demo: state -> ${s.id}")
        scenario.value = s
    }

    /** The demo light's connection: Connected, then the current scenario's messages ~1/s. */
    fun events(): Flow<B54BleManager.Event> = channelFlow {
        var connected = false
        scenario.collectLatest { s ->
            if (s == DemoScenario.DISCONNECTED) {
                if (connected) send(B54BleManager.Event.Disconnected)
                connected = false
                awaitCancellation()
            }
            if (!connected) {
                send(B54BleManager.Event.Connected)
                connected = true
            }
            while (true) {
                s.messages.forEach { send(B54BleManager.Event.Message(it)) }
                delay(STREAM_INTERVAL_MS)
            }
        }
    }
}
