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
@Composable
internal fun HistoryScreen(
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
                filtersActive = !filters.isDefault(),
                onFilter = onFilter
            )
            Spacer(Modifier.height(18.dp))
            AddEntryPetCard(
                pet = viewState.pet,
                onClick = {},
                onAddPet = onProfile
            )
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HistoryFilter.entries.toList().chunked(2).forEach { filtersRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filtersRow.forEach { filter ->
                            HistoryFilterChip(
                                label = filter.displayLabel(),
                                selected = filter == viewState.selectedFilter,
                                type = filter,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectedFilterChange(filter) }
                            )
                        }
                    }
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
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

internal enum class EpisodeDetailsTab {
    OVERVIEW,
    TIMELINE,
    NOTES
}
@Composable
internal fun EpisodeDetailScreen(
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
                                        Spacer(Modifier.height(6.dp))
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
                                        HistoryTimelineEntryRow(
                                            item = record.toHistoryTimelineItemUi(),
                                            onClick = { onOpenEntry(record) }
                                        )
                                        Spacer(Modifier.height(4.dp))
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

internal fun HistoryFilter.displayLabel(): String =
    when (this) {
        HistoryFilter.ALL -> "All"
        HistoryFilter.EPISODES -> "Episodes"
        HistoryFilter.MEDICATIONS -> "Medications"
        HistoryFilter.HEALTH_RECORDS -> "Health records"
    }

internal fun EpisodeFilter.displayLabel(): String =
    when (this) {
        EpisodeFilter.ALL -> "All"
        EpisodeFilter.ACTIVE -> "Active"
        EpisodeFilter.RESOLVED -> "Resolved"
    }

@Composable
internal fun EpisodeDetailsTabRow(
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
internal fun OverviewMetricCard(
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
internal fun DestructiveOutlineButton(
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
internal fun ConfirmationDialog(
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
internal fun EntryDetailsScreen(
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
                        StatusBadge(
                            if (record.type == CareRecordType.Medication) "Given" else "Recorded",
                            Color(0xFF22A85A),
                            Color(0xFFE9F8EE)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        EntryDetailRow("Date & time", record.dateTime) { CalendarIcon(it, PurpleDark) }
                        EntryDetailRow("Added by", relatedMedication?.administeredBy?.takeIf { it.isNotBlank() } ?: "Not specified") { UserIcon(it, PurpleDark) }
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
internal fun EntryDetailRow(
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
internal fun EntryPhotoState(photoPath: String) {
    if (photoPath.isBlank()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF7F7FB))
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CameraIcon(Modifier.size(24.dp), Muted)
                Spacer(Modifier.height(6.dp))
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
internal fun HistoryFiltersScreen(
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
internal fun ActiveHistoryFiltersCard(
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
