package co.betafocus.carelog.pets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.time.Clock

private val Purple = Color(0xFF6E4FEF)
private val PurpleDark = Color(0xFF583DE4)
private val Lavender = Color(0xFFF0EAFF)
private val Ink = Color(0xFF111322)
private val Muted = Color(0xFF5E6475)
private val Line = Color(0xFFE9E6F1)
private val CardBorder = Color(0xFFECE9F2)
private val AppBackground = Color(0xFFFBFAFF)

@Composable
@Preview
fun App(
    medicationRecordStore: MedicationRecordStore = InMemoryMedicationRecordStore(),
    careRecordStore: CareRecordStore = InMemoryCareRecordStore(),
    episodeStore: EpisodeStore = InMemoryEpisodeStore(),
    petStore: PetStore = InMemoryPetStore(),
    appSettingsStore: AppSettingsStore = InMemoryAppSettingsStore(),
    reportShareHandler: ReportShareHandler = NoOpReportShareHandler,
    onPickPetPhoto: (((String) -> Unit) -> Unit)? = null,
    onPickEntryPhoto: (((String) -> Unit) -> Unit)? = null
) {
    MaterialTheme {
        var activeScreen by remember { mutableStateOf(CareLogScreen.Home) }
        var selectedHistoryEpisodeId by remember { mutableStateOf<String?>(null) }
        var selectedEntryRecord by remember { mutableStateOf<CareRecord?>(null) }
        var entryDetailParentScreen by remember { mutableStateOf(CareLogScreen.History) }
        var addEntryParentScreen by remember { mutableStateOf(CareLogScreen.Home) }
        var editingEntryRecord by remember { mutableStateOf<CareRecord?>(null) }
        var editingMedicationRecord by remember { mutableStateOf<MedicationRecord?>(null) }
        val entryPhotoPicker = onPickEntryPhoto ?: onPickPetPhoto
        val medicationRecords = remember(medicationRecordStore) {
            mutableStateListOf<MedicationRecord>().apply {
                addAll(medicationRecordStore.loadMedicationRecords())
            }
        }
        val careEntries = remember(careRecordStore) {
            mutableStateListOf<CareEntry>().apply {
                addAll(careRecordStore.loadCareEntries())
            }
        }
        val episodes = remember(episodeStore) {
            mutableStateListOf<Episode>().apply {
                addAll(episodeStore.loadEpisodes())
            }
        }
        var petProfile by remember(petStore) { mutableStateOf(petStore.loadPet()) }
        var appSettings by remember(appSettingsStore) { mutableStateOf(appSettingsStore.loadSettings()) }
        var historyFilters by remember { mutableStateOf(HistoryFiltersState()) }
        var historyDraftFilters by remember { mutableStateOf(historyFilters) }
        var historySelectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }
        var historySelectedEpisodeFilter by remember { mutableStateOf(EpisodeFilter.ALL) }
        val careRecords = careEntries.mapNotNull { it.toCareRecord() }
        val medicationRecordsSnapshot = medicationRecords.toList()
        val episodesSnapshot = episodes.toList()
        val activeEpisodeId = episodes.firstOrNull { it.status == EpisodeStatus.ACTIVE }?.id
        val petStats = remember(careRecords, medicationRecordsSnapshot) {
            calculatePetStats(
                careRecords = careRecords,
                medicationRecords = medicationRecordsSnapshot
            )
        }
        val reportViewState = remember(careRecords, medicationRecordsSnapshot, petProfile, episodesSnapshot) {
            buildReportViewState(
                petProfile = petProfile,
                careRecords = careRecords,
                medicationRecords = medicationRecordsSnapshot,
                episodes = episodesSnapshot
            )
        }
        val historyEpisodes = remember(careRecords, episodesSnapshot) {
            buildHistoryEpisodes(careRecords, episodesSnapshot)
        }
        val homeViewState = remember(careRecords, medicationRecordsSnapshot, petProfile, episodesSnapshot) {
            buildHomeViewState(
                petProfile = petProfile,
                careRecords = careRecords,
                medicationRecords = medicationRecordsSnapshot,
                episodes = episodesSnapshot
            )
        }
        val selectedPetUi = remember(petProfile) {
            HomePetUi(
                name = petProfile.name,
                subtitle = "${petProfile.breed.ifBlank { petProfile.species.displayLabel() }} • ${petProfile.ageLabel()}",
                weightLabel = petProfile.weightLabel(),
                photoPath = petProfile.photoPath
            )
        }
        val addEntryViewState = remember(petProfile) {
            buildAddEntryViewState(petProfile)
        }
        val savePetProfile: (PetProfile) -> Unit = { pet ->
            petProfile = pet
            petStore.savePet(pet)
            activeScreen = CareLogScreen.Profile
        }
        val saveAppSettings: (AppSettings) -> Unit = { settings ->
            appSettings = settings
            appSettingsStore.saveSettings(settings)
            activeScreen = CareLogScreen.Profile
        }
        val openAddEntryFrom: (CareLogScreen) -> Unit = { parentScreen ->
            addEntryParentScreen = parentScreen
            activeScreen = CareLogScreen.AddRecord
        }
        val cancelEntryForm: () -> Unit = {
            val isEditing = editingEntryRecord != null || editingMedicationRecord != null
            editingEntryRecord = null
            editingMedicationRecord = null
            activeScreen = if (isEditing) CareLogScreen.EntryDetail else CareLogScreen.AddRecord
        }
        val saveMedicationRecord: (MedicationRecord) -> Unit = { record ->
            val linkedRecord = if (record.episodeId == null && activeEpisodeId != null) {
                record.copy(episodeId = activeEpisodeId)
            } else {
                record
            }
            val updatedEntryRecord = linkedRecord.toCareRecord()
            val originalMedication = editingMedicationRecord
            val originalEntry = editingEntryRecord
            if (originalMedication != null || originalEntry?.type == CareRecordType.Medication) {
                val matchMedication = originalMedication ?: medicationRecords.firstOrNull {
                    it.id == originalEntry?.id
                }
                if (matchMedication != null) {
                    medicationRecords.remove(matchMedication)
                }
                if (originalEntry != null) {
                    careEntries.removeAll { it.matchesRecord(originalEntry) }
                }
            }
            medicationRecords.add(0, linkedRecord)
            medicationRecordStore.saveMedicationRecords(medicationRecords.toList())
            careEntries.add(0, linkedRecord.toCareEntry())
            careRecordStore.saveCareEntries(careEntries.toList())
            editingMedicationRecord = null
            editingEntryRecord = null
            if (originalMedication != null || originalEntry != null) {
                selectedEntryRecord = updatedEntryRecord
                activeScreen = CareLogScreen.EntryDetail
            } else {
                activeScreen = addEntryParentScreen
            }
        }
        val saveCareRecord: (CareRecord) -> Unit = { record ->
            val linkedRecord = if (record.episodeId == null && activeEpisodeId != null) {
                record.copy(episodeId = activeEpisodeId)
            } else {
                record
            }
            val originalEntry = editingEntryRecord
            if (originalEntry != null) {
                careEntries.removeAll { it.matchesRecord(originalEntry) }
            }
            careEntries.add(0, linkedRecord.toEntry())
            careRecordStore.saveCareEntries(careEntries.toList())
            editingEntryRecord = null
            editingMedicationRecord = null
            if (originalEntry != null) {
                selectedEntryRecord = linkedRecord
                activeScreen = CareLogScreen.EntryDetail
            } else {
                activeScreen = addEntryParentScreen
            }
        }
        val saveEpisode: (Episode) -> Unit = { episode ->
            if (episode.status == EpisodeStatus.ACTIVE) {
                val normalized = episodes.map { it.copy(status = EpisodeStatus.CLOSED, endEpochMinutes = it.endEpochMinutes ?: episode.startEpochMinutes, updatedAtEpochMinutes = episode.updatedAtEpochMinutes) }
                episodes.clear()
                episodes.add(0, episode)
                episodes.addAll(normalized)
            } else {
                episodes.add(0, episode)
            }
            episodeStore.saveEpisodes(episodes.toList())
            activeScreen = CareLogScreen.Home
        }
        val closeEpisode: (String) -> Unit = closeEpisode@{ episodeId ->
            val targetEpisode = episodes.firstOrNull { it.id == episodeId } ?: return@closeEpisode
            val linkedRecordTimes = careRecords
                .filter { it.episodeId == episodeId }
                .map { it.occurredAtEpochMinutes } +
                medicationRecords
                    .filter { it.episodeId == episodeId }
                    .map { it.occurredAtEpochMinutes }
            val closedAt = linkedRecordTimes.maxOrNull() ?: targetEpisode.startEpochMinutes
            val updatedEpisodes = episodes.map { episode ->
                if (episode.id == episodeId) {
                    episode.copy(
                        status = EpisodeStatus.CLOSED,
                        endEpochMinutes = closedAt,
                        updatedAtEpochMinutes = closedAt
                    )
                } else {
                    episode
                }
            }
            episodes.clear()
            episodes.addAll(updatedEpisodes.sortedByDescending { it.startEpochMinutes })
            episodeStore.saveEpisodes(episodes.toList())
            historySelectedFilter = HistoryFilter.EPISODES
            historySelectedEpisodeFilter = EpisodeFilter.RESOLVED
            activeScreen = CareLogScreen.History
        }
        val markMedicationAsAdministered: (String) -> Unit = markMedicationAsAdministered@{ reminderId ->
            val sourceRecord = medicationRecords.firstOrNull { it.reminderId() == reminderId } ?: return@markMedicationAsAdministered
            val updatedRecords = medicationRecords
                .map { record ->
                    if (record.reminderId() == reminderId) {
                        record.copy(nextDose = "", nextDoseEpochMinutes = null)
                    } else {
                        record
                    }
                }
            val administeredEpochMinutes = sourceRecord.nextDoseEpochMinutes ?: sourceRecord.occurredAtEpochMinutes
            val administeredRecord = sourceRecord.copy(
                dateTime = formatDisplayDateTimeLabel(administeredEpochMinutes),
                nextDose = "",
                occurredAtEpochMinutes = administeredEpochMinutes,
                nextDoseEpochMinutes = null,
                episodeId = sourceRecord.episodeId ?: activeEpisodeId
            )
            medicationRecords.clear()
            medicationRecords.add(administeredRecord)
            medicationRecords.addAll(updatedRecords)
            medicationRecordStore.saveMedicationRecords(medicationRecords.toList())

            careEntries.add(0, administeredRecord.toCareEntry())
            careRecordStore.saveCareEntries(careEntries.toList())
        }
        val deleteAllData: () -> Unit = {
            medicationRecords.clear()
            medicationRecordStore.saveMedicationRecords(emptyList())
            careEntries.clear()
            careRecordStore.saveCareEntries(emptyList())
            episodes.clear()
            episodeStore.saveEpisodes(emptyList())
            petProfile = defaultPetProfile()
            petStore.savePet(petProfile)
            appSettings = AppSettings()
            appSettingsStore.saveSettings(appSettings)
            activeScreen = CareLogScreen.Profile
        }
        val savePetPhoto: (String) -> Unit = savePetPhoto@{ selectedPhotoPath ->
            if (selectedPhotoPath.isBlank()) return@savePetPhoto
            val updatedPet = petProfile.copy(
                photoPath = selectedPhotoPath,
                updatedAt = "2026-07-08T12:00:00Z"
            )
            petProfile = updatedPet
            petStore.savePet(updatedPet)
        }
        val deleteCareRecord: (CareRecord) -> Unit = deleteCareRecord@{ record ->
            if (record.type == CareRecordType.Medication) {
                val targetMedication = medicationRecords.firstOrNull {
                    it.id == record.id
                } ?: return@deleteCareRecord
                medicationRecords.remove(targetMedication)
                medicationRecordStore.saveMedicationRecords(medicationRecords.toList())
                careEntries.removeAll {
                    it.toCareRecord()?.id == record.id
                }
                careRecordStore.saveCareEntries(careEntries.toList())
            } else {
                careEntries.removeAll {
                    it.toCareRecord()?.id == record.id
                }
                careRecordStore.saveCareEntries(careEntries.toList())
            }
            selectedEntryRecord = null
            activeScreen = entryDetailParentScreen
        }

        when (activeScreen) {
            CareLogScreen.Home -> CareLogHome(
                viewState = homeViewState,
                onAddEntryClick = { openAddEntryFrom(CareLogScreen.Home) },
                onPetClick = { activeScreen = CareLogScreen.Profile },
                onStartEpisodeClick = { activeScreen = CareLogScreen.CreateEpisode },
                onOpenEpisodeClick = { activeScreen = CareLogScreen.History },
                onMarkMedicationGiven = markMedicationAsAdministered,
                onOpenHistoryClick = { activeScreen = CareLogScreen.History },
                onOpenReportsClick = { activeScreen = CareLogScreen.Reports },
                onOpenProfileClick = { activeScreen = CareLogScreen.Profile }
            )
            CareLogScreen.History -> HistoryScreen(
                pet = petProfile,
                careRecords = careRecords,
                medicationRecords = medicationRecords,
                historyEpisodes = historyEpisodes,
                filters = historyFilters,
                selectedFilter = historySelectedFilter,
                selectedEpisodeFilter = historySelectedEpisodeFilter,
                onAddRecord = { openAddEntryFrom(CareLogScreen.History) },
                onHome = { activeScreen = CareLogScreen.Home },
                onReports = { activeScreen = CareLogScreen.Reports },
                onProfile = { activeScreen = CareLogScreen.Profile },
                onStartEpisode = { activeScreen = CareLogScreen.CreateEpisode },
                onSelectedFilterChange = { historySelectedFilter = it },
                onSelectedEpisodeFilterChange = { historySelectedEpisodeFilter = it },
                onFilter = {
                    historyDraftFilters = historyFilters
                    activeScreen = CareLogScreen.HistoryFilters
                },
                onClearFilters = { historyFilters = HistoryFiltersState() },
                onEpisodeDetail = { episodeId ->
                    selectedHistoryEpisodeId = episodeId
                    activeScreen = CareLogScreen.HistoryEpisodeDetail
                },
                onEntryDetail = { record ->
                    entryDetailParentScreen = CareLogScreen.History
                    selectedEntryRecord = record
                    activeScreen = CareLogScreen.EntryDetail
                }
            )
            CareLogScreen.HistoryEpisodeDetail -> EpisodeDetailScreen(
                episode = historyEpisodes.firstOrNull { it.id == selectedHistoryEpisodeId } ?: historyEpisodes.firstOrNull { it.isActive } ?: historyEpisodes.firstOrNull(),
                onCloseEpisode = closeEpisode,
                onBack = { activeScreen = CareLogScreen.History },
                onOpenEntry = { record ->
                    entryDetailParentScreen = CareLogScreen.HistoryEpisodeDetail
                    selectedEntryRecord = record
                    activeScreen = CareLogScreen.EntryDetail
                },
                onAddRecord = { openAddEntryFrom(CareLogScreen.HistoryEpisodeDetail) },
                onHome = { activeScreen = CareLogScreen.Home },
                onReports = { activeScreen = CareLogScreen.Reports },
                onProfile = { activeScreen = CareLogScreen.Profile }
            )
            CareLogScreen.EntryDetail -> EntryDetailsScreen(
                record = selectedEntryRecord,
                relatedMedication = selectedEntryRecord?.takeIf { it.type == CareRecordType.Medication }?.let { record ->
                    medicationRecords.firstOrNull {
                        it.id == record.id
                    }
                },
                relatedEpisode = selectedEntryRecord?.episodeId?.let { episodeId ->
                    historyEpisodes.firstOrNull { it.id == episodeId }
                },
                onBack = { activeScreen = entryDetailParentScreen },
                onDelete = deleteCareRecord,
                onEdit = { record ->
                    editingEntryRecord = record
                    editingMedicationRecord = relatedMedicationFor(record, medicationRecords)
                    activeScreen = when (record.type) {
                        CareRecordType.Medication -> CareLogScreen.AddMedication
                        CareRecordType.Symptom -> CareLogScreen.AddSymptom
                        CareRecordType.Appetite -> CareLogScreen.AddAppetite
                        CareRecordType.Stool -> CareLogScreen.AddStool
                        CareRecordType.Vomit -> CareLogScreen.AddVomit
                        CareRecordType.Activity -> CareLogScreen.AddActivity
                        CareRecordType.Weight -> CareLogScreen.AddWeight
                        CareRecordType.Temperature -> CareLogScreen.AddTemperature
                        CareRecordType.Note -> CareLogScreen.AddNote
                    }
                },
                onOpenEpisode = { episodeId ->
                    selectedHistoryEpisodeId = episodeId
                    activeScreen = CareLogScreen.HistoryEpisodeDetail
                }
            )
            CareLogScreen.HistoryFilters -> HistoryFiltersScreen(
                filters = historyDraftFilters,
                onFiltersChange = { historyDraftFilters = it },
                onApply = {
                    historyFilters = historyDraftFilters
                    activeScreen = CareLogScreen.History
                },
                onReset = { historyDraftFilters = HistoryFiltersState() },
                onBack = {
                    historyDraftFilters = historyFilters
                    activeScreen = CareLogScreen.History
                }
            )
            CareLogScreen.Reports -> ReportsScreen(
                viewState = reportViewState,
                onAddRecord = { openAddEntryFrom(CareLogScreen.Reports) },
                onHome = { activeScreen = CareLogScreen.Home },
                onHistory = { activeScreen = CareLogScreen.History },
                onProfile = { activeScreen = CareLogScreen.Profile },
                onGenerate = { activeScreen = CareLogScreen.VetReport }
            )
            CareLogScreen.VetReport -> VetReportScreen(
                report = reportViewState.preview,
                reportShareHandler = reportShareHandler,
                onBack = { activeScreen = CareLogScreen.Reports },
                onAddRecord = { openAddEntryFrom(CareLogScreen.VetReport) },
                onHome = { activeScreen = CareLogScreen.Home },
                onHistory = { activeScreen = CareLogScreen.History },
                onProfile = { activeScreen = CareLogScreen.Profile }
            )
            CareLogScreen.Profile -> ProfileScreen(
                pet = petProfile,
                stats = petStats,
                settings = appSettings,
                onAddRecord = { openAddEntryFrom(CareLogScreen.Profile) },
                onHome = { activeScreen = CareLogScreen.Home },
                onHistory = { activeScreen = CareLogScreen.History },
                onReports = { activeScreen = CareLogScreen.Reports },
                onEditPet = { activeScreen = CareLogScreen.EditPet },
                onSettings = { activeScreen = CareLogScreen.ProfileSettings },
                onPickPhoto = if (onPickPetPhoto != null) {
                    {
                        onPickPetPhoto { selectedPhotoPath ->
                            savePetPhoto(selectedPhotoPath)
                        }
                    }
                } else {
                    null
                }
            )
            CareLogScreen.EditPet -> EditPetScreen(
                pet = petProfile,
                settings = appSettings,
                onBack = { activeScreen = CareLogScreen.Profile },
                onSave = savePetProfile,
                onPickPhoto = onPickPetPhoto
            )
            CareLogScreen.ProfileSettings -> SettingsScreen(
                settings = appSettings,
                onBack = { activeScreen = CareLogScreen.Profile },
                onSave = saveAppSettings,
                onDeleteAllData = deleteAllData
            )
            CareLogScreen.AddRecord -> AddRecordScreen(
                viewState = addEntryViewState,
                onCancel = { activeScreen = addEntryParentScreen },
                onRecent = { activeScreen = CareLogScreen.History },
                onAddPet = { activeScreen = CareLogScreen.Profile },
                onMedication = { activeScreen = CareLogScreen.AddMedication },
                onSymptom = { activeScreen = CareLogScreen.AddSymptom },
                onAppetite = { activeScreen = CareLogScreen.AddAppetite },
                onStool = { activeScreen = CareLogScreen.AddStool },
                onVomit = { activeScreen = CareLogScreen.AddVomit },
                onActivity = { activeScreen = CareLogScreen.AddActivity },
                onWeight = { activeScreen = CareLogScreen.AddWeight },
                onTemperature = { activeScreen = CareLogScreen.AddTemperature },
                onNote = { activeScreen = CareLogScreen.AddNote },
                onHome = { activeScreen = CareLogScreen.Home },
                onHistory = { activeScreen = CareLogScreen.History },
                onReports = { activeScreen = CareLogScreen.Reports },
                onProfile = { activeScreen = CareLogScreen.Profile }
            )
            CareLogScreen.CreateEpisode -> CreateEpisodeScreen(
                pet = selectedPetUi,
                onBack = { activeScreen = CareLogScreen.Home },
                onSave = saveEpisode
            )
            CareLogScreen.AddMedication -> MedicationRecordScreen(
                pet = HomePetUi(
                    name = petProfile.name,
                    subtitle = "${petProfile.breed.ifBlank { petProfile.species.displayLabel() }} • ${petProfile.ageLabel()}",
                    weightLabel = petProfile.weightLabel(),
                    photoPath = petProfile.photoPath
                ),
                settings = appSettings,
                initialRecord = editingMedicationRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveMedicationRecord
            )
            CareLogScreen.AddSymptom -> SymptomRecordScreen(
                pet = selectedPetUi,
                initialRecord = editingEntryRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveCareRecord
            )
            CareLogScreen.AddAppetite -> AppetiteRecordScreen(
                pet = selectedPetUi,
                initialRecord = editingEntryRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveCareRecord
            )
            CareLogScreen.AddStool -> StoolRecordScreen(
                pet = selectedPetUi,
                initialRecord = editingEntryRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveCareRecord
            )
            CareLogScreen.AddVomit -> VomitRecordScreen(
                pet = selectedPetUi,
                initialRecord = editingEntryRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveCareRecord
            )
            CareLogScreen.AddActivity -> ActivityRecordScreen(
                pet = selectedPetUi,
                initialRecord = editingEntryRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveCareRecord
            )
            CareLogScreen.AddWeight -> WeightRecordScreen(
                pet = selectedPetUi,
                initialRecord = editingEntryRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveCareRecord
            )
            CareLogScreen.AddTemperature -> TemperatureRecordScreen(
                pet = selectedPetUi,
                initialRecord = editingEntryRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveCareRecord
            )
            CareLogScreen.AddNote -> NoteRecordScreen(
                pet = selectedPetUi,
                initialRecord = editingEntryRecord,
                onPickPhoto = entryPhotoPicker,
                onCancel = cancelEntryForm,
                onSave = saveCareRecord
            )
        }
    }
}

private enum class CareLogScreen {
    Home,
    CreateEpisode,
    History,
    HistoryEpisodeDetail,
    EntryDetail,
    HistoryFilters,
    Reports,
    VetReport,
    Profile,
    EditPet,
    ProfileSettings,
    AddRecord,
    AddMedication,
    AddSymptom,
    AddAppetite,
    AddStool,
    AddVomit,
    AddActivity,
    AddWeight,
    AddTemperature,
    AddNote
}

enum class HistoryPeriodFilter {
    LAST_7_DAYS,
    LAST_30_DAYS,
    LAST_3_MONTHS,
    ALL_TIME
}

fun HistoryPeriodFilter.displayLabel(): String =
    when (this) {
        HistoryPeriodFilter.LAST_7_DAYS -> "Last 7 days"
        HistoryPeriodFilter.LAST_30_DAYS -> "Last 30 days"
        HistoryPeriodFilter.LAST_3_MONTHS -> "Last 3 months"
        HistoryPeriodFilter.ALL_TIME -> "All time"
    }

