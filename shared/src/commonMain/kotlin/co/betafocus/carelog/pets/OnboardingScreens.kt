package co.betafocus.carelog.pets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class OnboardingEducationStep {
    WELCOME,
    QUICK_RECORDS,
    EPISODES,
    EPISODE_LIFECYCLE,
    REPORTS
}

internal data class OnboardingPageUi(
    val title: String,
    val body: String,
    val actionLabel: String
)

private val onboardingPages = mapOf(
    OnboardingEducationStep.WELCOME to OnboardingPageUi(
        title = "Care for them. Remember everything.",
        body = "Track symptoms, medication, appetite, activity, and everyday observations in one place.",
        actionLabel = "Get started"
    ),
    OnboardingEducationStep.QUICK_RECORDS to OnboardingPageUi(
        title = "Record changes as they happen",
        body = "Use a quick record for one observation, measurement, medication dose, or note. Records can stand alone or belong to an episode.",
        actionLabel = "Continue"
    ),
    OnboardingEducationStep.EPISODES to OnboardingPageUi(
        title = "Group related records into an episode",
        body = "An episode follows one health issue over time. Symptoms, treatments, photos, and notes stay together in a clear timeline.",
        actionLabel = "Continue"
    ),
    OnboardingEducationStep.EPISODE_LIFECYCLE to OnboardingPageUi(
        title = "Follow the issue from start to resolution",
        body = "Start an episode, track changes, then close it when monitoring is complete. Quick records never require an episode.",
        actionLabel = "Continue"
    ),
    OnboardingEducationStep.REPORTS to OnboardingPageUi(
        title = "Be prepared for the next vet visit",
        body = "Turn an episode into a chronological summary of symptoms, medications, measurements, and notes.",
        actionLabel = "Create pet profile"
    )
)

@Composable
internal fun OnboardingScreen(
    onSkip: () -> Unit,
    onComplete: () -> Unit
) {
    var step by remember { mutableStateOf(OnboardingEducationStep.WELCOME) }
    val steps = OnboardingEducationStep.entries
    val page = onboardingPages.getValue(step)
    val stepIndex = steps.indexOf(step)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
            .padding(horizontal = 20.dp)
    ) {
        OnboardingTopBar(
            canGoBack = stepIndex > 0,
            onBack = { step = steps[stepIndex - 1] },
            onSkip = onSkip
        )
        OnboardingProgress(selectedIndex = stepIndex, count = steps.size)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(22.dp))
            OnboardingVisual(step)
            Spacer(Modifier.height(28.dp))
            Text(
                text = page.title,
                color = Ink,
                fontSize = 27.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = page.body,
                color = Muted,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                letterSpacing = 0.sp
            )
            if (step == OnboardingEducationStep.EPISODES) {
                Spacer(Modifier.height(18.dp))
                EpisodeGuidanceCard()
            }
            Spacer(Modifier.height(20.dp))
        }
        OnboardingPrimaryButton(
            label = page.actionLabel,
            onClick = {
                if (stepIndex == steps.lastIndex) onComplete() else step = steps[stepIndex + 1]
            }
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun OnboardingTopBar(
    canGoBack: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (canGoBack) {
            Surface(
                modifier = Modifier
                    .size(42.dp)
                    .clickable(onClick = onBack)
                    .semantics { contentDescription = "Previous onboarding step" },
                shape = RoundedCornerShape(13.dp),
                color = Color(0xFFF3F0FB)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BackIcon(Modifier.size(18.dp), Ink)
                }
            }
        } else {
            Spacer(Modifier.size(42.dp))
        }
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PawIcon(Modifier.size(22.dp), PurpleDark)
            Spacer(Modifier.width(7.dp))
            Text("CareLog Pets", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = "Skip",
            color = PurpleDark,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
            modifier = Modifier
                .clickable(onClick = onSkip)
                .padding(vertical = 12.dp)
                .semantics { contentDescription = "Skip introduction" }
        )
    }
}

@Composable
private fun OnboardingProgress(selectedIndex: Int, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { index ->
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .width(if (index == selectedIndex) 24.dp else 8.dp)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(if (index == selectedIndex) PurpleDark else Color(0xFFE2DDF1))
            )
        }
    }
}

@Composable
private fun OnboardingVisual(step: OnboardingEducationStep) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(250.dp),
        shape = RoundedCornerShape(24.dp),
        color = when (step) {
            OnboardingEducationStep.EPISODES,
            OnboardingEducationStep.EPISODE_LIFECYCLE -> Color(0xFFF1FAF5)
            else -> Color(0xFFF4F0FF)
        },
        border = BorderStroke(1.dp, Color(0xFFE9E2FA))
    ) {
        Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            when (step) {
                OnboardingEducationStep.WELCOME -> WelcomeVisual()
                OnboardingEducationStep.QUICK_RECORDS -> QuickRecordsVisual()
                OnboardingEducationStep.EPISODES -> EpisodeVisual()
                OnboardingEducationStep.EPISODE_LIFECYCLE -> LifecycleVisual()
                OnboardingEducationStep.REPORTS -> ReportVisual()
            }
        }
    }
}

@Composable
private fun WelcomeVisual() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        DogAvatar(Modifier.size(142.dp))
        Spacer(Modifier.height(14.dp))
        Text("Their health story, in one place", color = PurpleDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
    }
}

