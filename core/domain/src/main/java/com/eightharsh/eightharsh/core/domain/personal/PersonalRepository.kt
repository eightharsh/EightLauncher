package com.eightharsh.eightharsh.core.domain.personal

import kotlinx.coroutines.flow.Flow

data class QuickNote(
    val id: String,
    val text: String,
    val done: Boolean = false,
    val dueAt: Long? = null,
    val notified: Boolean = false,
    val pinned: Boolean = false
)

data class FocusSession(val packages: Set<String>, val endsAt: Long)

interface PersonalRepository {
    val focusSession: Flow<FocusSession?>
    suspend fun startFocus(packages: Set<String>, minutes: Int)
    suspend fun stopFocus()
    suspend fun clearCompletedNotes(): List<QuickNote>
    suspend fun restoreClearedNotes(notes: List<QuickNote>)
    suspend fun setNotePinned(id: String, pinned: Boolean)

    val countdown: Flow<Countdown?>
    val showCountdown: Flow<Boolean>
    suspend fun setCountdown(countdown: Countdown?)
    suspend fun setShowCountdown(value: Boolean)

    val showCalendar: Flow<Boolean>
    suspend fun setShowCalendar(value: Boolean)

    /** Folder (a document-tree URI) that eight backs up to once a week, or null when automatic backup is off. */
    val autoBackupFolder: Flow<String?>
    /** When the last automatic backup was written (epoch millis), or null if none yet. */
    val lastAutoBackup: Flow<Long?>
    /** Turns automatic backup on for [folder] (and backs up straight away), or off when null. */
    suspend fun setAutoBackupFolder(folder: String?)
    /** Writes one backup into the chosen folder now and keeps the newest few. */
    suspend fun runAutoBackup()

    val lifeProfile: Flow<LifeProfile?>
    val showLifeClock: Flow<Boolean>
    suspend fun setLifeProfile(profile: LifeProfile?)
    suspend fun setShowLifeClock(value: Boolean)

    val appGroups: Flow<AppGroups>
    /** Applies [transform] to the saved groups atomically; invalid results are rejected and nothing changes. */
    suspend fun updateAppGroups(transform: (AppGroups) -> AppGroups)

    /** Counts an attempt to open a paused app today and returns today's count for it, including this one. */
    suspend fun recordPauseAttempt(packageName: String): Int

    val notes: Flow<List<QuickNote>>
    val showNotes: Flow<Boolean>
    val shuffleOnUnlock: Flow<Boolean>
    val shuffledPackages: Flow<List<String>>
    suspend fun setShowNotes(value: Boolean)
    suspend fun setShuffleOnUnlock(value: Boolean)
    suspend fun saveNote(note: QuickNote)
    suspend fun deleteNote(id: String)
    suspend fun markNotified(id: String, dueAt: Long)
    suspend fun shuffleFavorites()
    suspend fun refreshReminders()
    suspend fun exportBackup(): String
    suspend fun importBackup(json: String)
}

/** Preserve every favorite, while ensuring an unlock changes the previous visible order. */
fun <T> shuffledDifferently(items: List<T>, random: kotlin.random.Random = kotlin.random.Random.Default): List<T> {
    if (items.size < 2) return items.toList()
    val shuffled = items.shuffled(random)
    return if (shuffled == items) items.drop(1) + items.first() else shuffled
}