data class HistoryFiltersState(
    val period: HistoryPeriodFilter = HistoryPeriodFilter.ALL_TIME,
    val includedTypes: Set<CareRecordType> = CareRecordType.entries.toSet()
)

fun HistoryFiltersState.isDefault(): Boolean =
    period == HistoryPeriodFilter.ALL_TIME && includedTypes == CareRecordType.entries.toSet()

fun HistoryFiltersState.summaryLabel(): String {
    val parts = buildList {
        if (period != HistoryPeriodFilter.ALL_TIME) {
            add(period.displayLabel())
        }
        if (includedTypes != CareRecordType.entries.toSet()) {
            add(
                when (includedTypes.size) {
                    0 -> "No record types"
                    1 -> "1 record type"
                    else -> "${includedTypes.size} record types"
                }
            )
        }
    }
    return parts.joinToString(" • ")
}

fun HistoryFiltersState.matches(
    type: CareRecordType,
    occurredAtEpochMinutes: Long,
    anchorEpochMinutes: Long
): Boolean {
    if (type !in includedTypes) return false
    return when (period) {
        HistoryPeriodFilter.LAST_7_DAYS -> occurredAtEpochMinutes >= anchorEpochMinutes - (7 * 24 * 60)
        HistoryPeriodFilter.LAST_30_DAYS -> occurredAtEpochMinutes >= anchorEpochMinutes - (30 * 24 * 60)
        HistoryPeriodFilter.LAST_3_MONTHS -> occurredAtEpochMinutes >= anchorEpochMinutes - (90 * 24 * 60)
        HistoryPeriodFilter.ALL_TIME -> true
    }
}

@Composable
private fun CareLogHome(
    viewState: HomeViewState,
    onAddEntryClick: () -> Unit,
    onPetClick: () -> Unit,
    onStartEpisodeClick: () -> Unit,
    onOpenEpisodeClick: () -> Unit,
    onMarkMedicationGiven: (String) -> Unit,
    onOpenHistoryClick: () -> Unit,
    onOpenReportsClick: () -> Unit,
    onOpenProfileClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                HomeGreetingHeader(
                    greeting = viewState.smartSummary.greeting,
                    onOpenReportsClick = onOpenReportsClick
                )
                Spacer(Modifier.height(14.dp))
                SmartSummaryCard(
                    pet = viewState.selectedPet,
                    summary = viewState.smartSummary
                )
                Spacer(Modifier.height(14.dp))
                PetOverviewCard(
                    pet = viewState.selectedPet,
                    onClick = onPetClick
                )
                Spacer(Modifier.height(18.dp))
                TodayHealthSection(
                    todayHealth = viewState.todayHealth,
                    onViewAll = onOpenHistoryClick
                )
                if (viewState.nextMedication != null) {
                    Spacer(Modifier.height(14.dp))
                    NextMedicationCard(
                        medication = viewState.nextMedication,
                        onMarkMedicationGiven = onMarkMedicationGiven
                    )
                }
                Spacer(Modifier.height(14.dp))
                EpisodeStatusCard(
                    episode = viewState.activeEpisode,
                    onStartEpisodeClick = onStartEpisodeClick,
                    onOpenEpisodeClick = onOpenEpisodeClick
                )
                Spacer(Modifier.height(18.dp))
                RecentActivityTimeline(
                    entries = viewState.recentEntries,
                    onViewAll = onOpenHistoryClick,
                    onEntryClick = onOpenHistoryClick
                )
                Spacer(Modifier.height(24.dp))
            }
            BottomNavigation(
                selected = BottomNavDestination.Home,
                onAddRecord = onAddEntryClick,
                onHome = {},
                onHistory = onOpenHistoryClick,
                onReports = onOpenReportsClick,
                onProfile = onOpenProfileClick
            )
        }
    }
}

@Composable
private fun AddRecordScreen(
    viewState: AddEntryViewState,
    onCancel: () -> Unit,
    onRecent: () -> Unit,
    onAddPet: () -> Unit,
    onMedication: () -> Unit,
    onSymptom: () -> Unit,
    onAppetite: () -> Unit,
    onStool: () -> Unit,
    onVomit: () -> Unit,
    onActivity: () -> Unit,
    onWeight: () -> Unit,
    onTemperature: () -> Unit,
    onNote: () -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onReports: () -> Unit,
    onProfile: () -> Unit
) {
    var showTip by remember(viewState.showTip) { mutableStateOf(viewState.showTip) }
    val onEntryTypeClick: (EntryType) -> Unit = { type ->
        when (type) {
            EntryType.MEDICATION -> onMedication()
            EntryType.SYMPTOM -> onSymptom()
            EntryType.APPETITE -> onAppetite()
            EntryType.STOOL -> onStool()
            EntryType.VOMIT -> onVomit()
            EntryType.ACTIVITY -> onActivity()
            EntryType.WEIGHT -> onWeight()
            EntryType.TEMPERATURE -> onTemperature()
            EntryType.NOTE -> onNote()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            AddEntryTopBar(
                onClose = onCancel,
                onRecent = onRecent
            )
            Spacer(Modifier.height(14.dp))
            AddEntryPetCard(
                pet = viewState.pet,
                onClick = {},
                onAddPet = onAddPet
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = "What would you like to add?",
                color = Ink,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
            Spacer(Modifier.height(14.dp))
            viewState.entryTypes.chunked(3).forEachIndexed { index, row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { entryType ->
                        AddEntryTypeTile(
                            entryType = entryType,
                            modifier = Modifier.weight(1f),
                            onClick = { onEntryTypeClick(entryType.type) }
                        )
                    }
                    repeat(3 - row.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
                if (index != viewState.entryTypes.chunked(3).lastIndex) {
                    Spacer(Modifier.height(12.dp))
                }
            }
            if (showTip) {
                Spacer(Modifier.height(14.dp))
                AddEntryTipCard(onDismiss = { showTip = false })
            }
            Spacer(Modifier.height(18.dp))
        }
        BottomNavigation(
            selected = BottomNavDestination.Home,
            onAddRecord = {},
            onHome = onHome,
            onHistory = onHistory,
            onReports = onReports,
            onProfile = onProfile
        )
    }
}

@Composable
private fun AddEntryTopBar(
    onClose: () -> Unit,
    onRecent: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF2EEF9))
                .clickable(onClick = onClose)
                .semantics { contentDescription = "Close add entry" },
            contentAlignment = Alignment.Center
        ) {
            Text("×", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        }
        Text(
            text = "Add entry",
            color = Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            modifier = Modifier.align(Alignment.Center)
        )
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable(onClick = onRecent)
                .semantics { contentDescription = "View recent entries" },
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClockIcon(Modifier.size(18.dp), PurpleDark)
            Spacer(Modifier.width(6.dp))
            Text("Recent", color = PurpleDark, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun AddEntryPetCard(
    pet: HomePetUi?,
    onClick: () -> Unit,
    onAddPet: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = if (pet != null) onClick else onAddPet)
            .semantics { contentDescription = "Selected pet" },
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        if (pet == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF0EAFF)),
                    contentAlignment = Alignment.Center
                ) {
                    PawIcon(Modifier.size(24.dp), PurpleDark)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Add your first pet", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Create a pet profile before adding health records.", color = Muted, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp)
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Lavender)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Add pet", color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PetAvatar(pet.photoPath, Modifier.size(54.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(pet.name, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                        Spacer(Modifier.width(6.dp))
                        DownChevronIcon(Modifier.size(13.dp), PurpleDark)
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(pet.subtitle, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF5F0FF))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CalendarIcon(Modifier.size(12.dp), PurpleDark)
                            Spacer(Modifier.width(6.dp))
                            Text(pet.weightLabel, color = PurpleDark, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddEntryTypeTile(
    entryType: EntryTypeUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = entryType.accent.color()
    val iconBackground = accent.copy(alpha = 0.14f)
    Surface(
        modifier = modifier
            .heightIn(min = 146.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Add ${entryType.title.lowercase()} entry" },
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                AddEntryIcon(
                    icon = entryType.icon,
                    accent = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = entryType.title,
                color = Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp,
                maxLines = 1
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = entryType.subtitle,
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AddEntryIcon(
    icon: EntryIcon,
    accent: Color,
    modifier: Modifier = Modifier
) {
    when (icon) {
        EntryIcon.MEDICATION -> CapsuleIcon(modifier)
        EntryIcon.SYMPTOM -> SymptomIcon(modifier)
        EntryIcon.APPETITE -> AppetiteIcon(modifier)
        EntryIcon.STOOL -> StoolIcon(modifier)
        EntryIcon.VOMIT -> VomitIcon(modifier)
        EntryIcon.ACTIVITY -> ActivityIcon(modifier)
        EntryIcon.WEIGHT -> WeightIcon(modifier)
        EntryIcon.TEMPERATURE -> TemperatureIcon(modifier)
        EntryIcon.NOTE -> NoteIcon(modifier)
    }
}

@Composable
private fun AddEntryPhotoCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Add photo", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("(optional)", color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
                }
                Spacer(Modifier.height(6.dp))
                Text("Attach a photo related to this entry", color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
            }
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF5F0FF))
                    .semantics { contentDescription = "Add photo" },
                contentAlignment = Alignment.Center
            ) {
                CameraIcon(Modifier.size(22.dp), PurpleDark)
            }
        }
    }
}

@Composable
private fun AddEntryTipCard(
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFF7F4FF),
        border = BorderStroke(1.dp, Color(0xFFECE3FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text("✦", color = PurpleDark, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Tip", color = PurpleDark, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Regular tracking helps you and your vet detect patterns and improve care.",
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.sp
                )
            }
            Text(
                text = "×",
                color = Muted,
                fontSize = 18.sp,
                modifier = Modifier.clickable(onClick = onDismiss)
            )
        }
    }
}

private fun EntryAccent.color(): Color =
    when (this) {
        EntryAccent.PURPLE -> PurpleDark
        EntryAccent.GREEN -> Color(0xFF43BC6C)
        EntryAccent.BROWN -> Color(0xFF9A6A38)
        EntryAccent.PINK -> Color(0xFFF06D98)
        EntryAccent.BLUE -> Color(0xFF3D8BE8)
        EntryAccent.INDIGO -> Color(0xFF6F63A7)
        EntryAccent.ORANGE -> Color(0xFFF5A400)
    }

@Composable
private fun ActiveEpisodeLinkCard(title: String, startedLabel: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE7F6ED)),
                contentAlignment = Alignment.Center
            ) {
                AppetiteNormalIcon(Modifier.size(20.dp), Color(0xFF36B978))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Active episode", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
                Spacer(Modifier.height(3.dp))
                Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(2.dp))
                Text("New entries will be linked here • Started $startedLabel", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
            }
        }
    }
}

private enum class MedicationFrequency(
    val label: String,
    val minuteInterval: Long
) {
    EVERY_8_HOURS("Every 8 hours", 8 * 60L),
    EVERY_12_HOURS("Every 12 hours", 12 * 60L),
    ONCE_DAILY("Once daily", 24 * 60L)
}

@Composable
private fun MedicationRecordScreen(
    pet: HomePetUi,
    settings: AppSettings,
    initialRecord: MedicationRecord? = null,
    onPickPhoto: (((String) -> Unit) -> Unit)? = null,
    onCancel: () -> Unit,
    onSave: (MedicationRecord) -> Unit
) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val unitOptions = remember {
        listOf("mg", "g", "ml", "drops", "tablet", "capsule", "packet", "application", "injection", "spray", "dose", "other")
    }
    val formOptions = remember {
        listOf("tablet", "capsule", "syrup", "drops", "powder", "packet", "paste", "cream/ointment", "spray", "injection", "spot-on pipette", "collar", "other")
    }
    var medicationName by remember(initialRecord) { mutableStateOf(initialRecord?.name.orEmpty()) }
    var dose by remember(initialRecord) { mutableStateOf(initialRecord?.dose.orEmpty()) }
    var unit by remember(initialRecord) { mutableStateOf(initialRecord?.unit.orEmpty()) }
    var form by remember(initialRecord) { mutableStateOf(initialRecord?.form?.lowercase().orEmpty()) }
    var administeredBy by remember(initialRecord) { mutableStateOf(initialRecord?.administeredBy.orEmpty()) }
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var reminderEnabled by remember(initialRecord, settings) { mutableStateOf(initialRecord?.nextDoseEpochMinutes != null || initialRecord?.nextDose?.isNotBlank() == true || settings.medicationRemindersEnabled) }
    var frequency by remember(initialRecord) {
        mutableStateOf(
            initialRecord?.nextDoseEpochMinutes
                ?.let { next ->
                    MedicationFrequency.entries.minByOrNull { freq ->
                        kotlin.math.abs((next - initialDateTimeEpochMinutes) - freq.minuteInterval)
                    }
                } ?: MedicationFrequency.EVERY_12_HOURS
        )
    }
    var note by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    val nextDoseEpochMinutes = remember(dateTimeEpochMinutes, frequency) {
        dateTimeEpochMinutes + frequency.minuteInterval
    }
    val nextDueLabel = remember(nextDoseEpochMinutes) { formatMedicationDueLabel(nextDoseEpochMinutes, currentEpochMinutes()) }
    val canSave = medicationName.trim().isNotEmpty() &&
        dose.trim().toDoubleOrNull() != null &&
        unit.trim().isNotEmpty() &&
        form.trim().isNotEmpty() &&
        dateTimeEpochMinutes > 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            EntryFormTopBar(
                title = "Medication",
                canSave = canSave,
                onClose = onCancel,
                onSave = {
                    if (!canSave) return@EntryFormTopBar
                    onSave(
                        MedicationRecord(
                            name = medicationName.trim(),
                            dose = dose.trim(),
                            unit = unit.trim(),
                            form = form.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                            administeredBy = administeredBy.trim().ifEmpty { "Unknown" },
                            dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                            nextDose = if (reminderEnabled) formatDisplayDateTimeLabel(nextDoseEpochMinutes) else "",
                            note = note.trim(),
                            photoPath = photoPath,
                            occurredAtEpochMinutes = dateTimeEpochMinutes,
                            nextDoseEpochMinutes = if (reminderEnabled) nextDoseEpochMinutes else null
                        )
                    )
                }
            )
            Spacer(Modifier.height(14.dp))
            AddEntryPetCard(
                pet = pet,
                onClick = {},
                onAddPet = {}
            )
            Spacer(Modifier.height(18.dp))
            MedicationSectionTitle("Medication details")
            Spacer(Modifier.height(10.dp))
            MedicationGroupedCard {
                EditableField(
                    label = "Medication name",
                    value = medicationName,
                    onValueChange = { medicationName = it },
                    trailing = { ChevronRightIcon(Modifier.size(16.dp), Muted) }
                )
                FormDivider()
                Row(Modifier.fillMaxWidth()) {
                    EditableField(
                        label = "Dose",
                        value = dose,
                        onValueChange = { dose = it },
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(76.dp).background(Line))
                    SelectionField(
                        label = "Unit",
                        value = unit,
                        options = unitOptions,
                        onValueChange = { unit = it },
                        modifier = Modifier.weight(1f)
                    )
                }
                FormDivider()
                SelectionField(
                    label = "Form",
                    value = form,
                    options = formOptions,
                    onValueChange = { form = it }
                )
                FormDivider()
                EditableField(
                    label = "Given by",
                    value = administeredBy,
                    onValueChange = { administeredBy = it },
                    trailing = { PersonBadgeIcon(Modifier.size(18.dp)) }
                )
                FormDivider()
                DateTimeSelectionField(
                    label = "Date & time",
                    valueEpochMinutes = dateTimeEpochMinutes,
                    options = relativeDateTimeOptions(dateTimeEpochMinutes, -180, 0, 180, 720),
                    onValueChange = { dateTimeEpochMinutes = it }
                )
            }
            Spacer(Modifier.height(18.dp))
            MedicationSectionTitle("Schedule & reminder")
            Spacer(Modifier.height(10.dp))
            MedicationGroupedCard {
                FormToggleField(
                    label = "Reminder",
                    value = "Get a reminder for this medication",
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it }
                )
                FormDivider()
                Box(Modifier.alpha(if (reminderEnabled) 1f else 0.42f)) {
                    SelectionField(
                        label = "Frequency",
                        value = frequency.label,
                        options = MedicationFrequency.entries.map { it.label },
                        onValueChange = { selected ->
                            if (reminderEnabled) {
                                frequency = MedicationFrequency.entries.first { it.label == selected }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                FormDivider()
                MedicationDisplayRow(
                    label = "Next due",
                    value = nextDueLabel,
                    enabled = reminderEnabled
                )
                FormDivider()
                MedicationDisplayRow(
                    label = "Quiet hours",
                    value = "${settings.quietHoursStart} - ${settings.quietHoursEnd}",
                    enabled = reminderEnabled
                )
            }
            Spacer(Modifier.height(18.dp))
            MedicationSectionTitle("Notes")
            Spacer(Modifier.height(10.dp))
            MedicationGroupedCard {
                EditableField(
                    label = "Notes (optional)",
                    value = note,
                    onValueChange = { note = it.take(200) },
                    singleLine = false,
                    minLines = 4
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${note.length}/200",
                    color = Muted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.End,
                    letterSpacing = 0.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(18.dp))
            MedicationSectionTitle("Photo")
            Spacer(Modifier.height(10.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun EntryFormTopBar(
    title: String,
    canSave: Boolean,
    onClose: () -> Unit,
    onSave: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF2EEF9))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Text("×", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        }
        Text(
            text = title,
            color = Ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            modifier = Modifier.align(Alignment.Center)
        )
        Text(
            text = "Save",
            color = if (canSave) PurpleDark else Muted.copy(alpha = 0.55f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable(enabled = canSave, onClick = onSave)
        )
    }
}

@Composable
private fun MedicationSectionTitle(title: String) {
    Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
}

@Composable
private fun MedicationGroupedCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            content = content
        )
    }
}

@Composable
private fun MedicationDisplayRow(
    label: String,
    value: String,
    enabled: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .alpha(if (enabled) 1f else 0.42f)
    ) {
        Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = if (label == "Next due" && enabled) PurpleDark else Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
    }
}

@Composable
private fun EditableField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(62.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                leading()
            }
            Spacer(Modifier.width(10.dp))
        }
        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    FormFieldLabel(label)
                    Spacer(Modifier.height(6.dp))
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        minLines = minLines,
                        maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = Ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (singleLine) 22.dp else (minLines * 20).dp),
                        decorationBox = { innerTextField ->
                            if (value.isEmpty()) {
                                FormFieldValue("")
                            }
                            innerTextField()
                        }
                    )
                }
                if (trailing != null) {
                    Spacer(Modifier.width(8.dp))
                    FormFieldTrailingIcon(trailing)
                }
            }
        }
    }
}

@Composable
private fun SelectionField(
    label: String,
    value: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit = { DownChevronIcon(Modifier.size(16.dp), Ink) }
) {
    var expanded by remember(label) { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(62.dp)
                        .clickable { expanded = true },
                    contentAlignment = Alignment.CenterStart
                ) {
                    leading()
                }
                Spacer(Modifier.width(10.dp))
            }
            PickerFieldShell(
                label = label,
                value = value,
                modifier = Modifier.weight(1f),
                onClick = { expanded = true },
                trailing = trailing
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, color = Ink, letterSpacing = 0.sp) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun dateTimeOptions(vararg labels: String): List<Long> =
    labels.mapNotNull(::parseDisplayDateTimeLabel)

private fun relativeDateTimeOptions(
    anchorEpochMinutes: Long,
    vararg offsetsInMinutes: Int
): List<Long> =
    offsetsInMinutes
        .map { anchorEpochMinutes + it.toLong() }
        .distinct()
        .sorted()

@Composable
private fun DateTimeSelectionField(
    label: String,
    valueEpochMinutes: Long,
    options: List<Long>,
    onValueChange: (Long) -> Unit
) {
    var showPicker by remember(valueEpochMinutes) { mutableStateOf(false) }

    PickerFieldShell(
        label = label,
        value = formatDisplayDateTimeLabel(valueEpochMinutes),
        onClick = { showPicker = true },
        trailing = { CalendarIcon(Modifier.size(18.dp), Ink) }
    )

    if (showPicker) {
        DateTimePickerDialog(
            initialEpochMinutes = valueEpochMinutes,
            onDismiss = { showPicker = false },
            onConfirm = {
                onValueChange(it)
                showPicker = false
            }
        )
    }
}

