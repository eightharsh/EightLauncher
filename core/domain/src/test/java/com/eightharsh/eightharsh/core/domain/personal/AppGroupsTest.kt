package com.eightharsh.eightharsh.core.domain.personal

import org.junit.Assert.*
import org.junit.Test

class AppGroupsTest {
    private val base = AppGroups().add("study", "Study").add("social", "Social")

    @Test fun `unassigned apps fall into Other which is last`() {
        val groups = base.assign("classroom", "study")
        val sections = groups.sections(listOf("amazon", "classroom", "insta")) { it }
        assertEquals(listOf("study", "social", OTHER_GROUP_ID), sections.map { it.id })
        assertEquals(listOf("classroom"), sections[0].items)
        assertEquals(emptyList<String>(), sections[1].items)
        assertEquals(listOf("amazon", "insta"), sections[2].items)
    }
    @Test fun `deleting a group returns its apps to Other`() {
        val groups = base.assign("insta", "social").delete("social")
        assertNull(groups.groupOf("insta"))
        assertFalse(groups.assignments.containsKey("insta"))
    }
    @Test fun `move reorders and ignores out of range`() {
        assertEquals(listOf("social", "study"), base.move("social", -1).groups.map { it.id })
        assertEquals(base, base.move("study", -1))
    }
    @Test fun `collapse toggles per group and for Other`() {
        val groups = base.toggleCollapsed("social").toggleCollapsed(OTHER_GROUP_ID)
        assertTrue(groups.groups.first { it.id == "social" }.collapsed)
        assertTrue(groups.otherCollapsed)
    }
    @Test fun `set members replaces exactly that group`() {
        val groups = base.assign("a", "study").assign("b", "study").assign("c", "social").setMembers("study", setOf("b", "d"))
        assertNull(groups.groupOf("a"))
        assertEquals("study", groups.groupOf("b"))
        assertEquals("study", groups.groupOf("d"))
        assertEquals("social", groups.groupOf("c"))
    }
    @Test fun `assigning to Other or an unknown group clears it`() {
        assertNull(base.assign("a", "study").assign("a", OTHER_GROUP_ID).groupOf("a"))
        assertNull(base.assign("a", "missing").groupOf("a"))
    }
    @Test fun `invalid groups are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { base.add("x", " ") }
        assertThrows(IllegalArgumentException::class.java) { base.add("study", "Again") }
        assertThrows(IllegalArgumentException::class.java) { base.add(OTHER_GROUP_ID, "Other") }
    }
    @Test fun `a hidden group leaves the sections and lists its apps as hidden`() {
        val groups = base.add("private", "Private").assign("bitwarden", "private").assign("classroom", "study")
            .setHidden("private", true)
        val sections = groups.sections(listOf("amazon", "classroom")) { it }
        assertEquals(listOf("study", "social", OTHER_GROUP_ID), sections.map { it.id })
        assertEquals(setOf("bitwarden"), groups.hiddenPackages)
        assertEquals(emptySet<String>(), groups.setHidden("private", false).hiddenPackages)
    }
    @Test fun `moving an app out of a hidden group unhides it`() {
        val groups = base.add("private", "Private").assign("bitwarden", "private").setHidden("private", true)
        assertEquals(emptySet<String>(), groups.assign("bitwarden", null).hiddenPackages)
    }
    @Test fun `hidden apps need four letters of search`() {
        val groups = base.add("private", "Private").assign("bitwarden", "private").setHidden("private", true)
        assertEquals(setOf("bitwarden"), groups.hiddenFromSearch(""))
        assertEquals(setOf("bitwarden"), groups.hiddenFromSearch(" bit "))
        assertEquals(emptySet<String>(), groups.hiddenFromSearch("bitw"))
    }
    @Test fun `tabs start with All and end with Other, without hidden groups`() {
        val groups = base.add("private", "Private").assign("bitwarden", "private").setHidden("private", true)
            .assign("classroom", "study")
        val tabs = groups.tabs(listOf("amazon", "bitwarden", "classroom")) { it }
        assertEquals(listOf("", "study", "social", OTHER_GROUP_ID), tabs.map { it.id })
        assertEquals(listOf("amazon", "classroom"), tabs[0].items)
    }
    @Test fun `All and Other tabs can be turned off`() {
        val groups = base.assign("classroom", "study").copy(showAll = false, showOther = false)
        assertEquals(listOf("study", "social"), groups.tabs(listOf("amazon", "classroom")) { it }.map { it.id })
    }
    @Test fun `with every tab off the list falls back to All`() {
        val groups = AppGroups().add("private", "Private").setHidden("private", true).copy(showAll = false, showOther = false)
        val tabs = groups.tabs(listOf("amazon")) { it }
        assertEquals(listOf(""), tabs.map { it.id })
        assertEquals(listOf("amazon"), tabs.single().items)
    }
    @Test fun `no groups means one plain list`() {
        assertEquals(listOf(""), AppGroups().tabs(listOf("a", "b")) { it }.map { it.id })
    }
}
