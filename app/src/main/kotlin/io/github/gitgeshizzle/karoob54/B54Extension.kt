package io.github.gitgeshizzle.karoob54

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import io.github.gitgeshizzle.karoob54.ble.B54BleManager
import io.github.gitgeshizzle.karoob54.ble.B54Light
import io.github.gitgeshizzle.karoob54.ble.isB54ScanResult
import io.github.gitgeshizzle.karoob54.data.BatteryDataType
import io.github.gitgeshizzle.karoob54.data.CyclesDataType
import io.github.gitgeshizzle.karoob54.data.LightModeDataType
import io.github.gitgeshizzle.karoob54.data.RuntimeBatteryDataType
import io.github.gitgeshizzle.karoob54.data.RuntimeDataType
import io.github.gitgeshizzle.karoob54.data.RuntimeModeDataType
import io.github.gitgeshizzle.karoob54.data.TemperatureDataType
import io.github.gitgeshizzle.karoob54.data.VoltageDataType
import io.github.gitgeshizzle.karoob54.demo.DemoMode
import io.hammerhead.karooext.KarooSystemService
import io.hammerhead.karooext.extension.KarooExtension
import io.hammerhead.karooext.internal.Emitter
import io.hammerhead.karooext.models.Device
import io.hammerhead.karooext.models.DeviceEvent
import io.hammerhead.karooext.models.ReleaseBluetooth
import io.hammerhead.karooext.models.RequestBluetooth
import io.hammerhead.karooext.models.SystemNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.ConcurrentHashMap

/**
 * Karoo extension for the B54.
 *
 * - declares the data fields (battery, runtime, light mode, combined runtime fields,
 *   voltage, temperature, cycles)
 * - shows a one-time in-ride alert when the light drops into reserve mode
 * - scans for the light via the Nordic UART Service
 * - connects on demand and streams the values
 */
class B54Extension : KarooExtension("b54", BuildConfig.VERSION_NAME) {

    private lateinit var karooSystem: KarooSystemService
    private lateinit var bleManager: B54BleManager
    private lateinit var settings: B54Settings
    private var automation: LightAutomation? = null
    private var reserveAlert: ReserveAlert? = null
    private var serviceJob: Job? = null
    private val devices = ConcurrentHashMap<String, B54Light>()

    override val types by lazy {
        listOf(
            BatteryDataType(extension),
            RuntimeDataType(extension),
            LightModeDataType(extension),
            RuntimeBatteryDataType(extension),
            RuntimeModeDataType(extension),
            VoltageDataType(extension),
            TemperatureDataType(extension),
            CyclesDataType(extension),
        )
    }

    override fun onCreate() {
        super.onCreate()
        if (Timber.forest().none { it is FileLogTree }) {
            // logcat is debug-only, but the persistent file log runs in every build: it's how a
            // failed ride gets diagnosed after the fact (logcat's ring buffer is long gone by the
            // time the Karoo is back on USB), which matters just as much for end users reporting
            // connection issues. App-private, size-capped, removed on uninstall. Pull with:
            // adb pull /sdcard/Android/data/<pkg>/files/b54-log.txt
            if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
            val fileLog = FileLogTree(applicationContext)
            Timber.plant(fileLog)
            Timber.i("=== session start: KarooB54 %s; log at %s ===", BuildConfig.VERSION_NAME, fileLog.path)
        }
        karooSystem = KarooSystemService(applicationContext)
        bleManager = B54BleManager(applicationContext)
        settings = B54Settings(applicationContext)
        DemoMode.install(applicationContext)
        serviceJob = CoroutineScope(Dispatchers.IO).launch {
            karooSystem.connect { connected ->
                if (connected) {
                    Timber.i("Connected to Karoo system — requesting Bluetooth")
                    // Allows the extension to use BLE
                    karooSystem.dispatch(RequestBluetooth(extension))
                    // Ride-state / autolight automations (consume events once connected)
                    if (automation == null) {
                        automation = LightAutomation(karooSystem, bleManager, settings).also { it.start() }
                    }
                    if (reserveAlert == null) {
                        reserveAlert = ReserveAlert(applicationContext, karooSystem).also { it.start() }
                    }
                    // Without BLE runtime permissions the scan finds nothing -> notify the user
                    if (!hasScanPermission()) {
                        karooSystem.dispatch(
                            SystemNotification(
                                "b54-permissions",
                                getString(R.string.perm_needed),
                                action = getString(R.string.notif_perm_action),
                                actionIntent = SETTINGS_ACTION,
                            ),
                        )
                    }
                }
            }
        }
    }

    override fun onBonusAction(actionId: String) {
        if (actionId == "open") {
            startActivity(
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    private fun hasScanPermission(): Boolean {
        val perm = B54Permissions.scan(Build.VERSION.SDK_INT)
        return checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED
    }

    override fun startScan(emitter: Emitter<Device>) {
        Timber.d("startScan")
        val seen = java.util.Collections.synchronizedSet(mutableSetOf<String>())
        val nus = B54BleManager.NUS_SERVICE.toString()
        if (DemoMode.ENABLED) emitter.onNext(light(DemoMode.ADDRESS, DemoMode.NAME).source)
        val job = CoroutineScope(Dispatchers.IO).launch {
            bleManager.scan().collect { s ->
                val name = s.name
                val isB54 = isB54ScanResult(name, s.serviceUuids, nus)
                if (isB54 && seen.add(s.address)) {
                    Timber.i("B54 detected: ${s.address} ($name)")
                    emitter.onNext(light(s.address, name).source)
                }
            }
        }
        emitter.setCancellable { job.cancel() }
    }

    override fun connectDevice(uid: String, emitter: Emitter<DeviceEvent>) {
        Timber.d("connectDevice $uid")
        val address = uid.substringAfter("${B54Light.PREFIX}-")
        light(address, null).connect(emitter)
    }

    /** The light for [address]; the demo address gets the debug-only demo link instead of BLE. */
    private fun light(address: String, name: String?): B54Light = devices.getOrPut(deviceUid(address)) {
        val demo = DemoMode.ENABLED && address == DemoMode.ADDRESS
        val link: (String) -> Flow<B54BleManager.Event> = if (demo) { _ -> DemoMode.events() } else bleManager::connect
        B54Light(link, extension, address, name ?: DemoMode.NAME.takeIf { demo })
    }

    override fun onDestroy() {
        DemoMode.uninstall(applicationContext)
        automation?.stop()
        automation = null
        reserveAlert?.stop()
        reserveAlert = null
        serviceJob?.cancel()
        serviceJob = null
        if (::karooSystem.isInitialized) {
            karooSystem.dispatch(ReleaseBluetooth(extension))
            karooSystem.disconnect()
        }
        super.onDestroy()
    }

    private fun deviceUid(address: String) = "${B54Light.PREFIX}-$address"

    companion object {
        private const val SETTINGS_ACTION = "io.github.gitgeshizzle.karoob54.SETTINGS"
    }
}