@Composable
private fun DateTimePickerDialog(
    initialEpochMinutes: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val initialParts = remember(initialEpochMinutes) { dateTimeParts(initialEpochMinutes) }
    var displayYear by remember(initialEpochMinutes) { mutableStateOf(initialParts.year) }
    var displayMonth by remember(initialEpochMinutes) { mutableStateOf(initialParts.month) }
    var selectedDay by remember(initialEpochMinutes) { mutableStateOf(initialParts.day) }
    var selectedHour by remember(initialEpochMinutes) { mutableStateOf(initialParts.hour) }
    var selectedMinute by remember(initialEpochMinutes) { mutableStateOf(initialParts.minute) }

    val dayCount = daysInMonth(displayYear, displayMonth)
    if (selectedDay > dayCount) {
        selectedDay = dayCount
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text("Select date & time", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(14.dp))
                CalendarMonthHeader(
                    year = displayYear,
                    month = displayMonth,
                    onPreviousMonth = {
                        if (displayMonth == 1) {
                            displayMonth = 12
                            displayYear -= 1
                        } else {
                            displayMonth -= 1
                        }
                    },
                    onNextMonth = {
                        if (displayMonth == 12) {
                            displayMonth = 1
                            displayYear += 1
                        } else {
                            displayMonth += 1
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                CalendarGrid(
                    year = displayYear,
                    month = displayMonth,
                    selectedDay = selectedDay,
                    onSelectDay = { selectedDay = it }
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickDateTimeActionChip(
                        label = "Today",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val now = dateTimeParts(currentEpochMinutes())
                            displayYear = now.year
                            displayMonth = now.month
                            selectedDay = now.day
                        }
                    )
                    QuickDateTimeActionChip(
                        label = "Now",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val now = dateTimeParts(currentEpochMinutes())
                            selectedHour = now.hour
                            selectedMinute = now.minute
                        }
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SelectionField(
                        label = "Hour",
                        value = selectedHour.toString().padStart(2, '0'),
                        options = (0..23).map { it.toString().padStart(2, '0') },
                        onValueChange = { selectedHour = it.toIntOrNull() ?: selectedHour },
                        modifier = Modifier.weight(1f)
                    )
                    SelectionField(
                        label = "Minute",
                        value = selectedMinute.toString().padStart(2, '0'),
                        options = (0..59).map { it.toString().padStart(2, '0') },
                        onValueChange = { selectedMinute = it.toIntOrNull() ?: selectedMinute },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Cancel", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.horizontalGradient(listOf(PurpleDark, Color(0xFF735AF0))))
                            .clickable {
                                onConfirm(
                                    toEpochMinutes(
                                        DateTimeParts(
                                            year = displayYear,
                                            month = displayMonth,
                                            day = selectedDay,
                                            hour = selectedHour,
                                            minute = selectedMinute
                                        )
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Apply", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDateTimeActionChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF7F4FF))
            .border(1.dp, Color(0xFFE5DDFF), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
    }
}

@Composable
private fun CalendarMonthHeader(
    year: Int,
    month: Int,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFF7F4FF))
                .clickable(onClick = onPreviousMonth),
            contentAlignment = Alignment.Center
        ) {
            BackIcon(Modifier.size(18.dp), Ink)
        }
        Text(
            text = "${monthLabel(month)} $year",
            color = Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFF7F4FF))
                .clickable(onClick = onNextMonth),
            contentAlignment = Alignment.Center
        ) {
            ChevronRightIcon(Modifier.size(18.dp), Ink)
        }
    }
}

@Composable
private fun CalendarGrid(
    year: Int,
    month: Int,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit
) {
    val weekdayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val firstDayIndex = firstDayOfWeekIndex(year, month)
    val totalDays = daysInMonth(year, month)
    val cells = buildList<Int?> {
        repeat(firstDayIndex) { add(null) }
        (1..totalDays).forEach { add(it) }
        while (size % 7 != 0) add(null)
    }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            weekdayLabels.forEach { label ->
                Text(
                    text = label,
                    color = Muted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        cells.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                week.forEach { day ->
                    CalendarDayCell(
                        day = day,
                        selected = day == selectedDay,
                        onClick = { day?.let(onSelectDay) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .background(
                when {
                    day == null -> Color.Transparent
                    selected -> Lavender
                    else -> Color(0xFFF9F7FD)
                }
            )
            .border(
                width = if (day != null && selected) 1.dp else 0.dp,
                color = if (selected) PurpleDark.copy(alpha = 0.24f) else Color.Transparent,
                shape = shape
            )
            .clickable(enabled = day != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day?.toString().orEmpty(),
            color = if (selected) PurpleDark else Ink,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            letterSpacing = 0.sp
        )
    }
}

@Composable
private fun PickerFieldShell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 62.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                FormFieldLabel(label)
                Spacer(Modifier.height(6.dp))
                FormFieldValue(value, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            FormFieldTrailingIcon(trailing)
        }
    }
}

@Composable
private fun FormFieldTrailingIcon(icon: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .width(20.dp)
            .height(24.dp),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}

@Composable
private fun FormFieldLabel(label: String) {
    Text(label, color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
}

@Composable
private fun FormFieldValue(
    value: String,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Text(
        text = value,
        color = Ink,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
    )
}

@Composable
private fun FormSectionLabel(label: String) {
    Text(label, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
}

@Composable
private fun FormToggleField(
    label: String,
    value: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            FormFieldLabel(label)
            Spacer(Modifier.height(6.dp))
            FormFieldValue(value)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SymptomRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val symptomOptions = listOf(
        "Diarrhea",
        "Vomiting",
        "Cough",
        "Sneezing",
        "Lethargy",
        "Itching",
        "Limping",
        "Pain",
        "Shivering",
        "Fever",
        "Refusing food",
        "Increased thirst",
        "Frequent urination",
        "Labored breathing",
        "Restlessness",
        "Other"
    )
    val severityOptions = listOf("Mild", "Medium", "Severe")
    var symptomType by remember(initialRecord) { mutableStateOf(initialRecord?.subtitle?.substringBefore(" •").orEmpty()) }
    var severity by remember(initialRecord) { mutableStateOf(initialRecord?.subtitle?.substringAfter("Severity:", "")?.trim().orEmpty()) }
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var note by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    RecordFormScreen(
        pet = pet,
        title = "Symptom",
        sectionTitle = "Symptom details",
        canSave = symptomType.isNotBlank() && severity.isNotBlank(),
        onCancel = onCancel,
        onSave = {
            onSave(
                CareRecord(
                    type = CareRecordType.Symptom,
                    title = "Symptom",
                    subtitle = "${symptomType.trim().ifEmpty { "Symptom" }} • Severity: $severity",
                    dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                    note = note.trim(),
                    photoPath = photoPath,
                    occurredAtEpochMinutes = dateTimeEpochMinutes
                )
            )
        }
    ) {
        RecordFormCard {
            SelectionField(
                label = "Symptom type",
                value = symptomType,
                options = symptomOptions,
                onValueChange = { symptomType = it }
            )
            FormDivider()
            FormSectionLabel("Severity")
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                severityOptions.forEach { option ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { severity = option }
                    ) {
                        SegmentedChoice(
                            label = option,
                            selected = severity == option,
                            accent = Color(0xFF36B978),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            DateTimeSelectionField(
                label = "Date & time",
                valueEpochMinutes = dateTimeEpochMinutes,
                options = relativeDateTimeOptions(dateTimeEpochMinutes, -90, 0, 180, 540),
                onValueChange = { dateTimeEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Notes (optional)",
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                minLines = 3
            )
            Spacer(Modifier.height(12.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
        }
    }
}

@Composable
private fun AppetiteRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val accent = Color(0xFF36B978)
    val appetiteStates = listOf(
        "Did not eat",
        "Ate a little",
        "Ate partially",
        "Normal",
        "Ate well",
        "Increased appetite"
    )
    var appetiteState by remember(initialRecord) { mutableStateOf(initialRecord?.subtitle.orEmpty()) }
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var note by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    RecordFormScreen(
        pet = pet,
        title = "Appetite",
        sectionTitle = "Appetite details",
        canSave = appetiteState.isNotBlank(),
        onCancel = onCancel,
        onSave = {
            onSave(
                CareRecord(
                    type = CareRecordType.Appetite,
                    title = "Appetite",
                    subtitle = appetiteState,
                    dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                    note = note.trim(),
                    photoPath = photoPath,
                    occurredAtEpochMinutes = dateTimeEpochMinutes
                )
            )
        }
    ) {
        RecordFormCard {
            SelectionField(
                label = "Appetite status",
                value = appetiteState,
                options = appetiteStates,
                onValueChange = { appetiteState = it }
            )
            FormDivider()
            DateTimeSelectionField(
                label = "Date & time",
                valueEpochMinutes = dateTimeEpochMinutes,
                options = relativeDateTimeOptions(dateTimeEpochMinutes, -240, 0, 300, 720),
                onValueChange = { dateTimeEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Notes (optional)",
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                minLines = 3
            )
            Spacer(Modifier.height(12.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
        }
    }
}

@Composable
private fun StoolRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val accent = Color(0xFF8B6137)
    val stoolStates = listOf(
        "Normal",
        "Soft",
        "Diarrhea",
        "Constipation",
        "With mucus",
        "With blood",
        "Unusual color",
        "Very dark",
        "Very light",
        "Did not go",
        "Other"
    )
    var stoolState by remember(initialRecord) { mutableStateOf(initialRecord?.subtitle.orEmpty()) }
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var note by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    RecordFormScreen(
        pet = pet,
        title = "Stool",
        sectionTitle = "Stool details",
        canSave = stoolState.isNotBlank(),
        onCancel = onCancel,
        onSave = {
            onSave(
                CareRecord(
                    type = CareRecordType.Stool,
                    title = "Stool",
                    subtitle = stoolState,
                    dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                    note = note.trim(),
                    photoPath = photoPath,
                    occurredAtEpochMinutes = dateTimeEpochMinutes
                )
            )
        }
    ) {
        RecordFormCard {
            SelectionField(
                label = "Stool status",
                value = stoolState,
                options = stoolStates,
                onValueChange = { stoolState = it }
            )
            FormDivider()
            DateTimeSelectionField(
                label = "Date & time",
                valueEpochMinutes = dateTimeEpochMinutes,
                options = relativeDateTimeOptions(dateTimeEpochMinutes, -120, 0, 240, 600),
                onValueChange = { dateTimeEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Notes (optional)",
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                minLines = 3
            )
            Spacer(Modifier.height(12.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
        }
    }
}

@Composable
private fun VomitRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val accent = Color(0xFFF06D98)
    val frequencyOptions = listOf("Once", "Repeated")
    val amountOptions = listOf("Small", "Medium", "Large")
    val contentOptions = listOf(
        "Food",
        "Foam",
        "Bile / yellow",
        "Water",
        "Grass",
        "Blood",
        "Foreign object",
        "Unknown",
        "Other"
    )
    val vomitParts = remember(initialRecord) { initialRecord?.subtitle?.split(" • ").orEmpty() }
    var frequency by remember(initialRecord) { mutableStateOf(vomitParts.getOrNull(0).orEmpty()) }
    var amount by remember(initialRecord) { mutableStateOf(vomitParts.getOrNull(1).orEmpty()) }
    var content by remember(initialRecord) { mutableStateOf(vomitParts.getOrNull(2).orEmpty()) }
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var note by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    RecordFormScreen(
        pet = pet,
        title = "Vomit",
        sectionTitle = "Vomit details",
        canSave = frequency.isNotBlank() && amount.isNotBlank() && content.isNotBlank(),
        onCancel = onCancel,
        onSave = {
            onSave(
                CareRecord(
                    type = CareRecordType.Vomit,
                    title = "Vomit",
                    subtitle = "$frequency • $amount • $content",
                    dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                    note = note.trim(),
                    photoPath = photoPath,
                    occurredAtEpochMinutes = dateTimeEpochMinutes
                )
            )
        }
    ) {
        RecordFormCard {
            SelectionField(
                label = "Frequency",
                value = frequency,
                options = frequencyOptions,
                onValueChange = { frequency = it }
            )
            FormDivider()
            SelectionField(
                label = "Amount",
                value = amount,
                options = amountOptions,
                onValueChange = { amount = it }
            )
            FormDivider()
            SelectionField(
                label = "Content",
                value = content,
                options = contentOptions,
                onValueChange = { content = it }
            )
            FormDivider()
            DateTimeSelectionField(
                label = "Date & time",
                valueEpochMinutes = dateTimeEpochMinutes,
                options = relativeDateTimeOptions(dateTimeEpochMinutes, -180, 0, 240, 480),
                onValueChange = { dateTimeEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Notes (optional)",
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                minLines = 3
            )
            Spacer(Modifier.height(12.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
        }
    }
}

@Composable
private fun ActivityRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val accent = Color(0xFF3287D8)
    val activityLevels = listOf(
        "Normal",
        "Low",
        "Very low",
        "Agitated",
        "Restless",
        "Hyperactive",
        "Sleeping more",
        "Hiding"
    )
    var activityLevel by remember(initialRecord) { mutableStateOf(initialRecord?.subtitle.orEmpty()) }
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var note by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    RecordFormScreen(
        pet = pet,
        title = "Activity",
        sectionTitle = "Activity details",
        canSave = activityLevel.isNotBlank(),
        onCancel = onCancel,
        onSave = {
            onSave(
                CareRecord(
                    type = CareRecordType.Activity,
                    title = "Activity",
                    subtitle = activityLevel,
                    dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                    note = note.trim(),
                    photoPath = photoPath,
                    occurredAtEpochMinutes = dateTimeEpochMinutes
                )
            )
        }
    ) {
        RecordFormCard {
            SelectionField(
                label = "Activity level",
                value = activityLevel,
                options = activityLevels,
                onValueChange = { activityLevel = it }
            )
            FormDivider()
            DateTimeSelectionField(
                label = "Date & time",
                valueEpochMinutes = dateTimeEpochMinutes,
                options = relativeDateTimeOptions(dateTimeEpochMinutes, -150, 0, 240, 570),
                onValueChange = { dateTimeEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Notes (optional)",
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                minLines = 3
            )
            Spacer(Modifier.height(12.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
        }
    }
}

@Composable
private fun WeightRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val weightParts = remember(initialRecord) { initialRecord?.subtitle?.split(" ").orEmpty() }
    var weight by remember(initialRecord) { mutableStateOf(weightParts.getOrNull(0).orEmpty()) }
    var unit by remember(initialRecord) { mutableStateOf(weightParts.getOrNull(1) ?: "kg") }
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var note by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    RecordFormScreen(
        pet = pet,
        title = "Weight",
        sectionTitle = "Weight details",
        canSave = weight.trim().toDoubleOrNull() != null && unit.isNotBlank(),
        onCancel = onCancel,
        onSave = {
            onSave(
                CareRecord(
                    type = CareRecordType.Weight,
                    title = "Weight",
                    subtitle = "${weight.trim().ifEmpty { "0" }} $unit",
                    dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                    note = note.trim(),
                    photoPath = photoPath,
                    occurredAtEpochMinutes = dateTimeEpochMinutes
                )
            )
        }
    ) {
        RecordFormCard {
            Row(Modifier.fillMaxWidth()) {
                EditableField(
                    label = "Weight",
                    value = weight,
                    onValueChange = { weight = it },
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(76.dp)
                        .background(Line)
                )
                SelectionField(
                    label = "Unit",
                    value = unit,
                    options = listOf("kg", "lb"),
                    onValueChange = { unit = it },
                    modifier = Modifier.weight(0.78f)
                )
            }
            FormDivider()
            DateTimeSelectionField(
                label = "Date & time",
                valueEpochMinutes = dateTimeEpochMinutes,
                options = relativeDateTimeOptions(dateTimeEpochMinutes, 0, 10080, 20160),
                onValueChange = { dateTimeEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Notes (optional)",
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                minLines = 3
            )
            Spacer(Modifier.height(12.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
        }
    }
}

@Composable
private fun TemperatureRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val temperatureParts = remember(initialRecord) { initialRecord?.subtitle?.split(" ").orEmpty() }
    var temperature by remember(initialRecord) { mutableStateOf(temperatureParts.getOrNull(0).orEmpty()) }
    var unit by remember(initialRecord) { mutableStateOf(temperatureParts.getOrNull(1) ?: "°C") }
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var note by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    RecordFormScreen(
        pet = pet,
        title = "Temperature",
        sectionTitle = "Temperature details",
        canSave = temperature.trim().toDoubleOrNull() != null && unit.isNotBlank(),
        onCancel = onCancel,
        onSave = {
            onSave(
                CareRecord(
                    type = CareRecordType.Temperature,
                    title = "Temperature",
                    subtitle = "${temperature.trim().ifEmpty { "0" }} $unit",
                    dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                    note = note.trim(),
                    photoPath = photoPath,
                    occurredAtEpochMinutes = dateTimeEpochMinutes
                )
            )
        }
    ) {
        RecordFormCard {
            Row(Modifier.fillMaxWidth()) {
                EditableField(
                    label = "Temperature",
                    value = temperature,
                    onValueChange = { temperature = it },
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(76.dp)
                        .background(Line)
                )
                SelectionField(
                    label = "Unit",
                    value = unit,
                    options = listOf("°C", "°F"),
                    onValueChange = { unit = it },
                    modifier = Modifier.weight(0.78f)
                )
            }
            FormDivider()
            DateTimeSelectionField(
                label = "Date & time",
                valueEpochMinutes = dateTimeEpochMinutes,
                options = relativeDateTimeOptions(dateTimeEpochMinutes, -240, 0, 300),
                onValueChange = { dateTimeEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Notes (optional)",
                value = note,
                onValueChange = { note = it },
                singleLine = false,
                minLines = 3
            )
            Spacer(Modifier.height(12.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
        }
    }
}

@Composable
private fun NoteRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
    val initialDateTimeEpochMinutes = remember(initialRecord) { initialRecord?.occurredAtEpochMinutes ?: currentEpochMinutes() }
    val quickPresets = listOf(
        "Slept more",
        "Seems better",
        "Seems worse",
        "Drank water",
        "Refused water",
        "After the walk",
        "After meal",
        "After medication"
    )
    var dateTimeEpochMinutes by remember(initialRecord) { mutableStateOf(initialDateTimeEpochMinutes) }
    var noteText by remember(initialRecord) { mutableStateOf(initialRecord?.note.orEmpty()) }
    var photoPath by remember(initialRecord) { mutableStateOf(initialRecord?.photoPath.orEmpty()) }

    RecordFormScreen(
        pet = pet,
        title = "Note",
        sectionTitle = "Note details",
        canSave = noteText.isNotBlank(),
        onCancel = onCancel,
        onSave = {
            onSave(
                CareRecord(
                    type = CareRecordType.Note,
                    title = "Note",
                    subtitle = noteText.lineSequence().firstOrNull()?.take(60)?.ifBlank { "Note added" } ?: "Note added",
                    dateTime = formatDisplayDateTimeLabel(dateTimeEpochMinutes),
                    note = noteText.trim(),
                    photoPath = photoPath,
                    occurredAtEpochMinutes = dateTimeEpochMinutes
                )
            )
        }
    ) {
        RecordFormCard {
            DateTimeSelectionField(
                label = "Date & time",
                valueEpochMinutes = dateTimeEpochMinutes,
                options = relativeDateTimeOptions(dateTimeEpochMinutes, -240, 0, 360, 510),
                onValueChange = { dateTimeEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Note text",
                value = noteText,
                onValueChange = { noteText = it },
                singleLine = false,
                minLines = 4
            )
            Spacer(Modifier.height(12.dp))
            FormSectionLabel("Quick presets (optional)")
            Spacer(Modifier.height(10.dp))
            quickPresets.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { preset ->
                        QuickPresetChip(
                            label = preset,
                            onClick = { noteText = appendNotePreset(noteText, preset) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(4.dp))
            PhotoPickerRow(
                photoPath = photoPath,
                onPickPhoto = onPickPhoto,
                onPhotoSelected = { photoPath = it }
            )
        }
    }
}

@Composable
private fun RecordFormScreen(
    pet: HomePetUi,
    title: String,
    sectionTitle: String,
    canSave: Boolean,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            EntryFormTopBar(
                title = title,
                canSave = canSave,
                onClose = onCancel,
                onSave = onSave
            )
            Spacer(Modifier.height(14.dp))
            AddEntryPetCard(
                pet = pet,
                onClick = {},
                onAddPet = {}
            )
            Spacer(Modifier.height(18.dp))
            MedicationSectionTitle(sectionTitle)
            Spacer(Modifier.height(10.dp))
            content()
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CreateEpisodeScreen(
    pet: HomePetUi,
    onBack: () -> Unit,
    onSave: (Episode) -> Unit
) {
    val initialStartEpochMinutes = remember { currentEpochMinutes() }
    var title by remember { mutableStateOf("Digestive issues") }
    var startEpochMinutes by remember { mutableStateOf(initialStartEpochMinutes) }
    var notes by remember { mutableStateOf("") }

    RecordFormScreen(
        pet = pet,
        title = "Episode",
        sectionTitle = "Episode details",
        canSave = title.trim().isNotEmpty(),
        onCancel = onBack,
        onSave = {
            val now = startEpochMinutes
            onSave(
                Episode(
                    id = "episode-${startEpochMinutes}-${title.hashCode()}",
                    title = title.trim().ifEmpty { "Episode" },
                    startEpochMinutes = startEpochMinutes,
                    endEpochMinutes = null,
                    status = EpisodeStatus.ACTIVE,
                    notes = notes.trim(),
                    createdAtEpochMinutes = now,
                    updatedAtEpochMinutes = now
                )
            )
        }
    ) {
        RecordFormCard {
            EditableField(
                label = "Episode title",
                value = title,
                onValueChange = { title = it }
            )
            FormDivider()
            DateTimeSelectionField(
                label = "Start date & time",
                valueEpochMinutes = startEpochMinutes,
                options = relativeDateTimeOptions(startEpochMinutes, -2880, -1440, 0, 1440),
                onValueChange = { startEpochMinutes = it }
            )
            FormDivider()
            EditableField(
                label = "Notes (optional)",
                value = notes,
                onValueChange = { notes = it },
                singleLine = false,
                minLines = 3
            )
        }
    }
}

@Composable
private fun RecordFormCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun HistoryScreen(
    pet: PetProfile,
    careRecords: List<CareRecord>,
    medicationRecords: List<MedicationRecord>,
    historyEpisodes: List<HistoryEpisode>,
    filters: HistoryFiltersState,
    selectedFilter: HistoryFilter,
    selectedEpisodeFilter: EpisodeFilter,
    onAddRecord: () -> Unit,
    onHome: () -> Unit,
    onReports: () -> Unit,
    onProfile: () -> Unit,
    onStartEpisode: () -> Unit,
    onSelectedFilterChange: (HistoryFilter) -> Unit,
    onSelectedEpisodeFilterChange: (EpisodeFilter) -> Unit,
    onFilter: () -> Unit,
    onClearFilters: () -> Unit,
    onEpisodeDetail: (String) -> Unit,
    onEntryDetail: (CareRecord) -> Unit
) {
    val viewState = remember(pet, careRecords, medicationRecords, historyEpisodes, filters, selectedFilter) {
        buildHistoryViewState(
            petProfile = pet,
            careRecords = careRecords,
            medicationRecords = medicationRecords,
            historyEpisodes = historyEpisodes,
            filters = filters,
            selectedFilter = selectedFilter
        )
    }
    val episodesViewState = remember(pet, careRecords, medicationRecords, historyEpisodes, filters, selectedEpisodeFilter) {
        buildEpisodesViewState(
            petProfile = pet,
            careRecords = careRecords,
            medicationRecords = medicationRecords,
            historyEpisodes = historyEpisodes,
            filters = filters,
            selectedFilter = selectedEpisodeFilter
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
        ) {
            HistoryHeader(
                title = "History",
                subtitle = viewState.pet?.let { "Browse all of ${it.name}'s health records." }
                    ?: "Browse your pet's health records.",
                onFilter = onFilter
            )
            Spacer(Modifier.height(18.dp))
            AddEntryPetCard(
                pet = viewState.pet,
                onClick = {},
                onAddPet = onProfile
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HistoryFilter.entries.forEach { filter ->
                    HistoryFilterChip(
                        label = filter.displayLabel(),
                        selected = filter == viewState.selectedFilter,
                        type = filter,
                        onClick = { onSelectedFilterChange(filter) }
                    )
                }
            }
            if (!filters.isDefault()) {
                Spacer(Modifier.height(12.dp))
                ActiveHistoryFiltersCard(
                    summary = filters.summaryLabel(),
                    onClear = onClearFilters
                )
            }
            Spacer(Modifier.height(20.dp))
            if (selectedFilter == HistoryFilter.EPISODES) {
                    EpisodesTabContent(
                        viewState = episodesViewState,
                        onEpisodeFilterChange = onSelectedEpisodeFilterChange,
                        onEpisodeClick = { episodeId -> onEpisodeDetail(episodeId) },
                        onStartEpisode = onStartEpisode,
                        showNoMatching = !filters.isDefault()
                    )
                } else {
                if (viewState.isEmpty) {
                    EmptyHistoryCard(
                        title = if (!filters.isDefault()) "No matching records" else "Nothing here yet",
                        subtitle = if (!filters.isDefault()) {
                            "Try changing the selected filter."
                        } else {
                            "Add your first health record for this pet."
                        }
                    )
                } else {
                    viewState.groups.forEachIndexed { index, group ->
                        Text(
                            text = group.monthLabel.lowercase().replaceFirstChar { it.uppercase() },
                            color = Ink,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.sp
                        )
                        Spacer(Modifier.height(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            group.items.forEach { item ->
                                HistoryTimelineEntryRow(
                                    item = item,
                                    onClick = if (item.isEpisode) {
                                        { onEpisodeDetail(item.id) }
                                    } else {
                                        careRecords.firstOrNull {
                                            it.id == item.id
                                        }?.let { record ->
                                            { onEntryDetail(record) }
                                        } ?: medicationRecords.firstOrNull {
                                            item.type == CareRecordType.Medication && it.id == item.id
                                        }?.toCareRecord()?.let { record ->
                                            { onEntryDetail(record) }
                                        }
                                    }
                                )
                            }
                        }
                        if (index != viewState.groups.lastIndex) {
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
        }
        BottomNavigation(BottomNavDestination.History, onAddRecord, onHome, {}, onReports, onProfile)
    }
}

private enum class EpisodeDetailsTab {
    OVERVIEW,
    TIMELINE,
    NOTES
}

@Composable
private fun EpisodeDetailScreen(
    episode: HistoryEpisode?,
    onCloseEpisode: (String) -> Unit,
    onBack: () -> Unit,
    onOpenEntry: (CareRecord) -> Unit,
    onAddRecord: () -> Unit,
    onHome: () -> Unit,
    onReports: () -> Unit,
    onProfile: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(EpisodeDetailsTab.OVERVIEW) }
    var showCloseDialog by remember { mutableStateOf(false) }
    val notes = episode?.records
        ?.mapNotNull { it.note.trim().takeIf(String::isNotEmpty) }
        ?.distinct()
        .orEmpty()

    if (showCloseDialog && episode != null) {
        ConfirmationDialog(
            title = "Close episode?",
            message = "This will mark ${episode.title.lowercase()} as resolved.",
            confirmLabel = "Close episode",
            onDismiss = { showCloseDialog = false },
            onConfirm = {
                showCloseDialog = false
                onCloseEpisode(episode.id)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        HistoryDetailTopBar("Episode details", onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            if (episode == null) {
                EmptyHistoryCard("No episode selected", "Choose an episode from History to see its details.")
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE9F8EE)),
                                contentAlignment = Alignment.Center
                            ) {
                                AppetiteNormalIcon(Modifier.size(24.dp), Color(0xFF22A85A))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(episode.title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Started ${episode.startedLabel} (${if (episode.isActive) "Day ${episode.dayCount}" else episode.periodLabel})",
                                    color = Muted,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    letterSpacing = 0.sp
                                )
                            }
                            StatusBadge(
                                label = if (episode.isActive) "Active" else "Resolved",
                                color = if (episode.isActive) Color(0xFF22A85A) else Muted,
                                background = if (episode.isActive) Color(0xFFE9F8EE) else Color(0xFFF2F3F6)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                EpisodeDetailsTabRow(selectedTab = selectedTab, onSelect = { selectedTab = it })
                Spacer(Modifier.height(16.dp))
                when (selectedTab) {
                    EpisodeDetailsTab.OVERVIEW -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                                Text("Overview", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    OverviewMetricCard("Vomiting", episode.overviewVomitingLabel(), Modifier.weight(1f))
                                    OverviewMetricCard("Appetite", episode.overviewAppetiteLabel(), Modifier.weight(1f))
                                    OverviewMetricCard("Stool", episode.overviewStoolLabel(), Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFFF9F6FF),
                                    border = BorderStroke(1.dp, Color(0xFFE7DEFF))
                                ) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text("Next dose", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                                        Spacer(Modifier.height(4.dp))
                                        Text(episode.overviewNextDoseLabel(), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFFFCFBFF),
                                    border = BorderStroke(1.dp, Color(0xFFEFE8FF))
                                ) {
                                    Text(
                                        text = episode.generatedSummaryText(),
                                        color = Muted,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        letterSpacing = 0.sp,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                        if (episode.isActive) {
                            Spacer(Modifier.height(16.dp))
                            DestructiveOutlineButton("Close episode") { showCloseDialog = true }
                        }
                    }
                    EpisodeDetailsTab.TIMELINE -> {
                        if (episode.records.isEmpty()) {
                            EmptyHistoryCard("No entries yet", "Entries linked to this episode will appear here.")
                        } else {
                            episode.records
                                .sortedByDescending { it.occurredAtEpochMinutes }
                                .groupBy { formatDisplayDateLabel(it.occurredAtEpochMinutes) }
                                .forEach { (day, records) ->
                                    EventSection(day.uppercase())
                                    records.forEach { record ->
                                        SavedEventRow(record, onClick = { onOpenEntry(record) })
                                    }
                                }
                        }
                    }
                    EpisodeDetailsTab.NOTES -> {
                        if (notes.isEmpty()) {
                            EmptyHistoryCard("No notes yet", "Notes saved on entries in this episode will appear here.")
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                notes.forEach { note ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, CardBorder)
                                    ) {
                                        Text(
                                            text = note,
                                            color = Ink,
                                            fontSize = 14.sp,
                                            lineHeight = 19.sp,
                                            letterSpacing = 0.sp,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (notes.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFFCFBFF),
                                border = BorderStroke(1.dp, Color(0xFFEFE8FF))
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Text("Care team notes", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Care notes saved with episode entries are shown here in one place.", color = Muted, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        BottomNavigation(BottomNavDestination.History, onAddRecord, onHome, {}, onReports, onProfile)
    }
}

private fun HistoryFilter.displayLabel(): String =
    when (this) {
        HistoryFilter.ALL -> "All"
        HistoryFilter.EPISODES -> "Episodes"
        HistoryFilter.MEDICATIONS -> "Medications"
        HistoryFilter.HEALTH_RECORDS -> "Health records"
    }

private fun EpisodeFilter.displayLabel(): String =
    when (this) {
        EpisodeFilter.ALL -> "All"
        EpisodeFilter.ACTIVE -> "Active"
        EpisodeFilter.RESOLVED -> "Resolved"
    }

@Composable
private fun EpisodeDetailsTabRow(
    selectedTab: EpisodeDetailsTab,
    onSelect: (EpisodeDetailsTab) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(Modifier.fillMaxWidth().padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            EpisodeDetailsTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Color(0xFFF3EEFF) else Color.Transparent)
                        .clickable { onSelect(tab) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(tab.displayLabel(), color = if (selected) PurpleDark else Muted, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, letterSpacing = 0.sp)
                }
            }
        }
    }
}

@Composable
private fun OverviewMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFBFBFE),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
            Spacer(Modifier.height(6.dp))
            Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun DestructiveOutlineButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF1CDD5))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = Color(0xFFD95B73), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun ConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(22.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
            Column(Modifier.padding(18.dp)) {
                Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(8.dp))
                Text(message, color = Muted, fontSize = 14.sp, lineHeight = 19.sp, letterSpacing = 0.sp)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f).height(44.dp).clickable(onClick = onDismiss),
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Cancel", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f).height(44.dp).clickable(onClick = onConfirm),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFF4F6),
                        border = BorderStroke(1.dp, Color(0xFFF0CFD7))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(confirmLabel, color = Color(0xFFD95B73), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryDetailsScreen(
    record: CareRecord?,
    relatedMedication: MedicationRecord?,
    relatedEpisode: HistoryEpisode?,
    onBack: () -> Unit,
    onDelete: (CareRecord) -> Unit,
    onEdit: (CareRecord) -> Unit,
    onOpenEpisode: (String) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    if (showDeleteDialog && record != null) {
        ConfirmationDialog(
            title = "Delete entry?",
            message = "This will remove the selected ${record.type.displayLabel().lowercase()} entry.",
            confirmLabel = "Delete",
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                onDelete(record)
            }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        HistoryDetailTopBar("Entry details", onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            if (record == null) {
                EmptyHistoryCard("No entry selected", "Choose a saved entry from History to see its details.")
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(42.dp).clip(CircleShape).background(record.type.timelineColor().copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            RecordTypeIcon(record.type, Modifier.size(22.dp), if (record.type == CareRecordType.Medication) PurpleDark else record.type.timelineColor())
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(record.type.displayLabel(), color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                            Spacer(Modifier.height(3.dp))
                            Text(record.entryHeaderSubtitle(relatedMedication), color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
                        }
                        StatusBadge("Completed", Color(0xFF22A85A), Color(0xFFE9F8EE))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        EntryDetailRow("Date & time", record.dateTime) { CalendarIcon(it, PurpleDark) }
                        EntryDetailRow("Added by", relatedMedication?.administeredBy ?: "Andrei") { UserIcon(it, PurpleDark) }
                        record.entryKeyValues(relatedMedication).forEachIndexed { index, pair ->
                            EntryDetailRow(pair.first, pair.second, divider = index != record.entryKeyValues(relatedMedication).lastIndex) { NoteIcon(it) }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Notes", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(record.note.ifBlank { "No notes added for this entry." }, color = Ink, fontSize = 14.sp, lineHeight = 19.sp, letterSpacing = 0.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                if (relatedEpisode != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenEpisode(relatedEpisode.id) },
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFF8FFF9),
                        border = BorderStroke(1.dp, Color(0xFFE0F2E5))
                    ) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFE9F8EE)), contentAlignment = Alignment.Center) {
                                AppetiteNormalIcon(Modifier.size(20.dp), Color(0xFF22A85A))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Related episode", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                                Spacer(Modifier.height(3.dp))
                                Text(relatedEpisode.title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                            }
                            StatusBadge(if (relatedEpisode.isActive) "Active" else "Resolved", if (relatedEpisode.isActive) Color(0xFF22A85A) else Muted, if (relatedEpisode.isActive) Color(0xFFE9F8EE) else Color(0xFFF2F3F6))
                            Spacer(Modifier.width(8.dp))
                            ChevronRightIcon(Modifier.size(16.dp), Muted)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Photo", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                        Spacer(Modifier.height(10.dp))
                        EntryPhotoState(record.photoPath)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f).height(48.dp).clickable { onEdit(record) },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFDCD3FF))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Edit entry", color = PurpleDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f).height(48.dp).clickable { showDeleteDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFF1CDD5))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Delete", color = Color(0xFFD95B73), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun EntryDetailRow(
    label: String,
    value: String,
    divider: Boolean = true,
    icon: @Composable (Modifier) -> Unit
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFF0EAFF)), contentAlignment = Alignment.Center) {
            icon(Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
            Spacer(Modifier.height(3.dp))
            Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp, letterSpacing = 0.sp)
            if (divider) {
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            }
        }
    }
}

@Composable
private fun EntryPhotoState(photoPath: String) {
    if (photoPath.isBlank()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF7F7FB))
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CameraIcon(Modifier.size(24.dp), Muted)
                Spacer(Modifier.height(10.dp))
                Text("No photo attached", color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
            }
        }
    } else {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF7F7FB),
            border = BorderStroke(1.dp, CardBorder)
        ) {
            PetAvatar(photoPath, Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun HistoryFiltersScreen(
    filters: HistoryFiltersState,
    onFiltersChange: (HistoryFiltersState) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onBack: () -> Unit
) {
    val allTypesSelected = filters.includedTypes == CareRecordType.entries.toSet()
    val noTypesSelected = filters.includedTypes.isEmpty()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
            .padding(horizontal = 18.dp)
    ) {
        HistoryDetailTopBar("Filters", onBack, trailingText = "Reset")
        Column(Modifier.verticalScroll(rememberScrollState())) {
            HistorySectionTitle("Period", compact = true)
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.fillMaxWidth()) {
                    FilterTextRow("Last 7 days", checked = filters.period == HistoryPeriodFilter.LAST_7_DAYS, onClick = {
                        onFiltersChange(filters.copy(period = HistoryPeriodFilter.LAST_7_DAYS))
                    })
                    FilterTextRow("Last 30 days", checked = filters.period == HistoryPeriodFilter.LAST_30_DAYS, onClick = {
                        onFiltersChange(filters.copy(period = HistoryPeriodFilter.LAST_30_DAYS))
                    })
                    FilterTextRow("Last 3 months", checked = filters.period == HistoryPeriodFilter.LAST_3_MONTHS, onClick = {
                        onFiltersChange(filters.copy(period = HistoryPeriodFilter.LAST_3_MONTHS))
                    })
                    FilterTextRow("All time", checked = filters.period == HistoryPeriodFilter.ALL_TIME, divider = false, onClick = {
                        onFiltersChange(filters.copy(period = HistoryPeriodFilter.ALL_TIME))
                    })
                }
            }
            Spacer(Modifier.height(18.dp))
            HistorySectionTitle("Record types", compact = true)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (noTypesSelected) {
                        "Select at least one type to see results"
                    } else {
                        "Select the types to include"
                    },
                    color = if (noTypesSelected) Color(0xFFD95C62) else Muted,
                    fontSize = 12.sp,
                    letterSpacing = 0.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (allTypesSelected) "Clear all" else "Select all",
                    color = PurpleDark,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.sp,
                    modifier = Modifier.clickable {
                        onFiltersChange(
                            filters.copy(
                                includedTypes = if (allTypesSelected) {
                                    emptySet()
                                } else {
                                    CareRecordType.entries.toSet()
                                }
                            )
                        )
                    }
                )
            }
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp)) {
                    val typeRows = CareRecordType.entries.chunked(4)
                    typeRows.forEachIndexed { rowIndex, rowItems ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowItems.forEach { type ->
                                FilterType(
                                    label = type.displayLabel(),
                                    selected = type in filters.includedTypes,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val nextTypes = if (type in filters.includedTypes) {
                                            if (filters.includedTypes.size == 1) {
                                                filters.includedTypes
                                            } else {
                                                filters.includedTypes - type
                                            }
                                        } else {
                                            filters.includedTypes + type
                                        }
                                        onFiltersChange(filters.copy(includedTypes = nextTypes))
                                    }
                                ) {
                                    RecordTypeIcon(type, it, type.timelineColor())
                                }
                            }
                            repeat(4 - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                        if (rowIndex != typeRows.lastIndex) {
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(listOf(PurpleDark, Color(0xFF735AF0))))
                    .clickable(onClick = onApply),
                contentAlignment = Alignment.Center
            ) {
                Text("Apply filters", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
            }
            Spacer(Modifier.height(16.dp))
            Text("Reset filters", color = PurpleDark, fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, letterSpacing = 0.sp, modifier = Modifier.fillMaxWidth().clickable(onClick = onReset))
            Spacer(Modifier.height(12.dp))
            Text("Cancel", color = Muted, fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, letterSpacing = 0.sp, modifier = Modifier.fillMaxWidth().clickable(onClick = onBack))
        }
    }
}

@Composable
private fun ActiveHistoryFiltersCard(
    summary: String,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Lavender.copy(alpha = 0.55f))
            .border(1.dp, PurpleDark.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterIcon(Modifier.size(16.dp), PurpleDark)
        Spacer(Modifier.width(10.dp))
        Text(
            text = summary,
            color = Ink,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "Clear filters",
            color = PurpleDark,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
            modifier = Modifier.clickable(onClick = onClear)
        )
    }
}

@Composable
private fun ReportsScreen(
    viewState: ReportViewState,
    onAddRecord: () -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit,
    onGenerate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Text("Reports", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(6.dp))
            Text("Generate a simple care summary you can share or export.", color = Muted, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.sp)
            Spacer(Modifier.height(18.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF3EEFF))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("Health summary", color = PurpleDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(viewState.preview.title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("${viewState.preview.startDateLabel} - ${viewState.preview.endDateLabel}", color = Muted, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    PetAvatar(viewState.pet.photoPath, Modifier.size(72.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard(viewState.preview.entryCountLabel, "Entries", "", Modifier.weight(1f), compact = true)
                StatCard(viewState.preview.symptomCountLabel, "Symptoms", "", Modifier.weight(1f), compact = true)
                StatCard(viewState.preview.medicationCountLabel, "Medications", "", Modifier.weight(1f), compact = true)
            }
            Spacer(Modifier.height(18.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Top insights", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                    Spacer(Modifier.height(12.dp))
                    ReportInsightRow("Vomiting", if (viewState.preview.symptoms.any { it.contains("vom", ignoreCase = true) }) "Observed in this period" else "No vomiting recorded")
                    ReportInsightRow("Appetite", viewState.preview.symptoms.firstOrNull { it.contains("appetite", ignoreCase = true) } ?: "No appetite concern recorded")
                    ReportInsightRow("Weight", viewState.preview.weightLabel)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.weight(1f).height(48.dp).clickable(onClick = onGenerate),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFDCD3FF))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Export PDF", color = PurpleDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f).height(48.dp).clickable(onClick = onGenerate),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(0.dp, Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(PurpleDark, Color(0xFF735AF0)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Share report", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                    }
                }
            }
            if (viewState.previousReports.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))
                ReportSectionTitle("Previous reports")
                Spacer(Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        viewState.previousReports.forEachIndexed { index, report ->
                            PreviousReportRow(
                                title = report.title,
                                period = report.periodLabel,
                                divider = index != viewState.previousReports.lastIndex
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        BottomNavigation(BottomNavDestination.Reports, onAddRecord, onHome, onHistory, {}, onProfile)
    }
}

@Composable
private fun VetReportScreen(
    report: ReportModel,
    reportShareHandler: ReportShareHandler,
    onBack: () -> Unit,
    onAddRecord: () -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        HistoryDetailTopBar("Report Preview", onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            ReportPreviewHeader(report)
            Spacer(Modifier.height(14.dp))
            ReportPreviewEpisodeCard(report)
            Spacer(Modifier.height(14.dp))
            ReportSummaryCard(report)
            Spacer(Modifier.height(14.dp))
            ReportSymptomsCard(report)
            Spacer(Modifier.height(14.dp))
            ReportMedicationCard(report)
            Spacer(Modifier.height(14.dp))
            ReportTimelineCard(report)
            Spacer(Modifier.height(14.dp))
            ReportNotesCard(report)
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShareActionButton("Share PDF") { reportShareHandler.sharePdf(report) }
                ShareActionButton("Share Text") { reportShareHandler.shareText(report) }
                ShareActionButton("Print") { reportShareHandler.printReport(report) }
            }
            Spacer(Modifier.height(18.dp))
        }
        BottomNavigation(BottomNavDestination.Reports, onAddRecord, onHome, onHistory, {}, onProfile)
    }
}

@Composable
private fun ProfileScreen(
    pet: PetProfile,
    stats: PetStats,
    settings: AppSettings,
    onAddRecord: () -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onReports: () -> Unit,
    onEditPet: () -> Unit,
    onSettings: () -> Unit,
    onPickPhoto: (() -> Unit)?
) {
    var selectedTab by remember { mutableStateOf(ProfileTab.PROFILE) }
    val caregivers = remember(stats) {
        buildList {
            if (stats.medicationCount > 0) {
                add(CaregiverSummaryUi(name = "Primary caregiver", detail = "${stats.medicationCount} medication logs"))
            }
            if (stats.entriesCount > 0) {
                add(CaregiverSummaryUi(name = "Shared timeline", detail = "${stats.entriesCount} total records"))
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Text("Profile", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                "Manage ${pet.name}'s profile and care preferences.",
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            )
            Spacer(Modifier.height(18.dp))
            ProfilePetCard(pet = pet, onEditPet = onEditPet, onPickPhoto = onPickPhoto)
            Spacer(Modifier.height(14.dp))
            ProfileTabRow(selectedTab = selectedTab, onSelectedTab = { selectedTab = it })
            Spacer(Modifier.height(16.dp))
            when (selectedTab) {
                ProfileTab.PROFILE -> {
                    ProfileSectionTitle("About ${pet.name}")
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            ProfileInfoRow("Name", pet.name, onClick = onEditPet) { UserIcon(it, PurpleDark) }
                            ProfileInfoRow("Breed", pet.breed.ifBlank { "Not added" }, onClick = onEditPet) { PawBadgeIcon(it, PurpleDark) }
                            ProfileInfoRow("Date of birth", pet.birthDate, onClick = onEditPet) { CalendarIcon(it, PurpleDark) }
                            ProfileInfoRow("Weight", pet.weightLabel(), onClick = onEditPet) { WeightIcon(it) }
                            ProfileInfoRow("Gender", pet.profileGenderLabel(), onClick = onEditPet) { PencilIcon(it, PurpleDark) }
                            ProfileInfoRow("Color", "Not added", divider = false, onClick = onEditPet) { HeartIcon(it, PurpleDark) }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    ProfileSectionTitle("Additional information")
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            ProfileInfoRow("Microchip ID (optional)", "Not added", onClick = onEditPet) { NoteIcon(it) }
                            ProfileInfoRow("Known conditions", "None", onClick = onEditPet) { HeartIcon(it, PurpleDark) }
                            ProfileInfoRow("Allergies", pet.allergies.ifBlank { "None" }, onClick = onEditPet) { CapsuleIcon(it) }
                            ProfileInfoRow("Notes", pet.notes.ifBlank { "No notes added yet." }, divider = false, onClick = onEditPet) { NoteIcon(it) }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    ProfileSectionTitle("Photos")
                    Spacer(Modifier.height(12.dp))
                    ProfilePhotosRow(
                        photoPath = pet.photoPath,
                        onPickPhoto = onPickPhoto
                    )
                }
                ProfileTab.CARE_TEAM -> {
                    ProfileSectionTitle("Care team")
                    Spacer(Modifier.height(12.dp))
                    if (caregivers.isEmpty()) {
                        EmptyHistoryCard(
                            "No caregivers yet",
                            "People involved in ${pet.name}'s care will appear here as you build the care routine."
                        )
                    } else {
                        Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                caregivers.forEachIndexed { index, caregiver ->
                                    ProfileInfoRow(
                                        title = caregiver.name,
                                        subtitle = caregiver.detail,
                                        divider = index != caregivers.lastIndex,
                                        showChevron = false
                                    ) { UserIcon(it, PurpleDark) }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF9F6FF),
                        border = BorderStroke(1.dp, Color(0xFFE7DEFF))
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Care team tools are kept light in this MVP.", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("This tab summarizes who is involved in care today. Editing caregiver details can come next.", color = Muted, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp)
                        }
                    }
                }
                ProfileTab.SETTINGS -> {
                    ProfileSectionTitle("Settings")
                    Spacer(Modifier.height(12.dp))
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            ProfileInfoRow("Units", "${settings.weightUnit.displayLabel()} / ${settings.temperatureUnit.displayLabel()}", onClick = onSettings) { RulerIcon(it, PurpleDark) }
                            ProfileInfoRow("Date format", settings.dateFormat.displayLabel(), onClick = onSettings) { CalendarIcon(it, PurpleDark) }
                            ProfileInfoRow("Reminders", if (settings.medicationRemindersEnabled) "Enabled" else "Disabled", onClick = onSettings) { CapsuleIcon(it) }
                            ProfileInfoRow("Quiet hours", "${settings.quietHoursStart} - ${settings.quietHoursEnd}", divider = false, onClick = onSettings) { ClockIcon(it, PurpleDark) }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            ProfileInfoRow("History summary", "${stats.historyDays} days tracked", onClick = onHistory) { ClockIcon(it, PurpleDark) }
                            ProfileInfoRow("Reports", "${stats.episodesCount} episodes in reports", onClick = onReports) { ReportIcon(it, PurpleDark) }
                            ProfileInfoRow("Open full settings", "Export data, app version, and data reset", divider = false, onClick = onSettings) { GearIcon(it, PurpleDark) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }
        BottomNavigation(BottomNavDestination.Profile, onAddRecord, onHome, onHistory, onReports, {})
    }
}

@Composable
private fun ProfilePetCard(
    pet: PetProfile,
    onEditPet: () -> Unit,
    onPickPhoto: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                PetAvatar(pet.photoPath, Modifier.size(72.dp))
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(27.dp)
                        .clip(CircleShape)
                        .background(PurpleDark)
                        .then(if (onPickPhoto != null) Modifier.clickable(onClick = onPickPhoto) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    CameraIcon(Modifier.size(15.dp), Color.White)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        pet.name,
                        color = Ink,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    PencilIcon(Modifier.size(16.dp), PurpleDark)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "${pet.breed.ifBlank { pet.species.displayLabel() }} • ${pet.ageLabel()}",
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF5F0FF))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WeightIcon(Modifier.size(12.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(pet.weightLabel(), color = PurpleDark, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                    }
                }
            }
            ChevronRightIcon(
                Modifier
                    .size(18.dp)
                    .clickable(onClick = onEditPet),
                Ink
            )
        }
    }
}

@Composable
private fun ProfileStat(label: String, value: String, modifier: Modifier = Modifier, icon: @Composable (Modifier) -> Unit) {
    Column(
        modifier = modifier
            .padding(horizontal = 6.dp)
            .heightIn(min = 108.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon(Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            label,
            color = Muted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            letterSpacing = 0.sp,
            maxLines = 1
        )
        Spacer(Modifier.height(6.dp))
        Text(
            value,
            color = Ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
            letterSpacing = 0.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileDivider() {
    Box(
        Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(Line)
    )
}

private enum class ProfileTab {
    PROFILE,
    CARE_TEAM,
    SETTINGS
}

private data class CaregiverSummaryUi(
    val name: String,
    val detail: String
)

@Composable
private fun ProfileTabRow(
    selectedTab: ProfileTab,
    onSelectedTab: (ProfileTab) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ProfileTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Color(0xFFF3EEFF) else Color.Transparent)
                        .clickable { onSelectedTab(tab) }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        when (tab) {
                            ProfileTab.PROFILE -> UserIcon(Modifier.size(14.dp), if (selected) PurpleDark else Muted)
                            ProfileTab.CARE_TEAM -> PhoneBubbleIcon(Modifier.size(14.dp), if (selected) PurpleDark else Muted)
                            ProfileTab.SETTINGS -> GearIcon(Modifier.size(14.dp), if (selected) PurpleDark else Muted)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tab.displayLabel(),
                            color = if (selected) PurpleDark else Muted,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            letterSpacing = 0.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePhotosRow(
    photoPath: String,
    onPickPhoto: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (photoPath.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.size(104.dp)
            ) {
                PetAvatar(photoPath, Modifier.fillMaxSize())
            }
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFDCD3FF)),
            modifier = Modifier
                .size(104.dp)
                .then(if (onPickPhoto != null) Modifier.clickable(onClick = onPickPhoto) else Modifier)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF3EEFF)),
                    contentAlignment = Alignment.Center
                ) {
                    PlusIcon(Modifier.size(16.dp), PurpleDark)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (photoPath.isBlank()) "Add photo" else "Change photo",
                    color = PurpleDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.sp
                )
            }
        }
    }
}

@Composable
private fun ProfileSectionTitle(title: String) {
    Text(title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
}

@Composable
private fun ProfileSummarySection(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileSectionTitle(title)
        Spacer(Modifier.weight(1f))
        Text(
            text = actionLabel,
            color = PurpleDark,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp,
            modifier = Modifier.clickable(onClick = onAction)
        )
    }
    Spacer(Modifier.height(12.dp))
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
private fun EditPetScreen(
    pet: PetProfile,
    settings: AppSettings,
    onBack: () -> Unit,
    onSave: (PetProfile) -> Unit,
    onPickPhoto: (((String) -> Unit) -> Unit)?
) {
    var name by remember(pet) { mutableStateOf(pet.name) }
    var species by remember(pet) { mutableStateOf(pet.species) }
    var breed by remember(pet) { mutableStateOf(pet.breed) }
    var birthDate by remember(pet) { mutableStateOf(pet.birthDate) }
    var sex by remember(pet) { mutableStateOf(pet.sex) }
    var currentWeight by remember(pet) { mutableStateOf(pet.currentWeight?.toString().orEmpty()) }
    var weightUnit by remember(pet) { mutableStateOf(pet.weightUnit) }
    var sterilized by remember(pet) { mutableStateOf(pet.isSterilized) }
    var allergies by remember(pet) { mutableStateOf(pet.allergies) }
    var notes by remember(pet) { mutableStateOf(pet.notes) }
    var photoPath by remember(pet) { mutableStateOf(pet.photoPath) }
    val canSave = name.isNotBlank() && (currentWeight.isBlank() || currentWeight.toDoubleOrNull() != null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFDFF))
            .safeContentPadding()
    ) {
        DetailTopBar(
            title = "Edit Pet",
            onBack = onBack,
            trailingText = "Save",
            onTrailingTextClick = if (canSave) {
                {
                    onSave(
                        pet.copy(
                            name = name.trim(),
                            species = species,
                            breed = breed.trim(),
                            birthDate = birthDate.trim(),
                            sex = sex,
                            currentWeight = currentWeight.toDoubleOrNull(),
                            weightUnit = weightUnit,
                            isSterilized = sterilized,
                            allergies = allergies.trim(),
                            notes = notes.trim(),
                            photoPath = photoPath,
                            updatedAt = "2026-07-06T12:00:00Z"
                        )
                    )
                }
            } else {
                null
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        PetAvatar(photoPath, Modifier.size(92.dp))
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(PurpleDark)
                                .then(
                                    if (onPickPhoto != null) {
                                        Modifier.clickable {
                                            onPickPhoto { selectedPhotoPath ->
                                                if (selectedPhotoPath.isNotBlank()) {
                                                    photoPath = selectedPhotoPath
                                                }
                                            }
                                        }
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            CameraIcon(Modifier.size(20.dp), Color.White)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (photoPath.isBlank()) "Tap to add a photo" else "Photo selected",
                        color = Muted,
                        fontSize = 12.sp,
                        letterSpacing = 0.sp
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            RecordFormCard {
                EditableField("Name", name, { name = it })
                FormDivider()
                SelectionField(
                    label = "Species",
                    value = species.displayLabel(),
                    options = PetSpecies.entries.map { it.displayLabel() },
                    onValueChange = { selected -> species = PetSpecies.entries.first { it.displayLabel() == selected } }
                )
                FormDivider()
                EditableField("Breed", breed, { breed = it })
                FormDivider()
                SelectionField(
                    label = "Birth date",
                    value = birthDate,
                    options = listOf("May 12, 2023", "Apr 03, 2022", "Jan 18, 2021"),
                    onValueChange = { birthDate = it },
                    trailing = { CalendarIcon(Modifier.size(18.dp), Ink) }
                )
                FormDivider()
                SelectionField(
                    label = "Sex",
                    value = sex.displayLabel(),
                    options = PetSex.entries.map { it.displayLabel() },
                    onValueChange = { selected -> sex = PetSex.entries.first { it.displayLabel() == selected } }
                )
                FormDivider()
                Row(Modifier.fillMaxWidth()) {
                    EditableField("Weight", currentWeight, { currentWeight = it }, modifier = Modifier.weight(1f))
                    Box(Modifier.width(1.dp).height(76.dp).background(Line))
                    SelectionField(
                        label = "Unit",
                        value = weightUnit.displayLabel(),
                        options = WeightUnit.entries.map { it.displayLabel() },
                        onValueChange = { selected -> weightUnit = WeightUnit.entries.first { it.displayLabel() == selected } },
                        modifier = Modifier.weight(0.78f)
                    )
                }
                FormDivider()
                SelectionField(
                    label = "Sterilized",
                    value = when (sterilized) {
                        true -> "Yes"
                        false -> "No"
                        null -> "Unknown"
                    },
                    options = listOf("Yes", "No", "Unknown"),
                    onValueChange = {
                        sterilized = when (it) {
                            "Yes" -> true
                            "No" -> false
                            else -> null
                        }
                    }
                )
                FormDivider()
                EditableField("Known allergies", allergies, { allergies = it }, singleLine = false, minLines = 2)
                FormDivider()
                EditableField("Notes", notes, { notes = it }, singleLine = false, minLines = 3)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onSave: (AppSettings) -> Unit,
    onDeleteAllData: () -> Unit
) {
    var weightUnit by remember(settings) { mutableStateOf(settings.weightUnit) }
    var temperatureUnit by remember(settings) { mutableStateOf(settings.temperatureUnit) }
    var dateFormat by remember(settings) { mutableStateOf(settings.dateFormat) }
    var remindersEnabled by remember(settings) { mutableStateOf(settings.medicationRemindersEnabled) }
    var quietHoursStart by remember(settings) { mutableStateOf(settings.quietHoursStart) }
    var quietHoursEnd by remember(settings) { mutableStateOf(settings.quietHoursEnd) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFEFDFF))
            .safeContentPadding()
    ) {
        DetailTopBar(
            title = "Settings",
            onBack = onBack,
            trailingText = "Save",
            onTrailingTextClick = {
                onSave(
                    AppSettings(
                        weightUnit = weightUnit,
                        temperatureUnit = temperatureUnit,
                        dateFormat = dateFormat,
                        medicationRemindersEnabled = remindersEnabled,
                        quietHoursStart = quietHoursStart,
                        quietHoursEnd = quietHoursEnd
                    )
                )
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            RecordFormCard {
                SelectionField(
                    label = "Units",
                    value = "${weightUnit.displayLabel()} / ${temperatureUnit.displayLabel()}",
                    options = listOf("kg / °C", "lb / °F"),
                    onValueChange = {
                        if (it == "kg / °C") {
                            weightUnit = WeightUnit.KG
                            temperatureUnit = TemperatureUnit.CELSIUS
                        } else {
                            weightUnit = WeightUnit.LB
                            temperatureUnit = TemperatureUnit.FAHRENHEIT
                        }
                    }
                )
                FormDivider()
                SelectionField(
                    label = "Date format",
                    value = dateFormat.displayLabel(),
                    options = DateFormatOption.entries.map { it.displayLabel() },
                    onValueChange = { selected -> dateFormat = DateFormatOption.entries.first { it.displayLabel() == selected } }
                )
                FormDivider()
                FormToggleField(
                    label = "Medication reminders",
                    value = if (remindersEnabled) "On" else "Off",
                    checked = remindersEnabled,
                    onCheckedChange = { remindersEnabled = it }
                )
                FormDivider()
                Row(Modifier.fillMaxWidth()) {
                    SelectionField(
                        label = "Quiet hours start",
                        value = quietHoursStart,
                        options = listOf("21:00", "22:00", "23:00"),
                        onValueChange = { quietHoursStart = it },
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(76.dp).background(Line))
                    SelectionField(
                        label = "Quiet hours end",
                        value = quietHoursEnd,
                        options = listOf("06:00", "07:00", "08:00"),
                        onValueChange = { quietHoursEnd = it },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    SettingsActionRow("Export data", "Prepare a local export bundle")
                    SettingsActionRow("Delete all data", "Clear pet, records, and settings", onClick = onDeleteAllData)
                    SettingsActionRow("App version", "1.0.0", divider = false)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingsActionRow(title: String, subtitle: String, divider: Boolean = true, onClick: (() -> Unit)? = null) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
        if (divider) {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        }
    }
}

@Composable
private fun ShortcutCard(label: String, modifier: Modifier = Modifier, onClick: () -> Unit, icon: @Composable (Modifier) -> Unit) {
    Surface(modifier = modifier.height(92.dp).clickable(onClick = onClick), shape = RoundedCornerShape(10.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            icon(Modifier.size(30.dp))
            Spacer(Modifier.height(10.dp))
            Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProfileInfoRow(
    title: String,
    subtitle: String,
    divider: Boolean = true,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = true,
    icon: @Composable (Modifier) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFF0EAFF)), contentAlignment = Alignment.Center) {
            icon(Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 9.dp)
        ) {
            Text(title, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
            Spacer(Modifier.height(3.dp))
            Text(
                subtitle,
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp,
                letterSpacing = 0.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (divider) {
                Spacer(Modifier.height(9.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            }
        }
        if (showChevron) {
            ChevronRightIcon(Modifier.size(16.dp), Muted)
        }
    }
}

fun PetSpecies.displayLabel(): String =
    when (this) {
        PetSpecies.DOG -> "Dog"
        PetSpecies.CAT -> "Cat"
    }

fun PetSex.displayLabel(): String =
    when (this) {
        PetSex.MALE -> "Male"
        PetSex.FEMALE -> "Female"
        PetSex.UNKNOWN -> "Unknown"
    }

fun WeightUnit.displayLabel(): String = name

fun TemperatureUnit.displayLabel(): String =
    when (this) {
        TemperatureUnit.CELSIUS -> "°C"
        TemperatureUnit.FAHRENHEIT -> "°F"
    }

fun CareRecordType.displayLabel(): String =
    when (this) {
        CareRecordType.Medication -> "Medication"
        CareRecordType.Symptom -> "Symptom"
        CareRecordType.Appetite -> "Appetite"
        CareRecordType.Stool -> "Stool"
        CareRecordType.Vomit -> "Vomit"
        CareRecordType.Activity -> "Activity"
        CareRecordType.Weight -> "Weight"
        CareRecordType.Temperature -> "Temperature"
        CareRecordType.Note -> "Note"
    }

private fun String.compactProfileStatValue(): String =
    replace(", 0", ", ")

private fun PetProfile.profileGenderLabel(): String =
    when (sex) {
        PetSex.FEMALE -> if (isSterilized == true) "Female (Spayed)" else "Female"
        PetSex.MALE -> if (isSterilized == true) "Male (Neutered)" else "Male"
        PetSex.UNKNOWN -> "Unknown"
    }

private fun ProfileTab.displayLabel(): String =
    when (this) {
        ProfileTab.PROFILE -> "Profile"
        ProfileTab.CARE_TEAM -> "Care team"
        ProfileTab.SETTINGS -> "Settings"
    }

private fun EpisodeDetailsTab.displayLabel(): String =
    when (this) {
        EpisodeDetailsTab.OVERVIEW -> "Overview"
        EpisodeDetailsTab.TIMELINE -> "Timeline"
        EpisodeDetailsTab.NOTES -> "Notes"
    }

private fun HistoryEpisode.overviewVomitingLabel(): String =
    records.filter { it.type == CareRecordType.Vomit }.maxOfOrNull { it.occurredAtEpochMinutes }?.let { latest ->
        val now = currentEpochMinutes()
        val hours = ((now - latest).coerceAtLeast(0L)) / 60L
        if (hours < 1L) "Recent" else "None for ${hours}h"
    } ?: "None"

private fun HistoryEpisode.overviewAppetiteLabel(): String =
    records.firstOrNull { it.type == CareRecordType.Appetite }?.subtitle ?: "Stable"

private fun HistoryEpisode.overviewStoolLabel(): String =
    records.firstOrNull { it.type == CareRecordType.Stool }?.subtitle?.substringBefore(" •") ?: "Normal"

private fun HistoryEpisode.overviewNextDoseLabel(): String =
    records.firstOrNull { it.type == CareRecordType.Medication }?.let {
        "Based on latest medication"
    } ?: "No dose planned"

private fun HistoryEpisode.generatedSummaryText(): String {
    val appetite = overviewAppetiteLabel().lowercase()
    val stool = overviewStoolLabel().lowercase()
    val vomiting = overviewVomitingLabel().lowercase()
    return buildString {
        append(title)
        append(" is being monitored. ")
        append("Vomiting is ")
        append(vomiting)
        append(", appetite looks ")
        append(appetite)
        append(", and stool is ")
        append(stool)
        append(".")
    }
}

private fun CareRecord.entryHeaderSubtitle(medication: MedicationRecord?): String =
    when (type) {
        CareRecordType.Medication -> medication?.let { "${it.name} ${it.displayDose}" } ?: subtitle.substringBefore(" •")
        CareRecordType.Weight, CareRecordType.Temperature -> subtitle
        else -> subtitle.substringBefore(" •").ifBlank { subtitle }
    }

private fun CareRecord.entryKeyValues(medication: MedicationRecord?): List<Pair<String, String>> =
    when (type) {
        CareRecordType.Medication -> listOfNotNull(
            medication?.dose?.let { "Dose" to "$it ${medication.unit}" },
            medication?.form?.let { "Form" to it },
            medication?.nextDose?.takeIf(String::isNotBlank)?.let { "Next due" to it },
            medication?.nextDose?.takeIf(String::isNotBlank)?.let { "Reminder" to "Enabled" }
        )
        CareRecordType.Symptom -> listOf(
            "Type" to subtitle.substringBefore(" •").ifBlank { "Symptom" },
            "Severity" to subtitle.substringAfter("Severity:", "Not set").trim(),
            "Frequency" to "1 episode"
        )
        CareRecordType.Appetite -> listOf("Appetite" to subtitle)
        CareRecordType.Stool -> listOf("Stool" to subtitle)
        CareRecordType.Vomit -> subtitle.split(" • ").mapIndexedNotNull { index, value ->
            when (index) {
                0 -> "Frequency" to value
                1 -> "Amount" to value
                2 -> "Content" to value
                else -> null
            }
        }
        CareRecordType.Activity -> listOf("Activity" to subtitle)
        CareRecordType.Weight -> listOf("Weight" to subtitle)
        CareRecordType.Temperature -> listOf("Temperature" to subtitle)
        CareRecordType.Note -> listOf("Observation" to subtitle)
    }

private fun CareEntry.matchesRecord(record: CareRecord): Boolean {
    val candidate = toCareRecord() ?: return false
    return candidate.id == record.id
}

private fun relatedMedicationFor(
    record: CareRecord,
    medicationRecords: List<MedicationRecord>
): MedicationRecord? =
    if (record.type == CareRecordType.Medication) {
        medicationRecords.firstOrNull {
            it.id == record.id
        }
    } else {
        null
    }

fun DateFormatOption.displayLabel(): String =
    when (this) {
        DateFormatOption.DAY_MONTH_YEAR -> "Day / Month / Year"
        DateFormatOption.MONTH_DAY_YEAR -> "Month / Day / Year"
    }

fun PetProfile.weightLabel(): String =
    currentWeight?.let { "${formatWeightValue(it)} ${weightUnit.displayLabel()}" } ?: "Not set"

fun PetProfile.sterilizedLabel(): String =
    when (isSterilized) {
        true -> "Yes"
        false -> "No"
        null -> "Unknown"
    }

fun PetProfile.ageLabel(): String {
    val birthYear = birthDate.takeLast(4).toIntOrNull() ?: return "Age unknown"
    val age = 2026 - birthYear
    return if (age > 0) "$age years" else "Less than 1 year"
}

fun formatWeightValue(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

@Composable
private fun MediaTile(index: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(86.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(
                when (index) {
                    0 -> Color(0xFFE3EFD7)
                    1 -> Color(0xFFEFE7DA)
                    2 -> Color(0xFFD7EAF5)
                    else -> Color(0xFFE2F0D8)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        DogAvatar(Modifier.size(62.dp))
    }
}

@Composable
private fun AddMediaTile(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(86.dp)
            .clip(RoundedCornerShape(9.dp))
            .border(1.dp, Color(0xFFCFC5FF), RoundedCornerShape(9.dp))
            .background(Color(0xFFFCFAFF)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PlusIcon(Modifier.size(28.dp), PurpleDark)
        Spacer(Modifier.height(7.dp))
        Text("Adaugă", color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
    }
}

@Composable
private fun ActiveReportCard(activeEpisode: ActiveEpisodeSummary) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE7F6ED)),
                contentAlignment = Alignment.Center
            ) {
                AppetiteNormalIcon(Modifier.size(24.dp), Color(0xFF36B978))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(activeEpisode.title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(4.dp))
                Text("${activeEpisode.startLabel} -> ${activeEpisode.statusLabel}", color = Muted, fontSize = 14.sp, letterSpacing = 0.sp)
            }
        }
    }
}

@Composable
private fun PrimaryReportButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.horizontalGradient(listOf(PurpleDark, Color(0xFF735AF0))))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
    }
}

@Composable
private fun PreviousReportRow(title: String, period: String, divider: Boolean = true) {
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        Spacer(Modifier.height(4.dp))
        Text(period, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
        if (divider) {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        }
    }
}

@Composable
private fun ReportInsightRow(title: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, modifier = Modifier.weight(1f))
            Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun ReportPreviewHeader(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PetAvatar(report.pet.photoPath, Modifier.size(72.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(report.pet.name, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(report.pet.breed, color = Muted, fontSize = 15.sp, lineHeight = 19.sp, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(report.pet.ageLabel, color = Muted, fontSize = 15.sp, letterSpacing = 0.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ReportPreviewEpisodeCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(report.title, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(report.startDateLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(8.dp))
                Text("->", color = Muted, fontSize = 15.sp, letterSpacing = 0.sp)
                Spacer(Modifier.width(8.dp))
                Text(report.endDateLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(14.dp))
            Text("Status", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
            Spacer(Modifier.height(4.dp))
            Text(report.statusLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun ReportSummaryCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Summary", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(12.dp))
            SummaryRow("Duration", report.durationLabel)
            SummaryRow("Entries", report.entryCountLabel)
            SummaryRow("Symptoms", report.symptomCountLabel)
            SummaryRow("Medications", report.medicationCountLabel)
            SummaryRow("Weight", report.weightLabel, divider = false)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, divider: Boolean = true) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Muted, fontSize = 14.sp, letterSpacing = 0.sp, modifier = Modifier.weight(1f))
            Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
        }
        if (divider) {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun HistorySectionTitle(
    title: String,
    prominent: Boolean = false,
    compact: Boolean = false
) {
    Text(
        title,
        color = Ink,
        fontSize = when {
            prominent -> 22.sp
            compact -> 14.sp
            else -> 16.sp
        },
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.sp
    )
}

@Composable
private fun ReportSectionTitle(title: String) {
    Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
}

@Composable
private fun LargeTitleTopBar(
    title: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(94.dp)
    ) {
        Text(
            title,
            color = Ink,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            modifier = Modifier.align(Alignment.BottomStart)
        )
        if (trailing != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                trailing()
            }
        }
    }
}

@Composable
private fun DetailTopBar(
    title: String,
    onBack: () -> Unit,
    trailingText: String? = null,
    onTrailingTextClick: (() -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(42.dp)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            BackIcon(Modifier.size(22.dp), Ink)
        }
        Text(
            title,
            color = Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            modifier = Modifier.align(Alignment.Center)
        )
        when {
            trailingText != null -> {
                Text(
                    trailingText,
                    color = PurpleDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .let { base ->
                            if (onTrailingTextClick != null) {
                                base.clickable(onClick = onTrailingTextClick)
                            } else {
                                base
                            }
                        }
                )
            }
            trailingIcon != null -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    trailingIcon()
                }
            }
        }
    }
}

@Composable
private fun ReportSymptomsCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Symptoms")
            Spacer(Modifier.height(10.dp))
            report.symptoms.forEachIndexed { index, symptom ->
                ReportBulletRow(symptom, divider = index != report.symptoms.lastIndex)
            }
        }
    }
}

@Composable
private fun ReportBulletRow(label: String, divider: Boolean = true) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✓", color = Color(0xFF159B50), fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.width(10.dp))
            Text(label, color = Ink, fontSize = 14.sp, letterSpacing = 0.sp)
        }
        if (divider) {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ReportMedicationCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Medication")
            Spacer(Modifier.height(12.dp))
            report.medications.forEachIndexed { index, medication ->
                MedicationPreviewRow(medication, divider = index != report.medications.lastIndex)
            }
        }
    }
}

@Composable
private fun MedicationPreviewRow(summary: ReportMedicationSummary, divider: Boolean = true) {
    Column(Modifier.fillMaxWidth()) {
        Text(summary.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        Spacer(Modifier.height(4.dp))
        Text(summary.doseCountLabel, color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        summary.schedule.forEach { entry ->
            Spacer(Modifier.height(3.dp))
            Text(entry, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
        }
        if (divider) {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ReportTimelineCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Timeline")
            Spacer(Modifier.height(12.dp))
            report.timeline.forEachIndexed { dayIndex, day ->
                Text(day.dateLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(8.dp))
                day.items.forEach { item ->
                    if (item.label.isBlank()) {
                        Text(item.time, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
                    } else {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Text(item.time, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp, modifier = Modifier.width(58.dp))
                            Text(item.label, color = Ink, fontSize = 13.sp, letterSpacing = 0.sp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                if (dayIndex != report.timeline.lastIndex) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ReportNotesCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Notes")
            Spacer(Modifier.height(12.dp))
            report.notes.forEachIndexed { index, note ->
                Text(note, color = Ink, fontSize = 14.sp, letterSpacing = 0.sp)
                if (index != report.notes.lastIndex) {
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun ShareActionButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, PurpleDark, RoundedCornerShape(10.dp))
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = PurpleDark, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
    }
}

@Composable
private fun ReportCardTitle(title: String) {
    Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
}

@Composable
private fun HistoryTopBar(title: String, onFilter: () -> Unit) {
    LargeTitleTopBar(
        title = title,
        trailing = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable(onClick = onFilter),
                contentAlignment = Alignment.Center
            ) {
                FilterIcon(Modifier.size(26.dp), Ink)
            }
        }
    )
}

@Composable
private fun HistoryHeader(
    title: String,
    subtitle: String,
    onFilter: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f)) {
            Spacer(Modifier.height(8.dp))
            Text(title, color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                letterSpacing = 0.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                .clickable(onClick = onFilter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterIcon(Modifier.size(18.dp), PurpleDark)
            Spacer(Modifier.width(8.dp))
            Text("Filter", color = PurpleDark, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun HistoryDetailTopBar(title: String, onBack: () -> Unit, trailingText: String? = null) {
    DetailTopBar(
        title = title,
        onBack = onBack,
        trailingText = trailingText,
        trailingIcon = if (trailingText == null) {
            {
                MoreIcon(Modifier.size(24.dp), Ink)
            }
        } else {
            null
        }
    )
}

@Composable
private fun HistoryPetCard(pet: PetProfile, compact: Boolean = false) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 92.dp else 124.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PetAvatar(pet.photoPath, Modifier.size(if (compact) 56.dp else 74.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        pet.name,
                        color = Ink,
                        fontSize = if (compact) 16.sp else 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(8.dp))
                    DownChevronIcon(Modifier.size(14.dp), Ink)
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    "${pet.breed.ifBlank { pet.species.displayLabel() }} • ${pet.ageLabel()}",
                    color = Muted,
                    fontSize = if (compact) 12.sp else 17.sp,
                    lineHeight = if (compact) 16.sp else 21.sp,
                    letterSpacing = 0.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HistoryTabs(selected: String, items: List<String>, onClick: (String) -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        items.forEach { item ->
            Column(
                modifier = Modifier
                    .height(42.dp)
                    .clickable { onClick(item) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    item,
                    color = if (item == selected) PurpleDark else Color(0xFF30364E),
                    fontSize = 15.sp,
                    fontWeight = if (item == selected) FontWeight.SemiBold else FontWeight.Medium,
                    letterSpacing = 0.sp
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .width(78.dp)
                        .height(2.dp)
                        .background(if (item == selected) PurpleDark else Color.Transparent)
                )
            }
        }
    }
}

@Composable
private fun HistoryFilterChip(
    label: String,
    selected: Boolean,
    type: HistoryFilter,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(40.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFFF4EEFF) else Color.White,
        border = BorderStroke(1.dp, if (selected) Color(0xFFE4D8FF) else CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HistoryFilterChipIcon(type = type, tint = if (selected) PurpleDark else Muted)
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = if (selected) PurpleDark else Ink,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.sp
            )
        }
    }
}

@Composable
private fun HistoryFilterChipIcon(type: HistoryFilter, tint: Color) {
    when (type) {
        HistoryFilter.ALL -> Canvas(Modifier.size(14.dp)) {
            val dotRadius = size.minDimension / 6f
            val offsets = listOf(
                Offset(size.width * 0.3f, size.height * 0.3f),
                Offset(size.width * 0.7f, size.height * 0.3f),
                Offset(size.width * 0.3f, size.height * 0.7f),
                Offset(size.width * 0.7f, size.height * 0.7f)
            )
            offsets.forEach { offset -> drawCircle(color = tint, radius = dotRadius, center = offset) }
        }
        HistoryFilter.EPISODES -> CalendarIcon(Modifier.size(14.dp), tint)
        HistoryFilter.MEDICATIONS -> CapsuleIcon(Modifier.size(14.dp))
        HistoryFilter.HEALTH_RECORDS -> SymptomIcon(Modifier.size(14.dp))
    }
}

@Composable
private fun EpisodesTabContent(
    viewState: EpisodesViewState,
    onEpisodeFilterChange: (EpisodeFilter) -> Unit,
    onEpisodeClick: (String) -> Unit,
    onStartEpisode: () -> Unit,
    showNoMatching: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EpisodeFilter.entries.forEach { filter ->
            EpisodeStatusChip(
                label = filter.displayLabel(),
                selected = filter == viewState.selectedFilter,
                filter = filter,
                onClick = { onEpisodeFilterChange(filter) }
            )
        }
    }
    Spacer(Modifier.height(22.dp))
    if (viewState.isEmpty) {
        EmptyHistoryCard(
            title = if (showNoMatching) "No matching records" else "No episodes yet",
            subtitle = if (showNoMatching) {
                "Try changing the selected filter."
            } else {
                "Start an episode to track symptoms, treatments, or observations."
            }
        )
        Spacer(Modifier.height(18.dp))
    } else {
        viewState.activeEpisode?.let { activeEpisode ->
            HistorySectionTitle("Active episode", prominent = true)
            Spacer(Modifier.height(12.dp))
            ActiveEpisodeOverviewCard(
                episode = activeEpisode,
                onClick = { onEpisodeClick(activeEpisode.id) }
            )
            Spacer(Modifier.height(22.dp))
        }
        if (viewState.pastEpisodes.isNotEmpty()) {
            HistorySectionTitle("Past episodes", prominent = true)
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                viewState.pastEpisodes.forEach { episode ->
                    PastEpisodeRow(
                        episode = episode,
                        onClick = { onEpisodeClick(episode.id) }
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
    OutlinedPrimaryActionButton(
        label = "Start a new episode",
        onClick = onStartEpisode
    )
}

@Composable
private fun EpisodeStatusChip(
    label: String,
    selected: Boolean,
    filter: EpisodeFilter,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(42.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFFF4EEFF) else Color.White,
        border = BorderStroke(1.dp, if (selected) Color(0xFFE4D8FF) else CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val dotColor = when (filter) {
                EpisodeFilter.ALL -> if (selected) PurpleDark else Color(0xFFCBC7D6)
                EpisodeFilter.ACTIVE -> Color(0xFF36B978)
                EpisodeFilter.RESOLVED -> Color(0xFFC6CBD8)
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                color = if (selected) PurpleDark else Ink,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.sp
            )
        }
    }
}

@Composable
private fun ActiveEpisodeOverviewCard(
    episode: EpisodesEpisodeUi,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFF6FFF8),
        border = BorderStroke(1.dp, Color(0xFFDDF3E3))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F8EE)),
                    contentAlignment = Alignment.Center
                ) {
                    EpisodeIconGlyph(episode.icon, Modifier.size(28.dp), Color(0xFF22A85A))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = episode.title,
                            color = Ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(10.dp))
                        StatusBadge(label = "Active", color = Color(0xFF22A85A), background = Color(0xFFE9F8EE))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Started on ${episode.startDateLabel} (${episode.durationLabel})",
                        color = Muted,
                        fontSize = 13.sp,
                        letterSpacing = 0.sp
                    )
                }
                ChevronRightIcon(Modifier.size(18.dp), Ink)
            }
            episode.summary?.let { summary ->
                Spacer(Modifier.height(16.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF2FBF5),
                    border = BorderStroke(1.dp, Color(0xFFE1F3E7))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EpisodeSummaryMetric("Vomiting", summary.vomitingLabel ?: "None", Modifier.weight(1f))
                        EpisodeMetricDivider()
                        EpisodeSummaryMetric("Appetite", summary.appetiteLabel ?: "No update", Modifier.weight(1f))
                        EpisodeMetricDivider()
                        EpisodeSummaryMetric("Next dose", summary.nextDoseLabel ?: "None", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PastEpisodeRow(
    episode: EpisodesEpisodeUi,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(episodePastAccent(episode.icon).copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                EpisodeIconGlyph(episode.icon, Modifier.size(22.dp), episodePastAccent(episode.icon))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = episode.title,
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = listOfNotNull(episode.startDateLabel, episode.endDateLabel).joinToString(" - "),
                    color = Muted,
                    fontSize = 13.sp,
                    letterSpacing = 0.sp
                )
                Spacer(Modifier.height(3.dp))
                Text(episode.durationLabel, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
            }
            Spacer(Modifier.width(10.dp))
            StatusBadge(label = "Resolved", color = Color(0xFF22A85A), background = Color(0xFFE9F8EE))
            Spacer(Modifier.width(10.dp))
            ChevronRightIcon(Modifier.size(16.dp), Muted)
        }
    }
}

@Composable
private fun EpisodeSummaryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier, horizontalAlignment = Alignment.Start) {
        Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
    }
}

@Composable
private fun EpisodeMetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(40.dp)
            .background(Line)
    )
}

@Composable
private fun StatusBadge(
    label: String,
    color: Color,
    background: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
    }
}

@Composable
private fun OutlinedPrimaryActionButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDCD3FF))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(PurpleDark),
                contentAlignment = Alignment.Center
            ) {
                PlusIcon(Modifier.size(10.dp), Color.White)
            }
            Spacer(Modifier.width(10.dp))
            Text(label, color = PurpleDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun EpisodeIconGlyph(
    icon: EpisodeIcon,
    modifier: Modifier,
    tint: Color
) {
    when (icon) {
        EpisodeIcon.DIGESTIVE -> AppetiteNormalIcon(modifier, tint)
        EpisodeIcon.ACTIVITY -> ActivityIcon(modifier)
        EpisodeIcon.WEIGHT -> WeightIcon(modifier)
        EpisodeIcon.TEMPERATURE -> TemperatureIcon(modifier)
        EpisodeIcon.GENERAL -> NoteIcon(modifier)
    }
}

private fun episodePastAccent(icon: EpisodeIcon): Color =
    when (icon) {
        EpisodeIcon.DIGESTIVE -> Color(0xFFB16F34)
        EpisodeIcon.ACTIVITY -> Color(0xFF4E88F2)
        EpisodeIcon.WEIGHT -> Color(0xFF6B50E9)
        EpisodeIcon.TEMPERATURE -> Color(0xFFE58D32)
        EpisodeIcon.GENERAL -> Color(0xFF8A7CE8)
    }

@Composable
private fun StatCard(
    value: String,
    label: String,
    subLabel: String,
    modifier: Modifier = Modifier,
    valueColor: Color = PurpleDark,
    compact: Boolean = false
) {
    val minHeight = if (compact) 94.dp else 102.dp
    val horizontalPadding = if (compact) 10.dp else 8.dp
    val verticalPadding = if (compact) 10.dp else 12.dp
    val valueSize = if (compact) 23.sp else 26.sp
    val valueBottomSpace = if (compact) 4.dp else 6.dp
    val labelSize = if (compact) 12.sp else 13.sp
    val subLabelSize = if (compact) 11.sp else 12.sp
    Surface(modifier = modifier.heightIn(min = minHeight), shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, color = valueColor, fontSize = valueSize, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(valueBottomSpace))
            Text(label, color = Ink, fontSize = labelSize, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subLabel.isNotEmpty()) {
                Text(subLabel, color = Muted, fontSize = subLabelSize, textAlign = TextAlign.Center, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun TimelineRow(
    date: String,
    dotColor: Color,
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 86.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.Top
    ) {
        Text(date, color = Muted, fontSize = 15.sp, letterSpacing = 0.sp, modifier = Modifier.width(72.dp).padding(top = 6.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(24.dp)) {
            Box(Modifier.size(13.dp).clip(CircleShape).background(dotColor))
            Box(Modifier.width(1.dp).weight(1f).background(Line))
        }
        Spacer(Modifier.width(12.dp))
        Column(
            Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
        ) {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = if (active) Color(0xFF18A957) else Muted, fontSize = 15.sp, fontWeight = if (active) FontWeight.Medium else FontWeight.Normal, lineHeight = 19.sp, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        }
        if (onClick != null) {
            ChevronRightIcon(Modifier.size(18.dp).padding(top = 8.dp), Muted)
        }
    }
}

@Composable
private fun HistoryTimelineEntryRow(
    item: HistoryTimelineItemUi,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        HistoryDateRail(
            label = item.dateLabel,
            accent = item.accent.color()
        )
        Spacer(Modifier.width(14.dp))
        Surface(
            modifier = Modifier
                .weight(1f)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(item.accent.color().copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    RecordTypeIcon(
                        item.type,
                        Modifier.size(21.dp),
                        if (item.type == CareRecordType.Medication) PurpleDark else item.accent.color()
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        color = Ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.subtitle,
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        letterSpacing = 0.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = item.timeLabel,
                        color = if (item.isEpisode) PurpleDark else Muted,
                        fontSize = 13.sp,
                        fontWeight = if (item.isEpisode) FontWeight.SemiBold else FontWeight.Medium,
                        letterSpacing = 0.sp
                    )
                    if (onClick != null) {
                        Spacer(Modifier.height(8.dp))
                        ChevronRightIcon(Modifier.size(16.dp), Muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryDateRail(
    label: String?,
    accent: Color
) {
    val parts = label?.split("|").orEmpty()
    val primaryLabel = parts.getOrNull(0)
    val secondaryLabel = parts.getOrNull(1)
    Column(
        modifier = Modifier.width(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(8.dp)
                .background(Color.Transparent)
        )
        if (primaryLabel != null) {
            Text(
                text = primaryLabel,
                color = if (secondaryLabel != null) PurpleDark else Muted,
                fontSize = 12.sp,
                fontWeight = if (secondaryLabel != null) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.sp,
                textAlign = TextAlign.Center
            )
            secondaryLabel?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = it,
                    color = Muted,
                    fontSize = 12.sp,
                    letterSpacing = 0.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(74.dp)
                .background(Line)
        )
    }
}

@Composable
private fun EpisodeCard(title: String, period: String, status: String, daysLabel: String, color: Color, onClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp).clickable(onClick = onClick), shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
                AppetiteNormalIcon(Modifier.size(30.dp), Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(period, color = Muted, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(status, color = Color(0xFF18A957), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                Text(daysLabel, color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
            }
            ChevronRightIcon(Modifier.size(18.dp), Ink)
        }
    }
}

@Composable
private fun EpisodeListRow(title: String, period: String, daysLabel: String, color: Color, onClick: () -> Unit, divider: Boolean = true) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
            Box(Modifier.size(20.dp).clip(CircleShape).background(color))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(period, color = Muted, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(daysLabel, color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
            if (divider) {
                Spacer(Modifier.height(9.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            }
        }
        ChevronRightIcon(Modifier.size(16.dp), Ink)
    }
}

@Composable
private fun MiniMetric(label: String, value: String) {
    Row(Modifier.fillMaxWidth().height(28.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp, modifier = Modifier.weight(1f))
        Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
    }
}

@Composable
private fun TagChip(label: String) {
    Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFE7F6ED)).padding(horizontal = 12.dp, vertical = 7.dp)) {
        Text(label, color = Color(0xFF159B50), fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
    }
}

@Composable
private fun EventSection(label: String) {
    Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
}

@Composable
private fun EventRow(time: String, title: String, subtitle: String, color: Color, onClick: (() -> Unit)? = null, icon: @Composable (Modifier) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(58.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.Top
    ) {
        Text(time, color = Muted, fontSize = 12.sp, letterSpacing = 0.sp, modifier = Modifier.width(48.dp).padding(top = 8.dp))
        Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            icon(Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp, lineHeight = 15.sp, letterSpacing = 0.sp)
            Spacer(Modifier.weight(1f))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        }
    }
}

@Composable
private fun SavedRecordRow(record: CareRecord) {
    val color = record.type.timelineColor()
    Row(Modifier.fillMaxWidth().height(58.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            RecordTypeIcon(record.type, Modifier.size(22.dp), color)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(record.title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Text(record.subtitle, color = Muted, fontSize = 12.sp, maxLines = 1, letterSpacing = 0.sp)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
        }
        Text(formatDisplayTimeLabel(record.occurredAtEpochMinutes), color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
    }
}

@Composable
private fun SavedEventRow(record: CareRecord, onClick: (() -> Unit)? = null) {
    EventRow(
        time = formatDisplayTimeLabel(record.occurredAtEpochMinutes),
        title = record.title,
        subtitle = record.subtitle,
        color = record.type.timelineColor(),
        onClick = onClick
    ) { modifier ->
        RecordTypeIcon(record.type, modifier, if (record.type == CareRecordType.Medication || record.type == CareRecordType.Appetite || record.type == CareRecordType.Stool || record.type == CareRecordType.Activity) Color.White else record.type.timelineColor())
    }
}

@Composable
private fun EmptyHistoryCard(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun RecordTypeIcon(type: CareRecordType, modifier: Modifier, color: Color) {
    when (type) {
        CareRecordType.Medication -> CapsuleIcon(modifier)
        CareRecordType.Symptom -> SymptomIcon(modifier)
        CareRecordType.Appetite -> AppetiteLowIcon(modifier, color)
        CareRecordType.Stool -> StoolStateIcon(modifier, color)
        CareRecordType.Vomit -> VomitIcon(modifier)
        CareRecordType.Activity -> ActivityIcon(modifier)
        CareRecordType.Weight -> WeightIcon(modifier)
        CareRecordType.Temperature -> TemperatureIcon(modifier)
        CareRecordType.Note -> NoteIcon(modifier)
    }
}

private fun CareRecordType.timelineColor(): Color =
    when (this) {
        CareRecordType.Medication -> Purple
        CareRecordType.Symptom -> Color(0xFFF05D98)
        CareRecordType.Appetite -> Color(0xFF36B978)
        CareRecordType.Stool -> Color(0xFF9A6A38)
        CareRecordType.Vomit -> Color(0xFFF06D98)
        CareRecordType.Activity -> Color(0xFF3287D8)
        CareRecordType.Weight -> Color(0xFF665D93)
        CareRecordType.Temperature -> Color(0xFFE96A5D)
        CareRecordType.Note -> Color(0xFFF5A400)
    }

@Composable
private fun MonthStrip() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BackIcon(Modifier.size(18.dp), Ink)
        Text("Mai 2024", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, letterSpacing = 0.sp, modifier = Modifier.weight(1f))
        ChevronRightIcon(Modifier.size(18.dp), Ink)
    }
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        listOf("L\n6", "M\n7", "M\n8", "J\n9", "V\n10", "S\n11", "D\n12").forEach { day ->
            val selected = day.endsWith("12")
            Box(Modifier.size(36.dp).clip(CircleShape).background(if (selected) PurpleDark else Color.Transparent), contentAlignment = Alignment.Center) {
                Text(day, color = if (selected) Color.White else Ink, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 15.sp, letterSpacing = 0.sp)
            }
        }
    }
}

@Composable
private fun MedicationHistoryRow(title: String, subtitle: String, color: Color, divider: Boolean = true) {
    Row(Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            CapsuleIcon(Modifier.size(24.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Text(subtitle, color = Muted, fontSize = 12.sp, lineHeight = 15.sp, letterSpacing = 0.sp)
            if (divider) {
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            }
        }
        ChevronRightIcon(Modifier.size(16.dp), Ink)
    }
}

@Composable
private fun FilterTextRow(label: String, checked: Boolean = false, divider: Boolean = true, onClick: () -> Unit = {}) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp, modifier = Modifier.weight(1f))
        if (checked) {
            Box(Modifier.size(18.dp).clip(CircleShape).background(PurpleDark), contentAlignment = Alignment.Center) {
                Text("✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            }
        }
    }
    if (divider) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
    }
}

@Composable
private fun DateBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.height(58.dp), shape = RoundedCornerShape(9.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, color = Muted, fontSize = 11.sp, letterSpacing = 0.sp)
                Spacer(Modifier.height(5.dp))
                Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
            }
            CalendarIcon(Modifier.size(17.dp), Ink)
        }
    }
}

@Composable
private fun FilterType(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable (Modifier) -> Unit
) {
    val tileShape = RoundedCornerShape(10.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .then(modifier)
            .clip(tileShape)
            .background(if (selected) Lavender.copy(alpha = 0.85f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) PurpleDark.copy(alpha = 0.28f) else Color.Transparent,
                shape = tileShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (selected) Color.White else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            icon(Modifier.size(22.dp))
            if (selected) {
                Box(Modifier.align(Alignment.TopEnd).size(15.dp).clip(CircleShape).background(PurpleDark), contentAlignment = Alignment.Center) {
                    Text("✓", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            color = if (selected) Ink else Muted,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = 12.sp,
            letterSpacing = 0.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FilterPickerRow(label: String, value: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.width(12.dp))
            Text(value, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp, modifier = Modifier.weight(1f))
            ChevronRightIcon(Modifier.size(15.dp), Ink)
        }
    }
}

@Composable
private fun HomeGreetingHeader(
    greeting: String,
    onOpenReportsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$greeting 👋",
            color = Color(0xFF5A6288),
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp
        )
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, Color(0xFFF0ECF8), CircleShape)
                .clickable(onClick = onOpenReportsClick),
            contentAlignment = Alignment.Center
        ) {
            BellIcon()
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Purple)
            )
        }
    }
}

@Composable
private fun SmartSummaryCard(
    pet: HomePetUi?,
    summary: SmartSummaryUi
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFF7F4FF),
        border = BorderStroke(1.dp, Color(0xFFEAE2FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFF4EEFF), Color(0xFFF8F5FF)))),
                contentAlignment = Alignment.Center
            ) {
                PetAvatar(pet?.photoPath.orEmpty(), Modifier.size(112.dp))
                if (pet != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("♥", color = PurpleDark, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                    }
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = summary.title,
                        color = Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp,
                        letterSpacing = 0.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text("✦", color = PurpleDark, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                }
                Spacer(Modifier.height(10.dp))
                summary.bullets.forEach { bullet ->
                    SummaryBulletRow(bullet)
                    Spacer(Modifier.height(8.dp))
                }
                summary.footer?.let { footer ->
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE8E0FB)))
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF0EAFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✦", color = PurpleDark, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = footer,
                            color = PurpleDark,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            letterSpacing = 0.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryBulletRow(bullet: SmartSummaryBulletUi) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SummaryBulletIcon(bullet.icon)
        Spacer(Modifier.width(10.dp))
        Text(
            text = bullet.text,
            color = Color(0xFF39405F),
            fontSize = 14.sp,
            letterSpacing = 0.sp
        )
    }
}

@Composable
private fun SummaryBulletIcon(icon: SummaryIcon) {
    val tint = when (icon) {
        SummaryIcon.CHECK -> Color(0xFF4EBB6B)
        SummaryIcon.CALENDAR -> PurpleDark
        SummaryIcon.APPETITE -> Color(0xFF4EBB6B)
        SummaryIcon.WARNING -> Color(0xFFF08C4A)
        SummaryIcon.MEDICATION -> PurpleDark
        SummaryIcon.NOTE -> PurpleDark
    }
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        when (icon) {
            SummaryIcon.CHECK -> Text("✓", color = tint, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            SummaryIcon.CALENDAR -> CalendarIcon(Modifier.size(12.dp), tint)
            SummaryIcon.APPETITE -> AppetiteNormalIcon(Modifier.size(12.dp), tint)
            SummaryIcon.WARNING -> Text("!", color = tint, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            SummaryIcon.MEDICATION -> CapsuleIcon(Modifier.size(12.dp))
            SummaryIcon.NOTE -> NoteIcon(Modifier.size(12.dp))
        }
    }
}

@Composable
private fun PetOverviewCard(
    pet: HomePetUi?,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PetAvatar(pet?.photoPath.orEmpty(), Modifier.size(66.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pet?.name ?: "Add your first pet",
                        color = Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp
                    )
                    Spacer(Modifier.width(6.dp))
                    DownChevronIcon(Modifier.size(13.dp), PurpleDark)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = pet?.subtitle ?: "Track symptoms, medications and episodes",
                    color = Muted,
                    fontSize = 14.sp,
                    letterSpacing = 0.sp
                )
                if (pet != null) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFFF5F0FF))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CalendarIcon(Modifier.size(12.dp), PurpleDark)
                            Spacer(Modifier.width(6.dp))
                            Text(pet.weightLabel, color = PurpleDark, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
                        }
                    }
                }
            }
            ChevronRightIcon(Modifier.size(18.dp), PurpleDark)
        }
    }
}

@Composable
private fun TodayHealthSection(
    todayHealth: TodayHealthUi,
    onViewAll: () -> Unit
) {
    val noEntries = todayHealth.medicationCount == 0 &&
        todayHealth.appetiteLabel == null &&
        todayHealth.stoolLabel == null &&
        (todayHealth.vomitingLabel == null || todayHealth.vomitingLabel == "None")
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Today's health", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.weight(1f))
            Text(
                text = "View all",
                color = PurpleDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp,
                modifier = Modifier.clickable(onClick = onViewAll)
            )
            Spacer(Modifier.width(4.dp))
            ChevronRightIcon(Modifier.size(14.dp), PurpleDark)
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TodayHealthTile(
                modifier = Modifier.weight(1f),
                icon = { CapsuleIcon(Modifier.size(18.dp)) },
                accent = PurpleDark,
                value = todayHealth.medicationCount.toString(),
                label = "Medications",
                detail = "today"
            )
            TodayHealthTile(
                modifier = Modifier.weight(1f),
                icon = { AppetiteNormalIcon(Modifier.size(18.dp), Color(0xFF43BC6C)) },
                accent = Color(0xFF43BC6C),
                value = todayHealth.appetiteLabel ?: "None",
                label = "Appetite",
                detail = "latest"
            )
            TodayHealthTile(
                modifier = Modifier.weight(1f),
                icon = { StoolStateIcon(Modifier.size(18.dp), Color(0xFF9A6A38)) },
                accent = Color(0xFF9A6A38),
                value = todayHealth.stoolLabel ?: "None",
                label = "Stool",
                detail = "latest"
            )
            TodayHealthTile(
                modifier = Modifier.weight(1f),
                icon = { VomitIcon(Modifier.size(18.dp)) },
                accent = Color(0xFFF06D98),
                value = todayHealth.vomitingLabel ?: "None",
                label = "Vomiting",
                detail = "latest"
            )
        }
        if (noEntries) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "No entries today yet. Add a symptom, medication, or note to start today's timeline.",
                color = Muted,
                fontSize = 12.sp,
                letterSpacing = 0.sp
            )
        }
    }
}

@Composable
private fun TodayHealthTile(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    accent: Color,
    value: String,
    label: String,
    detail: String
) {
    Surface(
        modifier = modifier.heightIn(min = 132.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(Modifier.height(12.dp))
            Text(value, color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, maxLines = 2, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            Text(label, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(2.dp))
            Text(detail, color = Muted, fontSize = 11.sp, letterSpacing = 0.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun NextMedicationCard(
    medication: NextMedicationUi,
    onMarkMedicationGiven: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFFBF9FF),
        border = BorderStroke(1.dp, Color(0xFFEDE6FF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1EBFF)),
                contentAlignment = Alignment.Center
            ) {
                ClockIcon(Modifier.size(20.dp), PurpleDark)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Next medication", color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                Spacer(Modifier.height(6.dp))
                Text(medication.medicationName, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(4.dp))
                Text(medication.dose, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CalendarIcon(Modifier.size(13.dp), PurpleDark)
                    Spacer(Modifier.width(6.dp))
                    Text(medication.dueAtLabel, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(Purple, Color(0xFF7B61F1))))
                        .clickable { onMarkMedicationGiven(medication.reminderId) }
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Text("Mark as given", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                }
            }
        }
    }
}

@Composable
private fun EpisodeStatusCard(
    episode: EpisodeUi?,
    onStartEpisodeClick: () -> Unit,
    onOpenEpisodeClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = if (episode != null) onOpenEpisodeClick else onStartEpisodeClick),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFF7FFF9),
        border = BorderStroke(1.dp, Color(0xFFE2F3E7))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE6F8EB)),
                contentAlignment = Alignment.Center
            ) {
                if (episode != null) {
                    AppetiteNormalIcon(Modifier.size(20.dp), Color(0xFF43BC6C))
                } else {
                    PlusIcon(Modifier.size(20.dp), Color(0xFF43BC6C))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = episode?.title ?: "No active episode",
                    color = Ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = episode?.let { "Started ${it.startedAtLabel} • ${it.dayLabel}" }
                        ?: "Start an episode to track symptoms, treatments or observations.",
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    letterSpacing = 0.sp
                )
            }
            if (episode != null) {
                ChevronRightIcon(Modifier.size(18.dp), Ink)
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE4F7EA))
                        .padding(horizontal = 16.dp, vertical = 11.dp)
                ) {
                    Text("Start episode", color = Color(0xFF2C9E56), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                }
            }
        }
    }
}

