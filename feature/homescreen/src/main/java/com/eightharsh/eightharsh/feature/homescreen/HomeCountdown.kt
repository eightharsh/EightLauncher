package com.eightharsh.eightharsh.feature.homescreen

import com.eightharsh.eightharsh.core.theme.EightAlpha
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.eightharsh.eightharsh.core.domain.personal.Countdown
import com.eightharsh.eightharsh.core.domain.personal.formatRemaining
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.utils.escapeShadow
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val MINUTE_MILLIS = 60_000L

/**
 * A quiet, status-bar-style countdown for the top-right corner of Home.
 * The small label sits above the remaining time; tapping swaps the remaining time for the exact date.
 */
@Composable
fun HomeCountdown(
    countdown: Countdown,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    shadow: Boolean = false,
) {
    val now by produceState(System.currentTimeMillis(), countdown.targetAt) {
        while (true) {
            value = System.currentTimeMillis()
            // Wake on the next minute boundary so it changes together with the clock.
            delay(MINUTE_MILLIS - value % MINUTE_MILLIS)
        }
    }
    var showDate by rememberSaveable { mutableStateOf(false) }
    val is24Hour = android.text.format.DateFormat.is24HourFormat(LocalContext.current)
    val dateFormat = remember(is24Hour) {
        SimpleDateFormat(if (is24Hour) "EEE d MMM · HH:mm" else "EEE d MMM · h:mm a", Locale.getDefault())
    }
    val remaining = formatRemaining(countdown.targetAt - now)
    val dateText = dateFormat.format(Date(countdown.targetAt))
    val label = countdown.label.ifBlank { "Countdown" }
    val valueText = when {
        showDate -> dateText
        remaining == null -> "Done"
        else -> "$remaining left"
    }
    val textShadow = escapeShadow(MaterialTheme.colorScheme.scrim, shadow)

    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                showDate = !showDate
            }
            .semantics(mergeDescendants = true) {
                contentDescription = if (remaining == null) "$label, done" else "$label, $remaining left, $dateText"
            }
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelMedium.copy(shadow = textShadow),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.alpha(EightAlpha.SECONDARY)
        )
        AnimatedContent(
            targetState = valueText,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "countdown-value"
        ) { text ->
            Text(
                text = text,
                color = color,
                style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
                fontWeight = FontWeight.W600,
                textAlign = TextAlign.End,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.alpha(if (remaining == null && !showDate) EightAlpha.SECONDARY else 1f)
            )
        }
    }
}

@Preview
@Composable
private fun HomeCountdownPreview() {
    EscapeThemePreview {
        HomeCountdown(Countdown("Trip", System.currentTimeMillis() + 3 * 86_400_000L + 4 * 3_600_000L))
    }
}
