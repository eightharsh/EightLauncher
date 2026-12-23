package com.eightharsh.eightharsh.core.domain.search

/** Android settings pages search can jump straight to. The screen each opens is chosen in the app layer. */
enum class SettingsShortcut(val label: String, val keywords: List<String>) {
    WIFI("Wi-Fi", listOf("wifi", "wi-fi", "wireless", "internet")),
    BLUETOOTH("Bluetooth", listOf("bluetooth", "headphones", "earbuds")),
    MOBILE_DATA("Mobile network", listOf("mobile data", "mobile network", "sim", "roaming", "cellular")),
    HOTSPOT("Hotspot & tethering", listOf("hotspot", "tethering")),
    AIRPLANE("Airplane mode", listOf("airplane", "aeroplane", "flight mode")),
    DATA_USAGE("Data usage", listOf("data usage", "data saver")),
    BATTERY("Battery", listOf("battery", "battery saver", "power")),
    DISPLAY("Display", listOf("display", "brightness", "dark mode", "dark theme", "screen timeout", "font size")),
    SOUND("Sound & vibration", listOf("sound", "volume", "ringtone", "vibration", "do not disturb", "dnd")),
    LOCATION("Location", listOf("location", "gps")),
    STORAGE("Storage", listOf("storage", "space")),
    APPS("Apps", listOf("apps", "applications", "permissions")),
    DEFAULT_APPS("Default apps", listOf("default apps", "home app", "launcher", "default browser")),
    SECURITY("Security", listOf("security", "lock screen", "fingerprint", "screen lock")),
    PRIVACY("Privacy", listOf("privacy")),
    ACCESSIBILITY("Accessibility", listOf("accessibility")),
    LANGUAGE("Languages", listOf("language", "locale")),
    KEYBOARD("Keyboard", listOf("keyboard", "input method")),
    DATE_TIME("Date & time", listOf("date", "time zone", "timezone")),
    NFC("NFC & payments", listOf("nfc", "contactless", "tap to pay")),
    VPN("VPN", listOf("vpn")),
    CAST("Cast", listOf("cast", "screen mirroring")),
    DEVELOPER("Developer options", listOf("developer options", "usb debugging")),
    ABOUT("About phone", listOf("about phone", "android version", "build number"));

    companion object {
        /** Up to [limit] shortcuts whose name or a keyword starts with [query]; needs 3 letters so short app searches stay clean. */
        fun match(query: String, limit: Int = 2): List<SettingsShortcut> {
            val q = query.trim().lowercase()
            if (q.length < 3) return emptyList()
            return entries.filter { s -> s.label.lowercase().startsWith(q) || s.keywords.any { it.startsWith(q) } }.take(limit)
        }
    }
}
