package co.betafocus.carelog.pets

data class ReportPet(
    val name: String,
    val speciesLabel: String,
    val breed: String,
    val ageLabel: String,
    val sexLabel: String,
    val sterilizedLabel: String,
    val weightLabel: String,
    val allergies: String,
    val profileNotes: String,
    val photoPath: String
)

data class ActiveEpisodeSummary(
    val title: String,
    val startLabel: String,
    val statusLabel: String
)

data class PreviousReportSummary(
    val title: String,
    val periodLabel: String
)

data class ReportMedicationSummary(
    val name: String,
    val doseLabel: String,
    val formLabel: String,
    val doseCountLabel: String,
    val administeredByLabel: String,
    val firstGivenLabel: String,
    val lastGivenLabel: String,
    val nextDueLabel: String?,
    val administrations: List<ReportMedicationAdministration>,
    val notes: List<String>
)

data class ReportMedicationAdministration(
    val dateLabel: String,
    val timeLabel: String,
    val administeredBy: String
)

data class ReportSnapshotItem(
    val label: String,
    val value: String,
    val detail: String? = null
)

data class ReportObservationSummary(
    val typeLabel: String,
    val countLabel: String,
    val latestValue: String,
    val firstRecordedLabel: String,
    val latestRecordedLabel: String,
    val recordedValues: List<String>
)

data class ReportMeasurementSummary(
    val typeLabel: String,
    val latestValue: String,
    val rangeLabel: String?,
    val changeLabel: String?,
    val readings: List<ReportMeasurementReading>
)

data class ReportMeasurementReading(
    val dateLabel: String,
    val timeLabel: String,
    val value: String
)

data class ReportTimelineItem(
    val time: String,
    val typeLabel: String,
    val title: String,
    val detail: String,
    val note: String?,
    val addedBy: String?,
    val hasPhoto: Boolean
)

data class ReportTimelineDay(
    val dateLabel: String,
    val items: List<ReportTimelineItem>
)

data class ReportNote(
    val dateLabel: String,
    val typeLabel: String,
    val text: String
)

data class ReportModel(
    val pet: ReportPet,
    val generatedAtLabel: String,
    val title: String,
    val startDateLabel: String,
    val endDateLabel: String,
    val statusLabel: String,
    val durationLabel: String,
    val entryCountLabel: String,
    val symptomCountLabel: String,
    val medicationCountLabel: String,
    val weightLabel: String,
    val vomitingInsightLabel: String,
    val appetiteInsightLabel: String,
    val episodeNotes: String?,
    val snapshot: List<ReportSnapshotItem>,
    val observations: List<ReportObservationSummary>,
    val measurements: List<ReportMeasurementSummary>,
    val symptoms: List<String>,
    val medications: List<ReportMedicationSummary>,
    val timeline: List<ReportTimelineDay>,
    val notes: List<ReportNote>
)

data class ReportViewState(
    val pet: ReportPet,
    val activeEpisode: ActiveEpisodeSummary,
    val previousReports: List<PreviousReportSummary>,
    val preview: ReportModel
)

data class EpisodeReportSource(
    val title: String,
    val startDateLabel: String,
    val endDateLabel: String,
    val statusLabel: String,
    val durationDays: Int,
    val notes: String?
)

