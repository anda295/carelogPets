package co.betafocus.carelog.pets

data class ReportPet(
    val name: String,
    val breed: String,
    val ageLabel: String,
    val weightLabel: String,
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
    val doseCountLabel: String,
    val schedule: List<String>
)

data class ReportTimelineItem(
    val time: String,
    val label: String
)

data class ReportTimelineDay(
    val dateLabel: String,
    val items: List<ReportTimelineItem>
)

data class ReportModel(
    val pet: ReportPet,
    val title: String,
    val startDateLabel: String,
    val endDateLabel: String,
    val statusLabel: String,
    val durationLabel: String,
    val entryCountLabel: String,
    val symptomCountLabel: String,
    val medicationCountLabel: String,
    val weightLabel: String,
    val symptoms: List<String>,
    val medications: List<ReportMedicationSummary>,
    val timeline: List<ReportTimelineDay>,
    val notes: List<String>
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
    val statusLabel: String
)

class GenerateReportUseCase {
    operator fun invoke(
        pet: ReportPet,
        episode: EpisodeReportSource,
        entries: List<CareRecord>,
        medications: List<MedicationRecord>
    ): ReportModel {
        val sortedEntries = entries.sortedByDescending { it.occurredAtEpochMinutes }
        val notes = entries.mapNotNull { it.note.trim().takeIf(String::isNotEmpty) }
            .distinct()
            .take(3)
            .ifEmpty {
                listOf(
                    "Much more active today.",
                    "Normal stool.",
                    "Appetite almost normal."
                )
            }

        val medicationSummaries = medications
            .groupBy { it.name }
            .entries
            .take(2)
            .map { (name, doses) ->
                ReportMedicationSummary(
                    name = name,
                    doseCountLabel = "${doses.size} doses",
                    schedule = doses
                        .sortedBy { it.occurredAtEpochMinutes }
                        .take(3)
                        .map { dose ->
                            formatDisplayTimeLabel(dose.occurredAtEpochMinutes)
                        }
                        .ifEmpty { listOf("08:00", "12:00", "20:00", "...") }
                )
            }
            .ifEmpty {
                listOf(
                    ReportMedicationSummary(
                        name = "Carprofen",
                        doseCountLabel = "6 doses",
                        schedule = listOf("12 May", "08:00", "12:00", "20:00", "...")
                    ),
                    ReportMedicationSummary(
                        name = "Probiotic",
                        doseCountLabel = "3 doses",
                        schedule = emptyList()
                    )
                )
            }

        val symptoms = entries
            .filter { it.type != CareRecordType.Medication && it.type != CareRecordType.Note }
            .map { it.subtitle.substringBefore(" •").trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(4)
            .ifEmpty { listOf("Observation") }

        val timeline = sortedEntries
            .groupBy { formatShortDisplayDateLabel(it.occurredAtEpochMinutes) }
            .entries
            .take(4)
            .map { (date, dayEntries) ->
                ReportTimelineDay(
                    dateLabel = date,
                    items = dayEntries
                        .sortedBy { it.occurredAtEpochMinutes }
                        .map { entry ->
                            ReportTimelineItem(
                                time = formatDisplayTimeLabel(entry.occurredAtEpochMinutes),
                                label = entry.subtitle
                            )
                        }
                )
            }

        return ReportModel(
            pet = pet,
            title = episode.title,
            startDateLabel = episode.startDateLabel,
            endDateLabel = episode.endDateLabel,
            statusLabel = episode.statusLabel,
            durationLabel = "${entries.map { epochDay(it.occurredAtEpochMinutes) }.distinct().size.coerceAtLeast(1)} days",
            entryCountLabel = entries.size.toString(),
            symptomCountLabel = entries.count { it.type != CareRecordType.Medication && it.type != CareRecordType.Note }.toString(),
            medicationCountLabel = medicationSummaries.size.toString(),
            weightLabel = pet.weightLabel,
            symptoms = symptoms,
            medications = medicationSummaries,
            timeline = timeline,
            notes = notes
        )
    }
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
        breed = petProfile.breed.ifBlank { petProfile.species.displayLabel() },
        ageLabel = petProfile.ageLabel(),
        weightLabel = petProfile.weightLabel(),
        photoPath = petProfile.photoPath
    )

