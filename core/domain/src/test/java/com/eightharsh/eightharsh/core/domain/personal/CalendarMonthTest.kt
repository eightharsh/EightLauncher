package com.eightharsh.eightharsh.core.domain.personal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class CalendarMonthTest {
    @Test fun `December 2026 starts on a Tuesday`() {
        val weeks = monthWeeks(YearMonth.of(2026, 12), DayOfWeek.MONDAY)
        assertNull(weeks[0][0])
        assertEquals(LocalDate.of(2026, 12, 1), weeks[0][1])
        assertEquals(5, weeks.size)
        assertEquals(LocalDate.of(2026, 12, 31), weeks.last()[3])
    }
    @Test fun `weeks can start on Sunday`() {
        val weeks = monthWeeks(YearMonth.of(2026, 12), DayOfWeek.SUNDAY)
        assertEquals(LocalDate.of(2026, 12, 1), weeks[0][2])
    }
    @Test fun `every row has seven cells and every day appears once`() {
        for (month in 1..12) {
            val ym = YearMonth.of(2027, month)
            val weeks = monthWeeks(ym, DayOfWeek.MONDAY)
            weeks.forEach { assertEquals(7, it.size) }
            assertEquals((1..ym.lengthOfMonth()).toList(), weeks.flatten().filterNotNull().map { it.dayOfMonth })
        }
    }
    @Test fun `a February that fits exactly is four rows`() {
        // February 2027 starts on a Monday and has 28 days
        assertEquals(4, monthWeeks(YearMonth.of(2027, 2), DayOfWeek.MONDAY).size)
    }
    @Test fun `weekdays start on the given day`() {
        assertEquals(DayOfWeek.SUNDAY, weekdays(DayOfWeek.SUNDAY).first())
        assertEquals(DayOfWeek.SATURDAY, weekdays(DayOfWeek.SUNDAY).last())
        assertEquals(7, weekdays(DayOfWeek.MONDAY).size)
    }
}
