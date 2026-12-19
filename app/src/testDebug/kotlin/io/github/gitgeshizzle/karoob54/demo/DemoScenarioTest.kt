package io.github.gitgeshizzle.karoob54.demo

import io.github.gitgeshizzle.karoob54.ble.B54EventMapper
import io.github.gitgeshizzle.karoob54.data.LightMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The demo messages must decode to the values each scenario claims. */
class DemoScenarioTest {

    private fun decode(s: DemoScenario): Triple<Double?, String?, Int?> {
        var battery: Double? = null
        var beam: String? = null
        var runtime: Int? = null
        val m = B54EventMapper("b54", "demo", onBeamMode = { beam = it }, onBattery = { battery = it }, onRuntime = { runtime = it })
        s.messages.forEach { m.map(it) }
        return Triple(battery, beam, runtime)
    }

    @Test
    fun normal_decodes() {
        assertEquals(Triple(80.0, "2", 300), decode(DemoScenario.NORMAL))
    }

    @Test
    fun reserve_decodes_to_reserve_mode_and_runtime() {
        val (battery, beam, runtime) = decode(DemoScenario.RESERVE)
        assertEquals(5.0, battery!!, 1e-6)
        assertEquals(LightMode.RESERVE, beam)
        assertEquals(150, runtime)
    }

    @Test
    fun charging_has_no_runtime() {
        assertNull(decode(DemoScenario.CHARGING).third)
    }

    @Test
    fun ids_resolve() {
        DemoScenario.entries.forEach { assertEquals(it, DemoScenario.byId(it.id)) }
        assertNull(DemoScenario.byId("nope"))
    }
}