class GenerateReportUseCase {
    operator fun invoke(
        pet: ReportPet,
        episode: EpisodeReportSource,
        entries: List<CareRecord>,
        medications: List<MedicationRecord>
    ): ReportModel {
        val nowEpochMinutes = currentEpochMinutes()
        val sortedEntries = entries.sortedBy { it.occurredAtEpochMinutes }
        val descendingEntries = sortedEntries.asReversed()
        val medicationById = medications.associateBy { it.id }
        val notes = sortedEntries.mapNotNull { entry ->
            val text = when {
                entry.note.isNotBlank() -> entry.note.trim()
                entry.type == CareRecordType.Note -> entry.subtitle.trim()
                else -> ""
            }
            text.takeIf { it.isNotBlank() }?.let {
                ReportNote(
                    dateLabel = formatDisplayDateTimeLabel(entry.occurredAtEpochMinutes),
                    typeLabel = entry.type.reportTypeLabel(),
                    text = it
                )
            }
        }.distinctBy { listOf(it.dateLabel, it.typeLabel, it.text) }

        val medicationSummaries = medications
            .groupBy { listOf(it.name, it.dose, it.unit, it.form).joinToString("\u001F") }
            .values
            .sortedBy { doses -> doses.minOfOrNull { it.occurredAtEpochMinutes } ?: Long.MAX_VALUE }
            .map { doses ->
                val sortedDoses = doses.sortedBy { it.occurredAtEpochMinutes }
                val firstDose = sortedDoses.first()
                val administrators = sortedDoses.map { it.administeredBy.trim() }.filter { it.isNotBlank() }.distinct()
                val nextDue = sortedDoses
                    .mapNotNull { it.nextDoseEpochMinutes }
                    .filter { it >= nowEpochMinutes }
                    .minOrNull()
                ReportMedicationSummary(
                    name = firstDose.name,
                    doseLabel = firstDose.displayDose,
                    formLabel = firstDose.form,
                    doseCountLabel = "${sortedDoses.size} administration" + if (sortedDoses.size == 1) "" else "s",
                    administeredByLabel = administrators.ifEmpty { listOf("Not recorded") }.joinToString(", "),
                    firstGivenLabel = formatDisplayDateTimeLabel(sortedDoses.first().occurredAtEpochMinutes),
                    lastGivenLabel = formatDisplayDateTimeLabel(sortedDoses.last().occurredAtEpochMinutes),
                    nextDueLabel = nextDue?.let(::formatDisplayDateTimeLabel),
                    administrations = sortedDoses.map { dose ->
                        ReportMedicationAdministration(
                            dateLabel = formatDisplayDateLabel(dose.occurredAtEpochMinutes),
                            timeLabel = formatDisplayTimeLabel(dose.occurredAtEpochMinutes),
                            administeredBy = dose.administeredBy.ifBlank { "Not recorded" }
                        )
                    },
                    notes = sortedDoses.map { it.note.trim() }.filter { it.isNotBlank() }.distinct()
                )
            }

        val vomitingCount = entries.count { it.type == CareRecordType.Vomit }
        val latestAppetite = descendingEntries.firstOrNull { it.type == CareRecordType.Appetite }
        val observations = reportObservationTypes.mapNotNull { type ->
            val records = sortedEntries.filter { it.type == type }
            records.takeIf { it.isNotEmpty() }?.let {
                ReportObservationSummary(
                    typeLabel = type.reportTypeLabel(),
                    countLabel = "${it.size} record" + if (it.size == 1) "" else "s",
                    latestValue = it.last().subtitle.ifBlank { "Recorded" },
                    firstRecordedLabel = formatDisplayDateTimeLabel(it.first().occurredAtEpochMinutes),
                    latestRecordedLabel = formatDisplayDateTimeLabel(it.last().occurredAtEpochMinutes),
                    recordedValues = it.map { record -> record.subtitle.trim() }
                        .filter { value -> value.isNotBlank() }
                        .distinct()
                )
            }
        }
        val measurements = listOf(CareRecordType.Weight, CareRecordType.Temperature).mapNotNull { type ->
            buildMeasurementSummary(type, sortedEntries.filter { it.type == type })
        }
        val symptoms = entries
            .filter { it.type != CareRecordType.Medication && it.type != CareRecordType.Note }
            .map { it.reportSymptomLabel() }
            .filter { it.isNotBlank() }
            .distinct()

        val timeline = sortedEntries
            .groupBy { formatShortDisplayDateLabel(it.occurredAtEpochMinutes) }
            .map { (date, dayEntries) ->
                ReportTimelineDay(
                    dateLabel = date,
                    items = dayEntries
                        .map { entry ->
                            val medication = medicationById[entry.id]
                            ReportTimelineItem(
                                time = formatDisplayTimeLabel(entry.occurredAtEpochMinutes),
                                typeLabel = entry.type.reportTypeLabel(),
                                title = medication?.name ?: entry.title.ifBlank { entry.type.reportTypeLabel() },
                                detail = medication?.let { "${it.displayDose} • ${it.form}" }
                                    ?: entry.subtitle.ifBlank { "Recorded entry" },
                                note = entry.note.trim().takeIf { it.isNotBlank() },
                                addedBy = medication?.administeredBy?.takeIf { it.isNotBlank() },
                                hasPhoto = entry.photoPath.isNotBlank()
                            )
                        }
                )
            }

        val latestByType = CareRecordType.entries.associateWith { type ->
            descendingEntries.firstOrNull { it.type == type }
        }
        val snapshot = buildList {
            add(
                ReportSnapshotItem(
                    label = "Vomiting",
                    value = when (vomitingCount) {
                        0 -> "None recorded"
                        1 -> "1 episode"
                        else -> "$vomitingCount episodes"
                    },
                    detail = latestByType[CareRecordType.Vomit]?.let {
                        "Latest ${formatDisplayDateTimeLabel(it.occurredAtEpochMinutes)}"
                    }
                )
            )
            add(snapshotItem("Appetite", latestByType[CareRecordType.Appetite]))
            add(snapshotItem("Stool", latestByType[CareRecordType.Stool]))
            add(snapshotItem("Activity", latestByType[CareRecordType.Activity]))
            add(snapshotItem("Temperature", latestByType[CareRecordType.Temperature]))
            add(snapshotItem("Weight", latestByType[CareRecordType.Weight], pet.weightLabel))
        }

        return ReportModel(
            pet = pet,
            generatedAtLabel = formatDisplayDateTimeLabel(nowEpochMinutes),
            title = episode.title,
            startDateLabel = episode.startDateLabel,
            endDateLabel = episode.endDateLabel,
            statusLabel = episode.statusLabel,
            durationLabel = "${episode.durationDays} day" + if (episode.durationDays == 1) "" else "s",
            entryCountLabel = entries.size.toString(),
            symptomCountLabel = entries.count { it.type != CareRecordType.Medication && it.type != CareRecordType.Note }.toString(),
            medicationCountLabel = medicationSummaries.size.toString(),
            weightLabel = pet.weightLabel,
            vomitingInsightLabel = when (vomitingCount) {
                0 -> "No vomiting recorded"
                1 -> "1 episode recorded"
                else -> "$vomitingCount episodes recorded"
            },
            appetiteInsightLabel = latestAppetite?.subtitle
                ?.substringBefore(" •")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: "No appetite record",
            episodeNotes = episode.notes?.trim()?.takeIf { it.isNotBlank() },
            snapshot = snapshot,
            observations = observations,
            measurements = measurements,
            symptoms = symptoms,
            medications = medicationSummaries,
            timeline = timeline,
            notes = notes
        )
    }
}

