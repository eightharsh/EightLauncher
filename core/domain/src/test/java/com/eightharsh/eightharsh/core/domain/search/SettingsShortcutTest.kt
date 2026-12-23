package com.eightharsh.eightharsh.core.domain.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsShortcutTest {
    @Test fun `matches names and keywords by their start`() {
        assertEquals(listOf(SettingsShortcut.WIFI), SettingsShortcut.match("wif"))
        assertEquals(listOf(SettingsShortcut.DISPLAY), SettingsShortcut.match("Bright"))
        assertEquals(listOf(SettingsShortcut.DISPLAY), SettingsShortcut.match("dark"))
        assertEquals(listOf(SettingsShortcut.DEFAULT_APPS), SettingsShortcut.match("launcher"))
    }
    @Test fun `short or unrelated searches show nothing`() {
        assertTrue(SettingsShortcut.match("wi").isEmpty())
        assertTrue(SettingsShortcut.match("whatsapp").isEmpty())
    }
    @Test fun `at most two shortcuts`() {
        assertTrue(SettingsShortcut.match("dat").size <= 2)
    }
}
