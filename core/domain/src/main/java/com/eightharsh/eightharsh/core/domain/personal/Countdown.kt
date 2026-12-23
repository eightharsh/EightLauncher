package com.eightharsh.eightharsh.core.domain.personal

const val COUNTDOWN_LABEL_MAX_LENGTH = 24
const val COUNTDOWN_MAX_TARGET = 4_102_444_800_000L // 2100-01-01, same bound as note reminders

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR

/** A single user-chosen moment the home screen counts down to. */
data class Countdown(val label: String, val targetAt: Long) {
    init {
        require(label.length <= COUNTDOWN_LABEL_MAX_LENGTH) { "Label is too long" }
        require(targetAt in 1..COUNTDOWN_MAX_TARGET) { "Date is out of range" }
    }
}

/**
 * Compact remaining-time text in the style of a status bar: "312 days", "12 days 4h", "3h 20m", "45m", "<1m".
 * Minutes are rounded up so the display never reads "0m" while time is still left.
 * Returns null once the target has been reached.
 */
fun formatRemaining(remainingMillis: Long): String? {
    if (remainingMillis <= 0) return null
    if (remainingMillis < MINUTE) return "<1m"
    val totalMinutes = (remainingMillis + MINUTE - 1) / MINUTE
    val days = totalMinutes / (DAY / MINUTE)
    val hours = (totalMinutes % (DAY / MINUTE)) / 60
    val minutes = totalMinutes % 60
    return when {
        days >= 30 -> "%,d days".format(days) // hours are noise on a long-term goal
        days > 0 -> {
            val dayText = if (days == 1L) "1 day" else "$days days"
            if (hours > 0) "$dayText ${hours}h" else dayText
        }
        hours > 0 -> if (minutes > 0) "${hours}h ${minutes}m" else "${hours}h"
        else -> "${minutes}m"
    }
}
