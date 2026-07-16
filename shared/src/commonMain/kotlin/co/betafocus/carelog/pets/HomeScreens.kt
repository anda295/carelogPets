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
internal fun CareLogHome(
    viewState: HomeViewState,
    onAddEntryClick: () -> Unit,
    onPetClick: () -> Unit,
    onStartEpisodeClick: () -> Unit,
    onOpenEpisodeClick: (String) -> Unit,
    onOpenEntryClick: (String) -> Unit,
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
                    onOpenEpisodeClick = {
                        viewState.activeEpisode?.id?.let(onOpenEpisodeClick)
                    }
                )
                Spacer(Modifier.height(18.dp))
                RecentActivityTimeline(
                    entries = viewState.recentEntries,
                    onViewAll = onOpenHistoryClick,
                    onEntryClick = onOpenEntryClick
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
internal fun HomeGreetingHeader(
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
internal fun SmartSummaryCard(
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
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFF4EEFF), Color(0xFFF8F5FF)))),
                contentAlignment = Alignment.Center
            ) {
                PetAvatar(pet?.photoPath.orEmpty(), Modifier.size(90.dp))
                if (pet != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(7.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("♥", color = PurpleDark, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                    }
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        text = summary.title,
                        color = Ink,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp,
                        letterSpacing = 0.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text("✦", color = PurpleDark, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                }
                Spacer(Modifier.height(8.dp))
                summary.bullets.forEach { bullet ->
                    SummaryBulletRow(bullet)
                    Spacer(Modifier.height(6.dp))
                }
                summary.footer?.let { footer ->
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE8E0FB)))
                    Spacer(Modifier.height(8.dp))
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
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            letterSpacing = 0.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SummaryBulletRow(bullet: SmartSummaryBulletUi) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SummaryBulletIcon(bullet.icon)
        Spacer(Modifier.width(10.dp))
        Text(
            text = bullet.text,
            color = Color(0xFF39405F),
            fontSize = 13.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.sp
        )
    }
}

@Composable
internal fun SummaryBulletIcon(icon: SummaryIcon) {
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
internal fun PetOverviewCard(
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
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PetAvatar(pet?.photoPath.orEmpty(), Modifier.size(58.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pet?.name ?: "Add your first pet",
                        color = Ink,
                        fontSize = 17.sp,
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
                    fontSize = 13.sp,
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
internal fun TodayHealthSection(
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
                value = todayHealth.appetiteLabel ?: "Not recorded",
                label = "Appetite",
                detail = "latest"
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TodayHealthTile(
                modifier = Modifier.weight(1f),
                icon = { StoolStateIcon(Modifier.size(18.dp), Color(0xFF9A6A38)) },
                accent = Color(0xFF9A6A38),
                value = todayHealth.stoolLabel ?: "Not recorded",
                label = "Stool",
                detail = "latest"
            )
            TodayHealthTile(
                modifier = Modifier.weight(1f),
                icon = { VomitIcon(Modifier.size(18.dp)) },
                accent = Color(0xFFF06D98),
                value = todayHealth.vomitingLabel ?: "Not recorded",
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
internal fun TodayHealthTile(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    accent: Color,
    value: String,
    label: String,
    detail: String
) {
    Surface(
        modifier = modifier.heightIn(min = 112.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF0ECF8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(Modifier.height(8.dp))
            Text(value, color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 19.sp, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(label, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, maxLines = 1, textAlign = TextAlign.Center)
            Spacer(Modifier.height(2.dp))
            Text(detail, color = Muted, fontSize = 11.sp, letterSpacing = 0.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun NextMedicationCard(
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
internal fun EpisodeStatusCard(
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
internal fun RecentActivityTimeline(
    entries: List<EntryUi>,
    onViewAll: () -> Unit,
    onEntryClick: (String) -> Unit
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
                            onClick = { onEntryClick(entry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun RecentActivityRow(
    entry: EntryUi,
    showDivider: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                .height(48.dp),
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
                .size(36.dp)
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

internal enum class BottomNavDestination {
    Home,
    History,
    Reports,
    Profile
}

@Composable
internal fun BottomNavigation(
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
            .height(76.dp)
            .background(Color.White)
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
internal fun HomeCard(minHeight: Dp, content: @Composable () -> Unit) {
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
internal fun HomeHealthyPreview() {
    CareLogHome(
        viewState = previewHomeHealthyState(),
        onAddEntryClick = {},
        onPetClick = {},
        onStartEpisodeClick = {},
        onOpenEpisodeClick = {},
        onOpenEntryClick = {},
        onMarkMedicationGiven = {},
        onOpenHistoryClick = {},
        onOpenReportsClick = {},
        onOpenProfileClick = {}
    )
}

@Preview
@Composable
internal fun HomeActiveEpisodePreview() {
    CareLogHome(
        viewState = previewHomeActiveEpisodeState(),
        onAddEntryClick = {},
        onPetClick = {},
        onStartEpisodeClick = {},
        onOpenEpisodeClick = {},
        onOpenEntryClick = {},
        onMarkMedicationGiven = {},
        onOpenHistoryClick = {},
        onOpenReportsClick = {},
        onOpenProfileClick = {}
    )
}

@Preview
@Composable
internal fun HomeNoPetPreview() {
    CareLogHome(
        viewState = previewHomeNoPetState(),
        onAddEntryClick = {},
        onPetClick = {},
        onStartEpisodeClick = {},
        onOpenEpisodeClick = {},
        onOpenEntryClick = {},
        onMarkMedicationGiven = {},
        onOpenHistoryClick = {},
        onOpenReportsClick = {},
        onOpenProfileClick = {}
    )
}

@Preview
@Composable
internal fun HomeSymptomsTodayPreview() {
    CareLogHome(
        viewState = previewHomeSymptomsState(),
        onAddEntryClick = {},
        onPetClick = {},
        onStartEpisodeClick = {},
        onOpenEpisodeClick = {},
        onOpenEntryClick = {},
        onMarkMedicationGiven = {},
        onOpenHistoryClick = {},
        onOpenReportsClick = {},
        onOpenProfileClick = {}
    )
}