@Composable
private fun RecentActivityTimeline(
    entries: List<EntryUi>,
    onViewAll: () -> Unit,
    onEntryClick: () -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Recent activity", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.weight(1f))
            Text(
                text = "View all",
                color = PurpleDark,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp,
                modifier = Modifier.clickable(onClick = onViewAll)
            )
            Spacer(Modifier.width(4.dp))
            ChevronRightIcon(Modifier.size(14.dp), PurpleDark)
        }
        Spacer(Modifier.height(12.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFF0ECF8))
        ) {
            if (entries.isEmpty()) {
                Text(
                    text = "No recent activity yet. New logs will appear here.",
                    color = Muted,
                    fontSize = 13.sp,
                    letterSpacing = 0.sp,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                Column(Modifier.fillMaxWidth()) {
                    entries.forEachIndexed { index, entry ->
                        RecentActivityRow(
                            entry = entry,
                            showDivider = index != entries.lastIndex,
                            onClick = onEntryClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentActivityRow(
    entry: EntryUi,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = entry.timeLabel,
            color = Muted,
            fontSize = 12.sp,
            letterSpacing = 0.sp,
            modifier = Modifier.width(44.dp)
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(56.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showDivider) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFEAE6F4))
                )
            }
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(entry.type.timelineColor())
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(entry.type.timelineColor().copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            RecordTypeIcon(
                type = entry.type,
                modifier = Modifier.size(18.dp),
                color = if (entry.type == CareRecordType.Appetite || entry.type == CareRecordType.Stool || entry.type == CareRecordType.Activity || entry.type == CareRecordType.Medication) entry.type.timelineColor() else entry.type.timelineColor()
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
            Spacer(Modifier.height(2.dp))
            Text(entry.subtitle, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        ChevronRightIcon(Modifier.size(16.dp), Muted)
    }
}

private enum class BottomNavDestination {
    Home,
    History,
    Reports,
    Profile
}

@Composable
private fun BottomNavigation(
    selected: BottomNavDestination,
    onAddRecord: () -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onReports: () -> Unit,
    onProfile: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onHome),
            contentAlignment = Alignment.Center
        ) {
            NavItem("Home", selected = selected == BottomNavDestination.Home, icon = { HomeIcon(it, if (selected == BottomNavDestination.Home) Purple else Color(0xFF70758D)) })
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onHistory),
            contentAlignment = Alignment.Center
        ) {
            NavItem("History", selected = selected == BottomNavDestination.History, icon = { ClockIcon(it, if (selected == BottomNavDestination.History) Purple else Color(0xFF70758D)) })
        }
        Box(
            modifier = Modifier
                .width(74.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(12.dp, CircleShape, ambientColor = Color(0x33735AF0), spotColor = Color(0x44735AF0))
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF816AF4), PurpleDark)))
                    .clickable(onClick = onAddRecord),
                contentAlignment = Alignment.Center
            ) {
                PlusIcon(Modifier.size(30.dp), Color.White)
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onReports),
            contentAlignment = Alignment.Center
        ) {
            NavItem("Reports", selected = selected == BottomNavDestination.Reports, icon = { ReportIcon(it, if (selected == BottomNavDestination.Reports) Purple else Color(0xFF70758D)) })
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onProfile),
            contentAlignment = Alignment.Center
        ) {
            NavItem("Profile", selected = selected == BottomNavDestination.Profile, icon = { UserIcon(it, if (selected == BottomNavDestination.Profile) Purple else Color(0xFF70758D)) })
        }
    }
}

