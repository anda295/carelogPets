package co.betafocus.carelog.pets

import kotlin.time.Clock

data class HomePetUi(
    val name: String,
    val subtitle: String,
    val weightLabel: String,
    val photoPath: String,
    val genderLabel: String = "",
    val breedLabel: String = "",
    val birthDateLabel: String = ""
)

internal fun PetProfile.toHomePetUi(): HomePetUi = HomePetUi(
    name = name,
    subtitle = "${breed.ifBlank { species.displayLabel() }} • ${ageLabel()}",
    weightLabel = weightLabel(),
    photoPath = photoPath,
    genderLabel = sex.displayLabel(),
    breedLabel = breed.ifBlank { species.displayLabel() },
    birthDateLabel = birthDate.ifBlank { "Not set" }
)

data class HomeDashboardStatusUi(
    val icon: SummaryIcon,
    val text: String
)

data class SmartSummaryUi(
    val greeting: String,
    val title: String,
    val bullets: List<SmartSummaryBulletUi>,
    val footer: String?
)

enum class SummaryIcon {
    CHECK,
    CALENDAR,
    APPETITE,
    WARNING,
    MEDICATION,
    NOTE
}

data class SmartSummaryBulletUi(
    val icon: SummaryIcon,
    val text: String
)

data class TodayHealthUi(
    val medicationCount: Int,
    val appetiteLabel: String?,
    val stoolLabel: String?,
    val vomitingLabel: String?
)

data class NextMedicationUi(
    val medicationName: String,
    val dose: String,
    val dueAtLabel: String,
    val reminderId: String,
    val sourceMedicationEntryId: String?
)

data class EpisodeUi(
    val id: String,
    val title: String,
    val startedAtLabel: String,
    val dayLabel: String,
    val statusLabel: String
)

data class EntryUi(
    val id: String,
    val timeLabel: String,
    val title: String,
    val subtitle: String,
    val type: CareRecordType
)

data class HomeViewState(
    val selectedPet: HomePetUi?,
    val smartSummary: SmartSummaryUi,
    val todayHealth: TodayHealthUi,
    val nextMedication: NextMedicationUi?,
    val activeEpisode: EpisodeUi?,
    val recentEntries: List<EntryUi>,
    val dashboardSummary: List<HomeDashboardStatusUi> = emptyList(),
    val isLoading: Boolean = false
)

data class MedicationAdministrationResult(
    val medicationRecords: List<MedicationRecord>,
    val administeredRecord: MedicationRecord
)

fun administerMedicationDose(
    records: List<MedicationRecord>,
    reminderId: String,
    activeEpisodeId: String?
): MedicationAdministrationResult? {
    val sourceRecord = records.firstOrNull { it.reminderId() == reminderId } ?: return null
    val administeredEpochMinutes = sourceRecord.nextDoseEpochMinutes ?: sourceRecord.occurredAtEpochMinutes
    val administeredRecord = sourceRecord.copy(
        id = generateLocalRecordId("med"),
        dateTime = formatDisplayDateTimeLabel(administeredEpochMinutes),
        nextDose = "",
        occurredAtEpochMinutes = administeredEpochMinutes,
        nextDoseEpochMinutes = null,
        episodeId = sourceRecord.episodeId ?: activeEpisodeId
    )
    val updatedSourceRecords = records.map { record ->
        if (record.id == sourceRecord.id) {
            record.copy(nextDose = "", nextDoseEpochMinutes = null)
        } else {
            record
        }
    }
    return MedicationAdministrationResult(
        medicationRecords = listOf(administeredRecord) + updatedSourceRecords,
        administeredRecord = administeredRecord
    )
}

