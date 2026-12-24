package com.eightharsh.eightharsh.core.ui.composables

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.eightharsh.eightharsh.core.theme.EightMotion
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eightharsh.eightharsh.core.theme.EightAlpha
import com.eightharsh.eightharsh.core.ui.R
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview

/*
 * Settings rows in eight's own style: plain text on the background, like Home. No cards, no fills; the
 * section labels (EscapeSubhead) do the grouping. isTopOfGroup / isBottomOfGroup are kept so callers
 * don't change, but no longer affect the look.
 */

/** The pressed highlight of a row has rounded corners, never a sharp rectangle. */
val SettingsRowShape = RoundedCornerShape(16.dp)

/** Horizontal inset shared by every row, so labels line up with the section labels above them. */
internal val SettingsRowInset = 20.dp

/**
 * Settings type: smaller and calmer than Home's large type, close to the phone's own Settings, so a page
 * of options reads as a list rather than a wall of big words.
 */
object SettingsType {
    val title @Composable get() = MaterialTheme.typography.bodyMedium.copy(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium)
    val label @Composable get() = MaterialTheme.typography.bodyMedium.copy(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.Medium)
    val summary @Composable get() = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp, lineHeight = 20.sp)
}

/** A hairline above a group, inset to line up with the text (used between groups, not between rows). */
@Composable
fun Modifier.settingsDivider(): Modifier {
    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    return drawBehind {
        val inset = SettingsRowInset.toPx()
        drawLine(color, Offset(inset, 0f), Offset(size.width - inset, 0f), strokeWidth = 1.dp.toPx())
    }
}

@Composable
internal fun SettingsRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .clip(SettingsRowShape)
            .then(modifier)
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .padding(horizontal = SettingsRowInset, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
internal fun RowScope.SettingsLabel(
    text: String,
    fontFamily: FontFamily? = null,
    singleLine: Boolean = false,
    bold: Boolean = false
) {
    Text(
        text = text,
        modifier = Modifier
            .weight(1f)
            .padding(end = 16.dp),
        style = SettingsType.label,
        color = MaterialTheme.colorScheme.onSurface,
        fontFamily = fontFamily,
        fontWeight = if (bold) FontWeight.SemiBold else null,
        maxLines = if (singleLine) 1 else Int.MAX_VALUE,
        overflow = TextOverflow.Ellipsis
    )
}

/** A setting that is on or off; tap the row to change it. */
@Composable
fun SettingsSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false
) {
    // Text only, like Home: the state is a word ("On" / "Off") rather than a switch graphic; the whole row toggles
    val emphasis by animateFloatAsState(if (checked) 1f else 0f, tween(EightMotion.QUICK), label = "switch")
    // A light tick on every change, so tapping a word feels as definite as flipping a switch.
    // Goes through the view, so it follows the "Vibration on touch" setting.
    val haptics = LocalHapticFeedback.current
    SettingsRow(Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = { on ->
        haptics.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
        onCheckedChange(on)
    })) {
        SettingsLabel(label)
        Text(
            text = if (checked) "On" else "Off",
            style = SettingsType.label,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.alpha(EightAlpha.MUTED + (1f - EightAlpha.MUTED) * emphasis)
        )
    }
}

/**
 * A row that opens something.
 *
 * @param diagonalArrow true when it leaves eight (system settings, a web page)
 * @param replaceIconWhichCheck show a tick instead of the arrow
 */
@Composable
fun SettingsNavigationItem(
    label: String,
    diagonalArrow: Boolean?,
    replaceIconWhichCheck: Boolean = false,
    onClick: () -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    summary: String? = null
) {
    SettingsRow(Modifier.clickable(onClick = onClick)) {
        if (summary == null) SettingsLabel(label) else Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(label, style = SettingsType.label, color = MaterialTheme.colorScheme.onSurface)
            // The current value, like the phone's Settings ("Vivid", "120 Hz")
            Text(summary, style = SettingsType.summary, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
        }
        if (replaceIconWhichCheck) Icon(Icons.Rounded.Check, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
    }
}

/** A plain choice row (fonts, lists). Selected rows are bold with a tick; disabled rows fade. */
@Composable
fun SettingsButton(
    modifier: Modifier = Modifier,
    label: String,
    onClick: () -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    fontFamily: FontFamily? = MaterialTheme.typography.bodyMedium.fontFamily,
    isDisabled: Boolean = false,
    useAutoResize: Boolean = true,
    isSelected: Boolean = false
) {
    SettingsRow(
        modifier
            .clickable(onClick = onClick, enabled = !isDisabled)
            .alpha(if (isDisabled) EightAlpha.FADED else 1f)
    ) {
        SettingsLabel(label, fontFamily = fontFamily, singleLine = true, bold = isSelected)
        if (isSelected) Icon(Icons.Rounded.Check, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
    }
}

/** A row that can be swiped left to delete. */
@Composable
fun SettingsSwipeableButton(
    label: String,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    fontFamily: FontFamily? = MaterialTheme.typography.bodyMedium.fontFamily,
    deleteIconContentDescription: String
) {
    val dismissState = rememberSwipeToDismissBoxState(positionalThreshold = { it * 0.5f })

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) onDeleteClick()
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = SettingsRowInset),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, deleteIconContentDescription, tint = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
    ) {
        SettingsRow(
            Modifier
                .background(MaterialTheme.colorScheme.background)
                .clickable(onClick = onClick)
        ) {
            SettingsLabel(label, fontFamily = fontFamily, singleLine = true)
        }
    }
}

/**
 * A category on the main Settings page: its name, and a short line saying what's inside, so you can find
 * a setting without opening every page.
 */
@Composable
fun SettingsCategoryItem(
    title: String,
    summary: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(SettingsRowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = SettingsRowInset, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.width(20.dp))
        }
        Column(
            Modifier
                .weight(1f)
                .padding(end = 16.dp)
        ) {
            Text(
                text = title,
                style = SettingsType.title,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = summary,
                style = SettingsType.summary,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

/** A line between groups of rows (the main Settings page), like the phone's own Settings. */
@Composable
fun SettingsGroupDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .height(1.dp)
            .settingsDivider()
    )
}

/** Spacer 30.dp height */
@Composable
fun SettingsSpacer() {
    Spacer(modifier = Modifier.height(30.dp))
}

/** Spacer 10.dp height */
@Composable
fun SettingsSmallSpacer() {
    Spacer(modifier = Modifier.height(10.dp))
}

/** A quiet notice at the top of Settings, in the same type as everything else rather than a coloured banner. */
@Composable
fun NotDefaultLauncher(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(SettingsRowShape)
            .clickable(onClick = onClick)
            .padding(horizontal = SettingsRowInset, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = stringResource(R.string.escape_not_default),
                style = SettingsType.label,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.exiting_apps_will_take_you_home),
                style = SettingsType.summary,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Preview
@Composable
fun PrevNotDefaultLauncher() {
    EscapeThemePreview {
        NotDefaultLauncher(onClick = {})
    }
}
