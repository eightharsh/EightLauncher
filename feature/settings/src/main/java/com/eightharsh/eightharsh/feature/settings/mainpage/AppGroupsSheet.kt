package com.eightharsh.eightharsh.feature.settings.mainpage

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.material3.Switch
import com.eightharsh.eightharsh.core.ui.composables.SheetHeader
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.domain.personal.APP_GROUPS_MAX
import com.eightharsh.eightharsh.core.domain.personal.APP_GROUP_NAME_MAX_LENGTH
import com.eightharsh.eightharsh.core.domain.personal.AppGroup
import com.eightharsh.eightharsh.core.domain.personal.AppGroups
import com.eightharsh.eightharsh.core.model.InstalledApp

/**
 * Editor for the user's app-list groups, kept to a plain list: tap a group to edit it, "New group" to add one,
 * and two switches for the built-in All and Other tabs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppGroupsSheet(
    groups: AppGroups,
    apps: List<InstalledApp>,
    onAdd: (String) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onMove: (String, Int) -> Unit,
    onSetHidden: (String, Boolean) -> Unit,
    onShowAll: (Boolean) -> Unit,
    onShowOther: (Boolean) -> Unit,
    onSetMembers: (String, Set<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    var choosing by rememberSaveable { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 25.dp)) {
            SheetHeader(title = "App groups")
            groups.groups.forEach { group ->
                GroupRow(
                    group = group,
                    count = groups.assignments.count { it.value == group.id },
                    onClick = { editing = group.id }
                )
            }
            if (groups.groups.size < APP_GROUPS_MAX) {
                Text(
                    "+ New group",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button) { adding = true }
                        .padding(vertical = 12.dp)
                )
            }
            if (groups.groups.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 15.dp))
                SwitchRow("Show All", groups.showAll, onShowAll)
                SwitchRow("Show Other", groups.showOther, onShowOther)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (adding) {
        NameDialog(
            title = "New group",
            initial = "",
            confirm = "Add",
            onConfirm = { onAdd(it); adding = false },
            onDismiss = { adding = false }
        )
    }
    editing?.let { id ->
        val index = groups.groups.indexOfFirst { it.id == id }
        if (index < 0) return@let
        val group = groups.groups[index]
        GroupDialog(
            group = group,
            count = groups.assignments.count { it.value == id },
            canMoveUp = index > 0,
            canMoveDown = index < groups.groups.lastIndex,
            onRename = { onRename(id, it) },
            onChooseApps = { choosing = id },
            onSetHidden = { onSetHidden(id, it) },
            onMove = { onMove(id, it) },
            onDelete = { deleting = id },
            onDismiss = { editing = null }
        )
    }
    deleting?.let { id ->
        val group = groups.groups.firstOrNull { it.id == id } ?: return@let
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${group.name}?", style = MaterialTheme.typography.bodyLarge) },
            text = { Text("Its apps go back to Other.", style = MaterialTheme.typography.bodySmall) },
            confirmButton = { TextButton(onClick = { onDelete(id); deleting = null; editing = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
    choosing?.let { id ->
        val group = groups.groups.firstOrNull { it.id == id } ?: return@let
        ChooseAppsDialog(
            group = group,
            groups = groups,
            apps = apps,
            onSave = { onSetMembers(id, it); choosing = null },
            onDismiss = { choosing = null }
        )
    }
}

/** One group: its name, "hidden" when it is, and how many apps it holds. */
@Composable
private fun GroupRow(group: AppGroup, count: Int, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)).clickable(onClickLabel = "Edit ${group.name}", onClick = onClick)
            .padding(vertical = 12.dp)
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Text(group.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f, fill = false))
            if (group.hidden) {
                Text(
                    "hidden",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
        }
        Text("$count", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = checked, role = Role.Switch, onValueChange = { on ->
                haptics.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                onChange(on)
            })
            .padding(vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        // Text, like the rest of eight's settings
        Text(
            if (checked) "On" else "Off",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (checked) 1f else com.eightharsh.eightharsh.core.theme.EightAlpha.MUTED)
        )
    }
}

/** Everything about one group in one place: name, apps, hidden, order and delete. */
@Composable
private fun GroupDialog(
    group: AppGroup,
    count: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onRename: (String) -> Unit,
    onChooseApps: () -> Unit,
    onSetHidden: (Boolean) -> Unit,
    onMove: (Int) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable(group.id) { mutableStateOf(group.name) }
    val save = { if (name.isNotBlank() && name.trim() != group.name) onRename(name.trim()) }
    AlertDialog(
        onDismissRequest = { save(); onDismiss() },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= APP_GROUP_NAME_MAX_LENGTH) name = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onChooseApps)
                        .padding(vertical = 12.dp)
                ) {
                    Text("Apps", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text("$count", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SwitchRow("Hidden", group.hidden, onSetHidden)
                Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    if (canMoveUp) TextButton(onClick = { onMove(-1) }) { Text("Move up") }
                    if (canMoveDown) TextButton(onClick = { onMove(1) }) { Text("Move down") }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { save(); onDismiss() }) { Text("Done") } }
    )
}

@Composable
private fun NameDialog(title: String, initial: String, confirm: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.bodyLarge) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= APP_GROUP_NAME_MAX_LENGTH) name = it },
                placeholder = { Text("e.g. Study") },
                singleLine = true
            )
        },
        confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = { onConfirm(name.trim()) }) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/** Tick the apps that belong in [group]. Apps currently in another group say so, and ticking moves them. */
@Composable
private fun ChooseAppsDialog(
    group: AppGroup,
    groups: AppGroups,
    apps: List<InstalledApp>,
    onSave: (Set<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by rememberSaveable(group.id) {
        mutableStateOf(groups.assignments.filterValues { it == group.id }.keys.toList())
    }
    var query by rememberSaveable { mutableStateOf("") }
    val names = remember(groups) { groups.groups.associate { it.id to it.name } }
    val sorted = remember(apps) { apps.distinctBy { it.packageName }.sortedBy { it.displayName.lowercase() } }
    val shown = sorted.filter { it.displayName.contains(query.trim(), ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apps in ${group.name}", style = MaterialTheme.typography.bodyLarge) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(Modifier.heightIn(max = 380.dp).padding(top = 8.dp)) {
                    items(shown, key = { it.packageName }) { app ->
                        val checked = app.packageName in selected
                        val elsewhere = groups.groupOf(app.packageName)?.takeIf { it != group.id }?.let(names::get)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .toggleable(checked, role = Role.Checkbox) {
                                    selected = if (it) selected + app.packageName else selected - app.packageName
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(app.displayName, style = MaterialTheme.typography.bodyMedium)
                                if (elsewhere != null && !checked) {
                                    Text(
                                        "In $elsewhere",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(selected.toSet()) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
