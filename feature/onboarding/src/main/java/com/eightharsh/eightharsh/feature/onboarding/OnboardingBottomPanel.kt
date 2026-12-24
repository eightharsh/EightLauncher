package com.eightharsh.eightharsh.feature.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EightAlpha
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview

/** Back and Continue as plain words, like the rest of eight: no panel, no floating buttons. */
@Composable
fun OnboardingBottomPanel(
    modifier: Modifier = Modifier,
    showPrevButton: Boolean = true,
    nextLabel: String = "Continue",
    onPrevButtonClick: () -> Unit = {},
    onNextButtonClick: () -> Unit = {}
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showPrevButton) {
            WordButton("Back", onPrevButtonClick, Modifier.alpha(EightAlpha.SECONDARY), bold = false)
        }
        Spacer(Modifier.weight(1f))
        WordButton(nextLabel, onNextButtonClick, bold = true)
    }
}

@Composable
private fun WordButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, bold: Boolean) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            // Plain text colour, not the theme accent: the words carry the meaning, weight shows the main one
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Preview
@Composable
private fun PrevOnboardingBottomPanel() {
    EscapeThemePreview {
        OnboardingBottomPanel()
    }
}
