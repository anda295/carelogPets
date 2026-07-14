package co.betafocus.carelog.pets

import platform.Foundation.NSUserDefaults

class IosAppSettingsStore : AppSettingsStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun loadSettings(): AppSettings =
        decodeAppSettings(defaults.stringForKey(KEY_SETTINGS).orEmpty()) ?: AppSettings()

    override fun saveSettings(settings: AppSettings) {
        defaults.setObject(encodeAppSettings(settings), forKey = KEY_SETTINGS)
    }
}

private const val KEY_SETTINGS = "app_settings"