fun buildHomeViewState(
    petProfile: PetProfile,
    careRecords: List<CareRecord>,
    medicationRecords: List<MedicationRecord>,
    episodes: List<Episode>
): HomeViewState {
    val nowEpochMinutes = Clock.System.now().toEpochMilliseconds() / 60_000L
    val currentEpochDay = epochDay(nowEpochMinutes)
    val sortedCareRecords = careRecords.sortedByDescending { it.occurredAtEpochMinutes }
    val sortedMedicationRecords = medicationRecords.sortedByDescending { it.occurredAtEpochMinutes }
    val recordsForToday = sortedCareRecords.filter { epochDay(it.occurredAtEpochMinutes) == currentEpochDay }

    val selectedPet = petProfile.takeIf { it.name.isNotBlank() }?.toHomePetUi()

    val activeEpisode = episodes
        .sortedByDescending { it.startEpochMinutes }
        .firstOrNull { it.status == EpisodeStatus.ACTIVE }
        ?.let { episode ->
            val currentEnd = maxOf(episode.startEpochMinutes, nowEpochMinutes)
            EpisodeUi(
                id = episode.id,
                title = episode.title,
                startedAtLabel = formatDisplayDateLabel(episode.startEpochMinutes),
                dayLabel = "Day ${(epochDay(currentEnd) - epochDay(episode.startEpochMinutes) + 1).toInt().coerceAtLeast(1)}",
                statusLabel = "Active"
            )
        }

    val nextMedication = sortedMedicationRecords
        .filter { !it.nextDose.isBlank() && it.nextDoseEpochMinutes != null }
        .sortedBy { it.nextDoseEpochMinutes ?: Long.MAX_VALUE }
        .let { scheduledRecords ->
            scheduledRecords.firstOrNull { (it.nextDoseEpochMinutes ?: Long.MAX_VALUE) >= nowEpochMinutes }
                ?: scheduledRecords.firstOrNull()
        }
        ?.let { record ->
            val dueEpochMinutes = record.nextDoseEpochMinutes ?: nowEpochMinutes
            NextMedicationUi(
                medicationName = record.name,
                dose = "${record.displayDose} • 1 ${record.form.lowercase()}",
                dueAtLabel = formatMedicationDueLabel(dueEpochMinutes, nowEpochMinutes),
                reminderId = record.reminderId(),
                sourceMedicationEntryId = record.id
            )
        }

    val lastMedicationRecord = sortedMedicationRecords.firstOrNull()
    val latestEntry = sortedCareRecords.firstOrNull()
    val appetiteLabel = recordsForToday.firstOrNull { it.type == CareRecordType.Appetite }?.subtitle
    val stoolLabel = recordsForToday.firstOrNull { it.type == CareRecordType.Stool }?.subtitle
    val vomitingCount = recordsForToday.count { it.type == CareRecordType.Vomit }
    val symptomCount = recordsForToday.count { it.type in homeSummarySymptomTypes }
    val activityLabel = recordsForToday.firstOrNull { it.type == CareRecordType.Activity }?.subtitle

    return HomeViewState(
        selectedPet = selectedPet,
        smartSummary = buildSmartSummary(
            pet = selectedPet,
            activeEpisode = activeEpisode,
            recordsForToday = recordsForToday,
            latestEntry = latestEntry,
            lastMedicationRecord = lastMedicationRecord,
            nextMedication = nextMedication,
            symptomCount = symptomCount,
            vomitingCount = vomitingCount,
            appetiteLabel = appetiteLabel,
            activityLabel = activityLabel,
            nowEpochMinutes = nowEpochMinutes
        ),
        todayHealth = TodayHealthUi(
            medicationCount = recordsForToday.count { it.type == CareRecordType.Medication },
            appetiteLabel = appetiteLabel,
            stoolLabel = stoolLabel,
            vomitingLabel = when (vomitingCount) {
                0 -> "None"
                1 -> "Once"
                else -> "$vomitingCount times"
            }
        ),
        nextMedication = nextMedication,
        activeEpisode = activeEpisode,
        recentEntries = sortedCareRecords.take(5).map { record -> record.toHomeEntryUi() },
        dashboardSummary = buildDashboardSummary(
            activeEpisode = activeEpisode,
            nextMedication = nextMedication,
            appetiteLabel = appetiteLabel
        )
    )
}

private fun buildDashboardSummary(
    activeEpisode: EpisodeUi?,
    nextMedication: NextMedicationUi?,
    appetiteLabel: String?
): List<HomeDashboardStatusUi> = listOf(
    if (activeEpisode == null) {
        HomeDashboardStatusUi(SummaryIcon.CHECK, "No active episodes")
    } else {
        HomeDashboardStatusUi(SummaryIcon.WARNING, "${activeEpisode.title} • ${activeEpisode.dayLabel}")
    },
    if (nextMedication == null) {
        HomeDashboardStatusUi(SummaryIcon.CHECK, "No medication due today")
    } else {
        HomeDashboardStatusUi(SummaryIcon.MEDICATION, "Next dose ${nextMedication.dueAtLabel}")
    },
    if (appetiteLabel.isNullOrBlank()) {
        HomeDashboardStatusUi(SummaryIcon.WARNING, "Appetite not recorded")
    } else {
        HomeDashboardStatusUi(SummaryIcon.APPETITE, "Appetite $appetiteLabel")
    }
)

