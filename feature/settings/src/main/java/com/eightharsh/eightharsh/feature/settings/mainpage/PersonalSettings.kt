package com.eightharsh.eightharsh.feature.settings.mainpage

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import com.eightharsh.eightharsh.core.ui.composables.SheetHeader
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.domain.repository.android.AppsRepository
import com.eightharsh.eightharsh.core.ui.composables.BottomSheetAction
import java.text.DateFormat
import java.util.Date
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eightharsh.eightharsh.core.domain.personal.AppGroups
import com.eightharsh.eightharsh.core.domain.personal.Countdown
import com.eightharsh.eightharsh.core.domain.personal.LifeProfile
import com.eightharsh.eightharsh.core.domain.personal.PersonalRepository
import androidx.compose.runtime.saveable.rememberSaveable
import com.eightharsh.eightharsh.core.ui.composables.SettingsSwitch
import com.eightharsh.eightharsh.core.ui.composables.SettingsNavigationItem
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class PersonalSettingsViewModel @Inject constructor(
    private val personal: PersonalRepository,
    appsRepository: AppsRepository
) : ViewModel() {
    val focus = personal.focusSession
    val apps = appsRepository.mainUserApps
    suspend fun startFocus(packages: Set<String>, minutes: Int) = personal.startFocus(packages, minutes)
    suspend fun stopFocus() = personal.stopFocus()

    val showNotes = personal.showNotes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val showCalendar = personal.showCalendar.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val shuffle = personal.shuffleOnUnlock.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val countdown = personal.countdown.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val showCountdown = personal.showCountdown.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    fun showCountdown(value: Boolean) { viewModelScope.launch { personal.setShowCountdown(value) } }
    fun saveCountdown(value: Countdown) { viewModelScope.launch {
        personal.setCountdown(value)
        personal.setShowCountdown(true)
    } }
    fun removeCountdown() { viewModelScope.launch {
        personal.setCountdown(null)
        personal.setShowCountdown(false)
    } }
    val lifeProfile = personal.lifeProfile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val showLifeClock = personal.showLifeClock.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    fun showLifeClock(value: Boolean) { viewModelScope.launch { personal.setShowLifeClock(value) } }
    fun saveLifeProfile(value: LifeProfile) { viewModelScope.launch {
        personal.setLifeProfile(value)
        personal.setShowLifeClock(true)
    } }
    fun removeLifeProfile() { viewModelScope.launch {
        personal.setLifeProfile(null)
        personal.setShowLifeClock(false)
    } }
    val appGroups = personal.appGroups.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppGroups())
    private fun groups(transform: (AppGroups) -> AppGroups) {
        viewModelScope.launch { runCatching { personal.updateAppGroups(transform) } }
    }
    fun addGroup(name: String) = groups { it.add(java.util.UUID.randomUUID().toString(), name) }
    fun renameGroup(id: String, name: String) = groups { it.rename(id, name) }
    fun deleteGroup(id: String) = groups { it.delete(id) }
    fun moveGroup(id: String, delta: Int) = groups { it.move(id, delta) }
    fun setGroupHidden(id: String, hidden: Boolean) = groups { it.setHidden(id, hidden) }
    fun setShowAllTab(show: Boolean) = groups { it.copy(showAll = show) }
    fun setShowOtherTab(show: Boolean) = groups { it.copy(showOther = show) }
    fun setGroupMembers(id: String, packages: Set<String>) = groups { it.setMembers(id, packages) }
    fun notes(value: Boolean) { viewModelScope.launch { personal.setShowNotes(value) } }
    fun calendar(value: Boolean) { viewModelScope.launch { personal.setShowCalendar(value) } }
    fun shuffle(value: Boolean) { viewModelScope.launch { personal.setShuffleOnUnlock(value) } }
    val autoBackupFolder = personal.autoBackupFolder.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val lastAutoBackup = personal.lastAutoBackup.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    suspend fun setAutoBackupFolder(folder: String?) = personal.setAutoBackupFolder(folder)
    suspend fun export() = personal.exportBackup()
    suspend fun restore(json: String) = personal.importBackup(json)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeExtrasSetting(viewModel: PersonalSettingsViewModel = hiltViewModel()) {
    val notes by viewModel.showNotes.collectAsState()
    val calendar by viewModel.showCalendar.collectAsState()
    SettingsSwitch(
        label = "Calendar",
        checked = calendar,
        isTopOfGroup = true,
        onCheckedChange = viewModel::calendar
    )
    SettingsSwitch(
        label = "Notes & tasks",
        checked = notes,
        isBottomOfGroup = true,
        onCheckedChange = viewModel::notes
    )
}

