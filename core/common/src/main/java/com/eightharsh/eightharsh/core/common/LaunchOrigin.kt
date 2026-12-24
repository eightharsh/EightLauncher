package com.eightharsh.eightharsh.core.common

import android.app.ActivityOptions
import android.graphics.Rect
import android.os.SystemClock
import android.view.View
import java.lang.ref.WeakReference

/**
 * Where the app you just tapped is on screen, so it can open out of that spot (Android 13 and older
 * animate this; newer versions use the system open animation but still receive the bounds). The tapped row records itself here right before
 * the launch; a launch that comes later (after a pause screen or a fingerprint check) opens normally.
 */
object LaunchOrigin {
    private const val FRESH_FOR_MS = 1_000L

    private var view: WeakReference<View>? = null
    private var boundsInWindow: Rect? = null
    private var recordedAt = 0L

    fun record(source: View, boundsInWindow: Rect) {
        view = WeakReference(source)
        this.boundsInWindow = Rect(boundsInWindow)
        recordedAt = SystemClock.uptimeMillis()
    }

    /** Launch options that reveal the app from the tapped item, and that item's bounds on screen. */
    fun consume(): Pair<ActivityOptions, Rect?> {
        val source = view?.get()
        val bounds = boundsInWindow
        val fresh = SystemClock.uptimeMillis() - recordedAt <= FRESH_FOR_MS
        view = null
        boundsInWindow = null
        if (source == null || bounds == null || !fresh || !source.isAttachedToWindow) {
            return ActivityOptions.makeBasic() to null
        }
        val inWindow = IntArray(2).also { source.getLocationInWindow(it) }
        val onScreen = IntArray(2).also { source.getLocationOnScreen(it) }
        val options = ActivityOptions.makeScaleUpAnimation(
            source,
            bounds.left - inWindow[0],
            bounds.top - inWindow[1],
            bounds.width(),
            bounds.height()
        )
        val screenBounds = Rect(bounds).apply { offset(onScreen[0] - inWindow[0], onScreen[1] - inWindow[1]) }
        return options to screenBounds
    }
}
