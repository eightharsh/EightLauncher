package com.eightharsh.eightharsh.feature.settings.mainpage

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import com.eightharsh.eightharsh.core.ui.composables.SheetHeader
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.domain.personal.LifeExpectancy
import com.eightharsh.eightharsh.core.domain.personal.LifeProfile
import com.eightharsh.eightharsh.core.domain.personal.Sex
import com.eightharsh.eightharsh.core.domain.personal.formatDaysLeft
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

private const val DAY_MILLIS = 86_400_000L

/** Bottom sheet for the life clock: date of birth, and a lifespan seeded from WHO data for country and sex. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeClockSheet(
    current: LifeProfile?,
    onSave: (LifeProfile) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val countryNames = rememberCountryNames()
    val defaultCountry = remember {
        runCatching { Locale.getDefault().isO3Country }.getOrDefault("").takeIf { it in countryNames }.orEmpty()
    }
    var birth by rememberSaveable { mutableStateOf(current?.birthEpochDay ?: LocalDate.of(2000, 1, 1).toEpochDay()) }
    var country by rememberSaveable { mutableStateOf(current?.countryIso3 ?: defaultCountry) }
    var sex by rememberSaveable { mutableStateOf(current?.sex ?: Sex.UNSPECIFIED) }
    val estimate = LifeExpectancy.lookup(country, sex) ?: LifeExpectancy.FALLBACK_YEARS
    var lifespan by rememberSaveable { mutableFloatStateOf(current?.lifespanYears ?: estimate) }
    var pickBirth by rememberSaveable { mutableStateOf(false) }
    var pickCountry by rememberSaveable { mutableStateOf(false) }

    // Changing country or sex resets the lifespan to the new WHO figure, so the default is always explained.
    fun reseed(newCountry: String, newSex: Sex) {
        country = newCountry
        sex = newSex
        lifespan = LifeExpectancy.lookup(newCountry, newSex) ?: LifeExpectancy.FALLBACK_YEARS
    }

    val profile = runCatching { LifeProfile(birth, country, sex, lifespan) }.getOrNull()
    val today = LocalDate.now().toEpochDay()

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 25.dp)) {
            SheetHeader(
                title = "Life clock",
                description = "Shows the days you have left on Home. Everything stays on this phone."
            )
            SheetLabel("Date of birth")
            OutlinedButton(onClick = { pickBirth = true }, modifier = Modifier.fillMaxWidth()) {
                Text(LocalDate.ofEpochDay(birth).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)))
            }
            SheetLabel("Country")
            OutlinedButton(onClick = { pickCountry = true }, modifier = Modifier.fillMaxWidth()) {
                Text(countryNames[country] ?: "Choose country")
            }
            SheetLabel("Sex")
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val options = listOf(Sex.MALE to "Male", Sex.FEMALE to "Female", Sex.UNSPECIFIED to "Not set")
                options.forEachIndexed { index, (value, text) ->
                    SegmentedButton(
                        selected = sex == value,
                        onClick = { reseed(country, value) },
                        shape = SegmentedButtonDefaults.itemShape(index, options.size)
                    ) { Text(text) }
                }
            }
            SheetLabel("Expected lifespan")
            LifespanStepper(lifespan = lifespan, onChange = { lifespan = it })
            Text(
                text = buildString {
                    append("WHO estimate")
                    countryNames[country]?.let { append(" for $it") }
                    append(": ${"%.1f".format(estimate)} years (${LifeExpectancy.SOURCE}). ")
                    append("This is life expectancy at birth; for adults the real figure is usually a little higher.")
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            profile?.let {
                Text(
                    text = (formatDaysLeft(it.daysLeft(today)) ?: "Past this lifespan") +
                        " · ${(it.fractionLived(today) * 100).roundToInt()}% lived",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
            Row(Modifier.fillMaxWidth()) {
                if (current != null) {
                    TextButton(onClick = { onRemove(); onDismiss() }) { Text("Remove") }
                }
                Spacer(Modifier.weight(1f))
                TextButton(enabled = profile != null, onClick = { profile?.let(onSave); onDismiss() }) { Text("Save") }
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (pickBirth) {
        BirthDatePicker(
            initialEpochDay = birth,
            onPicked = { birth = it; pickBirth = false },
            onDismiss = { pickBirth = false }
        )
    }
    if (pickCountry) {
        CountryPicker(
            names = countryNames,
            onPicked = { reseed(it, sex); pickCountry = false },
            onDismiss = { pickCountry = false }
        )
    }
}

@Composable
private fun SheetLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun LifespanStepper(lifespan: Float, onChange: (Float) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedButton(enabled = lifespan > 31f, onClick = { onChange((lifespan - 1f).coerceAtLeast(30f)) }) { Text("−1") }
        Text("${"%.1f".format(lifespan)} years", style = MaterialTheme.typography.bodyLarge)
        OutlinedButton(
            enabled = lifespan < LifeProfile.MAX_LIFESPAN_YEARS - 1f,
            onClick = { onChange((lifespan + 1f).coerceAtMost(LifeProfile.MAX_LIFESPAN_YEARS)) }
        ) { Text("+1") }
    }
}

/** ISO alpha-3 code to localized country name, limited to countries the WHO table covers. */
@Composable
private fun rememberCountryNames(): Map<String, String> = remember {
    Locale.getISOCountries().mapNotNull { code ->
        val locale = Locale("", code)
        runCatching { locale.isO3Country to locale.displayCountry }.getOrNull()
    }.filter { (iso3, _) -> iso3 in LifeExpectancy.countries }.toMap()
}

@Composable
private fun CountryPicker(names: Map<String, String>, onPicked: (String) -> Unit, onDismiss: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    val sorted = remember(names) { names.entries.sortedBy { it.value } }
    val shown = sorted.filter { it.value.contains(query.trim(), ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Country", style = MaterialTheme.typography.bodyMedium) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(Modifier.heightIn(max = 360.dp).padding(top = 8.dp)) {
                    items(shown, key = { it.key }) { (code, name) ->
                        Text(
                            name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onPicked(code) }.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDatePicker(initialEpochDay: Long, onPicked: (Long) -> Unit, onDismiss: () -> Unit) {
    val today = remember { LocalDate.now().toEpochDay() }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = LocalDate.ofEpochDay(initialEpochDay).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        yearRange = 1900..LocalDate.now().year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis / DAY_MILLIS in LifeProfile.MIN_BIRTH_EPOCH_DAY..today
            override fun isSelectableYear(year: Int) = year in 1900..LocalDate.now().year
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { state.selectedDateMillis?.let { onPicked(it / DAY_MILLIS) } ?: onDismiss() }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        // Stock type scale: the launcher's display font is too wide for the picker's fixed headline.
        MaterialTheme(typography = Typography()) { DatePicker(state = state) }
    }
}