/** Exam countdown and life clock: what Home counts down to. */
@Composable
fun GoalsSettings(viewModel: PersonalSettingsViewModel = hiltViewModel()) {
    val countdown by viewModel.countdown.collectAsState()
    val showCountdown by viewModel.showCountdown.collectAsState()
    var editCountdown by rememberSaveable { mutableStateOf(false) }
    val lifeProfile by viewModel.lifeProfile.collectAsState()
    val showLifeClock by viewModel.showLifeClock.collectAsState()
    var editLife by rememberSaveable { mutableStateOf(false) }

    SettingsSwitch(
        label = "Countdown on Home",
        checked = showCountdown && countdown != null,
        isTopOfGroup = true,
        onCheckedChange = { on -> if (on && countdown == null) editCountdown = true else viewModel.showCountdown(on) }
    )
    SettingsNavigationItem(
        label = countdown?.let { c ->
            val date = java.text.SimpleDateFormat(
                android.text.format.DateFormat.getBestDateTimePattern(java.util.Locale.getDefault(), "dMMM"),
                java.util.Locale.getDefault()
            ).format(Date(c.targetAt))
            if (c.label.isBlank()) "Countdown · $date" else "${c.label} · $date"
        } ?: "Set countdown date",
        diagonalArrow = false,
        onClick = { editCountdown = true }
    )
    SettingsSwitch(
        label = "Life clock on Home",
        checked = showLifeClock && lifeProfile != null,
        onCheckedChange = { on -> if (on && lifeProfile == null) editLife = true else viewModel.showLifeClock(on) }
    )
    SettingsNavigationItem(
        label = lifeProfile?.let { "Life clock · ${"%.1f".format(it.lifespanYears)} years" } ?: "Set up life clock",
        diagonalArrow = false,
        isBottomOfGroup = true,
        onClick = { editLife = true }
    )

    if (editCountdown) {
        CountdownSheet(
            current = countdown,
            onSave = viewModel::saveCountdown,
            onRemove = viewModel::removeCountdown,
            onDismiss = { editCountdown = false }
        )
    }
    if (editLife) {
        LifeClockSheet(
            current = lifeProfile,
            onSave = viewModel::saveLifeProfile,
            onRemove = viewModel::removeLifeProfile,
            onDismiss = { editLife = false }
        )
    }
}

/** Entry to the app-list groups editor. */
@Composable
fun AppGroupsSetting(
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    viewModel: PersonalSettingsViewModel = hiltViewModel()
) {
    val appGroups by viewModel.appGroups.collectAsState()
    var editGroups by rememberSaveable { mutableStateOf(false) }
    SettingsNavigationItem(
        label = when (appGroups.groups.size) {
            0 -> "App groups"
            1 -> "App groups · 1"
            else -> "App groups · ${appGroups.groups.size}"
        },
        diagonalArrow = false,
        isTopOfGroup = isTopOfGroup,
        isBottomOfGroup = isBottomOfGroup,
        onClick = { editGroups = true }
    )
    if (editGroups) {
        val apps by viewModel.apps.collectAsState(initial = emptyList())
        AppGroupsSheet(
            groups = appGroups,
            apps = apps,
            onAdd = viewModel::addGroup,
            onRename = viewModel::renameGroup,
            onDelete = viewModel::deleteGroup,
            onMove = viewModel::moveGroup,
            onSetHidden = viewModel::setGroupHidden,
            onShowAll = viewModel::setShowAllTab,
            onShowOther = viewModel::setShowOtherTab,
            onSetMembers = viewModel::setGroupMembers,
            onDismiss = { editGroups = false }
        )
    }
}

