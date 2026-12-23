package com.eightharsh.eightharsh.core.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/**
 * The launcher's shared design values. Use these instead of one-off numbers so every screen
 * fades, moves and steps back the same way.
 */
object EightAlpha {
    /** Present but one step behind the main thing: upcoming calendar days, the filled part of a progress line. */
    const val SOFT = 0.75f
    /** Labels, hints and descriptions that sit next to the main text ("Exam", "Life", empty states). */
    const val SECONDARY = 0.6f

    /** Things you can pick but haven't: unselected tabs. */
    const val MUTED = 0.45f

    /** Things already gone: past calendar days. */
    const val FADED = 0.35f

    /** Background tracks of thin progress lines. */
    const val TRACK = 0.2f
}

object EightMotion {
    /** Small state changes: fades, toggles, a selected tab. */
    const val QUICK = 150

    /** Things appearing or expanding in place. */
    const val STANDARD = 250

    /** Whole pages sliding in or out. */
    const val PAGE = 300

    /** Starts fast and settles gently, so movement feels immediate without being abrupt. */
    val Emphasized: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}
