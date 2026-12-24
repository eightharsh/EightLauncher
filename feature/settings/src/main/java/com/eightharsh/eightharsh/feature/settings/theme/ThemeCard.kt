package com.eightharsh.eightharsh.feature.settings.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.colours.AppColourScheme
import com.eightharsh.eightharsh.core.theme.colours.resolveColorScheme
import com.eightharsh.eightharsh.core.ui.utils.nameRes
import com.eightharsh.eightharsh.core.ui.composables.settingsDivider

/**
 * One theme as a plain row: a small dot showing the theme's background with its text colour inside, the
 * name, and a tick when chosen. The page itself already shows the theme, so no big coloured tiles.
 */
@Composable
fun ThemeCard(
    scheme: AppColourScheme,
    isSelected: Boolean,
    modifier: Modifier,
    label: String = stringResource(scheme.nameRes()),
    onClick: (AppColourScheme) -> Unit,
    isTopOfGroup: Boolean = false,
    isBottomOfGroup: Boolean = false,
    isDark: Boolean = true
) {
    val context = LocalContext.current
    val colors = remember(scheme, isDark) { scheme.resolveColorScheme(context, isDark) }
    val background = if (scheme == AppColourScheme.SYSTEM) colors.background
        else if (isDark && scheme != AppColourScheme.PAPER_INK) androidx.compose.ui.graphics.Color(0xFF242628) else colors.background

    Row(
        modifier = modifier
            .settingsDivider()
            .heightIn(min = 56.dp)
            .selectable(selected = isSelected, role = Role.RadioButton) { onClick(scheme) }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(background)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(colors.primary))
        }
        Text(
            text = label,
            style = com.eightharsh.eightharsh.core.ui.composables.SettingsType.label,
            fontWeight = if (isSelected) FontWeight.SemiBold else null,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        )
        if (isSelected) Icon(Icons.Rounded.Check, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
    }
}
