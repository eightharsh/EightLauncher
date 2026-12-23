package com.eightharsh.eightharsh.feature.appslist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.utils.escapeShadow

/** Up to three app names, then "+N" for the rest: "Aadhaar, Audio Recorder, Bitwarden +69". */
fun groupPreview(names: List<String>, shown: Int = 3): String = when {
    names.isEmpty() -> "Empty"
    names.size <= shown -> names.joinToString(", ")
    else -> names.take(shown).joinToString(", ") + " +${names.size - shown}"
}

/** A group in the app list: its name, like an app, with a quiet line previewing what is inside. */
@Composable
fun AppGroupRow(
    name: String,
    preview: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start,
    color: Color = MaterialTheme.colorScheme.primary,
    shadow: Boolean = false,
) {
    val textAlign = when (alignment) {
        Alignment.End -> TextAlign.End
        Alignment.CenterHorizontally -> TextAlign.Center
        else -> TextAlign.Start
    }
    val textShadow = escapeShadow(MaterialTheme.colorScheme.scrim, shadow)
    Column(
        horizontalAlignment = alignment,
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Open $name", onClick = onClick)
            .padding(vertical = 11.dp)
    ) {
        Text(
            text = name,
            color = color,
            textAlign = textAlign,
            style = MaterialTheme.typography.bodyMedium.copy(shadow = textShadow),
        )
        Text(
            text = preview,
            color = color,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodySmall.copy(shadow = textShadow),
            modifier = Modifier.padding(top = 2.dp).alpha(0.5f)
        )
    }
}

@Preview
@Composable
private fun AppGroupRowPreview() {
    EscapeThemePreview {
        AppGroupRow(name = "Study", preview = groupPreview(listOf("Brilliant", "ChatGPT")), onClick = {})
    }
}
