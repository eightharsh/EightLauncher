package com.eightharsh.eightharsh.core.domain.personal

import org.junit.Assert.*
import org.junit.Test

class MindfulPauseTest {
    @Test fun `wait grows by a second per attempt and is capped`() {
        assertEquals(5, pauseSeconds(1))
        assertEquals(6, pauseSeconds(2))
        assertEquals(14, pauseSeconds(10))
        assertEquals(30, pauseSeconds(26))
        assertEquals(30, pauseSeconds(200))
        assertEquals(5, pauseSeconds(0))
    }
    @Test fun `attempt text uses english ordinals`() {
        assertEquals("1st time today", attemptText(1))
        assertEquals("2nd time today", attemptText(2))
        assertEquals("3rd time today", attemptText(3))
        assertEquals("4th time today", attemptText(4))
        assertEquals("11th time today", attemptText(11))
        assertEquals("12th time today", attemptText(12))
        assertEquals("21st time today", attemptText(21))
        assertEquals("23rd time today", attemptText(23))
    }
    @Test fun `attempts count per app and reset on a new day`() {
        var attempts = PauseAttempts("2026-12-24", emptyMap())
        attempts = attempts.record("insta", "2026-12-24").record("insta", "2026-12-24").record("yt", "2026-12-24")
        assertEquals(2, attempts.counts["insta"])
        assertEquals(1, attempts.counts["yt"])
        attempts = attempts.record("insta", "2026-12-25")
        assertEquals(mapOf("insta" to 1), attempts.counts)
    }
}