private fun CareRecord.reportSymptomLabel(): String {
    val value = subtitle.substringBefore(" •").trim()
    if (value.isBlank()) return ""
    return when (type) {
        CareRecordType.Appetite -> "Appetite: $value"
        CareRecordType.Stool -> "Stool: $value"
        CareRecordType.Vomit -> "Vomiting: $value"
        CareRecordType.Activity -> "Activity: $value"
        CareRecordType.Weight -> "Weight: $value"
        CareRecordType.Temperature -> "Temperature: $value"
        CareRecordType.Symptom -> value
        CareRecordType.Medication,
        CareRecordType.Note -> ""
    }
}

private val reportObservationTypes = listOf(
    CareRecordType.Symptom,
    CareRecordType.Vomit,
    CareRecordType.Appetite,
    CareRecordType.Stool,
    CareRecordType.Activity
)

private fun CareRecordType.reportTypeLabel(): String =
    when (this) {
        CareRecordType.Medication -> "Medication"
        CareRecordType.Symptom -> "Symptom"
        CareRecordType.Appetite -> "Appetite"
        CareRecordType.Stool -> "Stool"
        CareRecordType.Vomit -> "Vomiting"
        CareRecordType.Activity -> "Activity"
        CareRecordType.Weight -> "Weight"
        CareRecordType.Temperature -> "Temperature"
        CareRecordType.Note -> "Note"
    }

private fun snapshotItem(
    label: String,
    record: CareRecord?,
    fallbackValue: String = "Not recorded"
): ReportSnapshotItem =
    ReportSnapshotItem(
        label = label,
        value = record?.subtitle?.takeIf { it.isNotBlank() } ?: fallbackValue,
        detail = record?.let { "Latest ${formatDisplayDateTimeLabel(it.occurredAtEpochMinutes)}" }
    )

private val reportNumberPattern = Regex("""-?\d+(?:[.,]\d+)?""")

