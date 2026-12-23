package com.eightharsh.eightharsh.core.domain.personal

const val PAUSE_BASE_SECONDS = 5
const val PAUSE_MAX_SECONDS = 30

/**
 * Wait before a paused app opens: 5 s the first time today, one second more for each further attempt, capped at 30 s.
 * The first open stays cheap; compulsive re-opening gets expensive.
 * [attemptToday] is 1-based and includes the current attempt.
 */
fun pauseSeconds(attemptToday: Int): Int =
    (PAUSE_BASE_SECONDS + (attemptToday - 1).coerceAtLeast(0)).coerceAtMost(PAUSE_MAX_SECONDS)

/** "1st time today", "2nd time today", "11th time today", "23rd time today". */
fun attemptText(attemptToday: Int): String {
    val n = attemptToday.coerceAtLeast(1)
    val suffix = if (n % 100 in 11..13) "th" else when (n % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$n$suffix time today"
}

/** Per-app attempt counts that reset when the date changes. */
data class PauseAttempts(val date: String, val counts: Map<String, Int>) {
    /** Records one more attempt for [packageName] on [today] and returns the updated counts. */
    fun record(packageName: String, today: String): PauseAttempts {
        val current = if (date == today) counts else emptyMap()
        return PauseAttempts(today, current + (packageName to (current[packageName] ?: 0) + 1))
    }
}
