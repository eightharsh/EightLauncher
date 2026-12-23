package com.eightharsh.eightharsh.feature.appslist

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast

private const val CLIP_LABEL = "eight calculator"
private const val CLEAR_AFTER_MS = 60_000L

/**
 * Copies a calculator answer, then clears it from the clipboard after a minute if it is still there,
 * so it doesn't linger for other apps to read. Android 13+ shows its own "copied" confirmation.
 */
fun copyResult(context: Context, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(CLIP_LABEL, text))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()

    Handler(Looper.getMainLooper()).postDelayed({
        // Only our own clip, and only if something else hasn't been copied since
        runCatching {
            val clip = clipboard.primaryClip
            val ours = clipboard.primaryClipDescription?.label == CLIP_LABEL &&
                clip?.getItemAt(0)?.text?.toString() == text
            if (ours) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) clipboard.clearPrimaryClip()
                else clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        }
    }, CLEAR_AFTER_MS)
}
