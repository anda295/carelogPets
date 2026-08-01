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
        get() = durationDays()

    fun durationDays(nowEpochMinutes: Long = Clock.System.now().toEpochMilliseconds() / 60_000L): Int {
        val effectiveEnd = if (isActive) nowEpochMinutes else endEpochMinutes
        return (epochDay(maxOf(startEpochMinutes, effectiveEnd)) - epochDay(startEpochMinutes) + 1)
            .toInt()
            .coerceAtLeast(1)
    }

    val periodLabel: String
        get() {
            val start = formatDisplayDateLabel(startEpochMinutes)
            val end = formatDisplayDateLabel(maxOf(startEpochMinutes, endEpochMinutes))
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

fun buildHistoryEpisodes(
    careRecords: List<CareRecord>,
    storedEpisodes: List<Episode>
): List<HistoryEpisode> {
    return storedEpisodes
        .sortedByDescending { it.startEpochMinutes }
        .map { episode ->
            val linkedRecords = careRecords
                .filter { it.episodeId == episode.id }
                .sortedByDescending { it.occurredAtEpochMinutes }
            HistoryEpisode(
                id = episode.id,
                title = episode.title,
                color = inferEpisodeColor(linkedRecords.firstOrNull()?.type ?: CareRecordType.Note),
                startEpochMinutes = episode.startEpochMinutes,
                endEpochMinutes = maxOf(
                    episode.startEpochMinutes,
                    episode.endEpochMinutes
                        ?: linkedRecords.maxOfOrNull { it.occurredAtEpochMinutes }
                        ?: episode.startEpochMinutes
                ),
                isActive = episode.status == EpisodeStatus.ACTIVE,
                records = linkedRecords
            )
        }
        .sortedByDescending { if (it.isActive) Long.MAX_VALUE else it.endEpochMinutes }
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
    val filteredHistoryEpisodes = historyEpisodes.filter { episode ->
        filters.matchesEpisode(episode, nowEpochMinutes)
    }

    val items = when (selectedFilter) {
        HistoryFilter.ALL -> {
            filteredCareRecords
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
            filteredCareRecords
                .filter { it.type == CareRecordType.Medication }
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
        pet = petProfile.takeIf { it.name.isNotBlank() }?.toHomePetUi(),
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
        filters.matchesEpisode(episode, nowEpochMinutes)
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
        pet = petProfile.takeIf { it.name.isNotBlank() }?.toHomePetUi(),
        selectedFilter = selectedFilter,
        activeEpisode = visibleActiveEpisode,
        pastEpisodes = visiblePastEpisodes,
        isEmpty = visibleActiveEpisode == null && visiblePastEpisodes.isEmpty()
    )
}

private fun HistoryFiltersState.matchesEpisode(
    episode: HistoryEpisode,
    anchorEpochMinutes: Long
): Boolean {
    if (episode.records.isNotEmpty()) {
        return episode.records.any {
            matches(it.type, it.occurredAtEpochMinutes, anchorEpochMinutes)
        }
    }

    if (includedTypes != CareRecordType.entries.toSet()) return false
    return when (period) {
        HistoryPeriodFilter.LAST_7_DAYS -> episode.startEpochMinutes >= anchorEpochMinutes - (7 * 24 * 60)
        HistoryPeriodFilter.LAST_30_DAYS -> episode.startEpochMinutes >= anchorEpochMinutes - (30 * 24 * 60)
        HistoryPeriodFilter.LAST_3_MONTHS -> episode.startEpochMinutes >= anchorEpochMinutes - (90 * 24 * 60)
        HistoryPeriodFilter.ALL_TIME -> true
    }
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
        val day = epochDay(record.occurredAtEpochMinutes)
        val item = record.toHistoryTimelineItemUi(
            dateLabel = if (lastDay != day) timelineDateRailLabel(record.occurredAtEpochMinutes, nowEpochMinutes) else null
        )
        lastDay = day
        item
    }
}

fun CareRecord.toHistoryTimelineItemUi(dateLabel: String? = null): HistoryTimelineItemUi {
    val content = timelineContent()
    return HistoryTimelineItemUi(
        id = id,
        dateLabel = dateLabel,
        title = content.first,
        subtitle = content.second,
        timeLabel = formatDisplayTimeLabel(occurredAtEpochMinutes),
        type = type,
        accent = type.historyAccent(),
        epochMinutes = occurredAtEpochMinutes
    )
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
    val durationDays = (epochDay(maxOf(startEpochMinutes, effectiveEnd)) - epochDay(startEpochMinutes) + 1)
        .toInt()
        .coerceAtLeast(1)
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
            vomitingCount = vomitingRecords.size,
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
    vomitingCount: Int,
    nowEpochMinutes: Long
): String {
    if (latestVomitEpochMinutes == null || vomitingCount == 0) return "None recorded"

    val hoursSince = ((nowEpochMinutes - latestVomitEpochMinutes).coerceAtLeast(0L)) / 60L
    val countLabel = "$vomitingCount episode" + if (vomitingCount == 1) "" else "s"
    return when {
        hoursSince < 1L -> "$countLabel • just now"
        hoursSince < 24L -> "$countLabel • ${hoursSince}h ago"
        else -> "$countLabel • ${hoursSince / 24L}d ago"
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