@Composable
private fun HomeCard(minHeight: Dp, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .shadow(10.dp, RoundedCornerShape(12.dp), ambientColor = Color(0x0F1C1640), spotColor = Color(0x0F1C1640)),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        content = content
    )
}

@Preview
@Composable
private fun HomeHealthyPreview() {
    CareLogHome(
        viewState = previewHomeHealthyState(),
        onAddEntryClick = {},
        onPetClick = {},
        onStartEpisodeClick = {},
        onOpenEpisodeClick = {},
        onMarkMedicationGiven = {},
        onOpenHistoryClick = {},
        onOpenReportsClick = {},
        onOpenProfileClick = {}
    )
}

@Preview
@Composable
private fun HomeActiveEpisodePreview() {
    CareLogHome(
        viewState = previewHomeActiveEpisodeState(),
        onAddEntryClick = {},
        onPetClick = {},
        onStartEpisodeClick = {},
        onOpenEpisodeClick = {},
        onMarkMedicationGiven = {},
        onOpenHistoryClick = {},
        onOpenReportsClick = {},
        onOpenProfileClick = {}
    )
}

@Preview
@Composable
private fun HomeNoPetPreview() {
    CareLogHome(
        viewState = previewHomeNoPetState(),
        onAddEntryClick = {},
        onPetClick = {},
        onStartEpisodeClick = {},
        onOpenEpisodeClick = {},
        onMarkMedicationGiven = {},
        onOpenHistoryClick = {},
        onOpenReportsClick = {},
        onOpenProfileClick = {}
    )
}

