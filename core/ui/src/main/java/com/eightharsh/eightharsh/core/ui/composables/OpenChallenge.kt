package com.eightharsh.eightharsh.core.ui.composables

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EscapeThemePreview
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

/**
 * Full-screen pause shown before an app the user has chosen to slow down.
 * Shows how often the app has been reached for today and the user's own goals, counts down [seconds],
 * then offers an explicit "Open" button. "Go back" (or the back gesture) is available throughout.
 */
@Composable
fun OpenChallenge(
    appName: String,
    attemptText: String,
    seconds: Int,
    goals: List<String>,
    enabled: Boolean,
    openApp: () -> Unit,
    goBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var remaining by rememberSaveable(appName, seconds) { mutableIntStateOf(seconds) }

    LaunchedEffect(appName, seconds) {
        while (remaining > 0) {
            delay(1.seconds)
            remaining--
        }
        if (enabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    BackHandler(onBack = goBack)

    val onColor = MaterialTheme.colorScheme.onPrimaryFixed

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryFixed,
                        MaterialTheme.colorScheme.secondaryFixed
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(0f, Float.POSITIVE_INFINITY)
                )
            )
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(appName, color = onColor, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text(
                attemptText,
                color = onColor,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.alpha(0.75f)
            )

            if (goals.isNotEmpty()) {
                Spacer(Modifier.height(40.dp))
                goals.forEach { goal ->
                    Text(
                        goal,
                        color = onColor,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(48.dp))
            AnimatedContent(
                targetState = remaining,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "pause-countdown"
            ) { value ->
                Text(
                    text = if (value > 0) value.toString() else " ",
                    color = onColor,
                    style = MaterialTheme.typography.displayMedium,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(32.dp))

            Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = {
                        if (enabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        goBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = onColor, contentColor = MaterialTheme.colorScheme.primaryFixed)
                ) {
                    Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Go back")
                }
                AnimatedVisibility(visible = remaining == 0, enter = fadeIn(), exit = fadeOut()) {
                    Row {
                        Spacer(Modifier.width(12.dp))
                        OutlinedButton(
                            onClick = openApp,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = onColor)
                        ) { Text("Open") }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun OpenChallengePreview() {
    EscapeThemePreview {
        OpenChallenge(
            appName = "Instagram",
            attemptText = "7th time today",
            seconds = 11,
            goals = listOf("Exam in 403 days", "16,530 days of life left"),
            enabled = false,
            openApp = {},
            goBack = {}
        )
    }
}
