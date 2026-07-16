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
internal fun HistoryTopBar(title: String, onFilter: () -> Unit) {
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
internal fun HistoryHeader(
    title: String,
    subtitle: String,
    filtersActive: Boolean,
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
        Box {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (filtersActive) Color(0xFFF4EEFF) else Color.White)
                    .border(1.dp, if (filtersActive) Color(0xFFE4D8FF) else CardBorder, RoundedCornerShape(16.dp))
                    .clickable(onClick = onFilter)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterIcon(Modifier.size(18.dp), PurpleDark)
                Spacer(Modifier.width(8.dp))
                Text("Filter", color = PurpleDark, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
            }
            if (filtersActive) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(PurpleDark)
                )
            }
        }
    }
}

@Composable
internal fun HistoryDetailTopBar(title: String, onBack: () -> Unit, trailingText: String? = null) {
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
internal fun HistoryPetCard(pet: PetProfile, compact: Boolean = false) {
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
internal fun HistoryTabs(selected: String, items: List<String>, onClick: (String) -> Unit = {}) {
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
internal fun HistoryFilterChip(
    label: String,
    selected: Boolean,
    type: HistoryFilter,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(40.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFFF4EEFF) else Color.White,
        border = BorderStroke(1.dp, if (selected) Color(0xFFE4D8FF) else CardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp),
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
internal fun HistoryFilterChipIcon(type: HistoryFilter, tint: Color) {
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
internal fun EpisodesTabContent(
    viewState: EpisodesViewState,
    onEpisodeFilterChange: (EpisodeFilter) -> Unit,
    onEpisodeClick: (String) -> Unit,
    onStartEpisode: () -> Unit,
    showNoMatching: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EpisodeFilter.entries.forEach { filter ->
            EpisodeStatusChip(
                label = filter.displayLabel(),
                selected = filter == viewState.selectedFilter,
                filter = filter,
                modifier = Modifier.weight(1f),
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
internal fun EpisodeStatusChip(
    label: String,
    selected: Boolean,
    filter: EpisodeFilter,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(42.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) Color(0xFFF4EEFF) else Color.White,
        border = BorderStroke(1.dp, if (selected) Color(0xFFE4D8FF) else CardBorder)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 9.dp),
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
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                letterSpacing = 0.sp
            )
        }
    }
}

@Composable
internal fun ActiveEpisodeOverviewCard(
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
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F8EE)),
                    contentAlignment = Alignment.Center
                ) {
                    EpisodeIconGlyph(episode.icon, Modifier.size(24.dp), Color(0xFF22A85A))
                }
                Spacer(Modifier.width(12.dp))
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
                Spacer(Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFF2FBF5),
                    border = BorderStroke(1.dp, Color(0xFFE1F3E7))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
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
internal fun PastEpisodeRow(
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
            Spacer(Modifier.width(8.dp))
            StatusBadge(label = "Resolved", color = Color(0xFF22A85A), background = Color(0xFFE9F8EE))
            Spacer(Modifier.width(8.dp))
            ChevronRightIcon(Modifier.size(16.dp), Muted)
        }
    }
}

@Composable
internal fun EpisodeSummaryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier, horizontalAlignment = Alignment.Start) {
        Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp, maxLines = 3, overflow = TextOverflow.Ellipsis, letterSpacing = 0.sp)
    }
}

@Composable
internal fun EpisodeMetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(40.dp)
            .background(Line)
    )
}

@Composable
internal fun StatusBadge(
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
internal fun OutlinedPrimaryActionButton(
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
internal fun EpisodeIconGlyph(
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

internal fun episodePastAccent(icon: EpisodeIcon): Color =
    when (icon) {
        EpisodeIcon.DIGESTIVE -> Color(0xFFB16F34)
        EpisodeIcon.ACTIVITY -> Color(0xFF4E88F2)
        EpisodeIcon.WEIGHT -> Color(0xFF6B50E9)
        EpisodeIcon.TEMPERATURE -> Color(0xFFE58D32)
        EpisodeIcon.GENERAL -> Color(0xFF8A7CE8)
    }

@Composable
internal fun StatCard(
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
internal fun TimelineRow(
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
internal fun HistoryTimelineEntryRow(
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
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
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
                        fontSize = 15.sp,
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
internal fun HistoryDateRail(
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
                .height(4.dp)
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
                Spacer(Modifier.height(2.dp))
                Text(
                    text = it,
                    color = Muted,
                    fontSize = 12.sp,
                    letterSpacing = 0.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(if (primaryLabel == null) 62.dp else 36.dp)
                .background(Line)
        )
    }
}

@Composable
internal fun EpisodeCard(title: String, period: String, status: String, daysLabel: String, color: Color, onClick: () -> Unit) {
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
internal fun EpisodeListRow(title: String, period: String, daysLabel: String, color: Color, onClick: () -> Unit, divider: Boolean = true) {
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
internal fun MiniMetric(label: String, value: String) {
    Row(Modifier.fillMaxWidth().height(28.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp, modifier = Modifier.weight(1f))
        Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
    }
}

@Composable
internal fun TagChip(label: String) {
    Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFE7F6ED)).padding(horizontal = 12.dp, vertical = 7.dp)) {
        Text(label, color = Color(0xFF159B50), fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
    }
}

@Composable
internal fun EventSection(label: String) {
    Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, modifier = Modifier.padding(top = 10.dp, bottom = 6.dp))
}

@Composable
internal fun EventRow(time: String, title: String, subtitle: String, color: Color, onClick: (() -> Unit)? = null, icon: @Composable (Modifier) -> Unit) {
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
internal fun SavedRecordRow(record: CareRecord) {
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
internal fun SavedEventRow(record: CareRecord, onClick: (() -> Unit)? = null) {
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
internal fun EmptyHistoryCard(title: String, subtitle: String) {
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
internal fun RecordTypeIcon(type: CareRecordType, modifier: Modifier, color: Color) {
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

internal fun CareRecordType.timelineColor(): Color =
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
internal fun MonthStrip() {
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
internal fun MedicationHistoryRow(title: String, subtitle: String, color: Color, divider: Boolean = true) {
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
internal fun FilterTextRow(label: String, checked: Boolean = false, divider: Boolean = true, onClick: () -> Unit = {}) {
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
internal fun DateBox(label: String, value: String, modifier: Modifier = Modifier) {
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
internal fun FilterType(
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
internal fun FilterPickerRow(label: String, value: String) {
    Surface(shape = RoundedCornerShape(10.dp), color = Color.White, border = BorderStroke(1.dp, CardBorder), modifier = Modifier.fillMaxWidth().height(48.dp)) {
        Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.width(12.dp))
            Text(value, color = Muted, fontSize = 13.sp, letterSpacing = 0.sp, modifier = Modifier.weight(1f))
            ChevronRightIcon(Modifier.size(15.dp), Ink)
        }
    }
}
