package com.eightharsh.eightharsh.core.ui.composables

import com.eightharsh.eightharsh.core.theme.EightMotion
import com.eightharsh.eightharsh.core.common.LaunchOrigin
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import com.eightharsh.eightharsh.core.theme.EightAlpha
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.ui.utils.escapeShadow


/**
 * An item displayed on the HomeScreen or Apps list
 *
 * If [showScreenTime] is enabled and [screenTime] is not null the screen time is written next to the app name.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreenItem(
    modifier: Modifier = Modifier,
    appName: String,
    screenTime: String? = null,
    onAppClick: () -> Unit,
    onAppLongClick: () -> Unit,
    showScreenTime: Boolean = false,
    alignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    color: Color = MaterialTheme.colorScheme.primary,
    screenTimeColor: Color = MaterialTheme.colorScheme.secondary,
    screenTimeAlpha: Float = EightAlpha.SECONDARY,
    shadow: Boolean = false
) {
    // Feedback like a system list: the name dims while your finger is on it, no ripple box
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressAlpha by animateFloatAsState(
        targetValue = if (pressed) EightAlpha.SECONDARY else 1f,
        animationSpec = tween(if (pressed) 60 else EightMotion.QUICK),
        label = "PressDim"
    )
    // Where the name sits in the window, so the app can open out of it (read only on tap, no recomposition)
    val view = LocalView.current
    val nameBounds = remember { android.graphics.Rect() }

    Row(
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = when (alignment) {
            Alignment.Start -> Arrangement.Start
            Alignment.CenterHorizontally -> Arrangement.Center
            Alignment.End -> Arrangement.End
            else -> Arrangement.Center
        }, modifier = modifier
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = {
                    if (!nameBounds.isEmpty) LaunchOrigin.record(view, nameBounds)
                    onAppClick()
                },
                onLongClick = onAppLongClick
            )
            .graphicsLayer { alpha = pressAlpha }
            .fillMaxWidth()
    ) {
        // App name text with click and long click handlers
        Text(
            appName,
            modifier = Modifier
                .onGloballyPositioned { coordinates ->
                    val b = coordinates.boundsInWindow()
                    nameBounds.set(b.left.toInt(), b.top.toInt(), b.right.toInt(), b.bottom.toInt())
                }
                .padding(vertical = 15.dp),
            color = color,
            style = MaterialTheme.typography.bodyMedium.copy(
                shadow = escapeShadow(
                    MaterialTheme.colorScheme.scrim,
                    shadow
                )
            ),
        )

        // Optional screen time
        if (showScreenTime && screenTime != null && screenTime != "0s") {
            Text(
                screenTime,
                modifier = Modifier
                    .padding(vertical = 15.dp, horizontal = 5.dp)
                    .alpha(screenTimeAlpha),
                color = screenTimeColor,
                style = MaterialTheme.typography.bodyMedium.copy(
                    shadow = escapeShadow(
                        MaterialTheme.colorScheme.scrim,
                        shadow
                    )
                )
            )
        }
    }
}