    val activeEpisode = historyEpisodes.firstOrNull()
    val previewEpisode = activeEpisode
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
            endDateLabel = previewEpisode?.let { formatDisplayDateLabel(it.endEpochMinutes) } ?: "Not available",
            statusLabel = if (previewEpisode?.isActive != false) "Active" else "Closed"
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
        previousReports = historyEpisodes.drop(1).take(3).map {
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
            fileName = "report.pdf",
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
        appendLine(report.pet.name)
        appendLine(report.pet.breed)
        appendLine(report.title)
        appendLine("${report.startDateLabel} - ${report.endDateLabel}")
        appendLine("Status: ${report.statusLabel}")
        appendLine()
        appendLine("Summary")
        appendLine("Duration: ${report.durationLabel}")
        appendLine("Entries: ${report.entryCountLabel}")
        appendLine("Symptoms: ${report.symptomCountLabel}")
        appendLine("Medications: ${report.medicationCountLabel}")
        appendLine("Weight: ${report.weightLabel}")
        appendLine()
        appendLine("Symptoms")
        report.symptoms.forEach { appendLine("- $it") }
        appendLine()
        appendLine("Notes")
        report.notes.forEach { appendLine(it) }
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
    val gapAfter: Int = 8
)

private class PdfDocumentBuilder {
    fun build(report: ReportModel): ByteArray {
        val pages = buildPages(report)
        val objects = mutableListOf<String>()
        objects += "<< /Type /Catalog /Pages 2 0 R >>"
        objects += buildPagesObject(pages.size)
        objects += "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>"

        val pageObjectNumbers = mutableListOf<Int>()
        pages.forEach { content ->
            val contentObjectNumber = objects.size + 4
            pageObjectNumbers += objects.size + 3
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
        val coverPage = listOf(
            PdfTextLine("CareLog Pets", fontSize = 24, gapAfter = 26),
            PdfTextLine(report.pet.name, fontSize = 20, gapAfter = 10),
            PdfTextLine(report.pet.breed, fontSize = 14, gapAfter = 10),
            PdfTextLine(report.pet.ageLabel, fontSize = 14, gapAfter = 24),
            PdfTextLine(report.title, fontSize = 22, gapAfter = 16),
            PdfTextLine("${report.startDateLabel} - ${report.endDateLabel}", fontSize = 14, gapAfter = 12),
            PdfTextLine("Status: ${report.statusLabel}", fontSize = 14, gapAfter = 26),
            PdfTextLine("Summary", fontSize = 18, gapAfter = 14),
            PdfTextLine("Duration: ${report.durationLabel}"),
            PdfTextLine("Entries: ${report.entryCountLabel}"),
            PdfTextLine("Symptoms: ${report.symptomCountLabel}"),
            PdfTextLine("Medications: ${report.medicationCountLabel}"),
            PdfTextLine("Weight: ${report.weightLabel}", gapAfter = 20)
        )

        val timelinePage = buildList {
            add(PdfTextLine("Timeline", fontSize = 20, gapAfter = 18))
            report.timeline.forEach { day ->
                add(PdfTextLine(day.dateLabel, fontSize = 16, gapAfter = 10))
                day.items.forEach { item ->
                    add(
                        PdfTextLine(
                            text = if (item.label.isBlank()) item.time else "${item.time}  ${item.label}",
                            fontSize = 12,
                            gapAfter = 8
                        )
                    )
                }
                add(PdfTextLine("", gapAfter = 10))
            }
        }

        val closingPage = buildList {
            add(PdfTextLine("Medications", fontSize = 20, gapAfter = 18))
            report.medications.forEach { medication ->
                add(PdfTextLine(medication.name, fontSize = 15, gapAfter = 8))
                add(PdfTextLine(medication.doseCountLabel))
                medication.schedule.forEach { schedule ->
                    add(PdfTextLine(schedule))
                }
                add(PdfTextLine("", gapAfter = 10))
            }
            add(PdfTextLine("Symptoms", fontSize = 20, gapAfter = 18))
            report.symptoms.forEach { symptom ->
                add(PdfTextLine("- $symptom"))
            }
            add(PdfTextLine("", gapAfter = 14))
            add(PdfTextLine("Notes", fontSize = 20, gapAfter = 18))
            report.notes.forEach { note ->
                add(PdfTextLine(note))
            }
        }

        return listOf(
            buildPageContent(coverPage),
            buildPageContent(timelinePage),
            buildPageContent(closingPage)
        )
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

    private fun buildPageContent(lines: List<PdfTextLine>): String {
        val builder = StringBuilder()
        var y = 790
        lines.forEach { line ->
            if (line.text.isNotEmpty()) {
                builder.append("BT /F1 ${line.fontSize} Tf 56 $y Td (${line.text.escapePdfText()}) Tj ET\n")
            }
            y -= line.gapAfter + line.fontSize
            if (y < 60) y = 60
        }
        return builder.toString()
    }
}

private fun String.escapePdfText(): String =
    replace("\\", "\\\\")
        .replace("(", "\\(")
        .replace(")", "\\)")
