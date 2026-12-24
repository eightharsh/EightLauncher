package com.eightharsh.eightharsh.feature.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eightharsh.eightharsh.core.theme.EightAlpha
import com.eightharsh.eightharsh.core.theme.EightMotion

/** The same thin 2 dp line as the life clock on Home: how far through setup you are. */
@Composable
fun OnboardingProgressBar(
    currentPage: Int,
    totalPages: Int,
    modifier: Modifier = Modifier
) {
    val target = if (totalPages <= 1) 1f else (currentPage + 1f) / totalPages
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(EightMotion.STANDARD, easing = EightMotion.Emphasized),
        label = "SetupProgress"
    )
    // Neutral like the text around it, so the only colour on screen is what you read
    val color = MaterialTheme.colorScheme.onSurface
    Box(
        modifier
            .padding(horizontal = 30.dp)
            .fillMaxWidth()
            .height(2.dp)
            .clip(RoundedCornerShape(1.dp))
            .background(color.copy(alpha = EightAlpha.TRACK))
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(target, 0f..1f) }
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .background(color.copy(alpha = EightAlpha.SOFT))
        )
    }
}
