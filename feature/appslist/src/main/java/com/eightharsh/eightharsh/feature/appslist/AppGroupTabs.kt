package com.eightharsh.eightharsh.feature.appslist

import com.eightharsh.eightharsh.core.ui.utils.pressDim
import androidx.compose.animation.core.tween
import com.eightharsh.eightharsh.core.theme.EightMotion
import com.eightharsh.eightharsh.core.theme.EightAlpha
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.utils.escapeShadow

/**
 * Plain-text tabs above the app list: "All  Study  Shopping  Other".
 * The selected one is bright with a short line under it, like the life clock's; the rest are faded.
 */
@Composable
fun AppGroupTabs(
    tabs: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    shadow: Boolean = false,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(top = 4.dp, bottom = 10.dp)
    ) {
        tabs.forEach { (id, name) ->
            val selected = id == selectedId
            val alpha by animateFloatAsState(if (selected) 1f else EightAlpha.MUTED, tween(EightMotion.QUICK), label = "tabAlpha")
            val line by animateColorAsState(if (selected) color else Color.Transparent, tween(EightMotion.QUICK), label = "tabLine")
            Column(
                horizontalAlignment = Alignment.Start,
                modifier = Modifier
                    .semantics { this.selected = selected }
                    .pressDim(role = Role.Tab) { onSelect(id) }
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = name,
                    color = color,
                    fontWeight = if (selected) FontWeight.W600 else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        shadow = escapeShadow(MaterialTheme.colorScheme.scrim, shadow)
                    ),
                    modifier = Modifier.alpha(alpha)
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .background(line, RoundedCornerShape(1.dp))
                )
            }
        }
    }
}

@Preview
@Composable
private fun AppGroupTabsPreview() {
    EscapeThemePreview {
        AppGroupTabs(
            tabs = listOf("" to "All", "study" to "Study", "other" to "Other"),
            selectedId = "study",
            onSelect = {}
        )
    }
}
