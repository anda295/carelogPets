package co.betafocus.carelog.pets

import android.content.Context

class AndroidAppSettingsStore(context: Context) : AppSettingsStore {
    private val preferences = context.getSharedPreferences("carelog_pets", Context.MODE_PRIVATE)

    override fun loadSettings(): AppSettings =
        decodeAppSettings(preferences.getString(KEY_SETTINGS, null).orEmpty()) ?: AppSettings()

    override fun saveSettings(settings: AppSettings) {
        preferences
            .edit()
            .putString(KEY_SETTINGS, encodeAppSettings(settings))
            .apply()
    }
}

private const val KEY_SETTINGS = "app_settings"
