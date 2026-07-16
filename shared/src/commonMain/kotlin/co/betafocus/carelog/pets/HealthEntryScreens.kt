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
internal fun SymptomRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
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
internal fun AppetiteRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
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
internal fun StoolRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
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
internal fun VomitRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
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
internal fun ActivityRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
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
internal fun WeightRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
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
internal fun TemperatureRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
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
internal fun NoteRecordScreen(pet: HomePetUi, initialRecord: CareRecord? = null, onPickPhoto: (((String) -> Unit) -> Unit)? = null, onCancel: () -> Unit, onSave: (CareRecord) -> Unit) {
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
internal fun RecordFormScreen(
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
internal fun CreateEpisodeScreen(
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
internal fun RecordFormCard(content: @Composable () -> Unit) {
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
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            content()
        }
    }
}
