package com.eightharsh.eightharsh.feature.appslist

import android.app.SearchManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import com.eightharsh.eightharsh.core.domain.search.SettingsShortcut

/** Opens the Android settings screen for [shortcut], or the main Settings page if this phone doesn't have it. */
fun openSettingsShortcut(context: Context, shortcut: SettingsShortcut) {
    val action = when (shortcut) {
        SettingsShortcut.WIFI -> Settings.ACTION_WIFI_SETTINGS
        SettingsShortcut.BLUETOOTH -> Settings.ACTION_BLUETOOTH_SETTINGS
        SettingsShortcut.MOBILE_DATA -> Settings.ACTION_DATA_ROAMING_SETTINGS
        SettingsShortcut.HOTSPOT -> Settings.ACTION_WIRELESS_SETTINGS
        SettingsShortcut.AIRPLANE -> Settings.ACTION_AIRPLANE_MODE_SETTINGS
        SettingsShortcut.DATA_USAGE ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) Settings.ACTION_DATA_USAGE_SETTINGS else Settings.ACTION_WIRELESS_SETTINGS
        SettingsShortcut.BATTERY -> Intent.ACTION_POWER_USAGE_SUMMARY
        SettingsShortcut.DISPLAY -> Settings.ACTION_DISPLAY_SETTINGS
        SettingsShortcut.SOUND -> Settings.ACTION_SOUND_SETTINGS
        SettingsShortcut.LOCATION -> Settings.ACTION_LOCATION_SOURCE_SETTINGS
        SettingsShortcut.STORAGE -> Settings.ACTION_INTERNAL_STORAGE_SETTINGS
        SettingsShortcut.APPS -> Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS
        SettingsShortcut.DEFAULT_APPS -> Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS
        SettingsShortcut.SECURITY -> Settings.ACTION_SECURITY_SETTINGS
        SettingsShortcut.PRIVACY -> Settings.ACTION_PRIVACY_SETTINGS
        SettingsShortcut.ACCESSIBILITY -> Settings.ACTION_ACCESSIBILITY_SETTINGS
        SettingsShortcut.LANGUAGE -> Settings.ACTION_LOCALE_SETTINGS
        SettingsShortcut.KEYBOARD -> Settings.ACTION_INPUT_METHOD_SETTINGS
        SettingsShortcut.DATE_TIME -> Settings.ACTION_DATE_SETTINGS
        SettingsShortcut.NFC -> Settings.ACTION_NFC_SETTINGS
        SettingsShortcut.VPN -> Settings.ACTION_VPN_SETTINGS
        SettingsShortcut.CAST -> Settings.ACTION_CAST_SETTINGS
        SettingsShortcut.DEVELOPER -> Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
        SettingsShortcut.ABOUT -> Settings.ACTION_DEVICE_INFO_SETTINGS
    }
    if (!tryStart(context, Intent(action))) tryStart(context, Intent(Settings.ACTION_SETTINGS))
}

/** Searches the web with the phone's own search app, falling back to the browser. */
fun launchWebSearch(context: Context, query: String) {
    val q = query.trim()
    if (q.isEmpty()) return
    if (!tryStart(context, Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, q))) {
        tryStart(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(q))))
    }
}

/** Copies a calculator answer; Android 13+ shows its own confirmation. */
fun copyResult(context: Context, text: String) {
    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("Result", text))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Toast.makeText(context, "Copied $text", Toast.LENGTH_SHORT).show()
}

private fun tryStart(context: Context, intent: Intent): Boolean = try {
    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}
