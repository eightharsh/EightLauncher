package com.eightharsh.eightharsh.core.data.personal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.eightharsh.eightharsh.core.data.database.ModifiedAppsDao
import com.eightharsh.eightharsh.core.data.entity.ModifiedAppEntity
import com.google.gson.JsonParser
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class BackupTest {
    private val state = MutableStateFlow<Preferences>(emptyPreferences())
    private val store = mockk<DataStore<Preferences>> {
        every { data } returns state
        coEvery { updateData(any()) } coAnswers {
            val transform = firstArg<suspend (Preferences) -> Preferences>()
            transform(state.value).also { state.value = it }
        }
    }
    private val apps = mockk<ModifiedAppsDao>(relaxed = true)
    private val repo = PersonalRepositoryImpl(store, apps, mockk<Context>())
    private fun backup(settings: String = "{}", notes: String = "[]") = """{"format":"eightharsh-backup","version":1,"settings":$settings,"notes":$notes,"apps":[]}"""

    @Test fun `export includes custom app data and excludes active sessions and widget binding`() = runBlocking {
        state.value = preferencesOf(intPreferencesKey("theme") to 11, stringPreferencesKey("active_session_package") to "private.app", intPreferencesKey("widget_ID") to 101)
        val app = ModifiedAppEntity("test.app", "Custom name", true, true, 2.5)
        coEvery { apps.getAllForBackup() } returns listOf(app)
        val root = JsonParser.parseString(repo.exportBackup()).asJsonObject
        assertEquals(11, root["settings"].asJsonObject["theme"].asInt)
        assertFalse(root["settings"].asJsonObject.has("active_session_package"))
        assertFalse(root["settings"].asJsonObject.has("widget_ID"))
        assertEquals("Custom name", root["apps"].asJsonArray[0].asJsonObject["displayName"].asString)
        assertEquals(2.5, root["apps"].asJsonArray[0].asJsonObject["favouritePosition"].asDouble, 0.0)
    }
    @Test fun `restore replaces supported preferences and retains onboarding and widget binding`() = runBlocking {
        state.value = preferencesOf(intPreferencesKey("theme") to 13, intPreferencesKey("widget_ID") to 101, booleanPreferencesKey("first_time") to false)
        repo.importBackup(backup("""{"theme":11,"apps_alignment":"Center","show_quick_notes":true}"""))
        assertEquals(11, state.value[intPreferencesKey("theme")])
        assertEquals("Center", state.value[stringPreferencesKey("apps_alignment")])
        assertEquals(101, state.value[intPreferencesKey("widget_ID")])
        assertEquals(false, state.value[booleanPreferencesKey("first_time")])
        coVerify(exactly = 1) { apps.restoreBackup(emptyList()) }
    }
    @Test fun `countdown survives export and restore`() = runBlocking {
        state.value = preferencesOf(stringPreferencesKey("countdown_label") to "Trip", longPreferencesKey("countdown_at") to 1_900_000_000_000L, booleanPreferencesKey("show_countdown") to true)
        coEvery { apps.getAllForBackup() } returns emptyList()
        val exported = repo.exportBackup()
        state.value = emptyPreferences()
        repo.importBackup(exported)
        assertEquals("Trip", state.value[stringPreferencesKey("countdown_label")])
        assertEquals(1_900_000_000_000L, state.value[longPreferencesKey("countdown_at")])
        assertEquals(true, state.value[booleanPreferencesKey("show_countdown")])
    }
    @Test fun `life clock survives export and restore`() = runBlocking {
        state.value = preferencesOf(longPreferencesKey("life_birth") to 11_000L, stringPreferencesKey("life_country") to "IND",
            stringPreferencesKey("life_sex") to "MALE", floatPreferencesKey("life_years") to 74.5f, booleanPreferencesKey("show_life_clock") to true)
        coEvery { apps.getAllForBackup() } returns emptyList()
        val exported = repo.exportBackup()
        state.value = emptyPreferences()
        repo.importBackup(exported)
        assertEquals(11_000L, state.value[longPreferencesKey("life_birth")])
        assertEquals("IND", state.value[stringPreferencesKey("life_country")])
        assertEquals("MALE", state.value[stringPreferencesKey("life_sex")])
        assertEquals(74.5f, state.value[floatPreferencesKey("life_years")])
        assertEquals(true, state.value[booleanPreferencesKey("show_life_clock")])
    }
    @Test fun `app groups survive export and restore`() = runBlocking {
        coEvery { apps.getAllForBackup() } returns emptyList()
        repo.updateAppGroups { it.add("study", "Study").assign("com.classroom", "study").toggleCollapsed("other").setHidden("study", true).copy(showAll = false, showOther = false) }
        val exported = repo.exportBackup()
        repo.updateAppGroups { com.eightharsh.eightharsh.core.domain.personal.AppGroups() }
        repo.importBackup(exported)
        val groups = repo.appGroups.first()
        assertEquals(listOf("Study"), groups.groups.map { it.name })
        assertEquals("study", groups.groupOf("com.classroom"))
        assertTrue(groups.otherCollapsed)
        assertTrue(groups.groups.single().hidden)
        assertFalse(groups.showAll)
        assertFalse(groups.showOther)
    }
    @Test fun `calendar switch survives export and restore`() = runBlocking {
        coEvery { apps.getAllForBackup() } returns emptyList()
        repo.setShowCalendar(true)
        val exported = repo.exportBackup()
        repo.setShowCalendar(false)
        repo.importBackup(exported)
        assertTrue(repo.showCalendar.first())
    }
    @Test fun `backup without app groups clears them`() = runBlocking {
        repo.updateAppGroups { it.add("study", "Study") }
        repo.importBackup(backup())
        assertTrue(repo.appGroups.first().isEmpty)
    }
    @Test fun `unknown sex value is rejected`() = runBlocking {
        try { repo.importBackup(backup("""{"life_sex":"ROBOT"}""")); fail("Should reject") } catch (_: IllegalArgumentException) { }
        coVerify(exactly = 0) { apps.restoreBackup(any()) }
    }
    @Test fun `out of range countdown is rejected`() = runBlocking {
        try { repo.importBackup(backup("""{"countdown_at":-1}""")); fail("Should reject") } catch (_: IllegalArgumentException) { }
        coVerify(exactly = 0) { apps.restoreBackup(any()) }
    }
    @Test fun `invalid alignment is rejected without modifying either store`() = runBlocking {
        val before = preferencesOf(intPreferencesKey("theme") to 13)
        state.value = before
        try { repo.importBackup(backup("""{"apps_alignment":"bad"}""")); fail("Should reject") } catch (_: IllegalArgumentException) { }
        assertEquals(before, state.value)
        coVerify(exactly = 0) { apps.restoreBackup(any()) }
    }
    @Test fun `unknown backup version is rejected without modifying apps`() = runBlocking {
        try { repo.importBackup(backup().replace("\"version\":1", "\"version\":2")); fail("Should reject") } catch (_: IllegalArgumentException) { }
        coVerify(exactly = 0) { apps.restoreBackup(any()) }
    }
    @Test fun `invalid notes are rejected before preferences or database change`() = runBlocking {
        try { repo.importBackup(backup(notes = """[{"id":"a","text":""}]""")); fail("Should reject") } catch (_: IllegalArgumentException) { }
        assertEquals(emptyPreferences(), state.value)
        coVerify(exactly = 0) { apps.restoreBackup(any()) }
    }
}
