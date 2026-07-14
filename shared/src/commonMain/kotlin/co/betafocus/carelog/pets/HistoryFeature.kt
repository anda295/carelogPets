package co.betafocus.carelog.pets

import androidx.compose.ui.graphics.Color
import kotlin.time.Clock

enum class HistoryFilter {
    ALL,
    EPISODES,
    MEDICATIONS,
    HEALTH_RECORDS
}

enum class EpisodeFilter {
    ALL,
    ACTIVE,
    RESOLVED
}

enum class EpisodeStatusUi {
    ACTIVE,
    RESOLVED
}

enum class EpisodeIcon {
    DIGESTIVE,
    ACTIVITY,
    WEIGHT,
    TEMPERATURE,
    GENERAL
}

data class EpisodeSummaryUi(
    val vomitingLabel: String?,
    val appetiteLabel: String?,
    val nextDoseLabel: String?
)

data class EpisodesEpisodeUi(
    val id: String,
    val title: String,
    val status: EpisodeStatusUi,
    val startDateLabel: String,
    val endDateLabel: String?,
    val durationLabel: String,
    val icon: EpisodeIcon,
    val summary: EpisodeSummaryUi?
)

data class EpisodesViewState(
    val pet: HomePetUi?,
    val selectedFilter: EpisodeFilter,
    val activeEpisode: EpisodesEpisodeUi?,
    val pastEpisodes: List<EpisodesEpisodeUi>,
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false
)

data class HistoryViewState(
    val pet: HomePetUi?,
    val selectedFilter: HistoryFilter,
    val groups: List<HistoryMonthGroup>,
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false
)

data class HistoryMonthGroup(
    val monthLabel: String,
    val items: List<HistoryTimelineItemUi>
)

data class HistoryTimelineItemUi(
    val id: String,
    val dateLabel: String?,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val type: CareRecordType,
    val accent: EntryAccent,
    val epochMinutes: Long,
    val isEpisode: Boolean = false
)

