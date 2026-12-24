package com.eightharsh.eightharsh.screens

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.domain.personal.APP_GROUPS_MAX
import com.eightharsh.eightharsh.core.domain.personal.APP_GROUP_NAME_MAX_LENGTH
import com.eightharsh.eightharsh.core.domain.personal.AppGroups
import com.eightharsh.eightharsh.core.domain.personal.OTHER_GROUP_ID

/** Lets the user pick which group an app belongs to, or create a new group for it. */
@Composable
fun MoveToGroupDialog(
    appName: String,
    groups: AppGroups,
    currentGroupId: String?,
    onMove: (String?) -> Unit,
    onCreate: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var creating by rememberSaveable { mutableStateOf(groups.isEmpty) }
    var newName by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Move $appName", style = MaterialTheme.typography.bodyLarge) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val options = groups.groups.map { it.id to it.name } + (OTHER_GROUP_ID to "Other")
                options.forEach { (id, name) ->
                    val selected = (currentGroupId ?: OTHER_GROUP_ID) == id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)).clickable(role = Role.RadioButton) { onMove(id.takeUnless { it == OTHER_GROUP_ID }) }
                            .padding(vertical = 4.dp)
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Text(name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(start = 12.dp))
                    }
                }
                if (creating) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { if (it.length <= APP_GROUP_NAME_MAX_LENGTH) newName = it },
                        label = { Text("New group name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    )
                } else if (groups.groups.size < APP_GROUPS_MAX) {
                    TextButton(onClick = { creating = true }) { Text("New group…") }
                }
            }
        },
        confirmButton = {
            if (creating) {
                TextButton(enabled = newName.isNotBlank(), onClick = { onCreate(newName.trim()) }) { Text("Create") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
