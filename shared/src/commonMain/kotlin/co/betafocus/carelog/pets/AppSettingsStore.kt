package co.betafocus.carelog.pets

enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT
}

enum class DateFormatOption {
    DAY_MONTH_YEAR,
    MONTH_DAY_YEAR
}

data class AppSettings(
    val weightUnit: WeightUnit = WeightUnit.KG,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val dateFormat: DateFormatOption = DateFormatOption.DAY_MONTH_YEAR,
    val medicationRemindersEnabled: Boolean = true,
    val quietHoursStart: String = "22:00",
    val quietHoursEnd: String = "07:00",
    val hasCompletedOnboarding: Boolean = false
)

interface AppSettingsStore {
    fun loadSettings(): AppSettings
    fun saveSettings(settings: AppSettings)
}

class InMemoryAppSettingsStore : AppSettingsStore {
    private var settings = AppSettings()

    override fun loadSettings(): AppSettings = settings

    override fun saveSettings(settings: AppSettings) {
        this.settings = settings
    }
}

fun encodeAppSettings(settings: AppSettings): String =
    listOf(
        settings.weightUnit.name,
        settings.temperatureUnit.name,
        settings.dateFormat.name,
        settings.medicationRemindersEnabled.toString(),
        settings.quietHoursStart,
        settings.quietHoursEnd,
        settings.hasCompletedOnboarding.toString()
    ).joinToString(SETTINGS_FIELD_SEPARATOR) { it.escapeSettingsField() }

fun decodeAppSettings(value: String): AppSettings? {
    if (value.isBlank()) return null
    val parts = value.split(SETTINGS_FIELD_SEPARATOR).map { it.unescapeSettingsField() }
    if (parts.size != 6 && parts.size != 7) return null
    return AppSettings(
        weightUnit = WeightUnit.entries.firstOrNull { it.name == parts[0] } ?: WeightUnit.KG,
        temperatureUnit = TemperatureUnit.entries.firstOrNull { it.name == parts[1] } ?: TemperatureUnit.CELSIUS,
        dateFormat = DateFormatOption.entries.firstOrNull { it.name == parts[2] } ?: DateFormatOption.DAY_MONTH_YEAR,
        medicationRemindersEnabled = parts[3].toBooleanStrictOrNull() ?: true,
        quietHoursStart = parts[4],
        quietHoursEnd = parts[5],
        // Six-field payloads were written by existing app versions.
        hasCompletedOnboarding = parts.getOrNull(6)?.toBooleanStrictOrNull() ?: true
    )
}

private const val SETTINGS_FIELD_SEPARATOR = "\u001C"

private fun String.escapeSettingsField(): String =
    replace("\\", "\\\\")
        .replace("\n", "\\n")
        .replace(SETTINGS_FIELD_SEPARATOR, "\\u001C")

private fun String.unescapeSettingsField(): String {
    val builder = StringBuilder()
    var index = 0
    while (index < length) {
        if (this[index] == '\\' && index + 1 < length) {
            when (this[index + 1]) {
                '\\' -> {
                    builder.append('\\')
                    index += 2
                }
                'n' -> {
                    builder.append('\n')
                    index += 2
                }
                'u' -> {
                    if (substring(index).startsWith("\\u001C")) {
                        builder.append(SETTINGS_FIELD_SEPARATOR)
                        index += 6
                    } else {
                        builder.append(this[index])
                        index += 1
                    }
                }
                else -> {
                    builder.append(this[index])
                    index += 1
                }
            }
        } else {
            builder.append(this[index])
            index += 1
        }
    }
    return builder.toString()
}
