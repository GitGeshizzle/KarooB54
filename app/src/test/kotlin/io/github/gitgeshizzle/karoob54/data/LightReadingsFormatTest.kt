package io.github.gitgeshizzle.karoob54.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit-tests the text formatting of the combined fields. */
class LightReadingsFormatTest {

    @Test
    fun runtime_is_hours_and_padded_minutes() {
        assertEquals("2:15", LightReadingsFormat.runtime(135))
        assertEquals("0:05", LightReadingsFormat.runtime(5))
        assertEquals("12:00", LightReadingsFormat.runtime(720))
    }

    @Test
    fun battery_is_rounded_percent() {
        assertEquals("87%", LightReadingsFormat.battery(86.6))
        assertEquals("100%", LightReadingsFormat.battery(100.0))
    }

    @Test
    fun voltage_has_one_decimal_with_a_dot() {
        assertEquals("12.1", LightReadingsFormat.voltage(12.08))
        assertEquals("9.0", LightReadingsFormat.voltage(9.0))
    }

    @Test
    fun missing_values_show_dash() {
        assertEquals(LightMode.DASH, LightReadingsFormat.runtime(null))
        assertEquals(LightMode.DASH, LightReadingsFormat.battery(null))
        assertEquals(LightMode.DASH, LightReadingsFormat.voltage(null))
    }
}