@Preview
@Composable
private fun HomeSymptomsTodayPreview() {
    CareLogHome(
        viewState = previewHomeSymptomsState(),
        onAddEntryClick = {},
        onPetClick = {},
        onStartEpisodeClick = {},
        onOpenEpisodeClick = {},
        onMarkMedicationGiven = {},
        onOpenHistoryClick = {},
        onOpenReportsClick = {},
        onOpenProfileClick = {}
    )
}

@Composable
private fun RecordOptionCard(
    label: String,
    background: Color,
    border: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    icon: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .height(88.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(11.dp),
        color = background,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                color = Ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp
            )
        }
    }
}

@Composable
private fun FormTextRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    showBottomDivider: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(label, color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
        if (value.isNotEmpty()) {
            Spacer(Modifier.height(7.dp))
            Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        }
    }
    if (showBottomDivider) {
        FormDivider()
    }
}

@Composable
private fun FormPickerRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: @Composable () -> Unit = { DownChevronIcon(Modifier.size(15.dp), Ink) }
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(label, color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
            Spacer(Modifier.height(7.dp))
            Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        }
        trailing()
    }
}

@Composable
private fun FormDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Line)
    )
}

private fun appendNotePreset(currentText: String, preset: String): String =
    when {
        currentText.isBlank() -> preset
        currentText.lineSequence().any { it.trim() == preset } -> currentText
        else -> "$currentText\n$preset"
    }