/** Focus mode and shuffling; sits under the "Pause before apps" entry in the Focus section. */
@Composable
fun FocusSettings(viewModel: PersonalSettingsViewModel = hiltViewModel()) {
    val shuffle by viewModel.shuffle.collectAsState()
    val focus by viewModel.focus.collectAsState(initial = null)
    var showFocus by rememberSaveable { mutableStateOf(false) }
    SettingsNavigationItem(
        label = if (focus == null) "Focus mode" else "Focus mode · On",
        diagonalArrow = false,
        onClick = { showFocus = true }
    )
    SettingsSwitch(
        label = "Shuffle favourites",
        checked = shuffle,
        isBottomOfGroup = true,
        onCheckedChange = viewModel::shuffle
    )
    if (showFocus) {
        FocusSheet(viewModel, onDismiss = { showFocus = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FocusSheet(viewModel: PersonalSettingsViewModel, onDismiss: () -> Unit) {
    val focus by viewModel.focus.collectAsState(initial = null)
    val apps by viewModel.apps.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var selected by remember { mutableStateOf(emptySet<String>()) }
    var duration by remember { mutableStateOf("25") }
    var error by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = { if (!busy) onDismiss() }) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 25.dp)) {
            SheetHeader(title = "Focus mode")
            val active = focus
            if (active != null) {
                Text(
                    "Ends at ${DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(active.endsAt))}",
                    style = MaterialTheme.typography.bodySmall
                )
                BottomSheetAction("End focus") {
                    if (!busy) scope.launch {
                        busy = true
                        try { viewModel.stopFocus(); onDismiss() }
                        catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
                        catch (_: Exception) { error = true }
                        finally { busy = false }
                    }
                }
            } else {
                Text("Choose apps to hide from Home and the app list during focus.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = duration,
                    onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) duration = it },
                    label = { Text("Minutes (1–180)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
                LazyColumn(Modifier.heightIn(max = 240.dp)) {
                    items(apps.distinctBy { it.packageName }, key = { it.packageName }) { app ->
                        val checked = app.packageName in selected
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).toggleable(checked, role = Role.Checkbox, onValueChange = {
                                selected = if (it) selected + app.packageName else selected - app.packageName
                            }).padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked, onCheckedChange = null)
                            Spacer(Modifier.width(12.dp))
                            Text(app.displayName, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                val minutes = duration.toIntOrNull()
                TextButton(
                    enabled = !busy && selected.isNotEmpty() && minutes != null && minutes in 1..180,
                    onClick = {
                        val length = minutes ?: return@TextButton
                        busy = true
                        scope.launch {
                            try { viewModel.startFocus(selected, length); onDismiss() }
                            catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
                            catch (_: Exception) { error = true }
                            finally { busy = false }
                        }
                    }
                ) { Text("Start focus") }
            }
            if (error) Text("Could not update Focus mode. Try again.", color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun BackupSettings(viewModel: PersonalSettingsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            busy = true
            message = runCatching {
                val backup = viewModel.export()
                withContext(Dispatchers.IO) { requireNotNull(context.contentResolver.openOutputStream(uri)).bufferedWriter().use { it.write(backup) } }
                "Backup saved. It contains your notes and app preferences; keep it private."
            }.getOrElse { "Could not save the backup." }
            busy = false
        }
    }
    val restore = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            runCatching {
                withContext(Dispatchers.IO) {
                    requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
                        val output = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var count = input.read(buffer)
                        while (count != -1) {
                            require(output.size() + count <= 1_000_000)
                            output.write(buffer, 0, count)
                            count = input.read(buffer)
                        }
                        output.toString("UTF-8")
                    }
                }
            }.onSuccess { pending = it }.onFailure { message = "Could not read this backup. Select an eightharsh JSON backup under 1 MB." }
            busy = false
        }
    }
    val autoFolder by viewModel.autoBackupFolder.collectAsState()
    val lastAuto by viewModel.lastAutoBackup.collectAsState()
    val pickFolder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            runCatching { viewModel.setAutoBackupFolder(uri.toString()) }
                .onFailure { message = "Could not back up to that folder. Pick a folder on this phone or one that syncs, like Drive." }
            busy = false
        }
    }
    SettingsSwitch(
        label = "Back up every week",
        checked = autoFolder != null,
        onCheckedChange = { on ->
            if (on) pickFolder.launch(null) else scope.launch { runCatching { viewModel.setAutoBackupFolder(null) } }
        },
        isTopOfGroup = true
    )
    Text(
        text = when {
            autoFolder == null -> "Saves a copy to a folder you choose. Pick one that syncs, like Drive, so it survives a lost phone."
            lastAuto != null -> "Last backup ${java.time.format.DateTimeFormatter.ofPattern("d MMM, HH:mm").format(java.time.Instant.ofEpochMilli(lastAuto!!).atZone(java.time.ZoneId.systemDefault()))}. Keeps the newest four in ${folderName(autoFolder!!)}."
            else -> "Backing up to ${folderName(autoFolder!!)}…"
        },
        style = com.eightharsh.eightharsh.core.ui.composables.SettingsType.summary,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp)
    )
    SettingsNavigationItem(label = if (busy) "Working…" else "Export settings & notes", diagonalArrow = false, onClick = { if (!busy) export.launch("eight-backup.json") })
    SettingsNavigationItem(label = "Restore settings & notes", diagonalArrow = false, isBottomOfGroup = true, onClick = { if (!busy) restore.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) })
    pending?.let { json -> AlertDialog(
        onDismissRequest = { if (!busy) pending = null },
        title = { Text("Restore backup?", style = MaterialTheme.typography.bodyMedium) },
        text = { Text("This replaces notes, favorites, hidden-app choices, and backed-up preferences. Usage history, widget bindings, and onboarding are kept on this device. Export your current setup first if you want to keep it.") },
        confirmButton = { TextButton(enabled = !busy, onClick = {
            busy = true
            scope.launch {
                message = runCatching { viewModel.restore(json); "Backup restored." }.getOrElse { "Backup could not be restored. Check that it is a valid eightharsh backup." }
                pending = null; busy = false
            }
        }) { Text("Restore") } },
        dismissButton = { TextButton(enabled = !busy, onClick = { pending = null }) { Text("Cancel") } }
    ) }
    message?.let { text -> AlertDialog(onDismissRequest = { message = null }, text = { Text(text) }, confirmButton = { TextButton(onClick = { message = null }) { Text("OK") } }) }
}

/** "Drive/eight" from a document-tree URI like content://…/tree/primary%3ADocuments%2Feight. */
private fun folderName(tree: String): String =
    android.net.Uri.decode(tree.substringAfterLast("/tree/")).substringAfter(":").ifBlank { "the chosen folder" }
