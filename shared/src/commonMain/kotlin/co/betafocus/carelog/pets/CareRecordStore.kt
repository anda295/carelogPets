package co.betafocus.carelog.pets

import kotlin.random.Random
import kotlin.time.Clock

enum class CareRecordType {
    Medication,
    Symptom,
    Appetite,
    Stool,
    Vomit,
    Activity,
    Weight,
    Temperature,
    Note
}

data class CareRecord(
    val id: String = generateLocalRecordId("entry"),
    val type: CareRecordType,
    val title: String,
    val subtitle: String,
    val dateTime: String,
    val note: String,
    val photoPath: String = "",
    val occurredAtEpochMinutes: Long = parseDisplayDateTimeLabel(dateTime) ?: 0L,
    val episodeId: String? = null
)

data class CareEntry(
    val type: CareRecordType,
    val payloadJson: String
)

interface CareRecordStore {
    fun loadCareEntries(): List<CareEntry>
    fun saveCareEntries(entries: List<CareEntry>)
}

class InMemoryCareRecordStore : CareRecordStore {
    private var entries = emptyList<CareEntry>()

    override fun loadCareEntries(): List<CareEntry> = entries

    override fun saveCareEntries(entries: List<CareEntry>) {
        this.entries = entries
    }
}

fun MedicationRecord.toCareRecord() = CareRecord(
    id = id,
    type = CareRecordType.Medication,
    title = "Medication",
    subtitle = "$name $displayDose • 1 ${form.lowercase()}",
    dateTime = dateTime,
    note = note,
    photoPath = photoPath,
    occurredAtEpochMinutes = occurredAtEpochMinutes,
    episodeId = episodeId
)

fun MedicationRecord.toCareEntry(): CareEntry = toCareRecord().toEntry()

fun CareRecord.toEntry(): CareEntry =
    CareEntry(
        type = type,
        payloadJson = encodeCareEntryPayload(
            id = id,
            title = title,
            subtitle = subtitle,
            dateTime = dateTime,
            note = note,
            photoPath = photoPath,
            occurredAtEpochMinutes = occurredAtEpochMinutes,
            episodeId = episodeId
        )
    )

fun CareEntry.toCareRecord(): CareRecord? {
    val payload = parseCareEntryPayload(payloadJson) ?: return null
    return CareRecord(
        id = payload.id,
        type = type,
        title = payload.title,
        subtitle = payload.subtitle,
        dateTime = payload.dateTime,
        note = payload.note,
        photoPath = payload.photoPath,
        occurredAtEpochMinutes = payload.occurredAtEpochMinutes,
        episodeId = payload.episodeId
    )
}

fun defaultSymptomRecord() = CareRecord(
    type = CareRecordType.Symptom,
    title = "Symptom",
    subtitle = "Diarrhea • Severity: Medium",
    dateTime = "May 12, 2024, 09:15",
    note = "Loose stools in the morning."
)

fun defaultAppetiteRecord() = CareRecord(
    type = CareRecordType.Appetite,
    title = "Appetite",
    subtitle = "Ate partially",
    dateTime = "May 12, 2024, 08:00",
    note = "Ate only half of the portion."
)

fun defaultStoolRecord() = CareRecord(
    type = CareRecordType.Stool,
    title = "Stool",
    subtitle = "Diarrhea",
    dateTime = "May 12, 2024, 09:20",
    note = "Very soft, twice so far today."
)

fun defaultVomitRecord() = CareRecord(
    type = CareRecordType.Vomit,
    title = "Vomit",
    subtitle = "Once • Small amount • Food",
    dateTime = "May 12, 2024, 07:45",
    note = "After the walk."
)

fun defaultActivityRecord() = CareRecord(
    type = CareRecordType.Activity,
    title = "Activity",
    subtitle = "Low",
    dateTime = "May 12, 2024, 11:00",
    note = "Moving more slowly than usual."
)

fun defaultWeightRecord() = CareRecord(
    type = CareRecordType.Weight,
    title = "Weight",
    subtitle = "22.4 kg",
    dateTime = "May 12, 2024, 10:00",
    note = "Weekly check-in."
)

fun defaultTemperatureRecord() = CareRecord(
    type = CareRecordType.Temperature,
    title = "Temperature",
    subtitle = "38.7 °C",
    dateTime = "May 12, 2024, 13:00",
    note = "Measured after the walk."
)