private fun historyAllTimelineContent(record: CareRecord): Pair<String, String> =
    when (record.type) {
        CareRecordType.Symptom -> {
            val symptomName = record.subtitle.substringBefore(" •").ifBlank { "Symptom" }
            val severity = record.subtitle.substringAfter("Severity:", "").trim()
            symptomName to if (severity.isNotEmpty()) "Severity: $severity" else record.subtitle
        }
        CareRecordType.Note -> {
            val notePreview = record.note.lineSequence().firstOrNull()?.trim().orEmpty()
            (if (notePreview.isNotEmpty()) notePreview else "Note") to "Observation"
        }
        CareRecordType.Medication -> "Medication" to record.subtitle
        else -> record.title to record.subtitle
    }

private fun currentEpochMinutes(): Long =
    Clock.System.now().toEpochMilliseconds() / 60_000L

@Composable
private fun QuickPresetChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFFFFBF1),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            CompactChoiceText(
                label = label,
                color = Ink,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }
    }
}

@Composable
private fun ToggleOn() {
    Box(
        modifier = Modifier
            .size(width = 42.dp, height = 26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Brush.horizontalGradient(listOf(PurpleDark, Color(0xFF816AF4))))
            .padding(3.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
private fun SegmentedChoice(label: String, selected: Boolean, accent: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent else Color.White)
            .border(
                1.dp,
                if (selected) accent else CardBorder,
                RoundedCornerShape(8.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        CompactChoiceText(
            label = label,
            color = if (selected) Color.White else Muted,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
    }
}

@Composable
private fun ChoiceCard(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Column(
        modifier = modifier
            .height(72.dp)
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.18f) else Color.White)
            .border(1.dp, if (selected) accent else CardBorder, shape)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(Modifier.height(6.dp))
        CompactChoiceText(
            label = label,
            color = Ink,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 13.sp
        )
    }
}

@Composable
private fun CompactChoiceText(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Medium,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.sp,
    lineHeight: androidx.compose.ui.unit.TextUnit = 14.sp
) {
    Text(
        text = label,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = TextAlign.Center,
        letterSpacing = 0.sp,
        lineHeight = lineHeight,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun NoteBox(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(10.dp))
        FormFieldLabel(label)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.dp, Line, RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            FormFieldValue(value)
        }
    }
}

@Composable
private fun PhotoPickerRow(
    photoPath: String,
    onPickPhoto: (((String) -> Unit) -> Unit)?,
    onPhotoSelected: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth()) {
        FormFieldLabel("Add photo (optional)")
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp, 50.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (photoPath.isBlank()) Color(0xFFE8E8EE) else Color(0xFFF2EEF9))
                    .then(
                        if (onPickPhoto != null) {
                            Modifier.clickable {
                                onPickPhoto { selectedPhotoPath ->
                                    if (selectedPhotoPath.isNotBlank()) {
                                        onPhotoSelected(selectedPhotoPath)
                                    }
                                }
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (photoPath.isBlank()) {
                    CameraIcon(Modifier.size(26.dp), Color(0xFF8D909B))
                } else {
                    PetAvatar(photoPath, Modifier.fillMaxSize())
                }
            }
            Column(Modifier.weight(1f)) {
                FormFieldValue(if (photoPath.isBlank()) "Add photo" else "Photo attached")
                Spacer(Modifier.height(4.dp))
                Text(
                    if (onPickPhoto == null) "Photo picker not available on this device." else if (photoPath.isBlank()) "Select an image for this entry." else "Tap the thumbnail to change the photo.",
                    color = Muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.sp
                )
            }
        }
    }
}

@Composable
private fun AddPhotoCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(104.dp)
            .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = Color(0x0F1C1640), spotColor = Color(0x0F1C1640)),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FormFieldValue("Add photo")
                Spacer(Modifier.width(4.dp))
                FormFieldLabel("(optional)")
            }
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .size(50.dp, 42.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFFE5E5EC)),
                contentAlignment = Alignment.Center
            ) {
                CameraIcon(Modifier.size(24.dp), Color.White)
            }
        }
    }
}

@Composable
private fun SummaryItem(value: String, label: String, subLabel: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = PurpleDark, fontSize = 19.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        Spacer(Modifier.height(5.dp))
        Text(label, color = Ink, fontSize = 12.sp, textAlign = TextAlign.Center, letterSpacing = 0.sp)
        Spacer(Modifier.height(2.dp))
        Text(subLabel, color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, letterSpacing = 0.sp)
    }
}

@Composable
private fun DividerLine() {
    Box(
        modifier = Modifier
            .height(52.dp)
            .width(1.dp)
            .background(Line)
    )
}

@Composable
private fun NavItem(label: String, selected: Boolean, icon: @Composable (Modifier) -> Unit) {
    val color = if (selected) PurpleDark else Color(0xFF70758D)
    Column(
        modifier = Modifier.width(58.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon(Modifier.size(22.dp))
        Spacer(Modifier.height(5.dp))
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp
        )
    }
}

@Composable
private fun IconButtonShell(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier.size(42.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun PetAvatar(photoPath: String, modifier: Modifier = Modifier) {
    val photoBitmap = rememberPetPhotoBitmap(photoPath)
    if (photoBitmap != null) {
        Image(
            bitmap = photoBitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape)
        )
    } else {
        DogAvatar(modifier)
    }
}

@Composable
private fun DogAvatar(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFEFE7DA))
    ) {
        val w = size.width
        val h = size.height
        drawCircle(Color(0xFFF4D8B1), radius = w * 0.32f, center = Offset(w * 0.5f, h * 0.48f))
        drawOval(Color(0xFFB77B40), topLeft = Offset(w * 0.17f, h * 0.28f), size = Size(w * 0.2f, h * 0.43f))
        drawOval(Color(0xFFB77B40), topLeft = Offset(w * 0.63f, h * 0.28f), size = Size(w * 0.2f, h * 0.43f))
        drawCircle(Color(0xFFF6C98B), radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.58f))
        drawCircle(Color(0xFF2C1C16), radius = w * 0.035f, center = Offset(w * 0.4f, h * 0.45f))
        drawCircle(Color(0xFF2C1C16), radius = w * 0.035f, center = Offset(w * 0.6f, h * 0.45f))
        drawOval(Color(0xFF2C1C16), topLeft = Offset(w * 0.445f, h * 0.54f), size = Size(w * 0.11f, h * 0.075f))
        drawArc(
            color = Color(0xFF2C1C16),
            startAngle = 18f,
            sweepAngle = 144f,
            useCenter = false,
            topLeft = Offset(w * 0.39f, h * 0.58f),
            size = Size(w * 0.22f, h * 0.15f),
            style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = Color(0xFFE87371),
            topLeft = Offset(w * 0.47f, h * 0.66f),
            size = Size(w * 0.08f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
    }
}

@Composable
private fun PawIcon(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier) {
        drawCircle(color, radius = size.minDimension * 0.18f, center = Offset(size.width * 0.5f, size.height * 0.62f))
        drawCircle(color, radius = size.minDimension * 0.11f, center = Offset(size.width * 0.24f, size.height * 0.45f))
        drawCircle(color, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.42f, size.height * 0.27f))
        drawCircle(color, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.61f, size.height * 0.27f))
        drawCircle(color, radius = size.minDimension * 0.11f, center = Offset(size.width * 0.78f, size.height * 0.45f))
    }
}