@Composable
private fun QuickRecordsVisual() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            OnboardingRecordRow("11:13", "Appetite", "Ate well", Color(0xFF39B96B))
            OnboardingRecordRow("09:45", "Stool", "Normal", Color(0xFFA87642))
            OnboardingRecordRow("08:30", "Medication", "Carprofen 50mg", PurpleDark)
            OnboardingRecordRow("07:20", "Note", "More active today", Color(0xFFF1A72C), divider = false)
        }
    }
}

@Composable
private fun OnboardingRecordRow(
    time: String,
    title: String,
    subtitle: String,
    accent: Color,
    divider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(time, color = Muted, fontSize = 11.sp, modifier = Modifier.width(42.dp), letterSpacing = 0.sp)
            Box(Modifier.size(9.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp, letterSpacing = 0.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
    }
}

@Composable
private fun EpisodeVisual() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFD9EEE1))
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(50.dp).clip(CircleShape).background(Color(0xFFE1F7E9)), contentAlignment = Alignment.Center) {
                    AppetiteNormalIcon(Modifier.size(27.dp), Color(0xFF28A85B))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Digestive issues", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                    Text("Started today", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
                }
                StatusBadge("Active", Color(0xFF238C4C), Color(0xFFE3F7EA))
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OnboardingEpisodeTag("Vomiting", Modifier.weight(1f))
                OnboardingEpisodeTag("Low appetite", Modifier.weight(1f))
            }
            Spacer(Modifier.height(8.dp))
            OnboardingEpisodeTag("Medication and daily notes", Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun OnboardingEpisodeTag(label: String, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF1FAF5))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color(0xFF278D51), fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, letterSpacing = 0.sp)
    }
}

@Composable
private fun EpisodeGuidanceCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(15.dp)) {
            Text("Start an episode for", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            Spacer(Modifier.height(6.dp))
            Text("Digestive issues, coughing, recovery, skin irritation, limping, or another concern you need to follow.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp, letterSpacing = 0.sp)
            Spacer(Modifier.height(10.dp))
            Text("Routine doses, weight checks, and general notes can stay as quick records.", color = PurpleDark, fontSize = 12.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun LifecycleVisual() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LifecycleRow("1", "Start", "Name the health issue", PurpleDark)
        LifecycleRow("2", "Track", "Add changes and treatments", Color(0xFF3287D8))
        LifecycleRow("3", "Close", "Mark it resolved", Color(0xFF2CA45A))
    }
}

@Composable
private fun LifecycleRow(number: String, title: String, subtitle: String, accent: Color) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).clip(CircleShape).background(accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Text(number, color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Text(subtitle, color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
            }
        }
    }
}

@Composable
private fun ReportVisual() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(Lavender), contentAlignment = Alignment.Center) {
                    ReportIcon(Modifier.size(24.dp), PurpleDark)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Vet report", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                    Text("Digestive issues", color = Muted, fontSize = 12.sp, letterSpacing = 0.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportMetric("18", "Entries", Modifier.weight(1f))
                ReportMetric("4", "Symptoms", Modifier.weight(1f))
                ReportMetric("2", "Medications", Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Text("Timeline · Treatments · Notes", color = PurpleDark, fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.sp)
        }
    }
}

@Composable
private fun ReportMetric(value: String, label: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8F6FC))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = PurpleDark, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
        Text(label, color = Muted, fontSize = 10.sp, textAlign = TextAlign.Center, letterSpacing = 0.sp)
    }
}

@Composable
private fun OnboardingPrimaryButton(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(17.dp))
                .background(Brush.horizontalGradient(listOf(PurpleDark, Color(0xFF765AF2)))),
            contentAlignment = Alignment.Center
        ) {
            Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp)
        }
    }
}

@Composable
internal fun OnboardingFirstActionScreen(
    petName: String,
    onAddRecord: () -> Unit,
    onStartEpisode: () -> Unit,
    onExploreHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeContentPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(0.6f))
        Box(Modifier.size(114.dp).clip(CircleShape).background(Lavender), contentAlignment = Alignment.Center) {
            PawIcon(Modifier.size(58.dp), PurpleDark)
        }
        Spacer(Modifier.height(26.dp))
        Text(
            text = if (petName.isBlank()) "You are ready" else "$petName is ready",
            color = Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            letterSpacing = 0.sp
        )
        Spacer(Modifier.height(10.dp))
        Text("What would you like to do first?", color = Muted, fontSize = 15.sp, textAlign = TextAlign.Center, letterSpacing = 0.sp)
        Spacer(Modifier.height(28.dp))
        FirstActionCard("Add a quick record", "Log an observation, dose, or measurement", PurpleDark, onAddRecord)
        Spacer(Modifier.height(12.dp))
        FirstActionCard("Start an episode", "Follow one health issue over time", Color(0xFF2CA45A), onStartEpisode)
        Spacer(Modifier.height(18.dp))
        Text(
            text = "Explore Home",
            color = PurpleDark,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp,
            modifier = Modifier.clickable(onClick = onExploreHome).padding(12.dp)
        )
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun FirstActionCard(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(accent.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
                PlusIcon(Modifier.size(20.dp), accent)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.sp)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, letterSpacing = 0.sp)
            }
            ChevronRightIcon(Modifier.size(17.dp), Muted)
        }
    }
}