private val homeSummarySymptomTypes = setOf(
    CareRecordType.Symptom,
    CareRecordType.Appetite,
    CareRecordType.Stool,
    CareRecordType.Vomit,
    CareRecordType.Activity,
    CareRecordType.Temperature
)

private fun buildSmartSummary(
    pet: HomePetUi?,
    activeEpisode: EpisodeUi?,
    recordsForToday: List<CareRecord>,
    latestEntry: CareRecord?,
    lastMedicationRecord: MedicationRecord?,
    nextMedication: NextMedicationUi?,
    symptomCount: Int,
    vomitingCount: Int,
    appetiteLabel: String?,
    activityLabel: String?,
    nowEpochMinutes: Long
): SmartSummaryUi {
    val greeting = buildGreeting(nowEpochMinutes)
    if (pet == null) {
        return SmartSummaryUi(
            greeting = greeting,
            title = "Add your first pet",
            bullets = listOf(
                SmartSummaryBulletUi(
                    icon = SummaryIcon.NOTE,
                    text = "Track symptoms, medications and notes in one place."
                )
            ),
            footer = null
        )
    }

    if (activeEpisode != null) {
        val bullets = buildList {
            add(SmartSummaryBulletUi(SummaryIcon.WARNING, "${activeEpisode.title} · ${activeEpisode.dayLabel}"))
            latestEntry?.let { add(SmartSummaryBulletUi(SummaryIcon.CALENDAR, "Last entry: ${it.homeSummaryLabel()}")) }
            nextMedication?.let { add(SmartSummaryBulletUi(SummaryIcon.MEDICATION, "Next medication: ${it.dueAtLabel}")) }
        }
        return SmartSummaryUi(
            greeting = greeting,
            title = "${pet.name} has an active episode",
            bullets = bullets,
            footer = "Keep an eye on changes and keep tracking so the vet report stays accurate."
        )
    }

    if (symptomCount > 0 || vomitingCount > 0) {
        val bullets = buildList {
            add(SmartSummaryBulletUi(SummaryIcon.WARNING, "$symptomCount symptoms logged today"))
            if (vomitingCount > 0) {
                add(SmartSummaryBulletUi(SummaryIcon.WARNING, "Vomiting: ${if (vomitingCount == 1) "Once" else "$vomitingCount times"}"))
            }
            nextMedication?.let { add(SmartSummaryBulletUi(SummaryIcon.MEDICATION, "Next medication: ${it.dueAtLabel}")) }
        }
        return SmartSummaryUi(
            greeting = greeting,
            title = "Keep an eye on ${pet.name}",
            bullets = bullets,
            footer = "Keep an eye on ${pet.name} and add notes as things change."
        )
    }

    val hasNormalObservation = appetiteLabel.equals("Normal", ignoreCase = true) ||
        appetiteLabel.equals("Ate well", ignoreCase = true) ||
        activityLabel.equals("Normal", ignoreCase = true)
    val bullets = buildList {
        add(SmartSummaryBulletUi(SummaryIcon.CHECK, "No active episodes"))
        lastMedicationRecord?.let {
            add(SmartSummaryBulletUi(SummaryIcon.CALENDAR, "Last medication: ${it.homeMedicationSummaryLabel(nowEpochMinutes)}"))
        }
        if (hasNormalObservation) {
            add(SmartSummaryBulletUi(SummaryIcon.APPETITE, "Appetite and activity are normal"))
        } else if (recordsForToday.isEmpty()) {
            add(SmartSummaryBulletUi(SummaryIcon.NOTE, "No health observations recorded today"))
        }
    }
    return SmartSummaryUi(
        greeting = greeting,
        title = if (hasNormalObservation) "${pet.name} is doing great today!" else "${pet.name}'s day at a glance",
        bullets = bullets,
        footer = if (hasNormalObservation) {
            "Keep it up! You're doing a great job caring for ${pet.name}."
        } else {
            "You're doing a great job caring for ${pet.name}. Add an observation when you notice a change."
        }
    )
}