fun defaultNoteRecord() = CareRecord(
    type = CareRecordType.Note,
    title = "Note",
    subtitle = "Had a good day. More playful than yesterday.",
    dateTime = "May 12, 2024, 12:30",
    note = "Had a good day. More playful than yesterday.\nNo other issues."
)

fun encodeCareEntries(entries: List<CareEntry>): String =
    entries.joinToString("\n") { entry ->
        listOf(
            entry.type.name,
            entry.payloadJson
        ).joinToString(CARE_FIELD_SEPARATOR) { it.escapeCareRecordField() }
    }

fun decodeCareEntries(value: String): List<CareEntry> =
    value
        .lineSequence()
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val parts = line.split(CARE_FIELD_SEPARATOR).map { it.unescapeCareRecordField() }
            if (parts.size != 2) return@mapNotNull null
            val type = CareRecordType.entries.firstOrNull { it.name == parts[0] } ?: return@mapNotNull null
            CareEntry(
                type = type,
                payloadJson = parts[1]
            )
        }
        .toList()

private const val CARE_FIELD_SEPARATOR = "\u001E"
private const val CARE_PAYLOAD_SEPARATOR = "\u001D"

private data class CareEntryPayload(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateTime: String,
    val note: String,
    val photoPath: String,
    val occurredAtEpochMinutes: Long,
    val episodeId: String?
)

private fun encodeCareEntryPayload(
    id: String,
    title: String,
    subtitle: String,
    dateTime: String,
    note: String,
    photoPath: String,
    occurredAtEpochMinutes: Long,
    episodeId: String?
): String = linkedMapOf(
    "id" to id,
    "title" to title,
    "subtitle" to subtitle,
    "dateTime" to dateTime,
    "note" to note,
    "photoPath" to photoPath,
    "occurredAtEpochMinutes" to occurredAtEpochMinutes.toString(),
    "episodeId" to episodeId.orEmpty()
).toPayloadJson()

private fun parseCareEntryPayload(value: String): CareEntryPayload? {
    if (value.startsWith("{")) {
        val payload = value.parsePayloadJson()
        val id = payload["id"]?.takeIf(String::isNotBlank)
        val title = payload["title"] ?: return null
        val subtitle = payload["subtitle"] ?: return null
        val dateTime = payload["dateTime"] ?: return null
        val note = payload["note"] ?: ""
        val photoPath = payload["photoPath"] ?: ""
        val occurredAtEpochMinutes = payload["occurredAtEpochMinutes"]?.toLongOrNull()
            ?: parseDisplayDateTimeLabel(dateTime)
            ?: 0L
        val episodeId = payload["episodeId"]?.takeIf(String::isNotBlank)
        return CareEntryPayload(
            id = id ?: legacyCareRecordId(
                type = null,
                title = title,
                subtitle = subtitle,
                occurredAtEpochMinutes = occurredAtEpochMinutes,
                episodeId = episodeId
            ),
            title = title,
            subtitle = subtitle,
            dateTime = dateTime,
            note = note,
            photoPath = photoPath,
            occurredAtEpochMinutes = occurredAtEpochMinutes,
            episodeId = episodeId
        )
    }

    val parts = value.split(CARE_PAYLOAD_SEPARATOR).map { it.unescapeCarePayloadField() }
    if (parts.size < 5) return null
    val hasId = parts.size >= 8
    val id = if (hasId) parts[0] else null
    val titleIndex = if (hasId) 1 else 0
    val subtitleIndex = if (hasId) 2 else 1
    val dateTimeIndex = if (hasId) 3 else 2
    val noteIndex = if (hasId) 4 else 3
    val photoPathIndex = if (hasId) 5 else 4
    val occurredIndex = if (hasId) 6 else 4
    val episodeIndex = if (hasId) 7 else 5
    val title = parts[titleIndex]
    val subtitle = parts[subtitleIndex]
    val dateTime = parts[dateTimeIndex]
    val photoPath = if (hasId) parts[photoPathIndex] else ""
    val occurredAtEpochMinutes = parts[occurredIndex].toLongOrNull() ?: parseDisplayDateTimeLabel(dateTime) ?: 0L
    val episodeId = parts.getOrNull(episodeIndex)?.takeIf(String::isNotBlank)
    return CareEntryPayload(
        id = id?.takeIf(String::isNotBlank) ?: legacyCareRecordId(
            type = null,
            title = title,
            subtitle = subtitle,
            occurredAtEpochMinutes = occurredAtEpochMinutes,
            episodeId = episodeId
        ),
        title = title,
        subtitle = subtitle,
        dateTime = dateTime,
        note = parts[noteIndex],
        photoPath = photoPath,
        occurredAtEpochMinutes = occurredAtEpochMinutes,
        episodeId = episodeId
    )
}

