package com.eightharsh.eightharsh.core.domain.personal

import java.time.LocalDate
import kotlin.math.roundToLong

private const val DAYS_PER_YEAR = 365.2425

enum class Sex { MALE, FEMALE, UNSPECIFIED }

/**
 * What the life clock counts down to: the date of birth plus an expected lifespan.
 * [countryIso3] and [sex] only record where the default lifespan came from; [lifespanYears] is what counts.
 */
data class LifeProfile(
    val birthEpochDay: Long,
    val countryIso3: String,
    val sex: Sex,
    val lifespanYears: Float,
) {
    init {
        require(birthEpochDay in MIN_BIRTH_EPOCH_DAY..LocalDate.now().toEpochDay()) { "Date of birth is out of range" }
        require(lifespanYears in 1f..MAX_LIFESPAN_YEARS) { "Lifespan is out of range" }
        require(countryIso3.isEmpty() || countryIso3.matches(Regex("[A-Z]{3}"))) { "Unknown country" }
    }

    val endEpochDay: Long get() = birthEpochDay + (lifespanYears * DAYS_PER_YEAR).roundToLong()

    fun daysLeft(todayEpochDay: Long): Long = (endEpochDay - todayEpochDay).coerceAtLeast(0)

    fun fractionLived(todayEpochDay: Long): Float {
        val total = (endEpochDay - birthEpochDay).toFloat()
        return ((todayEpochDay - birthEpochDay) / total).coerceIn(0f, 1f)
    }

    companion object {
        const val MAX_LIFESPAN_YEARS = 130f
        val MIN_BIRTH_EPOCH_DAY: Long = LocalDate.of(1900, 1, 1).toEpochDay()
    }
}

/** "15,820 days left", "1 day left"; null once the expected lifespan has been passed. */
fun formatDaysLeft(days: Long): String? = when {
    days <= 0 -> null
    days == 1L -> "1 day left"
    else -> "%,d days left".format(days)
}
