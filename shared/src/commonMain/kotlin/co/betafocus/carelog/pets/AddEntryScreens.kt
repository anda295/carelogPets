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
internal fun AddRecordScreen(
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
            Spacer(Modifier.height(14.dp))
            AddEntryPhotoCard()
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
internal fun AddEntryTopBar(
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
internal fun AddEntryPetCard(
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
                    .background(Color(0xFFFAF7FF))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PetAvatar(pet.photoPath, Modifier.size(58.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            pet.name,
                            color = Ink,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        DownChevronIcon(Modifier.size(13.dp), PurpleDark)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactPetInfoChip(
                            value = pet.weightLabel,
                            icon = { WeightIcon(Modifier.size(13.dp)) },
                            modifier = Modifier.weight(0.8f)
                        )
                        CompactPetInfoChip(
                            value = pet.birthDateLabel.ifBlank { "Not set" },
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
}

@Composable
internal fun CompactPetInfoChip(
    value: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF1EBFF))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.width(5.dp))
        Text(
            value,
            color = PurpleDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun AddEntryTypeTile(
    entryType: EntryTypeUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = entryType.accent.color()
    val iconBackground = accent.copy(alpha = 0.14f)
    Surface(
        modifier = modifier
            .height(124.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = "Add ${entryType.title.lowercase()} entry" },
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                AddEntryIcon(
                    icon = entryType.icon,
                    accent = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(9.dp))
            Text(
                text = entryType.title,
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = entryType.subtitle,
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun AddEntryIcon(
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
internal fun AddEntryPhotoCard() {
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
internal fun AddEntryTipCard(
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

internal fun EntryAccent.color(): Color =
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
internal fun ActiveEpisodeLinkCard(title: String, startedLabel: String) {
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