@Composable
private fun MenuIcon() = Canvas(Modifier.size(21.dp)) {
    val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
    drawLine(Ink, Offset(0f, size.height * 0.25f), Offset(size.width * 0.72f, size.height * 0.25f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(Ink, Offset(0f, size.height * 0.5f), Offset(size.width * 0.52f, size.height * 0.5f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    drawLine(Ink, Offset(0f, size.height * 0.75f), Offset(size.width * 0.65f, size.height * 0.75f), strokeWidth = stroke.width, cap = StrokeCap.Round)
}

@Composable
private fun BellIcon() = Canvas(Modifier.size(23.dp)) {
    val strokeWidth = 1.9.dp.toPx()
    val path = Path().apply {
        moveTo(size.width * 0.25f, size.height * 0.62f)
        cubicTo(size.width * 0.28f, size.height * 0.43f, size.width * 0.25f, size.height * 0.28f, size.width * 0.5f, size.height * 0.22f)
        cubicTo(size.width * 0.75f, size.height * 0.28f, size.width * 0.72f, size.height * 0.43f, size.width * 0.75f, size.height * 0.62f)
        lineTo(size.width * 0.84f, size.height * 0.72f)
        lineTo(size.width * 0.16f, size.height * 0.72f)
        close()
    }
    drawPath(path, Ink, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(Ink, Offset(size.width * 0.43f, size.height * 0.84f), Offset(size.width * 0.57f, size.height * 0.84f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun BackIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    drawLine(color, Offset(size.width * 0.62f, size.height * 0.2f), Offset(size.width * 0.34f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.34f, size.height * 0.5f), Offset(size.width * 0.62f, size.height * 0.8f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun FilterIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    val path = Path().apply {
        moveTo(size.width * 0.16f, size.height * 0.18f)
        lineTo(size.width * 0.84f, size.height * 0.18f)
        lineTo(size.width * 0.58f, size.height * 0.5f)
        lineTo(size.width * 0.58f, size.height * 0.78f)
        lineTo(size.width * 0.42f, size.height * 0.86f)
        lineTo(size.width * 0.42f, size.height * 0.5f)
        close()
    }
    drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
private fun MoreIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawCircle(color, radius = size.minDimension * 0.06f, center = Offset(size.width * 0.32f, size.height * 0.5f))
    drawCircle(color, radius = size.minDimension * 0.06f, center = Offset(size.width * 0.5f, size.height * 0.5f))
    drawCircle(color, radius = size.minDimension * 0.06f, center = Offset(size.width * 0.68f, size.height * 0.5f))
}

@Composable
private fun PhoneBubbleIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawCircle(color, radius = size.minDimension * 0.34f, center = center, style = Stroke(strokeWidth))
    drawLine(color, Offset(size.width * 0.34f, size.height * 0.72f), Offset(size.width * 0.25f, size.height * 0.84f), strokeWidth, StrokeCap.Round)
    val handset = Path().apply {
        moveTo(size.width * 0.38f, size.height * 0.34f)
        cubicTo(size.width * 0.52f, size.height * 0.52f, size.width * 0.48f, size.height * 0.6f, size.width * 0.66f, size.height * 0.66f)
    }
    drawPath(handset, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
private fun MailIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.16f, size.height * 0.26f),
        size = Size(size.width * 0.68f, size.height * 0.48f),
        cornerRadius = CornerRadius(size.width * 0.06f),
        style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawLine(color, Offset(size.width * 0.18f, size.height * 0.32f), Offset(size.width * 0.5f, size.height * 0.55f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.82f, size.height * 0.32f), Offset(size.width * 0.5f, size.height * 0.55f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun GearIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    drawCircle(color, radius = size.minDimension * 0.2f, center = center, style = Stroke(strokeWidth))
    repeat(8) { index ->
        val angle = index * 45f
        rotate(angle) {
            drawLine(color, Offset(size.width * 0.5f, size.height * 0.08f), Offset(size.width * 0.5f, size.height * 0.22f), strokeWidth, StrokeCap.Round)
        }
    }
}

@Composable
private fun PencilIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.2.dp.toPx()
    drawLine(color, Offset(size.width * 0.25f, size.height * 0.74f), Offset(size.width * 0.72f, size.height * 0.27f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.62f, size.height * 0.18f), Offset(size.width * 0.82f, size.height * 0.38f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.2f, size.height * 0.8f), Offset(size.width * 0.34f, size.height * 0.76f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun RulerIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    rotate(-38f) {
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.22f, size.height * 0.36f),
            size = Size(size.width * 0.56f, size.height * 0.28f),
            cornerRadius = CornerRadius(size.width * 0.05f),
            style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        repeat(4) { index ->
            val x = size.width * (0.34f + index * 0.1f)
            drawLine(color, Offset(x, size.height * 0.38f), Offset(x, size.height * 0.48f), strokeWidth * 0.75f, StrokeCap.Round)
        }
    }
}

@Composable
private fun ShieldIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    val path = Path().apply {
        moveTo(size.width * 0.5f, size.height * 0.14f)
        lineTo(size.width * 0.78f, size.height * 0.25f)
        lineTo(size.width * 0.74f, size.height * 0.56f)
        cubicTo(size.width * 0.7f, size.height * 0.72f, size.width * 0.58f, size.height * 0.82f, size.width * 0.5f, size.height * 0.88f)
        cubicTo(size.width * 0.42f, size.height * 0.82f, size.width * 0.3f, size.height * 0.72f, size.width * 0.26f, size.height * 0.56f)
        lineTo(size.width * 0.22f, size.height * 0.25f)
        close()
    }
    drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
private fun ClinicIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawRoundRect(color, Offset(size.width * 0.2f, size.height * 0.22f), Size(size.width * 0.6f, size.height * 0.62f), CornerRadius(size.width * 0.05f), style = Stroke(strokeWidth))
    drawLine(color, Offset(size.width * 0.36f, size.height * 0.38f), Offset(size.width * 0.64f, size.height * 0.38f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.26f), Offset(size.width * 0.5f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.32f, size.height * 0.84f), Offset(size.width * 0.32f, size.height * 0.62f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.68f, size.height * 0.84f), Offset(size.width * 0.68f, size.height * 0.62f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun ChevronRightIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    drawLine(color, Offset(size.width * 0.38f, size.height * 0.25f), Offset(size.width * 0.63f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.63f, size.height * 0.5f), Offset(size.width * 0.38f, size.height * 0.75f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun DownChevronIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawLine(color, Offset(size.width * 0.25f, size.height * 0.38f), Offset(size.width * 0.5f, size.height * 0.62f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.62f), Offset(size.width * 0.75f, size.height * 0.38f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun CapsuleIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    rotate(-42f) {
        val rect = Rect(Offset(size.width * 0.15f, size.height * 0.28f), Size(size.width * 0.7f, size.height * 0.44f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Purple, Color(0xFFD8CBFF))),
            topLeft = rect.topLeft,
            size = rect.size,
            cornerRadius = CornerRadius(size.height * 0.22f)
        )
        drawLine(Color.White.copy(alpha = 0.8f), Offset(size.width * 0.5f, size.height * 0.3f), Offset(size.width * 0.5f, size.height * 0.7f), 1.2.dp.toPx())
    }
}

@Composable
private fun SymptomIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val green = Color(0xFF46B978)
    drawCircle(green, radius = size.minDimension * 0.43f, center = center)
    drawCircle(Color.White, radius = size.minDimension * 0.04f, center = Offset(size.width * 0.36f, size.height * 0.4f))
    drawCircle(Color.White, radius = size.minDimension * 0.04f, center = Offset(size.width * 0.64f, size.height * 0.4f))
    drawArc(
        color = Color.White,
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(size.width * 0.32f, size.height * 0.56f),
        size = Size(size.width * 0.36f, size.height * 0.28f),
        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
    )
}

@Composable
private fun AppetiteIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val green = Color(0xFF41B875)
    drawRoundRect(
        color = green,
        topLeft = Offset(size.width * 0.16f, size.height * 0.48f),
        size = Size(size.width * 0.68f, size.height * 0.28f),
        cornerRadius = CornerRadius(size.width * 0.1f, size.width * 0.1f)
    )
    drawArc(
        color = green,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.22f, size.height * 0.26f),
        size = Size(size.width * 0.56f, size.height * 0.44f)
    )
    drawCircle(Color.White, radius = size.minDimension * 0.045f, center = Offset(size.width * 0.42f, size.height * 0.4f))
    drawCircle(Color.White, radius = size.minDimension * 0.04f, center = Offset(size.width * 0.55f, size.height * 0.34f))
    drawCircle(Color.White, radius = size.minDimension * 0.035f, center = Offset(size.width * 0.65f, size.height * 0.43f))
}

@Composable
private fun StoolIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val brown = Color(0xFF9A6A38)
    drawOval(brown, Offset(size.width * 0.16f, size.height * 0.66f), Size(size.width * 0.68f, size.height * 0.18f))
    drawOval(brown.copy(alpha = 0.95f), Offset(size.width * 0.24f, size.height * 0.51f), Size(size.width * 0.52f, size.height * 0.18f))
    drawOval(brown.copy(alpha = 0.92f), Offset(size.width * 0.32f, size.height * 0.37f), Size(size.width * 0.36f, size.height * 0.17f))
    val top = Path().apply {
        moveTo(size.width * 0.49f, size.height * 0.22f)
        cubicTo(size.width * 0.62f, size.height * 0.3f, size.width * 0.6f, size.height * 0.39f, size.width * 0.45f, size.height * 0.42f)
        cubicTo(size.width * 0.56f, size.height * 0.32f, size.width * 0.45f, size.height * 0.28f, size.width * 0.49f, size.height * 0.22f)
    }
    drawPath(top, brown)
}

@Composable
private fun VomitIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val pink = Color(0xFFE97896)
    drawRoundRect(
        color = pink.copy(alpha = 0.94f),
        topLeft = Offset(size.width * 0.22f, size.height * 0.55f),
        size = Size(size.width * 0.56f, size.height * 0.2f),
        cornerRadius = CornerRadius(size.width * 0.07f)
    )
    drawArc(
        color = pink,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.24f, size.height * 0.44f),
        size = Size(size.width * 0.52f, size.height * 0.38f)
    )
    drawCircle(pink, radius = size.minDimension * 0.045f, center = Offset(size.width * 0.38f, size.height * 0.34f))
    drawCircle(pink, radius = size.minDimension * 0.05f, center = Offset(size.width * 0.52f, size.height * 0.24f))
    drawCircle(pink, radius = size.minDimension * 0.035f, center = Offset(size.width * 0.62f, size.height * 0.37f))
    drawCircle(pink.copy(alpha = 0.7f), radius = size.minDimension * 0.03f, center = Offset(size.width * 0.46f, size.height * 0.43f))
}

@Composable
private fun ActivityIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val blue = Color(0xFF4598DA)
    val body = Path().apply {
        moveTo(size.width * 0.25f, size.height * 0.48f)
        cubicTo(size.width * 0.36f, size.height * 0.35f, size.width * 0.58f, size.height * 0.35f, size.width * 0.68f, size.height * 0.48f)
        lineTo(size.width * 0.58f, size.height * 0.62f)
        lineTo(size.width * 0.34f, size.height * 0.62f)
        close()
    }
    drawPath(body, blue)
    drawRoundRect(blue, Offset(size.width * 0.64f, size.height * 0.28f), Size(size.width * 0.18f, size.height * 0.16f), CornerRadius(4.dp.toPx()))
    drawLine(blue, Offset(size.width * 0.74f, size.height * 0.28f), Offset(size.width * 0.82f, size.height * 0.2f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(blue, Offset(size.width * 0.31f, size.height * 0.46f), Offset(size.width * 0.2f, size.height * 0.36f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(blue, Offset(size.width * 0.36f, size.height * 0.62f), Offset(size.width * 0.3f, size.height * 0.78f), 3.dp.toPx(), StrokeCap.Round)
    drawLine(blue, Offset(size.width * 0.57f, size.height * 0.62f), Offset(size.width * 0.66f, size.height * 0.78f), 3.dp.toPx(), StrokeCap.Round)
}

@Composable
private fun WeightIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val violet = Color(0xFF615A99)
    drawRoundRect(
        color = violet,
        topLeft = Offset(size.width * 0.18f, size.height * 0.18f),
        size = Size(size.width * 0.64f, size.height * 0.64f),
        cornerRadius = CornerRadius(size.width * 0.08f)
    )
    drawArc(
        color = Color.White,
        startAngle = 198f,
        sweepAngle = 144f,
        useCenter = false,
        topLeft = Offset(size.width * 0.34f, size.height * 0.31f),
        size = Size(size.width * 0.32f, size.height * 0.24f),
        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
    )
    drawLine(Color.White, Offset(size.width * 0.5f, size.height * 0.42f), Offset(size.width * 0.56f, size.height * 0.35f), 2.dp.toPx(), StrokeCap.Round)
}

@Composable
private fun NoteIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val yellow = Color(0xFFF5AF31)
    drawRoundRect(
        color = yellow,
        topLeft = Offset(size.width * 0.18f, size.height * 0.14f),
        size = Size(size.width * 0.64f, size.height * 0.72f),
        cornerRadius = CornerRadius(size.width * 0.06f)
    )
    repeat(3) { index ->
        val y = size.height * (0.34f + index * 0.14f)
        drawLine(Color.White, Offset(size.width * 0.32f, y), Offset(size.width * 0.68f, y), 2.dp.toPx(), StrokeCap.Round)
    }
}

@Composable
private fun TemperatureIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val red = Color(0xFFFF5C35)
    val strokeWidth = 3.dp.toPx()
    drawLine(red, Offset(size.width * 0.5f, size.height * 0.22f), Offset(size.width * 0.5f, size.height * 0.62f), strokeWidth, StrokeCap.Round)
    drawCircle(red, radius = size.minDimension * 0.18f, center = Offset(size.width * 0.5f, size.height * 0.68f), style = Stroke(strokeWidth))
    drawCircle(red, radius = size.minDimension * 0.07f, center = Offset(size.width * 0.5f, size.height * 0.68f))
    drawRoundRect(
        color = red,
        topLeft = Offset(size.width * 0.42f, size.height * 0.14f),
        size = Size(size.width * 0.16f, size.height * 0.48f),
        cornerRadius = CornerRadius(size.width * 0.08f),
        style = Stroke(strokeWidth)
    )
}

@Composable
private fun CameraIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.12f, size.height * 0.24f),
        size = Size(size.width * 0.76f, size.height * 0.58f),
        cornerRadius = CornerRadius(size.width * 0.08f)
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.28f, size.height * 0.14f),
        size = Size(size.width * 0.2f, size.height * 0.16f),
        cornerRadius = CornerRadius(size.width * 0.03f)
    )
    drawCircle(Color(0xFFC8C8D1), radius = size.minDimension * 0.16f, center = Offset(size.width * 0.52f, size.height * 0.54f))
    drawCircle(color, radius = size.minDimension * 0.1f, center = Offset(size.width * 0.52f, size.height * 0.54f))
}

@Composable
private fun CalendarIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.18f, size.height * 0.22f),
        size = Size(size.width * 0.64f, size.height * 0.62f),
        cornerRadius = CornerRadius(size.width * 0.08f),
        style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawLine(color, Offset(size.width * 0.18f, size.height * 0.4f), Offset(size.width * 0.82f, size.height * 0.4f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.33f, size.height * 0.14f), Offset(size.width * 0.33f, size.height * 0.28f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.67f, size.height * 0.14f), Offset(size.width * 0.67f, size.height * 0.28f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun PersonBadgeIcon(modifier: Modifier = Modifier) = Canvas(modifier) {
    val gray = Color(0xFFE5E6EA)
    val charcoal = Color(0xFF3A3D49)
    drawCircle(gray, radius = size.minDimension * 0.5f, center = center)
    drawCircle(charcoal, radius = size.minDimension * 0.15f, center = Offset(size.width * 0.5f, size.height * 0.36f))
    drawArc(
        color = charcoal,
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(size.width * 0.27f, size.height * 0.53f),
        size = Size(size.width * 0.46f, size.height * 0.34f),
        style = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
    )
}

@Composable
private fun AppetiteNoneIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.dp.toPx()
    drawLine(color, Offset(size.width * 0.34f, size.height * 0.26f), Offset(size.width * 0.5f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.66f, size.height * 0.26f), Offset(size.width * 0.5f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.32f, size.height * 0.68f), Offset(size.width * 0.68f, size.height * 0.68f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun AppetiteLowIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.24f, size.height * 0.46f),
        size = Size(size.width * 0.52f, size.height * 0.22f),
        cornerRadius = CornerRadius(size.width * 0.08f)
    )
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.32f, size.height * 0.26f),
        size = Size(size.width * 0.36f, size.height * 0.32f)
    )
    drawCircle(Color.White, radius = size.minDimension * 0.035f, center = Offset(size.width * 0.5f, size.height * 0.38f))
}

@Composable
private fun AppetiteNormalIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.22f, size.height * 0.5f),
        size = Size(size.width * 0.56f, size.height * 0.2f),
        cornerRadius = CornerRadius(size.width * 0.08f)
    )
    drawArc(
        color = color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(size.width * 0.26f, size.height * 0.28f),
        size = Size(size.width * 0.48f, size.height * 0.36f)
    )
    drawLine(Color.White, Offset(size.width * 0.36f, size.height * 0.44f), Offset(size.width * 0.64f, size.height * 0.44f), 1.4.dp.toPx(), StrokeCap.Round)
}

@Composable
private fun HeartIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val path = Path().apply {
        moveTo(size.width * 0.5f, size.height * 0.78f)
        cubicTo(size.width * 0.18f, size.height * 0.58f, size.width * 0.18f, size.height * 0.28f, size.width * 0.38f, size.height * 0.28f)
        cubicTo(size.width * 0.48f, size.height * 0.28f, size.width * 0.5f, size.height * 0.38f, size.width * 0.5f, size.height * 0.38f)
        cubicTo(size.width * 0.5f, size.height * 0.38f, size.width * 0.52f, size.height * 0.28f, size.width * 0.62f, size.height * 0.28f)
        cubicTo(size.width * 0.82f, size.height * 0.28f, size.width * 0.82f, size.height * 0.58f, size.width * 0.5f, size.height * 0.78f)
    }
    drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Composable
private fun StoolStateIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawOval(color, Offset(size.width * 0.16f, size.height * 0.58f), Size(size.width * 0.68f, size.height * 0.18f))
    drawOval(color, Offset(size.width * 0.25f, size.height * 0.44f), Size(size.width * 0.5f, size.height * 0.18f))
    drawOval(color, Offset(size.width * 0.34f, size.height * 0.31f), Size(size.width * 0.32f, size.height * 0.17f))
}

@Composable
private fun SoftStoolIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val path = Path().apply {
        moveTo(size.width * 0.25f, size.height * 0.74f)
        lineTo(size.width * 0.5f, size.height * 0.24f)
        lineTo(size.width * 0.78f, size.height * 0.74f)
        close()
    }
    drawPath(path, color)
}

@Composable
private fun DiarrheaIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.22f, size.height * 0.32f),
        size = Size(size.width * 0.56f, size.height * 0.36f),
        cornerRadius = CornerRadius(size.width * 0.13f),
        style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawLine(color, Offset(size.width * 0.38f, size.height * 0.72f), Offset(size.width * 0.32f, size.height * 0.82f), 1.8.dp.toPx(), StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.62f, size.height * 0.72f), Offset(size.width * 0.68f, size.height * 0.82f), 1.8.dp.toPx(), StrokeCap.Round)
}

@Composable
private fun ConstipationIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    repeat(4) { index ->
        val y = size.height * (0.28f + index * 0.13f)
        drawLine(color, Offset(size.width * 0.26f, y), Offset(size.width * 0.74f, y), strokeWidth, StrokeCap.Round)
    }
}

@Composable
private fun DropsIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val path = Path().apply {
        moveTo(size.width * 0.36f, size.height * 0.2f)
        cubicTo(size.width * 0.22f, size.height * 0.44f, size.width * 0.18f, size.height * 0.68f, size.width * 0.36f, size.height * 0.78f)
        cubicTo(size.width * 0.54f, size.height * 0.68f, size.width * 0.5f, size.height * 0.44f, size.width * 0.36f, size.height * 0.2f)
    }
    drawPath(path, color)
    drawCircle(color, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.68f, size.height * 0.58f))
}

@Composable
private fun SparkIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.18f), Offset(size.width * 0.5f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.58f), Offset(size.width * 0.5f, size.height * 0.82f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.18f, size.height * 0.5f), Offset(size.width * 0.42f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.58f, size.height * 0.5f), Offset(size.width * 0.82f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawCircle(color, radius = size.minDimension * 0.06f, center = center)
}

@Composable
private fun FoodIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawRoundRect(
        color = color,
        topLeft = Offset(size.width * 0.2f, size.height * 0.52f),
        size = Size(size.width * 0.6f, size.height * 0.2f),
        cornerRadius = CornerRadius(size.width * 0.08f),
        style = Stroke(1.8.dp.toPx())
    )
    drawLine(color, Offset(size.width * 0.32f, size.height * 0.4f), Offset(size.width * 0.68f, size.height * 0.4f), 1.8.dp.toPx(), StrokeCap.Round)
}

@Composable
private fun FoamIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawCircle(color, radius = size.minDimension * 0.09f, center = Offset(size.width * 0.36f, size.height * 0.55f), style = Stroke(1.7.dp.toPx()))
    drawCircle(color, radius = size.minDimension * 0.12f, center = Offset(size.width * 0.5f, size.height * 0.42f), style = Stroke(1.7.dp.toPx()))
    drawCircle(color, radius = size.minDimension * 0.09f, center = Offset(size.width * 0.65f, size.height * 0.56f), style = Stroke(1.7.dp.toPx()))
}

@Composable
private fun HairballIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawArc(color, 210f, 250f, false, Offset(size.width * 0.25f, size.height * 0.3f), Size(size.width * 0.5f, size.height * 0.42f), style = Stroke(strokeWidth, cap = StrokeCap.Round))
    drawArc(color, 20f, 260f, false, Offset(size.width * 0.32f, size.height * 0.22f), Size(size.width * 0.36f, size.height * 0.52f), style = Stroke(strokeWidth, cap = StrokeCap.Round))
}

@Composable
private fun BloodIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.18f), Offset(size.width * 0.5f, size.height * 0.58f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.58f), Offset(size.width * 0.28f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.58f), Offset(size.width * 0.72f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun ActivityLevelIcon(modifier: Modifier = Modifier, color: Color, brisk: Boolean) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawLine(color, Offset(size.width * 0.25f, size.height * 0.56f), Offset(size.width * 0.7f, size.height * 0.56f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.36f, size.height * 0.56f), Offset(size.width * 0.3f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.62f, size.height * 0.56f), Offset(size.width * 0.72f, size.height * 0.76f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.25f, size.height * 0.56f), Offset(size.width * 0.18f, size.height * 0.44f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.7f, size.height * 0.56f), Offset(size.width * 0.82f, size.height * 0.44f), strokeWidth, StrokeCap.Round)
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.79f, size.height * 0.36f))
    if (brisk) {
        drawLine(color, Offset(size.width * 0.16f, size.height * 0.32f), Offset(size.width * 0.1f, size.height * 0.22f), strokeWidth, StrokeCap.Round)
        drawLine(color, Offset(size.width * 0.26f, size.height * 0.3f), Offset(size.width * 0.25f, size.height * 0.16f), strokeWidth, StrokeCap.Round)
    }
}

@Composable
private fun PawBadgeIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawCircle(color, radius = size.minDimension * 0.17f, center = Offset(size.width * 0.5f, size.height * 0.62f))
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.32f, size.height * 0.45f))
    drawCircle(color, radius = size.minDimension * 0.09f, center = Offset(size.width * 0.44f, size.height * 0.34f))
    drawCircle(color, radius = size.minDimension * 0.09f, center = Offset(size.width * 0.58f, size.height * 0.34f))
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.72f, size.height * 0.45f))
}

@Composable
private fun SleepyPawIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    drawCircle(color, radius = size.minDimension * 0.15f, center = Offset(size.width * 0.42f, size.height * 0.64f))
    drawCircle(color, radius = size.minDimension * 0.07f, center = Offset(size.width * 0.25f, size.height * 0.47f))
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.36f, size.height * 0.36f))
    drawCircle(color, radius = size.minDimension * 0.08f, center = Offset(size.width * 0.5f, size.height * 0.36f))
    drawCircle(color, radius = size.minDimension * 0.07f, center = Offset(size.width * 0.63f, size.height * 0.47f))
    val strokeWidth = 1.5.dp.toPx()
    drawLine(color, Offset(size.width * 0.66f, size.height * 0.2f), Offset(size.width * 0.82f, size.height * 0.2f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.82f, size.height * 0.2f), Offset(size.width * 0.66f, size.height * 0.34f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.66f, size.height * 0.34f), Offset(size.width * 0.82f, size.height * 0.34f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun RestlessIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawLine(color, Offset(size.width * 0.24f, size.height * 0.72f), Offset(size.width * 0.4f, size.height * 0.44f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.4f, size.height * 0.44f), Offset(size.width * 0.52f, size.height * 0.66f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.52f, size.height * 0.66f), Offset(size.width * 0.7f, size.height * 0.34f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.28f, size.height * 0.26f), Offset(size.width * 0.22f, size.height * 0.16f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.78f, size.height * 0.7f), Offset(size.width * 0.86f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun PlusIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 2.5.dp.toPx()
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.22f), Offset(size.width * 0.5f, size.height * 0.78f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.22f, size.height * 0.5f), Offset(size.width * 0.78f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun HomeIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.9.dp.toPx()
    val roof = Path().apply {
        moveTo(size.width * 0.16f, size.height * 0.47f)
        lineTo(size.width * 0.5f, size.height * 0.18f)
        lineTo(size.width * 0.84f, size.height * 0.47f)
    }
    val body = Path().apply {
        moveTo(size.width * 0.25f, size.height * 0.43f)
        lineTo(size.width * 0.25f, size.height * 0.82f)
        lineTo(size.width * 0.75f, size.height * 0.82f)
        lineTo(size.width * 0.75f, size.height * 0.43f)
    }
    drawPath(roof, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(body, color, style = Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawRoundRect(color, Offset(size.width * 0.44f, size.height * 0.62f), Size(size.width * 0.12f, size.height * 0.2f), CornerRadius(2.dp.toPx()))
}

@Composable
private fun ClockIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawCircle(color, radius = size.minDimension * 0.33f, center = center, style = Stroke(strokeWidth))
    drawLine(color, center, Offset(size.width * 0.5f, size.height * 0.32f), strokeWidth, StrokeCap.Round)
    drawLine(color, center, Offset(size.width * 0.63f, size.height * 0.54f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun ReportIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.7.dp.toPx()
    drawRoundRect(color, Offset(size.width * 0.2f, size.height * 0.18f), Size(size.width * 0.6f, size.height * 0.66f), CornerRadius(3.dp.toPx()), style = Stroke(strokeWidth))
    drawLine(color, Offset(size.width * 0.35f, size.height * 0.65f), Offset(size.width * 0.35f, size.height * 0.5f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.5f, size.height * 0.65f), Offset(size.width * 0.5f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
    drawLine(color, Offset(size.width * 0.65f, size.height * 0.65f), Offset(size.width * 0.65f, size.height * 0.56f), strokeWidth, StrokeCap.Round)
}

@Composable
private fun UserIcon(modifier: Modifier = Modifier, color: Color) = Canvas(modifier) {
    val strokeWidth = 1.8.dp.toPx()
    drawCircle(color, radius = size.minDimension * 0.16f, center = Offset(size.width * 0.5f, size.height * 0.34f), style = Stroke(strokeWidth))
    drawArc(
        color = color,
        startAngle = 205f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(size.width * 0.24f, size.height * 0.52f),
        size = Size(size.width * 0.52f, size.height * 0.42f),
        style = Stroke(strokeWidth, cap = StrokeCap.Round)
    )
}