private fun buildMeasurementSummary(
    type: CareRecordType,
    records: List<CareRecord>
): ReportMeasurementSummary? {
    if (records.isEmpty()) return null
    val readings = records.map { record ->
        ReportMeasurementReading(
            dateLabel = formatDisplayDateLabel(record.occurredAtEpochMinutes),
            timeLabel = formatDisplayTimeLabel(record.occurredAtEpochMinutes),
            value = record.subtitle
        )
    }
    val numericValues = records.mapNotNull { record ->
        reportNumberPattern.find(record.subtitle)?.value?.replace(',', '.')?.toDoubleOrNull()
    }
    val unit = reportNumberPattern.replace(records.last().subtitle, "").trim()
    val rangeLabel = numericValues.takeIf { it.size >= 2 }?.let {
        "${formatReportNumber(it.minOrNull() ?: 0.0)} - ${formatReportNumber(it.maxOrNull() ?: 0.0)}" +
            unit.takeIf(String::isNotBlank)?.let { suffix -> " $suffix" }.orEmpty()
    }
    val changeLabel = numericValues.takeIf { it.size >= 2 }?.let {
        val change = it.last() - it.first()
        val prefix = if (change > 0) "+" else ""
        "$prefix${formatReportNumber(change)}" +
            unit.takeIf(String::isNotBlank)?.let { suffix -> " $suffix" }.orEmpty()
    }
    return ReportMeasurementSummary(
        typeLabel = type.reportTypeLabel(),
        latestValue = records.last().subtitle,
        rangeLabel = rangeLabel,
        changeLabel = changeLabel,
        readings = readings
    )
}

private fun formatReportNumber(value: Double): String =
    if (value == value.toInt().toDouble()) value.toInt().toString() else {
        ((value * 10.0).toInt() / 10.0).toString()
    }

fun buildReportViewState(
    petProfile: PetProfile,
    careRecords: List<CareRecord>,
    medicationRecords: List<MedicationRecord>,
    episodes: List<Episode>
): ReportViewState {
    val historyEpisodes = buildHistoryEpisodes(careRecords, episodes)
    val pet = ReportPet(
        name = petProfile.name,
        speciesLabel = petProfile.species.displayLabel(),
        breed = petProfile.breed.ifBlank { petProfile.species.displayLabel() },
        ageLabel = petProfile.ageLabel(),
        sexLabel = petProfile.sex.displayLabel(),
        sterilizedLabel = petProfile.sterilizedLabel(),
        weightLabel = petProfile.weightLabel(),
        allergies = petProfile.allergies.ifBlank { "None recorded" },
        profileNotes = petProfile.notes,
        photoPath = petProfile.photoPath
    )

    val activeEpisode = historyEpisodes.firstOrNull { it.isActive }
    val previewEpisode = activeEpisode ?: historyEpisodes.firstOrNull()
    val previewEntries = previewEpisode?.records ?: careRecords
    val previewMedications = medicationRecords.filter { record ->
        previewEpisode == null || when {
            record.episodeId == previewEpisode.id -> true
            record.episodeId != null -> false
            else -> record.occurredAtEpochMinutes in previewEpisode.startEpochMinutes..previewEpisode.endEpochMinutes
        }
    }

    val preview = GenerateReportUseCase().invoke(
        pet = pet,
        episode = EpisodeReportSource(
            title = previewEpisode?.title ?: "Care summary",
            startDateLabel = previewEpisode?.let { formatDisplayDateLabel(it.startEpochMinutes) } ?: "Not available",
            endDateLabel = previewEpisode?.let {
                if (it.isActive) "Present" else formatDisplayDateLabel(maxOf(it.startEpochMinutes, it.endEpochMinutes))
            } ?: "Not available",
            statusLabel = if (previewEpisode?.isActive == true) "Active" else "Resolved",
            durationDays = previewEpisode?.durationDays() ?: 1,
            notes = previewEpisode?.let { selected ->
                episodes.firstOrNull { it.id == selected.id }?.notes
            }
        ),
        entries = previewEntries,
        medications = previewMedications
    )

    return ReportViewState(
        pet = pet,
        activeEpisode = ActiveEpisodeSummary(
            title = activeEpisode?.title ?: "No active episode",
            startLabel = activeEpisode?.let { formatShortDisplayDateLabel(it.startEpochMinutes) } ?: "No records yet",
            statusLabel = if (activeEpisode?.isActive == true) "Active" else "Idle"
        ),
        previousReports = historyEpisodes.filterNot { it.isActive }.take(3).map {
            PreviousReportSummary(it.title, it.periodLabel)
        },
        preview = preview
    )
}

interface PdfGenerator {
    fun generate(report: ReportModel): GeneratedReportFile
}

data class GeneratedReportFile(
    val fileName: String,
    val bytes: ByteArray,
    val mimeType: String = "application/pdf"
)

