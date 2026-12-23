package com.eightharsh.eightharsh.feature.homescreen

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import com.eightharsh.eightharsh.core.domain.personal.monthWeeks
import com.eightharsh.eightharsh.core.domain.personal.weekdays
import com.eightharsh.eightharsh.core.theme.EightAlpha
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.utils.escapeShadow
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle as DayTextStyle
import java.time.temporal.WeekFields
import java.util.Locale

private val CellWidth = 36.dp
private val CellHeight = 34.dp

// Day numbers sit centred in their cells; nudging the grid by this much lines the outer digits up
// with the app names above and below it.
private val EdgeNudge = 10.dp

private const val UPCOMING_ALPHA = 0.75f
private const val PAST_ALPHA = 0.35f

/**
 * This month as a quiet text grid. Days already gone fade back, today is bold with a short line under it
 * (the same line as the selected tab and the life clock), and [markedDay] — the countdown's day — gets a dot.
 * It follows [today], so it moves on by itself at midnight and turns to the next month on the 1st.
 */
@Composable
fun HomeCalendar(
    today: LocalDate,
    markedDay: LocalDate?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Long-press does what it does anywhere else on Home (opens Settings), instead of opening the calendar
    onLongClick: () -> Unit = {},
    alignment: Alignment.Horizontal = Alignment.Start,
    color: Color = MaterialTheme.colorScheme.primary,
    shadow: Boolean = false,
) {
    val locale = Locale.getDefault()
    val month = YearMonth.from(today)
    val firstDay = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val weeks = remember(month, firstDay) { monthWeeks(month, firstDay) }
    val title = remember(month, locale) { month.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale)) }
    val spoken = remember(today, locale) { "Calendar, today is " + today.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)) }
    // Cells grow with the system text size so large text never crowds, but seven always fit the screen
    val fontScale = LocalDensity.current.fontScale
    val maxCell = (LocalConfiguration.current.screenWidthDp.dp - 60.dp) / 7
    val cellWidth = minOf(CellWidth * fontScale, maxCell)
    val cellHeight = CellHeight * fontScale
    val textShadow = escapeShadow(MaterialTheme.colorScheme.scrim, shadow)
    val dayStyle = MaterialTheme.typography.labelLarge.copy(shadow = textShadow)

    val nudge = when (alignment) {
        Alignment.Start -> -EdgeNudge
        Alignment.End -> EdgeNudge
        else -> 0.dp
    }
    Column(
        horizontalAlignment = alignment,
        modifier = modifier
            .combinedClickable(onClickLabel = "Open calendar", onClick = onClick, onLongClick = onLongClick)
            .clearAndSetSemantics { contentDescription = spoken }
            .padding(vertical = 8.dp)
            .offset(x = nudge)
    ) {
        // The title lines up with the app names exactly, so it undoes the grid's nudge
        Text(
            text = title,
            color = color,
            style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
            modifier = Modifier
                .offset(x = -nudge)
                .padding(bottom = 6.dp)
                .alpha(EightAlpha.SECONDARY)
        )
        Row {
            weekdays(firstDay).forEach { day ->
                Text(
                    text = day.getDisplayName(DayTextStyle.NARROW, locale),
                    color = color,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall.copy(shadow = textShadow),
                    modifier = Modifier
                        .width(cellWidth)
                        .alpha(EightAlpha.MUTED)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        weeks.forEach { week ->
            Row {
                week.forEach { date ->
                    Box(Modifier.size(cellWidth, cellHeight), contentAlignment = Alignment.Center) {
                        if (date != null) {
                            DayCell(
                                day = date.dayOfMonth,
                                isToday = date == today,
                                isPast = date < today,
                                isMarked = date == markedDay,
                                color = color,
                                style = dayStyle
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    isToday: Boolean,
    isPast: Boolean,
    isMarked: Boolean,
    color: Color,
    style: androidx.compose.ui.text.TextStyle,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(
            text = day.toString(),
            color = color,
            style = style,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            // Only today is at full strength, so the countdown stays the boldest thing on Home
            modifier = Modifier.alpha(
                when {
                    isToday -> 1f
                    isPast -> PAST_ALPHA
                    else -> UPCOMING_ALPHA
                }
            )
        )
        // Today gets the short line; the marked day gets a dot (today's line wins if they coincide)
        when {
            isToday -> Box(
                Modifier
                    .padding(top = 2.dp)
                    .size(width = 12.dp, height = 2.dp)
                    .background(color, RoundedCornerShape(1.dp))
            )
            isMarked -> Box(
                Modifier
                    .padding(top = 2.dp)
                    .size(4.dp)
                    .background(color, CircleShape)
            )
            else -> Spacer(Modifier.height(4.dp))
        }
    }
}

@Preview
@Composable
private fun HomeCalendarPreview() {
    EscapeThemePreview {
        HomeCalendar(
            today = LocalDate.of(2026, 12, 24),
            markedDay = LocalDate.of(2026, 12, 31),
            onClick = {}
        )
    }
}
