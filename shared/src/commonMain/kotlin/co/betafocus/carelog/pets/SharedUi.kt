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
internal fun RecordOptionCard(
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
internal fun FormTextRow(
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
internal fun FormPickerRow(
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
internal fun FormDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Line)
    )
}

internal fun appendNotePreset(currentText: String, preset: String): String =
    when {
        currentText.isBlank() -> preset
        currentText.lineSequence().any { it.trim() == preset } -> currentText
        else -> "$currentText\n$preset"
    }

internal fun historyAllTimelineContent(record: CareRecord): Pair<String, String> =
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

internal fun currentEpochMinutes(): Long =
    Clock.System.now().toEpochMilliseconds() / 60_000L

internal fun currentIsoTimestamp(): String = Clock.System.now().toString()

@Composable
internal fun QuickPresetChip(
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
internal fun ToggleOn() {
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
internal fun SegmentedChoice(label: String, selected: Boolean, accent: Color, modifier: Modifier = Modifier) {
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
internal fun ChoiceCard(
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
internal fun CompactChoiceText(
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
internal fun NoteBox(label: String, value: String) {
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
internal fun PhotoPickerRow(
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
internal fun AddPhotoCard() {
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
internal fun SummaryItem(value: String, label: String, subLabel: String, modifier: Modifier = Modifier) {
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
internal fun DividerLine() {
    Box(
        modifier = Modifier
            .height(52.dp)
            .width(1.dp)
            .background(Line)
    )
}

@Composable
internal fun NavItem(label: String, selected: Boolean, icon: @Composable (Modifier) -> Unit) {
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
internal fun IconButtonShell(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier.size(42.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
