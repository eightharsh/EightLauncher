package com.eightharsh.eightharsh.core.domain.personal

import org.junit.Assert.*
import org.junit.Test

class CountdownTest {
    private val minute = 60_000L
    private val hour = 60 * minute
    private val day = 24 * hour

    @Test fun `past or present target has no remaining text`() {
        assertNull(formatRemaining(0))
        assertNull(formatRemaining(-5 * minute))
    }
    @Test fun `under a minute reads as less than one minute`() {
        assertEquals("<1m", formatRemaining(30_000))
    }
    @Test fun `minutes round up so it never shows zero`() {
        assertEquals("1m", formatRemaining(minute))
        assertEquals("2m", formatRemaining(minute + 1))
        assertEquals("45m", formatRemaining(45 * minute))
    }
    @Test fun `hours drop zero minutes`() {
        assertEquals("3h 20m", formatRemaining(3 * hour + 20 * minute))
        assertEquals("2h", formatRemaining(2 * hour))
    }
    @Test fun `days show hours and drop zero hours`() {
        assertEquals("12 days 4h", formatRemaining(12 * day + 4 * hour))
        assertEquals("1 day", formatRemaining(day))
        assertEquals("1 day 3h", formatRemaining(day + 3 * hour))
    }
    @Test fun `long term goals show whole days only`() {
        assertEquals("312 days", formatRemaining(312 * day + 5 * hour))
        assertEquals(String.format("%,d days", 1200), formatRemaining(1200 * day))
        assertEquals("29 days 5h", formatRemaining(29 * day + 5 * hour))
    }
    @Test fun `invalid countdowns are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Countdown("x".repeat(COUNTDOWN_LABEL_MAX_LENGTH + 1), 1000) }
        assertThrows(IllegalArgumentException::class.java) { Countdown("Trip", 0) }
    }
}
