package co.betafocus.carelog.pets

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun administeringMedicationCreatesDistinctEntryAndClearsSchedule() {
        val source = defaultMedicationRecord().copy(
            id = "med-source",
            occurredAtEpochMinutes = 100,
            nextDoseEpochMinutes = 200,
            nextDose = formatDisplayDateTimeLabel(200)
        )

        val result = administerMedicationDose(
            records = listOf(source),
            reminderId = source.reminderId(),
            activeEpisodeId = "episode-active"
        )

        requireNotNull(result)
        assertEquals(2, result.medicationRecords.size)
        assertFalse(result.administeredRecord.id == source.id)
        assertEquals(200, result.administeredRecord.occurredAtEpochMinutes)
        assertEquals("episode-active", result.administeredRecord.episodeId)
        assertNull(result.medicationRecords.first { it.id == source.id }.nextDoseEpochMinutes)
    }

    @Test
    fun historyAllUsesCanonicalCareEntriesWithoutMedicationDuplicates() {
        val medication = defaultMedicationRecord().copy(id = "med-1", occurredAtEpochMinutes = 100)
        val state = buildHistoryViewState(
            petProfile = defaultPetProfile(),
            careRecords = listOf(medication.toCareRecord()),
            medicationRecords = listOf(medication),
            historyEpisodes = emptyList(),
            filters = HistoryFiltersState(),
            selectedFilter = HistoryFilter.ALL
        )

        assertEquals(1, state.groups.flatMap { it.items }.size)
    }

    @Test
    fun historyDoesNotInferEpisodesFromUnlinkedEntries() {
        assertTrue(buildHistoryEpisodes(listOf(defaultSymptomRecord()), emptyList()).isEmpty())
    }

    @Test
    fun episodesContainOnlyExplicitlyLinkedEntries() {
        val episode = Episode(
            id = "episode-1",
            title = "Digestive issues",
            startEpochMinutes = 100,
            endEpochMinutes = null,
            status = EpisodeStatus.ACTIVE,
            notes = "",
            createdAtEpochMinutes = 100,
            updatedAtEpochMinutes = 100
        )
        val linked = defaultSymptomRecord().copy(id = "linked", occurredAtEpochMinutes = 110, episodeId = episode.id)
        val unlinked = defaultNoteRecord().copy(id = "unlinked", occurredAtEpochMinutes = 120, episodeId = null)

        val result = buildHistoryEpisodes(listOf(linked, unlinked), listOf(episode))

        assertEquals(listOf("linked"), result.single().records.map { it.id })
    }

    @Test
    fun petStatsUsePersistedEpisodesAndCanonicalEntries() {
        val records = listOf(
            defaultMedicationRecord().copy(id = "med-1", occurredAtEpochMinutes = 100).toCareRecord(),
            defaultNoteRecord().copy(id = "note-1", occurredAtEpochMinutes = 100 + 1_440)
        )
        val episodes = listOf(
            Episode("episode-1", "One", 100, 200, EpisodeStatus.CLOSED, "", 100, 200),
            Episode("episode-2", "Two", 300, null, EpisodeStatus.ACTIVE, "", 300, 300)
        )

        val stats = calculatePetStats(records, episodes)

        assertEquals(2, stats.episodesCount)
        assertEquals(2, stats.entriesCount)
        assertEquals(1, stats.medicationCount)
        assertEquals(2, stats.historyDays)
    }

    @Test
    fun careEntryWritesJsonAndRoundTrips() {
        val original = defaultNoteRecord().copy(id = "note-json", note = "Comma, quote: \"okay\"")
        val entry = original.toEntry()

        assertTrue(entry.payloadJson.startsWith("{"))
        assertEquals(original, entry.toCareRecord(), entry.payloadJson)
    }

    @Test
    fun emptyPetProducesRealNoPetHomeState() {
        val state = buildHomeViewState(
            petProfile = emptyPetProfile(),
            careRecords = emptyList(),
            medicationRecords = emptyList(),
            episodes = emptyList()
        )

        assertNull(state.selectedPet)
        assertEquals("Add your first pet", state.smartSummary.title)
    }

    @Test
    fun appSettingsRoundTripPreservesOnboardingState() {
        val settings = AppSettings(hasCompletedOnboarding = true)

        assertEquals(settings, decodeAppSettings(encodeAppSettings(settings)))
    }

    @Test
    fun legacySettingsPayloadIsTreatedAsAlreadyOnboarded() {
        val legacyPayload = listOf(
            WeightUnit.KG.name,
            TemperatureUnit.CELSIUS.name,
            DateFormatOption.DAY_MONTH_YEAR.name,
            "true",
            "22:00",
            "07:00"
        ).joinToString("\u001C")

        assertEquals(true, decodeAppSettings(legacyPayload)?.hasCompletedOnboarding)
    }

    @Test
    fun pdfGeneratorProducesPdfBytes() {
        val report = buildReportViewState(
            petProfile = defaultPetProfile(),
            careRecords = listOf(defaultSymptomRecord(), defaultNoteRecord()),
            medicationRecords = listOf(defaultMedicationRecord()),
            episodes = emptyList()
        ).preview

        val pdf = SimplePdfGenerator().generate(report)
        val header = pdf.bytes.decodeToString(startIndex = 0, endIndex = 8)
        val body = pdf.bytes.decodeToString()

        assertEquals("report.pdf", pdf.fileName)
        assertEquals("application/pdf", pdf.mimeType)
        assertTrue(header.startsWith("%PDF-1.4"))
        assertTrue(body.contains("CareLog Pets"))
        assertTrue(body.contains(report.title))
        assertTrue(body.contains("xref"))
        assertTrue(body.contains("%%EOF"))
    }
}
