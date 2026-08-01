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
internal fun ReportsScreen(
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
            Text("Reports", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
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
                    ReportInsightRow("Vomiting", viewState.preview.vomitingInsightLabel)
                    ReportInsightRow("Appetite", viewState.preview.appetiteInsightLabel)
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
            } else {
                Spacer(Modifier.height(20.dp))
                ReportSectionTitle("Previous reports")
                Spacer(Modifier.height(10.dp))
                EmptyHistoryCard(
                    "No previous reports",
                    "Resolved episodes will appear here as report-ready summaries."
                )
            }
            Spacer(Modifier.height(18.dp))
        }
        BottomNavigation(
            selected = BottomNavDestination.Reports,
            onAddRecord = onAddRecord,
            onHome = onHome,
            onHistory = onHistory,
            onReports = {},
            onProfile = onProfile
        )
    }
}

@Composable
internal fun VetReportScreen(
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
            ReportClinicalSnapshotCard(report)
            Spacer(Modifier.height(14.dp))
            ReportSymptomsCard(report)
            if (report.measurements.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                ReportMeasurementsCard(report)
            }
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
internal fun ActiveReportCard(activeEpisode: ActiveEpisodeSummary) {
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
internal fun PrimaryReportButton(label: String, onClick: () -> Unit) {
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
internal fun PreviousReportRow(title: String, period: String, divider: Boolean = true) {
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
internal fun ReportInsightRow(title: String, value: String) {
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
internal fun ReportPreviewHeader(report: ReportModel) {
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
                Text(report.pet.name, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(report.pet.breed, color = Muted, fontSize = 15.sp, lineHeight = 19.sp, letterSpacing = 0.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${report.pet.speciesLabel} • ${report.pet.sexLabel} • ${report.pet.ageLabel}",
                    color = Muted,
                    fontSize = 13.sp,
                    letterSpacing = 0.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(report.pet.weightLabel, color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
            }
        }
    }
}

@Composable
internal fun ReportPreviewEpisodeCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(report.title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(report.startDateLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(8.dp))
                Text("–", color = Muted, fontSize = 15.sp, letterSpacing = 0.sp)
                Spacer(Modifier.width(8.dp))
                Text(report.endDateLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(14.dp))
            Text("Status", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
            Spacer(Modifier.height(4.dp))
            Text(report.statusLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            report.episodeNotes?.let { notes ->
                Spacer(Modifier.height(12.dp))
                Text("Episode notes", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
                Spacer(Modifier.height(4.dp))
                Text(notes, color = Ink, fontSize = 14.sp, lineHeight = 19.sp, letterSpacing = 0.sp)
            }
        }
    }
}

@Composable
internal fun ReportSummaryCard(report: ReportModel) {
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
            SummaryRow("Health records", report.symptomCountLabel)
            SummaryRow("Medications", report.medicationCountLabel)
            SummaryRow("Weight", report.weightLabel)
            SummaryRow("Generated", report.generatedAtLabel, divider = false)
        }
    }
}

@Composable
internal fun ReportClinicalSnapshotCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Clinical snapshot")
            Spacer(Modifier.height(12.dp))
            report.snapshot.forEachIndexed { index, item ->
                Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Text(item.label, color = Muted, fontSize = 13.sp, modifier = Modifier.width(92.dp), letterSpacing = 0.sp)
                        Column(Modifier.weight(1f)) {
                            Text(item.value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                            item.detail?.let {
                                Spacer(Modifier.height(2.dp))
                                Text(it, color = Muted, fontSize = 11.sp, letterSpacing = 0.sp)
                            }
                        }
                    }
                    if (index != report.snapshot.lastIndex) {
                        Spacer(Modifier.height(9.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                        Spacer(Modifier.height(9.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun SummaryRow(label: String, value: String, divider: Boolean = true) {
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
internal fun HistorySectionTitle(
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
internal fun ReportSectionTitle(title: String) {
    Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
}

@Composable
internal fun LargeTitleTopBar(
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
internal fun DetailTopBar(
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
internal fun ReportSymptomsCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Symptoms and observations")
            Spacer(Modifier.height(10.dp))
            if (report.observations.isEmpty()) {
                Text("No symptoms or observations recorded in this period.", color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
            } else {
                report.observations.forEachIndexed { index, observation ->
                    Column(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(observation.typeLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                            Spacer(Modifier.weight(1f))
                            Text(observation.countLabel, color = PurpleDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text("Latest: ${observation.latestValue}", color = Ink, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${observation.firstRecordedLabel} - ${observation.latestRecordedLabel}",
                            color = Muted,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp
                        )
                        if (observation.recordedValues.size > 1) {
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "Recorded values: ${observation.recordedValues.joinToString("; ")}",
                                color = Muted,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                letterSpacing = 0.sp
                            )
                        }
                        if (index != report.observations.lastIndex) {
                            Spacer(Modifier.height(11.dp))
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                            Spacer(Modifier.height(11.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReportMeasurementsCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Measurements")
            Spacer(Modifier.height(10.dp))
            report.measurements.forEachIndexed { index, measurement ->
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(measurement.typeLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                        Spacer(Modifier.weight(1f))
                        Text(measurement.latestValue, color = PurpleDark, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                    }
                    measurement.rangeLabel?.let {
                        Spacer(Modifier.height(5.dp))
                        Text("Range: $it", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
                    }
                    measurement.changeLabel?.let {
                        Spacer(Modifier.height(3.dp))
                        Text("Change: $it", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
                    }
                    Spacer(Modifier.height(7.dp))
                    measurement.readings.forEach { reading ->
                        Text(
                            "${reading.dateLabel}, ${reading.timeLabel}  ${reading.value}",
                            color = Ink,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            letterSpacing = 0.sp
                        )
                    }
                    if (index != report.measurements.lastIndex) {
                        Spacer(Modifier.height(11.dp))
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                        Spacer(Modifier.height(11.dp))
                    }
                }
            }
        }
    }
}

@Composable
internal fun ReportBulletRow(label: String, divider: Boolean = true) {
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
internal fun ReportMedicationCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Medication")
            Spacer(Modifier.height(12.dp))
            if (report.medications.isEmpty()) {
                Text("No medication recorded in this period.", color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
            } else {
                report.medications.forEachIndexed { index, medication ->
                    MedicationPreviewRow(medication, divider = index != report.medications.lastIndex)
                }
            }
        }
    }
}

@Composable
internal fun MedicationPreviewRow(summary: ReportMedicationSummary, divider: Boolean = true) {
    Column(Modifier.fillMaxWidth()) {
        Text(summary.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            "${summary.doseLabel} • ${summary.formLabel} • ${summary.doseCountLabel}",
            color = PurpleDark,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 18.sp,
            letterSpacing = 0.sp
        )
        Spacer(Modifier.height(6.dp))
        Text("Given by: ${summary.administeredByLabel}", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
        Text("First: ${summary.firstGivenLabel}", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
        Text("Latest: ${summary.lastGivenLabel}", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
        summary.nextDueLabel?.let {
            Text("Next due: $it", color = PurpleDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text("Administration history", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
        summary.administrations.forEach { administration ->
            Spacer(Modifier.height(3.dp))
            Text(
                "${administration.dateLabel}, ${administration.timeLabel} • ${administration.administeredBy}",
                color = Muted,
                fontSize = 12.sp,
                letterSpacing = 0.sp
            )
        }
        if (summary.notes.isNotEmpty()) {
            Spacer(Modifier.height(7.dp))
            Text("Notes: ${summary.notes.joinToString("; ")}", color = Muted, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.sp)
        }
        if (divider) {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
internal fun ReportTimelineCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Timeline")
            Spacer(Modifier.height(12.dp))
            if (report.timeline.isEmpty()) {
                Text("No entries recorded in this period.", color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
            }
            report.timeline.forEachIndexed { dayIndex, day ->
                Text(day.dateLabel, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(8.dp))
                day.items.forEachIndexed { itemIndex, item ->
                    ReportTimelineRow(
                        item = item,
                        showLine = itemIndex != day.items.lastIndex
                    )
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
internal fun ReportTimelineRow(
    item: ReportTimelineItem,
    showLine: Boolean
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            item.time,
            color = Muted,
            fontSize = 12.sp,
            letterSpacing = 0.sp,
            modifier = Modifier.width(48.dp).padding(top = 2.dp)
        )
        Column(
            modifier = Modifier.width(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(PurpleDark))
            if (showLine) {
                Box(Modifier.width(1.dp).height(32.dp).background(Line))
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f).padding(bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.typeLabel, color = PurpleDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                if (item.hasPhoto) {
                    Spacer(Modifier.width(6.dp))
                    Text("Photo attached", color = Muted, fontSize = 10.sp, letterSpacing = 0.sp)
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(item.title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Text(item.detail, color = Ink, fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.sp)
            item.addedBy?.let {
                Text("Given by $it", color = Muted, fontSize = 11.sp, letterSpacing = 0.sp)
            }
            item.note?.let {
                Spacer(Modifier.height(2.dp))
                Text("Note: $it", color = Muted, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.sp)
            }
        }
    }
}

@Composable
internal fun ReportNotesCard(report: ReportModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            ReportCardTitle("Notes")
            Spacer(Modifier.height(12.dp))
            if (report.notes.isEmpty()) {
                Text("No notes added in this period.", color = Muted, fontSize = 13.sp, letterSpacing = 0.sp)
            }
            report.notes.forEachIndexed { index, note ->
                Text("${note.dateLabel} • ${note.typeLabel}", color = PurpleDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
                Spacer(Modifier.height(3.dp))
                Text(note.text, color = Ink, fontSize = 14.sp, lineHeight = 19.sp, letterSpacing = 0.sp)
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
internal fun ShareActionButton(label: String, onClick: () -> Unit) {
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
internal fun ReportCardTitle(title: String) {
    Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
}