class SimplePdfGenerator : PdfGenerator {
    override fun generate(report: ReportModel): GeneratedReportFile {
        return GeneratedReportFile(
            fileName = "${report.pet.name}-${report.title}-report"
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "-")
                .trim('-')
                .ifBlank { "carelog-report" } + ".pdf",
            bytes = PdfDocumentBuilder().build(report)
        )
    }
}

class ShareReportUseCase(
    private val pdfGenerator: PdfGenerator = SimplePdfGenerator()
) {
    fun buildPdf(report: ReportModel): GeneratedReportFile = pdfGenerator.generate(report)

    fun buildText(report: ReportModel): String = buildString {
        appendLine("CareLog Pets")
        appendLine("Generated: ${report.generatedAtLabel}")
        appendLine()
        appendLine(report.pet.name)
        appendLine("${report.pet.speciesLabel} • ${report.pet.breed} • ${report.pet.sexLabel} • ${report.pet.ageLabel}")
        appendLine("Weight: ${report.pet.weightLabel}")
        appendLine("Sterilized: ${report.pet.sterilizedLabel}")
        appendLine("Known allergies: ${report.pet.allergies}")
        appendLine(report.title)
        appendLine("${report.startDateLabel} - ${report.endDateLabel}")
        appendLine("Status: ${report.statusLabel}")
        report.episodeNotes?.let { appendLine("Episode notes: $it") }
        appendLine()
        appendLine("Summary")
        appendLine("Duration: ${report.durationLabel}")
        appendLine("Entries: ${report.entryCountLabel}")
        appendLine("Health records: ${report.symptomCountLabel}")
        appendLine("Medications: ${report.medicationCountLabel}")
        appendLine("Weight: ${report.weightLabel}")
        appendLine()
        appendLine("Clinical snapshot")
        report.snapshot.forEach { item ->
            appendLine("- ${item.label}: ${item.value}${item.detail?.let { " ($it)" }.orEmpty()}")
        }
        appendLine()
        appendLine("Symptoms and observations")
        report.observations.forEach { observation ->
            appendLine("- ${observation.typeLabel}: ${observation.latestValue} (${observation.countLabel})")
            appendLine("  First: ${observation.firstRecordedLabel}")
            appendLine("  Latest: ${observation.latestRecordedLabel}")
        }
        if (report.measurements.isNotEmpty()) {
            appendLine()
            appendLine("Measurements")
            report.measurements.forEach { measurement ->
                appendLine("- ${measurement.typeLabel}: ${measurement.latestValue}")
                measurement.rangeLabel?.let { appendLine("  Range: $it") }
                measurement.changeLabel?.let { appendLine("  Change: $it") }
                measurement.readings.forEach { reading ->
                    appendLine("  ${reading.dateLabel}, ${reading.timeLabel}: ${reading.value}")
                }
            }
        }
        appendLine()
        appendLine("Medications")
        report.medications.forEach { medication ->
            appendLine("- ${medication.name}: ${medication.doseLabel}, ${medication.formLabel}")
            appendLine("  ${medication.doseCountLabel}; given by ${medication.administeredByLabel}")
            medication.administrations.forEach { administration ->
                appendLine("  ${administration.dateLabel}, ${administration.timeLabel}: ${administration.administeredBy}")
            }
            medication.nextDueLabel?.let { appendLine("  Next due: $it") }
        }
        appendLine()
        appendLine("Timeline")
        report.timeline.forEach { day ->
            appendLine(day.dateLabel)
            day.items.forEach { item ->
                appendLine("  ${item.time} ${item.typeLabel}: ${item.title} - ${item.detail}")
                item.addedBy?.let { appendLine("    Given by $it") }
                item.note?.let { appendLine("    Note: $it") }
            }
        }
        appendLine()
        appendLine("Notes")
        report.notes.forEach { appendLine("- ${it.dateLabel} • ${it.typeLabel}: ${it.text}") }
        appendLine()
        appendLine("This report contains owner-recorded observations and does not replace a veterinary examination.")
    }

    fun availableActions(): List<String> = listOf("Share PDF", "Share Text", "Print")
}

interface ReportShareHandler {
    fun sharePdf(report: ReportModel)
    fun shareText(report: ReportModel)
    fun printReport(report: ReportModel)
}

object NoOpReportShareHandler : ReportShareHandler {
    override fun sharePdf(report: ReportModel) = Unit
    override fun shareText(report: ReportModel) = Unit
    override fun printReport(report: ReportModel) = Unit
}

private data class PdfTextLine(
    val text: String,
    val fontSize: Int = 12,
    val gapAfter: Int = 7,
    val indent: Int = 0
)

