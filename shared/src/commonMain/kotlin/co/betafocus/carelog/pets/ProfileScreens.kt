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
internal fun ProfileScreen(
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
            Text("Profile", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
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
                            ProfileInfoRow("Gender", pet.profileGenderLabel(), onClick = onEditPet) { UserIcon(it, PurpleDark) }
                            ProfileInfoRow("Color", "Not added", divider = false, onClick = onEditPet) { NoteIcon(it) }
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
                            ProfileInfoRow(
                                "Quiet hours",
                                if (settings.medicationRemindersEnabled) "${settings.quietHoursStart} - ${settings.quietHoursEnd}" else "Disabled while reminders are off",
                                divider = false,
                                onClick = onSettings
                            ) { ClockIcon(it, PurpleDark) }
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
internal fun ProfilePetCard(
    pet: PetProfile,
    onEditPet: () -> Unit,
    onPickPhoto: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFFAF7FF),
        border = BorderStroke(1.dp, Color(0xFFE8E0F8)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEditPet)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                PetAvatar(pet.photoPath, Modifier.size(58.dp))
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(PurpleDark)
                        .then(if (onPickPhoto != null) Modifier.clickable(onClick = onPickPhoto) else Modifier),
                    contentAlignment = Alignment.Center
                ) {
                    CameraIcon(Modifier.size(13.dp), Color.White)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        pet.name,
                        color = Ink,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactPetInfoChip(
                        value = pet.weightLabel(),
                        icon = { WeightIcon(Modifier.size(13.dp)) },
                        modifier = Modifier.weight(0.8f)
                    )
                    CompactPetInfoChip(
                        value = pet.birthDate.ifBlank { "Not set" },
                        icon = { CakeIcon(Modifier.size(13.dp), PurpleDark) },
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            ChevronRightIcon(Modifier.size(18.dp), Muted)
        }
    }
}