internal fun generateLocalRecordId(prefix: String): String =
    buildString {
        append(prefix)
        append('-')
        append(Clock.System.now().toEpochMilliseconds())
        append('-')
        append(Random.nextLong().toString().removePrefix("-"))
    }

internal fun legacyCareRecordId(
    type: CareRecordType?,
    title: String,
    subtitle: String,
    occurredAtEpochMinutes: Long,
    episodeId: String?
): String =
    listOf(
        "legacy-care",
        type?.name.orEmpty(),
        occurredAtEpochMinutes.toString(),
        episodeId.orEmpty().hashCode().toString(),
        title.hashCode().toString(),
        subtitle.hashCode().toString()
    ).joinToString("-")

private fun String.escapeCareRecordField(): String =
    replace("\\", "\\\\")
        .replace("\n", "\\n")
        .replace(CARE_FIELD_SEPARATOR, "\\u001E")

private fun String.unescapeCareRecordField(): String {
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
                    if (substring(index).startsWith("\\u001E")) {
                        builder.append(CARE_FIELD_SEPARATOR)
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

private fun String.escapeCarePayloadField(): String =
    replace("\\", "\\\\")
        .replace("\n", "\\n")
        .replace(CARE_PAYLOAD_SEPARATOR, "\\u001D")

private fun String.unescapeCarePayloadField(): String {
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
                    if (substring(index).startsWith("\\u001D")) {
                        builder.append(CARE_PAYLOAD_SEPARATOR)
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

private fun Map<String, String>.toPayloadJson(): String =
    entries.joinToString(prefix = "{", postfix = "}") { (key, value) ->
        "\"${key.escapeJson()}\":\"${value.escapeJson()}\""
    }

private fun String.parsePayloadJson(): Map<String, String> {
    val trimmed = trim()
    if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return emptyMap()
    val content = trimmed.substring(1, trimmed.lastIndex)
    if (content.isBlank()) return emptyMap()

    val pairs = mutableListOf<String>()
    val current = StringBuilder()
    var escaping = false
    var inQuotes = false
    content.forEach { char ->
        when {
            escaping -> {
                current.append(char)
                escaping = false
            }
            char == '\\' -> {
                current.append(char)
                escaping = true
            }
            char == '"' -> {
                current.append(char)
                inQuotes = !inQuotes
            }
            char == ',' && !inQuotes -> {
                pairs += current.toString()
                current.clear()
            }
            else -> current.append(char)
        }
    }
    if (current.isNotEmpty()) pairs += current.toString()

    return buildMap {
        pairs.forEach { pair ->
            val separatorIndex = pair.indexOf(':')
            if (separatorIndex <= 0) return@forEach
            val rawKey = pair.substring(0, separatorIndex).trim().removeSurrounding("\"")
            val rawValue = pair.substring(separatorIndex + 1).trim().removeSurrounding("\"")
            put(rawKey.unescapeJson(), rawValue.unescapeJson())
        }
    }
}

private fun String.escapeJson(): String {
    val source = this
    return buildString(source.length) {
        source.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(char)
            }
        }
    }
}

private fun String.unescapeJson(): String {
    val builder = StringBuilder(length)
    var index = 0
    while (index < length) {
        val char = this[index]
        if (char == '\\' && index + 1 < length) {
            when (this[index + 1]) {
                '\\' -> {
                    builder.append('\\')
                    index += 2
                }
                '"' -> {
                    builder.append('"')
                    index += 2
                }
                'n' -> {
                    builder.append('\n')
                    index += 2
                }
                'r' -> {
                    builder.append('\r')
                    index += 2
                }
                't' -> {
                    builder.append('\t')
                    index += 2
                }
                else -> {
                    builder.append(char)
                    index += 1
                }
            }
        } else {
            builder.append(char)
            index += 1
        }
    }
    return builder.toString()
}
