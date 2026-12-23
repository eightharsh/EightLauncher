package com.eightharsh.eightharsh.feature.appslist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.utils.escapeShadow

/** Title of an entered group in the app list; tapping it (or Back) returns to the group names. */
@Composable
fun AppGroupHeader(
    name: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    shadow: Boolean = false,
    onBack: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clickable(role = Role.Button, onClickLabel = "Back to groups", onClick = onBack)
            .padding(top = 12.dp, bottom = 8.dp)
            .alpha(0.6f)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = name,
            color = color,
            style = MaterialTheme.typography.bodyMedium.copy(shadow = escapeShadow(MaterialTheme.colorScheme.scrim, shadow)),
            fontWeight = FontWeight.W600,
        )
    }
}

@Preview
@Composable
private fun AppGroupHeaderPreview() {
    EscapeThemePreview {
        AppGroupHeader(name = "Study", onBack = {})
    }
}