@Composable
internal fun ProfileStat(label: String, value: String, modifier: Modifier = Modifier, icon: @Composable (Modifier) -> Unit) {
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
internal fun ProfileDivider() {
    Box(
        Modifier
            .width(1.dp)
            .fillMaxHeight()
            .background(Line)
    )
}

internal enum class ProfileTab {
    PROFILE,
    CARE_TEAM,
    SETTINGS
}

internal data class CaregiverSummaryUi(
    val name: String,
    val detail: String
)

@Composable
internal fun ProfileTabRow(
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
internal fun ProfilePhotosRow(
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
internal fun ProfileSectionTitle(title: String) {
    Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
}

@Composable
internal fun ProfileSummarySection(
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
internal fun EditPetScreen(
    pet: PetProfile,
    settings: AppSettings,
    isOnboarding: Boolean = false,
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
    val breedOptions = petBreedOptions(species)
    val selectedBreed = breed.takeIf { it in breedOptions } ?: OTHER_BREED
    val canSave = name.isNotBlank() && (currentWeight.isBlank() || currentWeight.toDoubleOrNull() != null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
    ) {
        DetailTopBar(
            title = if (isOnboarding) "Create pet" else "Edit Pet",
            onBack = onBack,
            trailingText = if (isOnboarding) "Create" else "Save",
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
                            updatedAt = currentIsoTimestamp()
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
                Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box {
                        PetAvatar(photoPath, Modifier.size(78.dp))
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(34.dp)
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
                    onValueChange = { selected ->
                        val newSpecies = PetSpecies.entries.first { it.displayLabel() == selected }
                        if (newSpecies != species) {
                            species = newSpecies
                            breed = defaultBreed(newSpecies)
                        }
                    }
                )
                FormDivider()
                SelectionField(
                    label = "Breed",
                    value = selectedBreed,
                    options = breedOptions + OTHER_BREED,
                    onValueChange = { selected ->
                        breed = if (selected == OTHER_BREED) "" else selected
                    }
                )
                if (selectedBreed == OTHER_BREED) {
                    FormDivider()
                    EditableField("Other breed", breed, { breed = it })
                }
                FormDivider()
                DateSelectionField(
                    label = "Birth date",
                    valueEpochMinutes = parseDisplayDateLabel(birthDate),
                    onValueChange = { birthDate = formatDisplayDateLabel(it) }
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
                    Box(Modifier.width(1.dp).height(50.dp).background(Line))
                    SelectionField(
                        label = "Unit",
                        value = weightUnit.displayLabel(),
                        options = WeightUnit.entries.map { it.displayLabel() },
                        onValueChange = { selected -> weightUnit = WeightUnit.entries.first { it.displayLabel() == selected } },
                        modifier = Modifier
                            .weight(0.78f)
                            .padding(start = 12.dp)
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
internal fun SettingsScreen(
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
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (showDeleteConfirmation) {
        ConfirmationDialog(
            title = "Delete all data?",
            message = "This permanently removes the pet profile, episodes, entries, medication schedules, and settings from this device.",
            confirmLabel = "Delete all",
            onDismiss = { showDeleteConfirmation = false },
            onConfirm = {
                showDeleteConfirmation = false
                onDeleteAllData()
            }
        )
    }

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
                        quietHoursEnd = quietHoursEnd,
                        hasCompletedOnboarding = settings.hasCompletedOnboarding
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
                    TimeSelectionField(
                        label = "Quiet hours start",
                        value = quietHoursStart,
                        onValueChange = { quietHoursStart = it },
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(50.dp).background(Line))
                    TimeSelectionField(
                        label = "Quiet hours end",
                        value = quietHoursEnd,
                        onValueChange = { quietHoursEnd = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Surface(shape = RoundedCornerShape(12.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    SettingsActionRow("Export data", "Prepare a local export bundle")
                    SettingsActionRow(
                        "Delete all data",
                        "Clear pet, records, and settings",
                        onClick = { showDeleteConfirmation = true }
                    )
                    SettingsActionRow("App version", "1.0.0", divider = false)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

private const val OTHER_BREED = "Other"

internal fun defaultBreed(species: PetSpecies): String =
    when (species) {
        PetSpecies.DOG -> "Mixed breed"
        PetSpecies.CAT -> "Domestic Shorthair"
    }

internal fun petBreedOptions(species: PetSpecies): List<String> =
    when (species) {
        PetSpecies.DOG -> listOf(
            "Mixed breed",
            "Labrador Retriever",
            "Golden Retriever",
            "German Shepherd",
            "French Bulldog",
            "Bulldog",
            "Poodle",
            "Beagle",
            "Rottweiler",
            "Dachshund",
            "Yorkshire Terrier",
            "Chihuahua",
            "Border Collie",
            "Shih Tzu",
            "Cocker Spaniel",
            "Siberian Husky"
        )
        PetSpecies.CAT -> listOf(
            "Domestic Shorthair",
            "Domestic Longhair",
            "British Shorthair",
            "Maine Coon",
            "Ragdoll",
            "Siamese",
            "Persian",
            "Bengal",
            "Sphynx",
            "Scottish Fold",
            "Russian Blue",
            "Norwegian Forest Cat"
        )
    }

@Composable
internal fun SettingsActionRow(title: String, subtitle: String, divider: Boolean = true, onClick: (() -> Unit)? = null) {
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
internal fun ShortcutCard(label: String, modifier: Modifier = Modifier, onClick: () -> Unit, icon: @Composable (Modifier) -> Unit) {
    Surface(modifier = modifier.height(92.dp).clickable(onClick = onClick), shape = RoundedCornerShape(10.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            icon(Modifier.size(30.dp))
            Spacer(Modifier.height(10.dp))
            Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
internal fun ProfileInfoRow(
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
            .heightIn(min = 56.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFF0EAFF)), contentAlignment = Alignment.Center) {
            icon(Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 7.dp)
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

internal fun String.compactProfileStatValue(): String =
    replace(", 0", ", ")

internal fun PetProfile.profileGenderLabel(): String =
    when (sex) {
        PetSex.FEMALE -> if (isSterilized == true) "Female (Spayed)" else "Female"
        PetSex.MALE -> if (isSterilized == true) "Male (Neutered)" else "Male"
        PetSex.UNKNOWN -> "Unknown"
    }

internal fun ProfileTab.displayLabel(): String =
    when (this) {
        ProfileTab.PROFILE -> "Profile"
        ProfileTab.CARE_TEAM -> "Care team"
        ProfileTab.SETTINGS -> "Settings"
    }

internal fun EpisodeDetailsTab.displayLabel(): String =
    when (this) {
        EpisodeDetailsTab.OVERVIEW -> "Overview"
        EpisodeDetailsTab.TIMELINE -> "Timeline"
        EpisodeDetailsTab.NOTES -> "Notes"
    }

internal fun HistoryEpisode.overviewVomitingLabel(): String =
    records.filter { it.type == CareRecordType.Vomit }.maxOfOrNull { it.occurredAtEpochMinutes }?.let { latest ->
        val now = currentEpochMinutes()
        val hours = ((now - latest).coerceAtLeast(0L)) / 60L
        if (hours < 1L) "Recent" else "None for ${hours}h"
    } ?: "Not recorded"

internal fun HistoryEpisode.overviewAppetiteLabel(): String =
    records.firstOrNull { it.type == CareRecordType.Appetite }?.subtitle ?: "Not recorded"

internal fun HistoryEpisode.overviewStoolLabel(): String =
    records.firstOrNull { it.type == CareRecordType.Stool }?.subtitle?.substringBefore(" •") ?: "Not recorded"

internal fun HistoryEpisode.overviewNextDoseLabel(): String =
    records.firstOrNull { it.type == CareRecordType.Medication }?.let {
        "Based on latest medication"
    } ?: "Not scheduled"

internal fun HistoryEpisode.generatedSummaryText(): String {
    val observations = buildList {
        overviewVomitingLabel().takeUnless { it == "Not recorded" }?.let { add("vomiting: ${it.lowercase()}") }
        overviewAppetiteLabel().takeUnless { it == "Not recorded" }?.let { add("appetite: ${it.lowercase()}") }
        overviewStoolLabel().takeUnless { it == "Not recorded" }?.let { add("stool: ${it.lowercase()}") }
    }
    return if (observations.isEmpty()) {
        "$title is active. Add observations to build a useful episode summary."
    } else {
        "$title is being monitored. Latest observations: ${observations.joinToString()}."
    }
}

internal fun CareRecord.entryHeaderSubtitle(medication: MedicationRecord?): String =
    when (type) {
        CareRecordType.Medication -> medication?.let { "${it.name} ${it.displayDose}" } ?: subtitle.substringBefore(" •")
        CareRecordType.Weight, CareRecordType.Temperature -> subtitle
        else -> subtitle.substringBefore(" •").ifBlank { subtitle }
    }

internal fun CareRecord.entryKeyValues(medication: MedicationRecord?): List<Pair<String, String>> =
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

internal fun CareEntry.matchesRecord(record: CareRecord): Boolean {
    val candidate = toCareRecord() ?: return false
    return candidate.id == record.id
}

internal fun relatedMedicationFor(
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
internal fun MediaTile(index: Int, modifier: Modifier = Modifier) {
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
internal fun AddMediaTile(modifier: Modifier = Modifier) {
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