private fun buildGreeting(nowEpochMinutes: Long): String {
    val hour = dateTimeParts(nowEpochMinutes).hour
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

private fun CareRecord.toHomeEntryUi(): EntryUi {
    val homeTitle = when (type) {
        CareRecordType.Medication -> subtitle.substringBefore(" •").ifBlank { title }
        else -> title
    }
    val homeSubtitle = when (type) {
        CareRecordType.Medication -> subtitle.substringAfter(" •", subtitle)
        CareRecordType.Note -> note.lineSequence().firstOrNull()?.ifBlank { subtitle } ?: subtitle
        else -> subtitle
    }
    return EntryUi(
        id = id,
        timeLabel = formatDisplayTimeLabel(occurredAtEpochMinutes),
        title = homeTitle,
        subtitle = homeSubtitle,
        type = type
    )
}

private fun CareRecord.homeSummaryLabel(): String =
    when (type) {
        CareRecordType.Medication -> subtitle.substringBefore(" •").ifBlank { title }
        CareRecordType.Note -> "Note"
        else -> "$title • ${subtitle.substringBefore(" •")}"
    }

private fun MedicationRecord.homeMedicationSummaryLabel(nowEpochMinutes: Long): String {
    val dayDelta = epochDay(nowEpochMinutes) - epochDay(occurredAtEpochMinutes)
    val dayLabel = when (dayDelta) {
        0L -> "Today"
        1L -> "Yesterday"
        else -> formatShortDisplayDateLabel(occurredAtEpochMinutes)
    }
    return "$dayLabel, ${formatDisplayTimeLabel(occurredAtEpochMinutes)}"
}

fun formatMedicationDueLabel(
    dueEpochMinutes: Long,
    nowEpochMinutes: Long
): String =
    when {
        dueEpochMinutes < nowEpochMinutes -> "Overdue ${formatDisplayTimeLabel(dueEpochMinutes)}"
        epochDay(dueEpochMinutes) == epochDay(nowEpochMinutes) -> "Today, ${formatDisplayTimeLabel(dueEpochMinutes)}"
        epochDay(dueEpochMinutes) == epochDay(nowEpochMinutes) + 1 -> "Tomorrow, ${formatDisplayTimeLabel(dueEpochMinutes)}"
        else -> "${formatShortDisplayDateLabel(dueEpochMinutes)} • ${formatDisplayTimeLabel(dueEpochMinutes)}"
    }

fun MedicationRecord.reminderId(): String = listOf(id, nextDoseEpochMinutes ?: nextDose).joinToString("|")

fun MedicationRecord.dateLabel(): String = formatDisplayDateLabel(occurredAtEpochMinutes)

fun CareRecord.dateLabel(): String = formatDisplayDateLabel(occurredAtEpochMinutes)

fun String.dateLabel(): String = substringBeforeLast(",").trim()

fun String.timeLabel(): String = substringAfterLast(",").trim()

fun inferEpisodeTitle(type: CareRecordType): String =
    when (type) {
        CareRecordType.Medication,
        CareRecordType.Symptom,
        CareRecordType.Appetite,
        CareRecordType.Stool,
        CareRecordType.Vomit -> "Digestive issues"
        CareRecordType.Activity -> "Activity change"
        CareRecordType.Weight -> "Weight monitoring"
        CareRecordType.Temperature -> "Temperature monitoring"
        CareRecordType.Note -> "General observation"
    }

fun previewHomeHealthyState(): HomeViewState =
    HomeViewState(
        selectedPet = HomePetUi(
            name = "Ema",
            subtitle = "Golden Retriever • 4 years",
            weightLabel = "24.2 LB",
            photoPath = "",
            genderLabel = "Female",
            breedLabel = "Golden Retriever",
            birthDateLabel = "May 12, 2022"
        ),
        smartSummary = SmartSummaryUi(
            greeting = "Good morning",
            title = "Ema is doing great today!",
            bullets = listOf(
                SmartSummaryBulletUi(SummaryIcon.CHECK, "No active episodes"),
                SmartSummaryBulletUi(SummaryIcon.CALENDAR, "Last medication: Yesterday, 19:30"),
                SmartSummaryBulletUi(SummaryIcon.APPETITE, "Appetite and activity are normal")
            ),
            footer = "Keep it up! You're doing a great job caring for Ema."
        ),
        todayHealth = TodayHealthUi(
            medicationCount = 0,
            appetiteLabel = "Good",
            stoolLabel = "Normal",
            vomitingLabel = "None"
        ),
        nextMedication = NextMedicationUi(
            medicationName = "Carprofen 50mg",
            dose = "1 tablet",
            dueAtLabel = "Today, 18:00",
            reminderId = "preview-reminder",
            sourceMedicationEntryId = null
        ),
        activeEpisode = null,
        dashboardSummary = listOf(
            HomeDashboardStatusUi(SummaryIcon.CHECK, "No active episodes"),
            HomeDashboardStatusUi(SummaryIcon.MEDICATION, "Next dose Today, 18:00"),
            HomeDashboardStatusUi(SummaryIcon.APPETITE, "Appetite Good")
        ),
        recentEntries = listOf(
            EntryUi("1", "11:13", "Appetite", "Ate well", CareRecordType.Appetite),
            EntryUi("2", "09:45", "Stool", "Normal", CareRecordType.Stool),
            EntryUi("3", "08:30", "Carprofen 50mg", "1 tablet • Given by Andrei", CareRecordType.Medication),
            EntryUi("4", "07:20", "Note", "More active this morning", CareRecordType.Note)
        )
    )

fun previewHomeActiveEpisodeState(): HomeViewState =
    previewHomeHealthyState().copy(
        smartSummary = SmartSummaryUi(
            greeting = "Good afternoon",
            title = "Ema has an active episode",
            bullets = listOf(
                SmartSummaryBulletUi(SummaryIcon.WARNING, "Digestive issues · Day 3"),
                SmartSummaryBulletUi(SummaryIcon.CALENDAR, "Last entry: Stool • Soft"),
                SmartSummaryBulletUi(SummaryIcon.MEDICATION, "Next medication: Today, 18:00")
            ),
            footer = "Keep an eye on changes and keep tracking so the vet report stays accurate."
        ),
        activeEpisode = EpisodeUi(
            id = "episode-1",
            title = "Digestive issues",
            startedAtLabel = "Jul 7, 2026",
            dayLabel = "Day 3",
            statusLabel = "Active"
        ),
        dashboardSummary = listOf(
            HomeDashboardStatusUi(SummaryIcon.WARNING, "Digestive issues • Day 3"),
            HomeDashboardStatusUi(SummaryIcon.MEDICATION, "Next dose Today, 18:00"),
            HomeDashboardStatusUi(SummaryIcon.APPETITE, "Appetite improving")
        )
    )

fun previewHomeNoPetState(): HomeViewState =
    HomeViewState(
        selectedPet = null,
        smartSummary = SmartSummaryUi(
            greeting = "Good morning",
            title = "Add your first pet",
            bullets = listOf(
                SmartSummaryBulletUi(SummaryIcon.NOTE, "Track symptoms, medications and notes in one place.")
            ),
            footer = null
        ),
        todayHealth = TodayHealthUi(
            medicationCount = 0,
            appetiteLabel = null,
            stoolLabel = null,
            vomitingLabel = "None"
        ),
        nextMedication = null,
        activeEpisode = null,
        recentEntries = emptyList()
    )

fun previewHomeSymptomsState(): HomeViewState =
    previewHomeHealthyState().copy(
        smartSummary = SmartSummaryUi(
            greeting = "Good evening",
            title = "Keep an eye on Ema",
            bullets = listOf(
                SmartSummaryBulletUi(SummaryIcon.WARNING, "3 symptoms logged today"),
                SmartSummaryBulletUi(SummaryIcon.WARNING, "Vomiting: Once"),
                SmartSummaryBulletUi(SummaryIcon.MEDICATION, "Next medication: Today, 18:00")
            ),
            footer = "Keep an eye on Ema and add notes as things change."
        ),
        todayHealth = TodayHealthUi(
            medicationCount = 1,
            appetiteLabel = "Ate a little",
            stoolLabel = "Soft",
            vomitingLabel = "Once"
        ),
        dashboardSummary = listOf(
            HomeDashboardStatusUi(SummaryIcon.CHECK, "No active episodes"),
            HomeDashboardStatusUi(SummaryIcon.MEDICATION, "Next dose Today, 18:00"),
            HomeDashboardStatusUi(SummaryIcon.APPETITE, "Appetite Ate a little")
        ),
        recentEntries = listOf(
            EntryUi("1", "11:13", "Appetite", "Ate a little", CareRecordType.Appetite),
            EntryUi("2", "09:45", "Vomit", "Once • Food", CareRecordType.Vomit),
            EntryUi("3", "09:05", "Stool", "Soft", CareRecordType.Stool),
            EntryUi("4", "08:30", "Carprofen 50mg", "1 tablet • Given by Andrei", CareRecordType.Medication)
        )
    )
