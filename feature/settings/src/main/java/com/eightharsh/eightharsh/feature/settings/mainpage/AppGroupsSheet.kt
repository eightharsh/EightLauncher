package com.eightharsh.eightharsh.feature.settings.mainpage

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.domain.personal.APP_GROUPS_MAX
import com.eightharsh.eightharsh.core.domain.personal.APP_GROUP_NAME_MAX_LENGTH
import com.eightharsh.eightharsh.core.domain.personal.AppGroup
import com.eightharsh.eightharsh.core.domain.personal.AppGroups
import com.eightharsh.eightharsh.core.model.InstalledApp

/** Editor for the user's own app-list groups. Apps not placed in a group stay in "Other". */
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
    var newName by rememberSaveable { mutableStateOf("") }
    var renaming by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by rememberSaveable { mutableStateOf<String?>(null) }
    var choosing by rememberSaveable { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        // Taken inside the sheet: it is its own window, with its own focus and keyboard
        val focusManager = LocalFocusManager.current
        val keyboard = LocalSoftwareKeyboardController.current
        Column(Modifier.fillMaxWidth().padding(horizontal = 25.dp)) {
            SheetHeader(
                title = "App groups",
                description = "Groups appear as tabs in your app list. Long-press any app to move it. " +
                    "Hidden groups (eye) stay out of sight: search finds them after 4 letters, and they open with your fingerprint."
            )
            groups.groups.forEachIndexed { index, group ->
                GroupRow(
                    group = group,
                    count = groups.assignments.count { it.value == group.id },
                    canMoveUp = index > 0,
                    canMoveDown = index < groups.groups.lastIndex,
                    onChooseApps = { choosing = group.id },
                    onRename = { renaming = group.id },
                    onMove = { onMove(group.id, it) },
                    onToggleHidden = { onSetHidden(group.id, !group.hidden) },
                    onDelete = { deleting = group.id },
                )
            }
            if (groups.groups.size < APP_GROUPS_MAX) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { if (it.length <= APP_GROUP_NAME_MAX_LENGTH) newName = it },
                        label = { Text("New group, e.g. Study") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(enabled = newName.isNotBlank(), onClick = { onAdd(newName.trim()); newName = ""; focusManager.clearFocus(); keyboard?.hide() }) { Text("Add") }
                }
            }
            if (groups.groups.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 15.dp))
                TabSwitch("“All” tab", "Every app in one list", groups.showAll, onShowAll)
                TabSwitch("“Other” tab", "Apps not in any group", groups.showOther, onShowOther)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    renaming?.let { id ->
        val group = groups.groups.firstOrNull { it.id == id } ?: return@let
        RenameDialog(group.name, onRename = { onRename(id, it); renaming = null }, onDismiss = { renaming = null })
    }
    deleting?.let { id ->
        val group = groups.groups.firstOrNull { it.id == id } ?: return@let
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${group.name}?", style = MaterialTheme.typography.bodyLarge) },
            text = { Text("Its apps move back to Other. Nothing is uninstalled.") },
            confirmButton = { TextButton(onClick = { onDelete(id); deleting = null }) { Text("Delete") } },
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

/** Turns one of the built-in tabs on or off; apps left without a tab are still found by search. */
@Composable
private fun TabSwitch(label: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 8.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun GroupRow(
    group: AppGroup,
    count: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onChooseApps: () -> Unit,
    onRename: () -> Unit,
    onMove: (Int) -> Unit,
    onToggleHidden: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Column(Modifier.weight(1f).clickable(onClick = onRename).padding(vertical = 8.dp)) {
            Text(group.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                (if (count == 1) "1 app" else "$count apps") + if (group.hidden) " · hidden, search only" else "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        TextButton(onClick = onChooseApps) { Text("Apps") }
        IconButton(onClick = onToggleHidden) {
            Icon(
                if (group.hidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                if (group.hidden) "Show ${group.name}" else "Hide ${group.name}"
            )
        }
        IconButton(enabled = canMoveUp, onClick = { onMove(-1) }) { Icon(Icons.Default.KeyboardArrowUp, "Move ${group.name} up") }
        IconButton(enabled = canMoveDown, onClick = { onMove(1) }) { Icon(Icons.Default.KeyboardArrowDown, "Move ${group.name} down") }
        IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Delete ${group.name}") }
    }
}

@Composable
private fun RenameDialog(current: String, onRename: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename group", style = MaterialTheme.typography.bodyLarge) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= APP_GROUP_NAME_MAX_LENGTH) name = it },
                singleLine = true
            )
        },
        confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = { onRename(name.trim()) }) { Text("Save") } },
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
