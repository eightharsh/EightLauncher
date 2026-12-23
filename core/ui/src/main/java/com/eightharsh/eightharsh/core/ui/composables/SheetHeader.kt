package com.eightharsh.eightharsh.core.ui.composables

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview

/**
 * Title, divider and optional explanation at the top of a bottom sheet, matching the app long-press
 * menu so every sheet in the launcher opens the same way.
 */
@Composable
fun SheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Column(modifier.padding(top = 10.dp)) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 32.sp, lineHeight = 36.sp),
        )
        HorizontalDivider(Modifier.padding(vertical = 15.dp))
        if (description != null) {
            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}

@Preview
@Composable
private fun SheetHeaderPreview() {
    EscapeThemePreview {
        SheetHeader(title = "Countdown", description = "Shown in the top-right corner of Home.")
    }
}
