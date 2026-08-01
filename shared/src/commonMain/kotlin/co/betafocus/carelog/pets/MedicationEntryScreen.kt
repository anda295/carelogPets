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
internal enum class MedicationFrequency(
    val label: String,
    val minuteInterval: Long
) {
    EVERY_8_HOURS("Every 8 hours", 8 * 60L),
    EVERY_12_HOURS("Every 12 hours", 12 * 60L),
    ONCE_DAILY("Once daily", 24 * 60L)
}

@Composable
internal fun MedicationRecordScreen(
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
            MedicationSectionTitle("Medication details")
            Spacer(Modifier.height(8.dp))
            MedicationGroupedCard {
                EditableField(
                    label = "Medication name",
                    value = medicationName,
                    onValueChange = { medicationName = it },
                    placeholder = "e.g. Amoxicillin"
                )
                FormDivider()
                Row(Modifier.fillMaxWidth()) {
                    EditableField(
                        label = "Dose",
                        value = dose,
                        onValueChange = { dose = it },
                        placeholder = "e.g. 1",
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(50.dp).background(Line))
                    SelectionField(
                        label = "Unit",
                        value = unit,
                        options = unitOptions,
                        onValueChange = { unit = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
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
                    placeholder = "Select person",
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
            Spacer(Modifier.height(16.dp))
            MedicationSectionTitle("Schedule & reminder")
            Spacer(Modifier.height(8.dp))
            MedicationGroupedCard {
                FormToggleField(
                    label = "Reminder",
                    value = "Get a reminder for this medication",
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it }
                )
                if (reminderEnabled) {
                    FormDivider()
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
                    FormDivider()
                    MedicationDisplayRow(
                        label = "Next due",
                        value = nextDueLabel,
                        enabled = true
                    )
                    FormDivider()
                    MedicationDisplayRow(
                        label = "Quiet hours",
                        value = "${settings.quietHoursStart} - ${settings.quietHoursEnd}",
                        enabled = true
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            MedicationSectionTitle("Notes")
            Spacer(Modifier.height(8.dp))
            MedicationGroupedCard {
                EditableField(
                    label = "Notes (optional)",
                    value = note,
                    onValueChange = { note = it.take(200) },
                    placeholder = "Add notes...",
                    singleLine = false,
                    minLines = 2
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
            Spacer(Modifier.height(16.dp))
            MedicationSectionTitle("Photo")
            Spacer(Modifier.height(8.dp))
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
internal fun EntryFormTopBar(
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
internal fun MedicationSectionTitle(title: String) {
    Text(title, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
}

@Composable
internal fun MedicationGroupedCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            content = content
        )
    }
}

@Composable
internal fun MedicationDisplayRow(
    label: String,
    value: String,
    enabled: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .alpha(if (enabled) 1f else 0.42f)
    ) {
        Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = if (label == "Next due" && enabled) PurpleDark else Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
    }
}

@Composable
internal fun EditableField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    placeholder: String = ""
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(48.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                leading()
            }
            Spacer(Modifier.width(10.dp))
        }
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FormFieldLabel(label)
                Spacer(Modifier.height(4.dp))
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
                        .heightIn(min = if (singleLine) 20.dp else (minLines * 18).dp),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder.ifBlank { defaultEditablePlaceholder(label) },
                                color = Color(0xFF8A93B1),
                                fontSize = 14.sp,
                                letterSpacing = 0.sp
                            )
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

@Composable
internal fun SelectionField(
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
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(48.dp)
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

internal fun dateTimeOptions(vararg labels: String): List<Long> =
    labels.mapNotNull(::parseDisplayDateTimeLabel)

internal fun relativeDateTimeOptions(
    anchorEpochMinutes: Long,
    vararg offsetsInMinutes: Int
): List<Long> =
    offsetsInMinutes
        .map { anchorEpochMinutes + it.toLong() }
        .distinct()
        .sorted()

@Composable
internal fun DateTimeSelectionField(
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
internal fun DateSelectionField(
    label: String,
    valueEpochMinutes: Long?,
    onValueChange: (Long) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }

    PickerFieldShell(
        label = label,
        value = valueEpochMinutes?.let(::formatDisplayDateLabel) ?: "Select date",
        onClick = { showPicker = true },
        trailing = { CalendarIcon(Modifier.size(18.dp), Ink) }
    )

    if (showPicker) {
        DateTimePickerDialog(
            initialEpochMinutes = valueEpochMinutes ?: currentEpochMinutes(),
            includeTime = false,
            onDismiss = { showPicker = false },
            onConfirm = {
                onValueChange(it)
                showPicker = false
            }
        )
    }
}

@Composable
internal fun TimeSelectionField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    PickerFieldShell(
        label = label,
        value = value,
        modifier = modifier,
        onClick = { showPicker = true },
        trailing = { ClockIcon(Modifier.size(18.dp), Ink) }
    )

    if (showPicker) {
        TimePickerDialog(
            initialValue = value,
            onDismiss = { showPicker = false },
            onConfirm = {
                onValueChange(it)
                showPicker = false
            }
        )
    }
}

@Composable
internal fun TimePickerDialog(
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val initialParts = remember(initialValue) {
        parseDisplayTimeLabel(initialValue)
            ?: dateTimeParts(currentEpochMinutes()).let { TimeParts(it.hour, it.minute) }
    }
    var selectedHour by remember(initialValue) { mutableStateOf(initialParts.hour) }
    var selectedMinute by remember(initialValue) { mutableStateOf(initialParts.minute) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Select time", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TimeStepperField(
                        label = "Hour",
                        value = selectedHour,
                        onDecrease = { selectedHour = if (selectedHour == 0) 23 else selectedHour - 1 },
                        onIncrease = { selectedHour = if (selectedHour == 23) 0 else selectedHour + 1 },
                        modifier = Modifier.weight(1f)
                    )
                    TimeStepperField(
                        label = "Minute",
                        value = selectedMinute,
                        onDecrease = { selectedMinute = if (selectedMinute == 0) 59 else selectedMinute - 1 },
                        onIncrease = { selectedMinute = if (selectedMinute == 59) 0 else selectedMinute + 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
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
                            .clickable { onConfirm(formatDisplayTimeLabel(selectedHour, selectedMinute)) },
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
internal fun TimeStepperField(
    label: String,
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
            FormFieldLabel(label)
            Spacer(Modifier.height(3.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TimeStepButton(symbol = "−", contentDescription = "Decrease $label", onClick = onDecrease)
                Text(
                    value.toString().padStart(2, '0'),
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.sp
                )
                TimeStepButton(symbol = "+", contentDescription = "Increase $label", onClick = onIncrease)
            }
        }
    }
}

@Composable
private fun TimeStepButton(symbol: String, contentDescription: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF5F1FF))
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = PurpleDark, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
    }
}

@Composable
internal fun DateTimePickerDialog(
    initialEpochMinutes: Long,
    includeTime: Boolean = true,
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
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Text(
                    if (includeTime) "Select date & time" else "Select date",
                    color = Ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp
                )
                Column(
                    modifier = Modifier
                        .heightIn(max = if (includeTime) 510.dp else 390.dp)
                        .verticalScroll(rememberScrollState())
                ) {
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
                    if (includeTime) {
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
                    }
                    if (includeTime) {
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TimeStepperField(
                                label = "Hour",
                                value = selectedHour,
                                onDecrease = { selectedHour = if (selectedHour == 0) 23 else selectedHour - 1 },
                                onIncrease = { selectedHour = if (selectedHour == 23) 0 else selectedHour + 1 },
                                modifier = Modifier.weight(1f)
                            )
                            TimeStepperField(
                                label = "Minute",
                                value = selectedMinute,
                                onDecrease = { selectedMinute = if (selectedMinute == 0) 59 else selectedMinute - 1 },
                                onIncrease = { selectedMinute = if (selectedMinute == 59) 0 else selectedMinute + 1 },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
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
                                            hour = if (includeTime) selectedHour else 0,
                                            minute = if (includeTime) selectedMinute else 0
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
internal fun QuickDateTimeActionChip(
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
internal fun CalendarMonthHeader(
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
internal fun CalendarGrid(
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
internal fun CalendarDayCell(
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
internal fun PickerFieldShell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(0.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 0.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                FormFieldLabel(label)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = value.ifBlank { defaultFormPlaceholder(label) },
                    color = if (value.isBlank()) Color(0xFF8A93B1) else Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            FormFieldTrailingIcon(trailing)
        }
    }
}

@Composable
internal fun FormFieldTrailingIcon(icon: @Composable () -> Unit) {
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
internal fun FormFieldLabel(label: String) {
    Text(label, color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
}

@Composable
internal fun FormFieldValue(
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
internal fun FormSectionLabel(label: String) {
    Text(label, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
}

@Composable
internal fun FormToggleField(
    label: String,
    value: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            FormFieldLabel(label)
            Spacer(Modifier.height(4.dp))
            FormFieldValue(value)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

private fun defaultFormPlaceholder(label: String): String =
    "Select ${label.lowercase().removeSuffix(" (optional)")}"

private fun defaultEditablePlaceholder(label: String): String =
    when {
        label.contains("note", ignoreCase = true) -> "Add notes..."
        label.contains("given by", ignoreCase = true) -> "Select person"
        else -> "Enter ${label.lowercase().removeSuffix(" (optional)")}"
    }