private class PdfDocumentBuilder {
    fun build(report: ReportModel): ByteArray {
        val pages = buildPages(report)
        val objects = mutableListOf<String>()
        objects += "<< /Type /Catalog /Pages 2 0 R >>"
        objects += buildPagesObject(pages.size)
        objects += "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"

        pages.forEach { content ->
            val contentObjectNumber = objects.size + 2
            objects += buildPageObject(contentObjectNumber)
            objects += buildContentStream(content)
        }

        val pdf = StringBuilder()
        pdf.append("%PDF-1.4\n")
        val offsets = mutableListOf(0)
        objects.forEachIndexed { index, objectBody ->
            offsets += pdf.length
            pdf.append("${index + 1} 0 obj\n")
            pdf.append(objectBody)
            pdf.append("\nendobj\n")
        }
        val xrefOffset = pdf.length
        pdf.append("xref\n")
        pdf.append("0 ${objects.size + 1}\n")
        pdf.append("0000000000 65535 f \n")
        offsets.drop(1).forEach { offset ->
            pdf.append(offset.toString().padStart(10, '0'))
            pdf.append(" 00000 n \n")
        }
        pdf.append("trailer\n")
        pdf.append("<< /Size ${objects.size + 1} /Root 1 0 R >>\n")
        pdf.append("startxref\n")
        pdf.append(xrefOffset)
        pdf.append("\n%%EOF")
        return pdf.toString().encodeToByteArray()
    }

    private fun buildPages(report: ReportModel): List<String> {
        val logicalPages = buildSections(report).flatMap(::paginate)
        return logicalPages.mapIndexed { index, lines ->
            buildPageContent(
                lines = lines,
                pageNumber = index + 1,
                pageCount = logicalPages.size,
                generatedAtLabel = report.generatedAtLabel
            )
        }
    }

