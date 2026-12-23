package com.eightharsh.eightharsh.feature.homescreen

import com.eightharsh.eightharsh.core.theme.EightAlpha
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.domain.personal.LifeProfile
import com.eightharsh.eightharsh.core.domain.personal.Sex
import com.eightharsh.eightharsh.core.domain.personal.formatDaysLeft
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.utils.escapeShadow
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.roundToInt

private const val HOUR_MILLIS = 3_600_000L

/**
 * Days of life left, with a thin line showing how much has been lived.
 * Tapping swaps the days for the percentage lived.
 */
@Composable
fun HomeLifeClock(
    profile: LifeProfile,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    shadow: Boolean = false,
) {
    // Days change at midnight; an hourly check is plenty and catches midnight.
    val today by produceState(LocalDate.now().toEpochDay()) {
        while (true) {
            value = LocalDate.now().toEpochDay()
            delay(HOUR_MILLIS)
        }
    }
    var showPercent by rememberSaveable { mutableStateOf(false) }
    val days = formatDaysLeft(profile.daysLeft(today))
    val lived = profile.fractionLived(today)
    val percent = "${(lived * 100).roundToInt()}% lived"
    val valueText = when {
        showPercent -> percent
        days == null -> "Bonus time"
        else -> days
    }
    val textShadow = escapeShadow(MaterialTheme.colorScheme.scrim, shadow)

    Column(
        horizontalAlignment = Alignment.End,
        modifier = modifier
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                showPercent = !showPercent
            }
            .semantics(mergeDescendants = true) {
                contentDescription = "Life clock: ${days ?: "past expected lifespan"}, $percent"
            }
    ) {
        Text(
            text = "Life",
            color = color,
            style = MaterialTheme.typography.labelMedium.copy(shadow = textShadow),
            modifier = Modifier.alpha(EightAlpha.SECONDARY)
        )
        AnimatedContent(
            targetState = valueText,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "life-value"
        ) { text ->
            Text(
                text = text,
                color = color,
                style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
                fontWeight = FontWeight.W600,
                textAlign = TextAlign.End,
                maxLines = 1,
                softWrap = false,
            )
        }
        Spacer(Modifier.height(4.dp))
        LivedLine(fraction = lived, color = color)
    }
}

/** A 2dp track; the filled part is time already lived. */
@Composable
private fun LivedLine(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .width(72.dp)
            .height(2.dp)
            .clip(RoundedCornerShape(1.dp))
            .background(color.copy(alpha = EightAlpha.TRACK))
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction)
                .background(color.copy(alpha = EightAlpha.SOFT))
        )
    }
}

@Preview
@Composable
private fun HomeLifeClockPreview() {
    EscapeThemePreview {
        HomeLifeClock(LifeProfile(LocalDate.of(2000, 1, 1).toEpochDay(), "IND", Sex.MALE, 80f))
    }
}