data class HistoryEpisode(
    val id: String,
    val title: String,
    val color: Color,
    val startEpochMinutes: Long,
    val endEpochMinutes: Long,
    val isActive: Boolean,
    val records: List<CareRecord>
) {
    val dayCount: Int
        get() = records.map { epochDay(it.occurredAtEpochMinutes) }.distinct().size.coerceAtLeast(1)

    val periodLabel: String
        get() {
            val start = formatDisplayDateLabel(startEpochMinutes)
            val end = formatDisplayDateLabel(endEpochMinutes)
            return if (start == end) start else "$start - $end"
        }

    val timelineDateLabel: String
        get() = formatShortDisplayDateLabel(startEpochMinutes)

    val timelineStatusLabel: String
        get() = if (isActive) "Active until present" else periodLabel

    val startedLabel: String
        get() = formatDisplayDateLabel(startEpochMinutes)

    val symptomTags: List<String>
        get() = records
            .filter { it.type != CareRecordType.Medication && it.type != CareRecordType.Note }
            .map { it.subtitle.substringBefore(" •").trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(3)

    val medicationCount: Int
        get() = records.count { it.type == CareRecordType.Medication }

    val symptomCount: Int
        get() = records.count { it.type != CareRecordType.Medication && it.type != CareRecordType.Note }

    val noteCount: Int
        get() = records.count { it.type == CareRecordType.Note || it.note.isNotBlank() }
}

fun buildHistoryEpisodes(careRecords: List<CareRecord>): List<HistoryEpisode> {
    if (careRecords.isEmpty()) return emptyList()
    val sorted = careRecords.sortedBy { it.occurredAtEpochMinutes }
    val clusters = mutableListOf<MutableList<CareRecord>>()

    sorted.forEach { record ->
        val lastCluster = clusters.lastOrNull()
        val lastRecord = lastCluster?.lastOrNull()
        if (
            lastCluster != null &&
            lastRecord != null &&
            inferEpisodeTitle(record.type) == inferEpisodeTitle(lastRecord.type) &&
            epochDay(record.occurredAtEpochMinutes) - epochDay(lastRecord.occurredAtEpochMinutes) <= 1
        ) {
            lastCluster += record
        } else {
            clusters += mutableListOf(record)
        }
    }

    return clusters
        .mapIndexed { index, records ->
            val sortedRecords = records.sortedByDescending { it.occurredAtEpochMinutes }
            val first = records.first()
            val start = records.minOf { it.occurredAtEpochMinutes }
            val end = records.maxOf { it.occurredAtEpochMinutes }
            HistoryEpisode(
                id = "episode-$index-${start}",
                title = inferEpisodeTitle(first.type),
                color = inferEpisodeColor(first.type),
                startEpochMinutes = start,
                endEpochMinutes = end,
                isActive = false,
                records = sortedRecords
            )
        }
        .sortedByDescending { it.endEpochMinutes }
        .mapIndexed { index, episode ->
            if (index == 0) episode.copy(isActive = true) else episode
        }
}

fun buildHistoryEpisodes(
    careRecords: List<CareRecord>,
    storedEpisodes: List<Episode>
): List<HistoryEpisode> {
    if (storedEpisodes.isEmpty()) return buildHistoryEpisodes(careRecords)

    val matchedRecords = mutableListOf<CareRecord>()

    val storedHistoryEpisodes = storedEpisodes
        .sortedByDescending { it.startEpochMinutes }
        .map { episode ->
            val linkedRecords = careRecords
                .filter { it.episodeId == episode.id }
                .sortedByDescending { it.occurredAtEpochMinutes }
            val records = if (linkedRecords.isNotEmpty()) {
                linkedRecords
            } else {
                careRecords
                    .filter { record ->
                        record.occurredAtEpochMinutes >= episode.startEpochMinutes &&
                            (episode.endEpochMinutes == null || record.occurredAtEpochMinutes <= episode.endEpochMinutes)
                    }
                    .sortedByDescending { it.occurredAtEpochMinutes }
            }
            matchedRecords += records
            HistoryEpisode(
                id = episode.id,
                title = episode.title,
                color = inferEpisodeColor(records.firstOrNull()?.type ?: CareRecordType.Note),
                startEpochMinutes = episode.startEpochMinutes,
                endEpochMinutes = episode.endEpochMinutes ?: records.maxOfOrNull { it.occurredAtEpochMinutes } ?: episode.startEpochMinutes,
                isActive = episode.status == EpisodeStatus.ACTIVE,
                records = records
            )
        }

    val orphanRecords = careRecords.toMutableList().apply {
        matchedRecords.forEach { matchedRecord -> remove(matchedRecord) }
    }

    return (storedHistoryEpisodes + buildHistoryEpisodes(orphanRecords))
        .sortedByDescending { it.endEpochMinutes }
}

fun historyMonthLabel(epochMinutes: Long): String {
    val label = formatDisplayDateLabel(epochMinutes)
    val parts = label.split(" ")
    return if (parts.size >= 3) "${parts[0].uppercase()} ${parts[2]}" else label.uppercase()
}

fun buildHistoryViewState(
    petProfile: PetProfile,
    careRecords: List<CareRecord>,
    medicationRecords: List<MedicationRecord>,
    historyEpisodes: List<HistoryEpisode>,
    filters: HistoryFiltersState,
    selectedFilter: HistoryFilter
): HistoryViewState {
    val nowEpochMinutes = Clock.System.now().toEpochMilliseconds() / 60_000L
    val filteredCareRecords = careRecords.filter {
        filters.matches(it.type, it.occurredAtEpochMinutes, nowEpochMinutes)
    }
    val filteredMedicationRecords = medicationRecords.filter {
        filters.matches(CareRecordType.Medication, it.occurredAtEpochMinutes, nowEpochMinutes)
    }
    val filteredHistoryEpisodes = historyEpisodes.filter { episode ->
        episode.records.any { filters.matches(it.type, it.occurredAtEpochMinutes, nowEpochMinutes) }
    }

    val items = when (selectedFilter) {
        HistoryFilter.ALL -> {
            (filteredCareRecords + filteredMedicationRecords.map { it.toCareRecord() })
                .sortedByDescending { it.occurredAtEpochMinutes }
                .take(100)
                .toTimelineItems(nowEpochMinutes)
        }
        HistoryFilter.EPISODES -> {
            filteredHistoryEpisodes
                .sortedByDescending { it.endEpochMinutes }
                .take(100)
                .toEpisodeTimelineItems(nowEpochMinutes)
        }
        HistoryFilter.MEDICATIONS -> {
            filteredMedicationRecords
                .map { it.toCareRecord() }
                .sortedByDescending { it.occurredAtEpochMinutes }
                .take(100)
                .toTimelineItems(nowEpochMinutes)
        }
        HistoryFilter.HEALTH_RECORDS -> {
            filteredCareRecords
                .filter { it.type != CareRecordType.Medication }
                .sortedByDescending { it.occurredAtEpochMinutes }
                .take(100)
                .toTimelineItems(nowEpochMinutes)
        }
    }

    return HistoryViewState(
        pet = petProfile.takeIf { it.name.isNotBlank() }?.let {
            HomePetUi(
                name = it.name,
                subtitle = "${it.breed.ifBlank { breedFallback(it.species) }} • ${it.ageLabel()}",
                weightLabel = it.weightLabel(),
                photoPath = it.photoPath
            )
        },
        selectedFilter = selectedFilter,
        groups = items.groupBy { historyMonthLabel(it.epochMinutes) }
            .map { (month, monthItems) -> HistoryMonthGroup(monthLabel = month, items = monthItems) },
        isEmpty = items.isEmpty()
    )
}

fun buildEpisodesViewState(
    petProfile: PetProfile,
    careRecords: List<CareRecord>,
    medicationRecords: List<MedicationRecord>,
    historyEpisodes: List<HistoryEpisode>,
    filters: HistoryFiltersState,
    selectedFilter: EpisodeFilter
): EpisodesViewState {
    val nowEpochMinutes = Clock.System.now().toEpochMilliseconds() / 60_000L
    val filteredCareRecords = careRecords.filter {
        filters.matches(it.type, it.occurredAtEpochMinutes, nowEpochMinutes)
    }
    val filteredMedicationRecords = medicationRecords.filter {
        filters.matches(CareRecordType.Medication, it.occurredAtEpochMinutes, nowEpochMinutes)
    }
    val filteredHistoryEpisodes = historyEpisodes.filter { episode ->
        episode.records.any { filters.matches(it.type, it.occurredAtEpochMinutes, nowEpochMinutes) }
    }
        .sortedByDescending { it.startEpochMinutes }

    val activeEpisode = filteredHistoryEpisodes.firstOrNull { it.isActive }
        ?.toEpisodesEpisodeUi(
            nowEpochMinutes = nowEpochMinutes,
            careRecords = filteredCareRecords,
            medicationRecords = filteredMedicationRecords,
            includeSummary = true
        )

    val pastEpisodes = filteredHistoryEpisodes
        .filterNot { it.isActive }
        .map { episode ->
            episode.toEpisodesEpisodeUi(
                nowEpochMinutes = nowEpochMinutes,
                careRecords = filteredCareRecords,
                medicationRecords = filteredMedicationRecords,
                includeSummary = false
            )
        }

    val visibleActiveEpisode = when (selectedFilter) {
        EpisodeFilter.ALL, EpisodeFilter.ACTIVE -> activeEpisode
        EpisodeFilter.RESOLVED -> null
    }
    val visiblePastEpisodes = when (selectedFilter) {
        EpisodeFilter.ALL, EpisodeFilter.RESOLVED -> pastEpisodes
        EpisodeFilter.ACTIVE -> emptyList()
    }

    return EpisodesViewState(
        pet = petProfile.takeIf { it.name.isNotBlank() }?.let {
            HomePetUi(
                name = it.name,
                subtitle = "${it.breed.ifBlank { breedFallback(it.species) }} • ${it.ageLabel()}",
                weightLabel = it.weightLabel(),
                photoPath = it.photoPath
            )
        },
        selectedFilter = selectedFilter,
        activeEpisode = visibleActiveEpisode,
        pastEpisodes = visiblePastEpisodes,
        isEmpty = visibleActiveEpisode == null && visiblePastEpisodes.isEmpty()
    )
}

fun inferEpisodeColor(type: CareRecordType) = when (type) {
    CareRecordType.Medication,
    CareRecordType.Symptom,
    CareRecordType.Appetite,
    CareRecordType.Stool,
    CareRecordType.Vomit -> Color(0xFF36B978)
    CareRecordType.Activity -> Color(0xFF3287D8)
    CareRecordType.Weight -> Color(0xFF6B50E9)
    CareRecordType.Temperature -> Color(0xFFE96A5D)
    CareRecordType.Note -> Color(0xFFF5A400)
}

private fun List<CareRecord>.toTimelineItems(nowEpochMinutes: Long): List<HistoryTimelineItemUi> {
    var lastDay: Long? = null
    return map { record ->
        val content = record.timelineContent()
        val day = epochDay(record.occurredAtEpochMinutes)
        val item = HistoryTimelineItemUi(
            id = record.id,
            dateLabel = if (lastDay != day) timelineDateRailLabel(record.occurredAtEpochMinutes, nowEpochMinutes) else null,
            title = content.first,
            subtitle = content.second,
            timeLabel = formatDisplayTimeLabel(record.occurredAtEpochMinutes),
            type = record.type,
            accent = record.type.historyAccent(),
            epochMinutes = record.occurredAtEpochMinutes
        )
        lastDay = day
        item
    }
}

private fun List<HistoryEpisode>.toEpisodeTimelineItems(nowEpochMinutes: Long): List<HistoryTimelineItemUi> {
    var lastDay: Long? = null
    return map { episode ->
        val anchorEpochMinutes = if (episode.isActive) episode.startEpochMinutes else episode.endEpochMinutes
        val day = epochDay(anchorEpochMinutes)
        val dayCountLabel = "${episode.dayCount} day" + if (episode.dayCount == 1) "" else "s"
        val subtitle = if (episode.isActive) {
            "Started ${episode.startedLabel} • Active"
        } else {
            "${episode.periodLabel} • $dayCountLabel"
        }
        val item = HistoryTimelineItemUi(
            id = episode.id,
            dateLabel = if (lastDay != day) timelineDateRailLabel(anchorEpochMinutes, nowEpochMinutes) else null,
            title = episode.title,
            subtitle = subtitle,
            timeLabel = if (episode.isActive) "Active" else dayCountLabel,
            type = episode.records.firstOrNull()?.type ?: CareRecordType.Note,
            accent = episode.records.firstOrNull()?.type?.historyAccent() ?: EntryAccent.ORANGE,
            epochMinutes = anchorEpochMinutes,
            isEpisode = true
        )
        lastDay = day
        item
    }
}

private fun CareRecord.timelineContent(): Pair<String, String> =
    when (type) {
        CareRecordType.Medication -> {
            val medicationName = subtitle.substringBefore(" •").ifBlank { title }
            val details = subtitle.substringAfter(" •", "").ifBlank { "Dose given" }
            medicationName to details
        }
        CareRecordType.Symptom -> {
            val symptomName = subtitle.substringBefore(" •").ifBlank { "Symptom" }
            val severity = subtitle.substringAfter("Severity:", "").trim()
            symptomName to if (severity.isNotEmpty()) "Severity: $severity" else subtitle
        }
        CareRecordType.Note -> {
            val notePreview = note.lineSequence().firstOrNull()?.trim().orEmpty()
            "Note" to if (notePreview.isNotEmpty()) notePreview else "Observation"
        }
        else -> title to subtitle
    }

private fun CareRecordType.historyAccent(): EntryAccent =
    when (this) {
        CareRecordType.Medication -> EntryAccent.PURPLE
        CareRecordType.Symptom, CareRecordType.Appetite -> EntryAccent.GREEN
        CareRecordType.Stool -> EntryAccent.BROWN
        CareRecordType.Vomit -> EntryAccent.PINK
        CareRecordType.Activity -> EntryAccent.BLUE
        CareRecordType.Weight -> EntryAccent.INDIGO
        CareRecordType.Temperature, CareRecordType.Note -> EntryAccent.ORANGE
    }

private fun timelineDateRailLabel(
    epochMinutes: Long,
    nowEpochMinutes: Long
): String {
    val shortLabel = formatShortDisplayDateLabel(epochMinutes)
    return if (epochDay(epochMinutes) == epochDay(nowEpochMinutes)) {
        "Today|$shortLabel"
    } else {
        shortLabel
    }
}

private fun breedFallback(species: PetSpecies): String =
    when (species) {
        PetSpecies.DOG -> "Dog"
        PetSpecies.CAT -> "Cat"
    }

private fun HistoryEpisode.toEpisodesEpisodeUi(
    nowEpochMinutes: Long,
    careRecords: List<CareRecord>,
    medicationRecords: List<MedicationRecord>,
    includeSummary: Boolean
): EpisodesEpisodeUi {
    val linkedCareRecords = linkedCareRecords(careRecords)
    val linkedMedicationRecords = linkedMedicationRecords(medicationRecords)
    val effectiveEnd = if (isActive) nowEpochMinutes else endEpochMinutes
    val durationDays = (epochDay(effectiveEnd) - epochDay(startEpochMinutes) + 1).toInt().coerceAtLeast(1)
    return EpisodesEpisodeUi(
        id = id,
        title = title,
        status = if (isActive) EpisodeStatusUi.ACTIVE else EpisodeStatusUi.RESOLVED,
        startDateLabel = formatDisplayDateLabel(startEpochMinutes),
        endDateLabel = if (isActive) null else formatDisplayDateLabel(endEpochMinutes),
        durationLabel = if (isActive) "Day $durationDays" else "$durationDays day" + if (durationDays == 1) "" else "s",
        icon = records.firstOrNull()?.type?.episodeIcon() ?: EpisodeIcon.GENERAL,
        summary = if (includeSummary) {
            buildEpisodeSummary(
                startEpochMinutes = startEpochMinutes,
                nowEpochMinutes = nowEpochMinutes,
                careRecords = linkedCareRecords,
                medicationRecords = linkedMedicationRecords
            )
        } else {
            null
        }
    )
}

private fun HistoryEpisode.linkedCareRecords(
    careRecords: List<CareRecord>
): List<CareRecord> {
    val explicitRecords = careRecords
        .filter { it.episodeId == id }
        .sortedByDescending { it.occurredAtEpochMinutes }
    if (explicitRecords.isNotEmpty()) return explicitRecords
    return records
}

private fun HistoryEpisode.linkedMedicationRecords(
    medicationRecords: List<MedicationRecord>
): List<MedicationRecord> {
    val explicitRecords = medicationRecords
        .filter { it.episodeId == id }
        .sortedByDescending { it.occurredAtEpochMinutes }
    if (explicitRecords.isNotEmpty()) return explicitRecords
    return medicationRecords
        .filter { record ->
            record.occurredAtEpochMinutes >= startEpochMinutes &&
                (isActive || record.occurredAtEpochMinutes <= endEpochMinutes)
        }
        .sortedByDescending { it.occurredAtEpochMinutes }
}

private fun buildEpisodeSummary(
    startEpochMinutes: Long,
    nowEpochMinutes: Long,
    careRecords: List<CareRecord>,
    medicationRecords: List<MedicationRecord>
): EpisodeSummaryUi {
    val vomitingRecords = careRecords
        .filter { it.type == CareRecordType.Vomit }
        .sortedByDescending { it.occurredAtEpochMinutes }
    val latestVomit = vomitingRecords.firstOrNull()
    val appetiteRecords = careRecords
        .filter { it.type == CareRecordType.Appetite }
        .sortedByDescending { it.occurredAtEpochMinutes }
    val nextDoseRecord = medicationRecords
        .filter { !it.nextDose.isBlank() && it.nextDoseEpochMinutes != null }
        .sortedBy { it.nextDoseEpochMinutes ?: Long.MAX_VALUE }
        .firstOrNull { (it.nextDoseEpochMinutes ?: Long.MAX_VALUE) >= nowEpochMinutes }

    return EpisodeSummaryUi(
        vomitingLabel = formatVomitingSummary(
            latestVomitEpochMinutes = latestVomit?.occurredAtEpochMinutes,
            startEpochMinutes = startEpochMinutes,
            nowEpochMinutes = nowEpochMinutes
        ),
        appetiteLabel = appetiteTrendLabel(appetiteRecords),
        nextDoseLabel = nextDoseRecord?.nextDoseEpochMinutes?.let { dueEpochMinutes ->
            formatEpisodeDoseSummary(dueEpochMinutes, nowEpochMinutes)
        } ?: "No dose planned"
    )
}

private fun CareRecordType.episodeIcon(): EpisodeIcon =
    when (this) {
        CareRecordType.Medication,
        CareRecordType.Symptom,
        CareRecordType.Appetite,
        CareRecordType.Stool,
        CareRecordType.Vomit -> EpisodeIcon.DIGESTIVE
        CareRecordType.Activity -> EpisodeIcon.ACTIVITY
        CareRecordType.Weight -> EpisodeIcon.WEIGHT
        CareRecordType.Temperature -> EpisodeIcon.TEMPERATURE
        CareRecordType.Note -> EpisodeIcon.GENERAL
    }

private fun formatVomitingSummary(
    latestVomitEpochMinutes: Long?,
    startEpochMinutes: Long,
    nowEpochMinutes: Long
): String {
    val referenceEpochMinutes = latestVomitEpochMinutes ?: startEpochMinutes
    val hoursSince = ((nowEpochMinutes - referenceEpochMinutes).coerceAtLeast(0L)) / 60L
    return when {
        hoursSince < 1L -> "No episodes recently"
        hoursSince < 24L -> "None for ${hoursSince}h"
        else -> "None for ${hoursSince / 24L}d"
    }
}

private fun appetiteTrendLabel(records: List<CareRecord>): String {
    val latest = records.getOrNull(0)?.subtitle?.appetiteScore() ?: return "No update"
    val previous = records.getOrNull(1)?.subtitle?.appetiteScore()
    return when {
        previous != null && latest > previous -> "Improving"
        previous != null && latest < previous -> "Lower"
        latest >= 4 -> "Good"
        latest == 3 -> "Stable"
        latest == 2 -> "Reduced"
        else -> "Poor"
    }
}

private fun String.appetiteScore(): Int =
    when (trim().lowercase()) {
        "did not eat" -> 1
        "ate a little" -> 2
        "ate partially" -> 3
        "normal" -> 4
        "ate well" -> 5
        "increased appetite" -> 6
        else -> 3
    }

private fun formatEpisodeDoseSummary(
    dueEpochMinutes: Long,
    nowEpochMinutes: Long
): String =
    when {
        dueEpochMinutes < nowEpochMinutes -> "Overdue"
        epochDay(dueEpochMinutes) == epochDay(nowEpochMinutes) -> "Today, ${formatDisplayTimeLabel(dueEpochMinutes)}"
        epochDay(dueEpochMinutes) == epochDay(nowEpochMinutes) + 1 -> "Tomorrow, ${formatDisplayTimeLabel(dueEpochMinutes)}"
        else -> "${formatShortDisplayDateLabel(dueEpochMinutes)}, ${formatDisplayTimeLabel(dueEpochMinutes)}"
    }