    private fun buildSections(report: ReportModel): List<List<PdfTextLine>> {
        val cover = buildList {
            add(PdfTextLine("CareLog Pets", fontSize = 24, gapAfter = 22))
            add(PdfTextLine("Veterinary care report", fontSize = 14, gapAfter = 20))
            add(PdfTextLine(report.pet.name, fontSize = 20, gapAfter = 8))
            add(PdfTextLine("${report.pet.speciesLabel} | ${report.pet.breed} | ${report.pet.sexLabel} | ${report.pet.ageLabel}"))
            add(PdfTextLine("Current weight: ${report.pet.weightLabel}"))
            add(PdfTextLine("Sterilized: ${report.pet.sterilizedLabel}"))
            add(PdfTextLine("Known allergies: ${report.pet.allergies}", gapAfter = 16))
            add(PdfTextLine(report.title, fontSize = 20, gapAfter = 10))
            add(PdfTextLine("${report.startDateLabel} - ${report.endDateLabel}"))
            add(PdfTextLine("Status: ${report.statusLabel} | Duration: ${report.durationLabel}", gapAfter = 16))
            report.episodeNotes?.let { add(PdfTextLine("Episode notes: $it", gapAfter = 16)) }
            add(PdfTextLine("Report summary", fontSize = 17, gapAfter = 10))
            add(PdfTextLine("Total entries: ${report.entryCountLabel}"))
            add(PdfTextLine("Health records: ${report.symptomCountLabel}"))
            add(PdfTextLine("Medications: ${report.medicationCountLabel}"))
            add(PdfTextLine("Generated: ${report.generatedAtLabel}", gapAfter = 14))
            add(PdfTextLine("Pet profile notes: ${report.pet.profileNotes.ifBlank { "None recorded" }}"))
        }

        val observations = buildList {
            add(PdfTextLine("Clinical snapshot", fontSize = 20, gapAfter = 14))
            report.snapshot.forEach { item ->
                add(PdfTextLine("${item.label}: ${item.value}"))
                item.detail?.let { add(PdfTextLine(it, fontSize = 10, gapAfter = 8, indent = 16)) }
            }
            add(PdfTextLine("", gapAfter = 10))
            add(PdfTextLine("Symptoms and observations", fontSize = 20, gapAfter = 14))
            if (report.observations.isEmpty()) {
                add(PdfTextLine("No symptoms or observations recorded in this episode."))
            }
            report.observations.forEach { observation ->
                add(PdfTextLine("${observation.typeLabel} | ${observation.countLabel}", fontSize = 15, gapAfter = 7))
                add(PdfTextLine("Latest: ${observation.latestValue}", indent = 14))
                add(PdfTextLine("First recorded: ${observation.firstRecordedLabel}", fontSize = 10, indent = 14))
                add(PdfTextLine("Latest recorded: ${observation.latestRecordedLabel}", fontSize = 10, indent = 14))
                if (observation.recordedValues.size > 1) {
                    add(PdfTextLine("Recorded values: ${observation.recordedValues.joinToString("; ")}", fontSize = 10, gapAfter = 10, indent = 14))
                }
            }
            if (report.measurements.isNotEmpty()) {
                add(PdfTextLine("", gapAfter = 10))
                add(PdfTextLine("Measurements", fontSize = 20, gapAfter = 14))
                report.measurements.forEach { measurement ->
                    add(PdfTextLine("${measurement.typeLabel} | Latest: ${measurement.latestValue}", fontSize = 15))
                    measurement.rangeLabel?.let { add(PdfTextLine("Range: $it", indent = 14)) }
                    measurement.changeLabel?.let { add(PdfTextLine("Change: $it", indent = 14)) }
                    measurement.readings.forEach { reading ->
                        add(PdfTextLine("${reading.dateLabel}, ${reading.timeLabel}: ${reading.value}", fontSize = 10, indent = 14))
                    }
                    add(PdfTextLine("", gapAfter = 8))
                }
            }
        }

        val medications = buildList {
            add(PdfTextLine("Medications", fontSize = 20, gapAfter = 14))
            if (report.medications.isEmpty()) add(PdfTextLine("No medication recorded in this episode."))
            report.medications.forEach { medication ->
                add(PdfTextLine(medication.name, fontSize = 16, gapAfter = 7))
                add(PdfTextLine("Dose: ${medication.doseLabel} | Form: ${medication.formLabel}", indent = 14))
                add(PdfTextLine("${medication.doseCountLabel} | Given by: ${medication.administeredByLabel}", indent = 14))
                add(PdfTextLine("First: ${medication.firstGivenLabel}", fontSize = 10, indent = 14))
                add(PdfTextLine("Latest: ${medication.lastGivenLabel}", fontSize = 10, indent = 14))
                medication.nextDueLabel?.let { add(PdfTextLine("Next due: $it", fontSize = 10, indent = 14)) }
                add(PdfTextLine("Administration history", fontSize = 12, gapAfter = 6, indent = 14))
                medication.administrations.forEach { administration ->
                    add(PdfTextLine("${administration.dateLabel}, ${administration.timeLabel} | ${administration.administeredBy}", fontSize = 10, indent = 28))
                }
                medication.notes.forEach { add(PdfTextLine("Note: $it", fontSize = 10, indent = 14)) }
                add(PdfTextLine("", gapAfter = 10))
            }
        }

        val timeline = buildList {
            add(PdfTextLine("Complete timeline", fontSize = 20, gapAfter = 14))
            if (report.timeline.isEmpty()) add(PdfTextLine("No entries recorded in this episode."))
            report.timeline.forEach { day ->
                add(PdfTextLine(day.dateLabel, fontSize = 16, gapAfter = 8))
                day.items.forEach { item ->
                    add(PdfTextLine("${item.time} | ${item.typeLabel} | ${item.title}", fontSize = 12, gapAfter = 5, indent = 8))
                    add(PdfTextLine(item.detail, fontSize = 10, indent = 22))
                    item.addedBy?.let { add(PdfTextLine("Given by: $it", fontSize = 10, indent = 22)) }
                    item.note?.let { add(PdfTextLine("Note: $it", fontSize = 10, gapAfter = 8, indent = 22)) }
                    if (item.hasPhoto) add(PdfTextLine("Photo attached", fontSize = 10, indent = 22))
                }
                add(PdfTextLine("", gapAfter = 8))
            }
        }

        val notes = buildList {
            add(PdfTextLine("Notes", fontSize = 20, gapAfter = 14))
            if (report.notes.isEmpty()) add(PdfTextLine("No notes recorded in this episode."))
            report.notes.forEach { note ->
                add(PdfTextLine("${note.dateLabel} | ${note.typeLabel}", fontSize = 12, gapAfter = 5))
                add(PdfTextLine(note.text, fontSize = 11, gapAfter = 10, indent = 14))
            }
            add(PdfTextLine("", gapAfter = 14))
            add(PdfTextLine("Important information", fontSize = 16, gapAfter = 10))
            add(
                PdfTextLine(
                    "This report contains owner-recorded observations and does not replace a veterinary examination. Contact a veterinarian if the pet's condition is concerning or worsening.",
                    fontSize = 10
                )
            )
        }
        return listOf(cover, observations, medications, timeline, notes)
    }

