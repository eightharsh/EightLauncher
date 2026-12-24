package com.eightharsh.eightharsh.core.ui.composables

import com.eightharsh.eightharsh.core.ui.utils.pressDim
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import com.eightharsh.eightharsh.core.ui.utils.bouncyClickable

/**
 * Title header with back button
 *
 * @param title The text shown on the header
 */
@Composable
fun EscapeHeader(
    goBack: () -> Unit,
    title: String,
    hideBack: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface,
    padding: Boolean = true
) {
    Row(
        modifier = Modifier
            .pressDim(onClickLabel = "Go back") { goBack() }
            .padding(
                20.dp, if (padding) {
                    120.dp
                } else {
                    0.dp
                }, 0.dp, 8.dp
            )
            .height(70.dp) // Set a fixed height for the header
    ) {
        // No back arrow: the title itself goes back (and so does the phone's back gesture)
        AutoResizingText(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
    }
}


/**
 * @param title The text shown on the subhead
 */
@Composable
fun EscapeSubhead(title: String) {
    // Like the phone's own Settings: a small bold heading with a line running to the edge ("Brightness ───")
    val lineColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.semantics { heading() }
        )
        Box(
            Modifier
                .padding(start = 12.dp)
                .weight(1f)
                .height(1.dp)
                .background(lineColor)
        )
    }
}

@Preview
@Composable
private fun EscapeSubheadPreview() {
    EscapeThemePreview {
        EscapeSubhead(
            title = "Subhead Title"
        )
    }
}
