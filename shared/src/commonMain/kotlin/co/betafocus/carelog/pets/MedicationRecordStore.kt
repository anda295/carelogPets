package co.betafocus.carelog.pets

data class MedicationRecord(
    val id: String = generateLocalRecordId("med"),
    val name: String,
    val dose: String,
    val unit: String,
    val form: String,
    val administeredBy: String,
    val dateTime: String,
    val nextDose: String,
    val note: String,
    val photoPath: String = "",
    val occurredAtEpochMinutes: Long = parseDisplayDateTimeLabel(dateTime) ?: 0L,
    val nextDoseEpochMinutes: Long? = parseDisplayDateTimeLabel(nextDose),
    val episodeId: String? = null
) {
    val displayDose: String
        get() = "$dose$unit"
}

interface MedicationRecordStore {
    fun loadMedicationRecords(): List<MedicationRecord>
    fun saveMedicationRecords(records: List<MedicationRecord>)
}

class InMemoryMedicationRecordStore : MedicationRecordStore {
    private var records = emptyList<MedicationRecord>()

    override fun loadMedicationRecords(): List<MedicationRecord> = records

    override fun saveMedicationRecords(records: List<MedicationRecord>) {
        this.records = records
    }
}

fun defaultMedicationRecord() = MedicationRecord(
    name = "Carprofen",
    dose = "50",
    unit = "mg",
    form = "Tablet",
    administeredBy = "Andrei",
    dateTime = "May 12, 2024, 10:30",
    nextDose = "May 12, 2024, 18:30",
    note = "After meal"
)

fun encodeMedicationRecords(records: List<MedicationRecord>): String =
    records.joinToString("\n") { record ->
        listOf(
            record.name,
            record.dose,
            record.unit,
            record.form,
            record.administeredBy,
            record.dateTime,
            record.nextDose,
            record.note,
            record.photoPath,
            record.occurredAtEpochMinutes.toString(),
            record.nextDoseEpochMinutes?.toString().orEmpty(),
            record.episodeId.orEmpty(),
            record.id
        ).joinToString(FIELD_SEPARATOR) { it.escapeLocalRecordField() }
    }

fun decodeMedicationRecords(value: String): List<MedicationRecord> =
    value
        .lineSequence()
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val parts = line.split(FIELD_SEPARATOR).map { it.unescapeLocalRecordField() }
            if (parts.size == 8 || parts.size == 10 || parts.size == 11 || parts.size == 12 || parts.size == 13) {
                val hasPhotoAndId = parts.size == 13
                val hasPhotoOnly = parts.size == 12
                val occurredIndex = when {
                    hasPhotoAndId || hasPhotoOnly -> 9
                    else -> 8
                }
                val nextDoseIndex = when {
                    hasPhotoAndId || hasPhotoOnly -> 10
                    else -> 9
                }
                val episodeIndex = when {
                    hasPhotoAndId || hasPhotoOnly -> 11
                    else -> 10
                }
                val recordId = if (hasPhotoAndId) parts.getOrNull(12)?.takeIf(String::isNotBlank) else null
                MedicationRecord(
                    id = recordId ?: legacyMedicationRecordId(
                        name = parts[0],
                        dose = parts[1],
                        unit = parts[2],
                        form = parts[3],
                        administeredBy = parts[4],
                        occurredAtEpochMinutes = parts.getOrNull(occurredIndex)?.toLongOrNull() ?: parseDisplayDateTimeLabel(parts[5]) ?: 0L,
                        episodeId = parts.getOrNull(episodeIndex)?.takeIf(String::isNotBlank)
                    ),
                    name = parts[0],
                    dose = parts[1],
                    unit = parts[2],
                    form = parts[3],
                    administeredBy = parts[4],
                    dateTime = parts[5],
                    nextDose = parts[6],
                    note = parts[7],
                    photoPath = if (hasPhotoAndId || hasPhotoOnly) parts[8] else "",
                    occurredAtEpochMinutes = parts.getOrNull(occurredIndex)?.toLongOrNull() ?: parseDisplayDateTimeLabel(parts[5]) ?: 0L,
                    nextDoseEpochMinutes = parts.getOrNull(nextDoseIndex)?.toLongOrNull() ?: parseDisplayDateTimeLabel(parts[6]),
                    episodeId = parts.getOrNull(episodeIndex)?.takeIf(String::isNotBlank)
                )
            } else {
                null
            }
        }
        .toList()

private const val FIELD_SEPARATOR = "\u001F"

private fun String.escapeLocalRecordField(): String =
    replace("\\", "\\\\")
        .replace("\n", "\\n")
        .replace(FIELD_SEPARATOR, "\\u001F")

private fun String.unescapeLocalRecordField(): String {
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
                    if (substring(index).startsWith("\\u001F")) {
                        builder.append(FIELD_SEPARATOR)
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

private fun legacyMedicationRecordId(
    name: String,
    dose: String,
    unit: String,
    form: String,
    administeredBy: String,
    occurredAtEpochMinutes: Long,
    episodeId: String?
): String =
    listOf(
        "legacy-med",
        occurredAtEpochMinutes.toString(),
        episodeId.orEmpty().hashCode().toString(),
        name.hashCode().toString(),
        dose.hashCode().toString(),
        unit.hashCode().toString(),
        form.hashCode().toString(),
        administeredBy.hashCode().toString()
    ).joinToString("-")
