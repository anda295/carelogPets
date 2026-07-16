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

internal val Purple = Color(0xFF6E4FEF)
internal val PurpleDark = Color(0xFF583DE4)
internal val Lavender = Color(0xFFF0EAFF)
internal val Ink = Color(0xFF111322)
internal val Muted = Color(0xFF5E6475)
internal val Line = Color(0xFFE9E6F1)
internal val CardBorder = Color(0xFFECE9F2)
internal val AppBackground = Color(0xFFFBFAFF)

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
        var activeScreen by remember {
            mutableStateOf(
                if (appSettings.hasCompletedOnboarding || petProfile.name.isNotBlank()) {
                    CareLogScreen.Home
                } else {
                    CareLogScreen.Onboarding
                }
            )
        }
        var onboardingPetCreation by remember { mutableStateOf(false) }
        var historyFilters by remember { mutableStateOf(HistoryFiltersState()) }
        var historyDraftFilters by remember { mutableStateOf(historyFilters) }
        var historySelectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }
        var historySelectedEpisodeFilter by remember { mutableStateOf(EpisodeFilter.ALL) }
        val careRecords = careEntries.mapNotNull { it.toCareRecord() }
        val medicationRecordsSnapshot = medicationRecords.toList()
        val episodesSnapshot = episodes.toList()
        val activeEpisodeId = episodes.firstOrNull { it.status == EpisodeStatus.ACTIVE }?.id
        val petStats = remember(careRecords, episodesSnapshot) {
            calculatePetStats(
                careRecords = careRecords,
                episodes = episodesSnapshot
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
        val completeOnboarding: (CareLogScreen) -> Unit = { destination ->
            val completedSettings = appSettings.copy(hasCompletedOnboarding = true)
            appSettings = completedSettings
            appSettingsStore.saveSettings(completedSettings)
            activeScreen = destination
        }
        val savePetProfile: (PetProfile) -> Unit = { pet ->
            petProfile = pet
            petStore.savePet(pet)
            if (onboardingPetCreation) {
                onboardingPetCreation = false
                activeScreen = CareLogScreen.OnboardingFirstAction
            } else {
                activeScreen = CareLogScreen.Profile
            }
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
        val openProfile: () -> Unit = {
            activeScreen = if (petProfile.name.isBlank()) CareLogScreen.EditPet else CareLogScreen.Profile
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
                val normalized = episodes.map { existingEpisode ->
                    val closedAt = maxOf(
                        existingEpisode.startEpochMinutes,
                        existingEpisode.endEpochMinutes ?: episode.startEpochMinutes
                    )
                    existingEpisode.copy(
                        status = EpisodeStatus.CLOSED,
                        endEpochMinutes = closedAt,
                        updatedAtEpochMinutes = maxOf(existingEpisode.updatedAtEpochMinutes, closedAt)
                    )
                }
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
            val closedAt = maxOf(targetEpisode.startEpochMinutes, currentEpochMinutes())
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
            val result = administerMedicationDose(
                records = medicationRecords,
                reminderId = reminderId,
                activeEpisodeId = activeEpisodeId
            ) ?: return@markMedicationAsAdministered
            medicationRecords.clear()
            medicationRecords.addAll(result.medicationRecords)
            medicationRecordStore.saveMedicationRecords(medicationRecords.toList())

            careEntries.add(0, result.administeredRecord.toCareEntry())
            careRecordStore.saveCareEntries(careEntries.toList())
        }
        val deleteAllData: () -> Unit = {
            medicationRecords.clear()
            medicationRecordStore.saveMedicationRecords(emptyList())
            careEntries.clear()
            careRecordStore.saveCareEntries(emptyList())
            episodes.clear()
            episodeStore.saveEpisodes(emptyList())
            petProfile = emptyPetProfile()
            petStore.savePet(petProfile)
            appSettings = AppSettings()
            appSettingsStore.saveSettings(appSettings)
            activeScreen = CareLogScreen.Onboarding
        }
        val savePetPhoto: (String) -> Unit = savePetPhoto@{ selectedPhotoPath ->
            if (selectedPhotoPath.isBlank()) return@savePetPhoto
            val updatedPet = petProfile.copy(
                photoPath = selectedPhotoPath,
                updatedAt = currentIsoTimestamp()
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
            CareLogScreen.Onboarding -> OnboardingScreen(
                onSkip = {
                    onboardingPetCreation = true
                    activeScreen = CareLogScreen.EditPet
                },
                onComplete = {
                    onboardingPetCreation = true
                    activeScreen = CareLogScreen.EditPet
                }
            )
            CareLogScreen.OnboardingFirstAction -> OnboardingFirstActionScreen(
                petName = petProfile.name,
                onAddRecord = {
                    completeOnboarding(CareLogScreen.AddRecord)
                    addEntryParentScreen = CareLogScreen.Home
                },
                onStartEpisode = { completeOnboarding(CareLogScreen.CreateEpisode) },
                onExploreHome = { completeOnboarding(CareLogScreen.Home) }
            )
            CareLogScreen.Home -> CareLogHome(
                viewState = homeViewState,
                onAddEntryClick = { openAddEntryFrom(CareLogScreen.Home) },
                onPetClick = openProfile,
                onStartEpisodeClick = {
                    activeScreen = if (petProfile.name.isBlank()) CareLogScreen.EditPet else CareLogScreen.CreateEpisode
                },
                onOpenEpisodeClick = { episodeId ->
                    selectedHistoryEpisodeId = episodeId
                    activeScreen = CareLogScreen.HistoryEpisodeDetail
                },
                onOpenEntryClick = { entryId ->
                    careRecords.firstOrNull { it.id == entryId }?.let { record ->
                        entryDetailParentScreen = CareLogScreen.Home
                        selectedEntryRecord = record
                        activeScreen = CareLogScreen.EntryDetail
                    }
                },
                onMarkMedicationGiven = markMedicationAsAdministered,
                onOpenHistoryClick = { activeScreen = CareLogScreen.History },
                onOpenReportsClick = { activeScreen = CareLogScreen.Reports },
                onOpenProfileClick = openProfile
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
                onProfile = openProfile,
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
                onProfile = openProfile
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
                onProfile = openProfile,
                onGenerate = { activeScreen = CareLogScreen.VetReport }
            )
            CareLogScreen.VetReport -> VetReportScreen(
                report = reportViewState.preview,
                reportShareHandler = reportShareHandler,
                onBack = { activeScreen = CareLogScreen.Reports },
                onAddRecord = { openAddEntryFrom(CareLogScreen.VetReport) },
                onHome = { activeScreen = CareLogScreen.Home },
                onHistory = { activeScreen = CareLogScreen.History },
                onProfile = openProfile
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
                isOnboarding = onboardingPetCreation,
                onBack = {
                    activeScreen = if (onboardingPetCreation) CareLogScreen.Onboarding else CareLogScreen.Profile
                },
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
                onAddPet = { activeScreen = CareLogScreen.EditPet },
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
                onProfile = openProfile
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

internal enum class CareLogScreen {
    Onboarding,
    OnboardingFirstAction,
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
