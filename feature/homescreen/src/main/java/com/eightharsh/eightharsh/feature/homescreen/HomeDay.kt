package com.eightharsh.eightharsh.feature.homescreen

import androidx.compose.foundation.layout.offset
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eightharsh.eightharsh.core.theme.EightAlpha
import com.eightharsh.eightharsh.core.ui.utils.pressDim
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/**
 * The "Day" clock style: today's weekday as one large word with a full stop ("Thu."), and a single quiet
 * line under it with the time, the date, the battery and, if shown, today's screen time ("12:30 • 24 Dec • 92%").
 * Tap the day for the calendar, the line for the clock.
 */
@Composable
fun HomeDay(
    today: LocalDate,
    hour: Int,
    minute: Int,
    isPm: Boolean,
    twelveHour: Boolean,
    showDate: Boolean,
    /** Today's screen time ("2h 10m"), shown at the end of the line when that setting is on. */
    screenTime: String?,
    alignment: Alignment.Horizontal,
    color: Color,
    onDayClick: () -> Unit,
    onTimeClick: () -> Unit
) {
    val locale = Locale.getDefault()
    val day = today.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).removeSuffix(".") + "."
    val battery = rememberBatteryPercent()
    val time = "%d:%02d".format(hour, minute) + if (twelveHour) (if (isPm) " pm" else " am") else ""
    val date = "${today.dayOfMonth} ${today.month.getDisplayName(TextStyle.SHORT, locale)}"
    val parts = listOfNotNull(time, date.takeIf { showDate }, battery?.let { "$it%" }, screenTime)
    // Jost's bullet is tiny; draw the separators a size up and bold so they read as clear dots
    val info = buildAnnotatedString {
        parts.forEachIndexed { i, part ->
            if (i > 0) withStyle(SpanStyle(fontWeight = FontWeight.Black, fontSize = 22.sp)) { append(" · ") }
            append(part)
        }
    }

    Column(horizontalAlignment = alignment) {
        Text(
            text = day,
            color = color,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 96.sp,
                lineHeight = 100.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-2).sp
            ),
            modifier = Modifier
                .pressDim(onClickLabel = "Open calendar", onClick = onDayClick)
                .semantics {
                    heading()
                    contentDescription = today.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
                }
        )
        Row(
            Modifier
                .padding(start = 4.dp)
                // Tucked right under the word, like a subtitle
                .offset(y = (-8).dp)
                .pressDim(onClickLabel = "Open clock", onClick = onTimeClick)
                .clearAndSetSemantics {
                    contentDescription = listOfNotNull(
                        "Time $time",
                        today.toString().takeIf { showDate }?.let { date },
                        battery?.let { "battery $it percent" },
                        screenTime?.let { "screen time today $it" }
                    ).joinToString(", ")
                }
        ) {
            Text(
                text = info,
                color = color,
                // Readable, not a whisper: the line is the information, the word above is the mood
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 18.sp, lineHeight = 24.sp),
                fontWeight = FontWeight.Medium,
                modifier = Modifier.alpha(0.8f)
            )
        }
    }
}

/** Battery level in percent, kept up to date from the system's battery broadcast (no permission needed). */
@Composable
private fun rememberBatteryPercent(): Int? {
    val context = LocalContext.current
    var percent by remember { mutableIntStateOf(-1) }
    DisposableEffect(context) {
        fun read(intent: Intent?) {
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level >= 0 && scale > 0) percent = level * 100 / scale
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) = read(intent)
        }
        // Sticky broadcast: the current level comes back straight away
        read(context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED)))
        onDispose { context.unregisterReceiver(receiver) }
    }
    return percent.takeIf { it >= 0 }
}
