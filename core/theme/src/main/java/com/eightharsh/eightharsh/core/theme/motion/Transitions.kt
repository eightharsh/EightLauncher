package com.eightharsh.eightharsh.core.theme.motion

import androidx.compose.animation.core.tween
import com.eightharsh.eightharsh.core.theme.EightMotion
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith

const val TRANSITION_DURATION = EightMotion.PAGE

fun enterTransition() = slideInHorizontally(
    initialOffsetX = { it },
    animationSpec = tween(TRANSITION_DURATION, easing = EightMotion.Emphasized)
) + scaleIn(
    tween(TRANSITION_DURATION, easing = EightMotion.Emphasized),
    initialScale = 0.9f
) togetherWith slideOutHorizontally(
    targetOffsetX = { -it / 4 },
    animationSpec = tween(TRANSITION_DURATION, easing = EightMotion.Emphasized),
) + scaleOut(
    tween(TRANSITION_DURATION, easing = EightMotion.Emphasized),
    targetScale = 0.9f
) + fadeOut(
    tween(TRANSITION_DURATION, easing = EightMotion.Emphasized),
    targetAlpha = 0.1f
)

fun exitTransition() = slideInHorizontally(
    initialOffsetX = { -it / 4 },
    animationSpec = tween(TRANSITION_DURATION, easing = EightMotion.Emphasized),
) + scaleIn(
    tween(TRANSITION_DURATION, easing = EightMotion.Emphasized),
    initialScale = 0.9f
) togetherWith slideOutHorizontally(
    targetOffsetX = { it },
    animationSpec = tween(TRANSITION_DURATION, easing = EightMotion.Emphasized)
) + scaleOut(
    tween(TRANSITION_DURATION, easing = EightMotion.Emphasized),
    targetScale = 0.9f
) + fadeOut(
    tween(TRANSITION_DURATION, easing = EightMotion.Emphasized),
    targetAlpha = 0.1f
)