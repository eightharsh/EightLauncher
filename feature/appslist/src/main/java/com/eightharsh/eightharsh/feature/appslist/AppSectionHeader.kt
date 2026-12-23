package com.eightharsh.eightharsh.feature.appslist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.utils.escapeShadow

/** A quiet, tappable group title in the app list; the chevron turns when the group is closed. */
@Composable
fun AppSectionHeader(
    name: String,
    count: Int,
    collapsed: Boolean,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    shadow: Boolean = false,
    onClick: () -> Unit,
) {
    val rotation by animateFloatAsState(if (collapsed) -90f else 0f, label = "section-chevron")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { stateDescription = if (collapsed) "Closed" else "Open" }
            .padding(top = 20.dp, bottom = 4.dp)
            .alpha(0.6f)
    ) {
        Text(
            text = name,
            color = color,
            style = MaterialTheme.typography.bodyMedium.copy(shadow = escapeShadow(MaterialTheme.colorScheme.scrim, shadow)),
            fontWeight = FontWeight.W600,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = count.toString(),
            color = color,
            style = MaterialTheme.typography.labelMedium,
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp).rotate(rotation)
        )
    }
}

@Preview
@Composable
private fun AppSectionHeaderPreview() {
    EscapeThemePreview {
        AppSectionHeader(name = "Social", count = 6, collapsed = true, onClick = {})
    }
}
