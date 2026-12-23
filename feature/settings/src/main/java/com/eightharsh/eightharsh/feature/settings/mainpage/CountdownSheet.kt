package com.eightharsh.eightharsh.feature.settings.mainpage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.Typography
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.domain.personal.COUNTDOWN_LABEL_MAX_LENGTH
import com.eightharsh.eightharsh.core.domain.personal.Countdown
import com.eightharsh.eightharsh.core.domain.personal.formatRemaining
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** Bottom sheet for choosing what Home counts down to: a short label plus a date and time. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountdownSheet(
    current: Countdown?,
    onSave: (Countdown) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val zone = ZoneId.systemDefault()
    val initial = remember(current) {
        current?.let { Instant.ofEpochMilli(it.targetAt).atZone(zone).toLocalDateTime() }
            ?: LocalDate.now().plusDays(7).atTime(9, 0)
    }
    var label by rememberSaveable { mutableStateOf(current?.label.orEmpty()) }
    var date by rememberSaveable { mutableStateOf(initial.toLocalDate().toEpochDay()) }
    var minuteOfDay by rememberSaveable { mutableStateOf(initial.hour * 60 + initial.minute) }
    var pickDate by rememberSaveable { mutableStateOf(false) }
    var pickTime by rememberSaveable { mutableStateOf(false) }

    val target = LocalDateTime.of(LocalDate.ofEpochDay(date), LocalTime.of(minuteOfDay / 60, minuteOfDay % 60))
    val targetMillis = target.atZone(zone).toInstant().toEpochMilli()
    val remaining = formatRemaining(targetMillis - System.currentTimeMillis())

    ModalBottomSheet(onDismissRequest = onDismiss) {
        // Taken inside the sheet: it is its own window, with its own focus and keyboard
        val focusManager = LocalFocusManager.current
        val keyboard = LocalSoftwareKeyboardController.current
        Column(Modifier.fillMaxWidth().padding(horizontal = 25.dp)) {
            Text("Countdown", style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Text(
                "Shown in the top-right corner of Home. Tap it there to see the exact date.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedTextField(
                value = label,
                onValueChange = { if (it.length <= COUNTDOWN_LABEL_MAX_LENGTH) label = it },
                label = { Text("Label, e.g. Exam, Trip") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            )
            Row(Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { focusManager.clearFocus(); keyboard?.hide(); pickDate = true }, modifier = Modifier.weight(1f)) {
                    Text(target.toLocalDate().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)))
                }
                Spacer(Modifier.padding(4.dp))
                OutlinedButton(onClick = { focusManager.clearFocus(); keyboard?.hide(); pickTime = true }, modifier = Modifier.weight(1f)) {
                    Text(target.toLocalTime().format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)))
                }
            }
            Text(
                text = remaining?.let { "$it left" } ?: "Pick a time in the future.",
                style = MaterialTheme.typography.bodySmall,
                color = if (remaining == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Row(Modifier.fillMaxWidth()) {
                if (current != null) {
                    TextButton(onClick = { onRemove(); onDismiss() }) { Text("Remove") }
                }
                Spacer(Modifier.weight(1f))
                TextButton(
                    enabled = remaining != null,
                    onClick = { onSave(Countdown(label.trim(), targetMillis)); onDismiss() }
                ) { Text("Save") }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (pickDate) {
        CountdownDatePicker(
            initialEpochDay = date,
            onPicked = { date = it; pickDate = false },
            onDismiss = { pickDate = false }
        )
    }
    if (pickTime) {
        CountdownTimePicker(
            initialMinuteOfDay = minuteOfDay,
            onPicked = { minuteOfDay = it; pickTime = false },
            onDismiss = { pickTime = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountdownDatePicker(initialEpochDay: Long, onPicked: (Long) -> Unit, onDismiss: () -> Unit) {
    val today = remember { LocalDate.now().toEpochDay() }
    // DatePicker works in UTC midnights, so convert through epoch days to avoid time-zone drift.
    val state = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.ofEpochDay(initialEpochDay).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis / 86_400_000L >= today
            override fun isSelectableYear(year: Int) = year in LocalDate.now().year..2099
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.selectedDateMillis?.let { onPicked(it / 86_400_000L) } ?: onDismiss() }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        // The launcher's display font is too wide for the picker's fixed headline; use the stock type scale here.
        MaterialTheme(typography = Typography()) { DatePicker(state = state) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountdownTimePicker(initialMinuteOfDay: Int, onPicked: (Int) -> Unit, onDismiss: () -> Unit) {
    val is24Hour = android.text.format.DateFormat.is24HourFormat(LocalContext.current)
    val state = rememberTimePickerState(initialMinuteOfDay / 60, initialMinuteOfDay % 60, is24Hour)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onPicked(state.hour * 60 + state.minute) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = { MaterialTheme(typography = Typography()) { TimePicker(state = state) } }
    )
}
