package com.eightharsh.eightharsh.core.domain.personal

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** The weeks of [month] as rows of seven days starting on [firstDay]; null cells pad the first and last week. */
fun monthWeeks(month: YearMonth, firstDay: DayOfWeek): List<List<LocalDate?>> {
    val lead = (month.atDay(1).dayOfWeek.value - firstDay.value + 7) % 7
    val cells: List<LocalDate?> = List(lead) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
    return (cells + List((7 - cells.size % 7) % 7) { null }).chunked(7)
}

/** The seven weekdays in display order, starting on [firstDay]. */
fun weekdays(firstDay: DayOfWeek): List<DayOfWeek> = (0L until 7L).map { firstDay.plus(it) }
