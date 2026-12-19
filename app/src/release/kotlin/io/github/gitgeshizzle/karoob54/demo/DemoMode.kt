package io.github.gitgeshizzle.karoob54.demo

import android.content.Context
import io.github.gitgeshizzle.karoob54.ble.B54BleManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Release stub: the demo light only exists in debug builds (see src/debug). */
object DemoMode {
    const val ENABLED = false
    const val ADDRESS = "DEMO"
    const val NAME = "Demo"

    fun install(context: Context) = Unit

    fun uninstall(context: Context) = Unit

    fun events(): Flow<B54BleManager.Event> = emptyFlow()
}
