package io.github.gitgeshizzle.karoob54

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit-tests when the one-time reserve alert fires. */
class ReserveTrackerTest {

    @Test
    fun alerts_once_on_entering_reserve() {
        val t = ReserveTracker()
        assertFalse(t.onBeam("2"))
        assertTrue(t.onBeam("r"))
        assertFalse(t.onBeam("r"))
    }

    @Test
    fun reconnect_while_in_reserve_does_not_alert_again() {
        val t = ReserveTracker()
        t.onBeam("2")
        assertTrue(t.onBeam("r"))
        assertFalse(t.onBeam(null)) // disconnect
        assertFalse(t.onBeam("r"))  // reconnect, still reserve
    }

    @Test
    fun alerts_if_already_in_reserve_when_first_seen() {
        assertTrue(ReserveTracker().onBeam("r"))
    }

    @Test
    fun alerts_again_after_leaving_reserve() {
        val t = ReserveTracker()
        assertTrue(t.onBeam("r"))
        assertFalse(t.onBeam("c")) // charging
        assertTrue(t.onBeam("r"))
    }
}
