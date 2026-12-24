package com.eightharsh.eightharsh.core.ui.composables

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EightAlpha
import com.eightharsh.eightharsh.core.theme.EightMotion

/**
 * A label with a few word choices, eight style: the chosen word is bold with a short line under it
 * (like today in the calendar); the others are quieter. Replaces Material segmented buttons.
 */
@Composable
fun SettingsSingleChoiceSegmentedButtons(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    enabled: Boolean = true
) {
    val haptics = LocalHapticFeedback.current
    LabelAndChoices(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .alpha(if (enabled) 1f else EightAlpha.FADED)
            .padding(horizontal = SettingsRowInset, vertical = 4.dp),
        label = {
            if (label.isNotEmpty()) Text(
                text = label,
                style = com.eightharsh.eightharsh.core.ui.composables.SettingsType.label,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    ) {
        Row(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                val emphasis by animateFloatAsState(
                    targetValue = if (selected) 1f else 0f,
                    animationSpec = tween(EightMotion.QUICK),
                    label = "choice"
                )
                Column(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .selectable(selected = selected, enabled = enabled, role = Role.RadioButton) {
                            if (!selected) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onSelectedIndexChange(index)
                        }
                        .padding(horizontal = ChoicePadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = option,
                        style = com.eightharsh.eightharsh.core.ui.composables.SettingsType.label,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.alpha(EightAlpha.MUTED + (1f - EightAlpha.MUTED) * emphasis)
                    )
                    Box(
                        Modifier
                            .padding(top = 4.dp)
                            .width(14.dp)
                            .height(2.dp)
                            .graphicsLayer { alpha = emphasis }
                            .background(MaterialTheme.colorScheme.onSurface)
                    )
                }
            }
        }
    }
}

/**
 * Label on the left and choices on the right when they fit on one line; otherwise the choices go under
 * the label (lined up with its first letter) instead of squeezing the label into several lines.
 */
@Composable
private fun LabelAndChoices(
    modifier: Modifier,
    label: @Composable () -> Unit,
    choices: @Composable () -> Unit
) {
    val choiceInset = with(LocalDensity.current) { ChoicePadding.roundToPx() }
    Layout(contents = listOf(label, choices), modifier = modifier) { (labelM, choicesM), c ->
        val loose = c.copy(minWidth = 0, minHeight = 0)
        val choice = choicesM.first().measure(loose)
        val labelWidth = labelM.firstOrNull()?.maxIntrinsicWidth(c.maxHeight) ?: 0
        val gap = 16.dp.roundToPx()
        if (labelM.isEmpty() || labelWidth + gap + choice.width <= c.maxWidth) {
            val text = labelM.firstOrNull()?.measure(loose.copy(maxWidth = (c.maxWidth - choice.width - gap).coerceAtLeast(0)))
            val height = maxOf(c.minHeight, choice.height, text?.height ?: 0)
            layout(c.maxWidth, height) {
                text?.placeRelative(0, (height - text.height) / 2)
                // Without a label the choices start at the edge, with the first word lined up with labels above
                val x = if (text == null) -choiceInset else c.maxWidth - choice.width + choiceInset
                choice.placeRelative(x, (height - choice.height) / 2)
            }
        } else {
            val text = labelM.first().measure(loose)
            val top = 12.dp.roundToPx()
            layout(c.maxWidth, top + text.height + choice.height) {
                text.placeRelative(0, top)
                choice.placeRelative(-choiceInset, top + text.height)
            }
        }
    }
}

private val ChoicePadding = 10.dp

/** A label, a slider and a reset button. */
@Composable
fun SettingsSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    resetButtonContentDescription: String
) {
    SettingsRow(modifier) {
        SettingsLabel(label)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.weight(1.5f)
        )
        IconButton(onClick = onReset) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = resetButtonContentDescription,
                modifier = Modifier
                    .size(20.dp)
                    .alpha(EightAlpha.SECONDARY),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
