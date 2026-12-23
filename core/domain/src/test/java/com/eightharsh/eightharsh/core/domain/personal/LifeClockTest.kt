package com.eightharsh.eightharsh.core.domain.personal

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class LifeClockTest {
    private val birth = LocalDate.of(2000, 1, 1).toEpochDay()

    @Test fun `days left counts from today to the expected end`() {
        val profile = LifeProfile(birth, "IND", Sex.MALE, 80f)
        val end = LocalDate.of(2080, 1, 1).toEpochDay()
        assertTrue(kotlin.math.abs(profile.endEpochDay - end) <= 1)
        assertEquals(364L, profile.daysLeft(profile.endEpochDay - 364))
        assertEquals(0L, profile.daysLeft(end + 30))
    }
    @Test fun `fraction lived is clamped between zero and one`() {
        val profile = LifeProfile(birth, "", Sex.UNSPECIFIED, 80f)
        assertEquals(0f, profile.fractionLived(birth - 10), 0f)
        assertEquals(0.5f, profile.fractionLived(birth + (profile.endEpochDay - birth) / 2), 0.001f)
        assertEquals(1f, profile.fractionLived(profile.endEpochDay + 100), 0f)
    }
    @Test fun `days text uses grouping and singular`() {
        assertEquals("1 day left", formatDaysLeft(1))
        assertEquals(String.format("%,d days left", 15820), formatDaysLeft(15820))
        assertNull(formatDaysLeft(0))
    }
    @Test fun `invalid profiles are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { LifeProfile(LocalDate.now().plusDays(1).toEpochDay(), "IND", Sex.MALE, 80f) }
        assertThrows(IllegalArgumentException::class.java) { LifeProfile(birth, "IND", Sex.MALE, 200f) }
        assertThrows(IllegalArgumentException::class.java) { LifeProfile(birth, "india", Sex.MALE, 80f) }
    }
    @Test fun `WHO table has sensible values`() {
        assertEquals(69.3f, LifeExpectancy.lookup("IND", Sex.MALE)!!, 0.01f)
        assertEquals(72.8f, LifeExpectancy.lookup("IND", Sex.FEMALE)!!, 0.01f)
        assertNull(LifeExpectancy.lookup("XXX", Sex.MALE))
        assertTrue(LifeExpectancy.countries.size > 150)
    }
}