    private fun paginate(lines: List<PdfTextLine>): List<List<PdfTextLine>> {
        val pages = mutableListOf<MutableList<PdfTextLine>>()
        var page = mutableListOf<PdfTextLine>()
        var remainingHeight = 720
        val continuationHeader = lines.firstOrNull()?.text?.takeIf { it.isNotBlank() }?.let {
            PdfTextLine("$it (continued)", fontSize = 16, gapAfter = 12)
        }
        lines.flatMap(::wrapLine).forEach { line ->
            val lineHeight = line.fontSize + line.gapAfter
            if (page.isNotEmpty() && remainingHeight - lineHeight < 0) {
                pages += page
                page = mutableListOf()
                remainingHeight = 720
                continuationHeader?.let {
                    page += it
                    remainingHeight -= it.fontSize + it.gapAfter
                }
            }
            page += line
            remainingHeight -= lineHeight
        }
        if (page.isNotEmpty()) pages += page
        return pages.ifEmpty { listOf(emptyList()) }
    }

    private fun wrapLine(line: PdfTextLine): List<PdfTextLine> {
        if (line.text.isBlank()) return listOf(line)
        val availableWidth = (480 - line.indent).coerceAtLeast(120)
        val maxCharacters = (availableWidth / (line.fontSize * 0.52)).toInt().coerceAtLeast(18)
        if (line.text.length <= maxCharacters) return listOf(line)
        val wrapped = mutableListOf<String>()
        var current = ""
        line.text.split(Regex("\\s+")).forEach { word ->
            if (current.isEmpty()) {
                current = word
            } else if (current.length + 1 + word.length <= maxCharacters) {
                current += " $word"
            } else {
                wrapped += current
                current = word
            }
        }
        if (current.isNotEmpty()) wrapped += current
        return wrapped.mapIndexed { index, text ->
            line.copy(
                text = text,
                gapAfter = if (index == wrapped.lastIndex) line.gapAfter else 2
            )
        }
    }

    private fun buildPagesObject(pageCount: Int): String {
        val kids = buildString {
            repeat(pageCount) { index ->
                append("${4 + index * 2} 0 R ")
            }
        }.trim()
        return "<< /Type /Pages /Count $pageCount /Kids [ $kids ] >>"
    }

    private fun buildPageObject(contentObjectNumber: Int): String =
        "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents $contentObjectNumber 0 R >>"

    private fun buildContentStream(content: String): String =
        "<< /Length ${content.encodeToByteArray().size} >>\nstream\n$content\nendstream"

    private fun buildPageContent(
        lines: List<PdfTextLine>,
        pageNumber: Int,
        pageCount: Int,
        generatedAtLabel: String
    ): String {
        val builder = StringBuilder()
        var y = 790
        lines.forEach { line ->
            if (line.text.isNotEmpty()) {
                builder.append("BT /F1 ${line.fontSize} Tf ${56 + line.indent} $y Td (${line.text.escapePdfText()}) Tj ET\n")
            }
            y -= line.gapAfter + line.fontSize
        }
        builder.append("BT /F1 8 Tf 56 38 Td (CareLog Pets | Generated ${generatedAtLabel.escapePdfText()}) Tj ET\n")
        builder.append("BT /F1 8 Tf 56 24 Td (Owner-recorded observations; not a substitute for veterinary examination.) Tj ET\n")
        builder.append("BT /F1 8 Tf 500 24 Td (Page $pageNumber of $pageCount) Tj ET\n")
        return builder.toString()
    }
}

private fun String.escapePdfText(): String =
    toPdfSafeText()
        .replace("\\", "\\\\")
        .replace("(", "\\(")
        .replace(")", "\\)")

private fun String.toPdfSafeText(): String =
    replace("•", "|")
        .replace("–", "-")
        .replace("—", "-")
        .replace("°", " deg ")
        .replace("ă", "a").replace("Ă", "A")
        .replace("â", "a").replace("Â", "A")
        .replace("î", "i").replace("Î", "I")
        .replace("ș", "s").replace("Ș", "S")
        .replace("ş", "s").replace("Ş", "S")
        .replace("ț", "t").replace("Ț", "T")
        .replace("ţ", "t").replace("Ţ", "T")
        .replace("’", "'")
        .replace("“", "\"")
        .replace("”", "\"")
