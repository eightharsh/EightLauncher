package com.eightharsh.eightharsh.core.domain.personal

const val APP_GROUP_NAME_MAX_LENGTH = 24
const val APP_GROUPS_MAX = 12
const val OTHER_GROUP_ID = "other"

/** Letters a search needs before it shows apps from hidden groups, so a glance at "b" doesn't reveal them. */
const val HIDDEN_GROUP_SEARCH_MIN_LENGTH = 4

/**
 * A user's app group. A [hidden] group is out of sight: no tab, and its apps leave All and Home favourites,
 * but search still finds them. It hides, it doesn't lock.
 */
data class AppGroup(val id: String, val name: String, val collapsed: Boolean = false, val hidden: Boolean = false) {
    init {
        require(id.matches(Regex("[a-zA-Z0-9-]{1,64}")) && id != OTHER_GROUP_ID) { "Invalid group id" }
        require(name.isNotBlank() && name.length <= APP_GROUP_NAME_MAX_LENGTH) { "Invalid group name" }
    }
}

/** One group of the app list: a user group, or "Other" for everything not placed in a group. */
data class AppSection<T>(val id: String, val name: String, val collapsed: Boolean, val items: List<T>)

/**
 * The user's own app groups, in display order, plus which group each app belongs to.
 * Apps without a (valid) group fall into "Other", which always comes last.
 */
data class AppGroups(
    val groups: List<AppGroup> = emptyList(),
    val assignments: Map<String, String> = emptyMap(),
    val otherCollapsed: Boolean = false,
    /** Whether the app list shows an "All" tab first. Turn off once everything is arranged. */
    val showAll: Boolean = true,
    /** Whether the app list shows an "Other" tab for apps not in any group. */
    val showOther: Boolean = true,
) {
    init {
        require(groups.size <= APP_GROUPS_MAX) { "Too many groups" }
        require(groups.map { it.id }.distinct().size == groups.size) { "Duplicate group ids" }
    }

    val isEmpty: Boolean get() = groups.isEmpty()

    fun groupOf(packageName: String): String? = assignments[packageName]?.takeIf { id -> groups.any { it.id == id } }

    fun add(id: String, name: String): AppGroups = copy(groups = groups + AppGroup(id, name.trim()))

    fun rename(id: String, name: String): AppGroups =
        copy(groups = groups.map { if (it.id == id) it.copy(name = name.trim()) else it })

    /** Removes a group; its apps go back to Other. */
    fun delete(id: String): AppGroups =
        copy(groups = groups.filterNot { it.id == id }, assignments = assignments.filterValues { it != id })

    /** Moves a group up (-1) or down (+1) in the list. */
    fun move(id: String, delta: Int): AppGroups {
        val from = groups.indexOfFirst { it.id == id }
        val to = from + delta
        if (from < 0 || to !in groups.indices) return this
        return copy(groups = groups.toMutableList().apply { add(to, removeAt(from)) })
    }

    fun setHidden(id: String, hidden: Boolean): AppGroups =
        copy(groups = groups.map { if (it.id == id) it.copy(hidden = hidden) else it })

    /** Apps in hidden groups: kept out of the app list and Home, still found by search. */
    val hiddenPackages: Set<String>
        get() {
            val hiddenIds = groups.filter { it.hidden }.mapTo(mutableSetOf()) { it.id }
            return assignments.filterValues { it in hiddenIds }.keys
        }

    /**
     * The app list's tabs: "All" (id "") if shown, each visible group, then Other if shown.
     * Apps of hidden groups are left out. With no groups, or if every tab is turned off, it is one plain "All" list.
     */
    fun <T> tabs(items: List<T>, packageOf: (T) -> String): List<AppSection<T>> {
        val hidden = hiddenPackages
        val visible = if (hidden.isEmpty()) items else items.filterNot { packageOf(it) in hidden }
        val all = AppSection("", "All", false, visible)
        if (isEmpty) return listOf(all)
        val tabs = buildList {
            if (showAll) add(all)
            sections(visible, packageOf).forEach { if (it.id != OTHER_GROUP_ID || showOther) add(it) }
        }
        return tabs.ifEmpty { listOf(all) }
    }

    /** Hidden apps a search for [query] must still leave out: all of them until it is long enough. */
    fun hiddenFromSearch(query: String): Set<String> =
        if (query.trim().length < HIDDEN_GROUP_SEARCH_MIN_LENGTH) hiddenPackages else emptySet()

    fun toggleCollapsed(id: String): AppGroups =
        if (id == OTHER_GROUP_ID) copy(otherCollapsed = !otherCollapsed)
        else copy(groups = groups.map { if (it.id == id) it.copy(collapsed = !it.collapsed) else it })

    /** Puts an app in a group, or back in Other when [groupId] is null or Other. */
    fun assign(packageName: String, groupId: String?): AppGroups =
        if (groupId == null || groupId == OTHER_GROUP_ID || groups.none { it.id == groupId }) copy(assignments = assignments - packageName)
        else copy(assignments = assignments + (packageName to groupId))

    /** Makes [packageNames] exactly the members of [groupId]; apps unticked from it go back to Other. */
    fun setMembers(groupId: String, packageNames: Set<String>): AppGroups {
        if (groups.none { it.id == groupId }) return this
        val kept = assignments.filterValues { it != groupId }
        return copy(assignments = kept + packageNames.associateWith { groupId })
    }

    /** Splits [items] (already in list order) into sections: each visible group in order, then Other. Empty groups still show; hidden ones don't. */
    fun <T> sections(items: List<T>, packageOf: (T) -> String): List<AppSection<T>> {
        val byGroup = items.groupBy { groupOf(packageOf(it)) ?: OTHER_GROUP_ID }
        return groups.filterNot { it.hidden }.map { AppSection(it.id, it.name, it.collapsed, byGroup[it.id].orEmpty()) } +
            AppSection(OTHER_GROUP_ID, "Other", otherCollapsed, byGroup[OTHER_GROUP_ID].orEmpty())
    }
}
