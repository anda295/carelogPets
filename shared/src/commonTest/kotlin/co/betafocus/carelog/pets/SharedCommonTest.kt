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
    fun newlyCreatedEpisodeAppearsInHistoryBeforeItHasEntries() {
        val episode = Episode(
            id = "episode-new",
            title = "Digestive issues",
            startEpochMinutes = currentEpochMinutes(),
            endEpochMinutes = null,
            status = EpisodeStatus.ACTIVE,
            notes = "",
            createdAtEpochMinutes = currentEpochMinutes(),
            updatedAtEpochMinutes = currentEpochMinutes()
        )
        val historyEpisodes = buildHistoryEpisodes(emptyList(), listOf(episode))

        val episodesState = buildEpisodesViewState(
            petProfile = defaultPetProfile(),
            careRecords = emptyList(),
            medicationRecords = emptyList(),
            historyEpisodes = historyEpisodes,
            filters = HistoryFiltersState(),
            selectedFilter = EpisodeFilter.ALL
        )
        val timelineState = buildHistoryViewState(
            petProfile = defaultPetProfile(),
            careRecords = emptyList(),
            medicationRecords = emptyList(),
            historyEpisodes = historyEpisodes,
            filters = HistoryFiltersState(),
            selectedFilter = HistoryFilter.EPISODES
        )

        assertEquals(episode.id, episodesState.activeEpisode?.id)
        assertEquals(episode.id, timelineState.groups.single().items.single().id)
    }

    @Test
    fun activeEpisodeSummaryReflectsLinkedVomitingRecords() {
        val now = currentEpochMinutes()
        val episode = Episode(
            id = "episode-vomiting",
            title = "Digestive issues",
            startEpochMinutes = now - 120,
            endEpochMinutes = null,
            status = EpisodeStatus.ACTIVE,
            notes = "",
            createdAtEpochMinutes = now - 120,
            updatedAtEpochMinutes = now
        )
        val vomitingRecord = defaultVomitRecord().copy(
            id = "vomit-linked",
            episodeId = episode.id,
            occurredAtEpochMinutes = now
        )
        val historyEpisodes = buildHistoryEpisodes(
            careRecords = listOf(vomitingRecord),
            storedEpisodes = listOf(episode)
        )

        val stateWithVomiting = buildEpisodesViewState(
            petProfile = defaultPetProfile(),
            careRecords = listOf(vomitingRecord),
            medicationRecords = emptyList(),
            historyEpisodes = historyEpisodes,
            filters = HistoryFiltersState(),
            selectedFilter = EpisodeFilter.ALL
        )
        val stateWithoutVomiting = buildEpisodesViewState(
            petProfile = defaultPetProfile(),
            careRecords = emptyList(),
            medicationRecords = emptyList(),
            historyEpisodes = buildHistoryEpisodes(emptyList(), listOf(episode)),
            filters = HistoryFiltersState(),
            selectedFilter = EpisodeFilter.ALL
        )

        assertTrue(stateWithVomiting.activeEpisode?.summary?.vomitingLabel?.startsWith("1 episode") == true)
        assertEquals("None recorded", stateWithoutVomiting.activeEpisode?.summary?.vomitingLabel)
    }

    @Test
    fun reportInsightsUseLinkedRecordTypesAndLatestValues() {
        val now = currentEpochMinutes()
        val episode = Episode(
            id = "episode-report",
            title = "Digestive issues",
            startEpochMinutes = now - 120,
            endEpochMinutes = null,
            status = EpisodeStatus.ACTIVE,
            notes = "",
            createdAtEpochMinutes = now - 120,
            updatedAtEpochMinutes = now
        )
        val vomiting = defaultVomitRecord().copy(
            id = "vomit-report",
            episodeId = episode.id,
            subtitle = "Once • Food",
            occurredAtEpochMinutes = now - 30
        )
        val appetite = defaultAppetiteRecord().copy(
            id = "appetite-report",
            episodeId = episode.id,
            subtitle = "Ate a little",
            occurredAtEpochMinutes = now
        )

        val report = buildReportViewState(
            petProfile = defaultPetProfile(),
            careRecords = listOf(vomiting, appetite),
            medicationRecords = emptyList(),
            episodes = listOf(episode)
        ).preview

        assertEquals("1 episode recorded", report.vomitingInsightLabel)
        assertEquals("Ate a little", report.appetiteInsightLabel)
        assertTrue("Vomiting: Once" in report.symptoms)
        assertTrue("Appetite: Ate a little" in report.symptoms)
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
    fun homeDashboardMapsPetDetailsAndThreeStatusItems() {
        val state = buildHomeViewState(
            petProfile = defaultPetProfile(),
            careRecords = emptyList(),
            medicationRecords = emptyList(),
            episodes = emptyList()
        )

        assertEquals(defaultPetProfile().sex.displayLabel(), state.selectedPet?.genderLabel)
        assertEquals(3, state.dashboardSummary.size)
        assertEquals("No active episodes", state.dashboardSummary.first().text)
        assertTrue(state.smartSummary.footer?.contains("great job caring") == true)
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
    fun profileBirthDateParserSupportsFullAndAbbreviatedMonthLabels() {
        val fullMonth = parseDisplayDateLabel("April 3, 2022")
        val abbreviatedMonth = parseDisplayDateLabel("Apr 03, 2022")

        assertEquals(fullMonth, abbreviatedMonth)
        assertEquals("April 3, 2022", formatDisplayDateLabel(requireNotNull(abbreviatedMonth)))
    }

    @Test
    fun quietHoursSupportAnyValidHourAndMinute() {
        assertEquals(TimeParts(22, 37), parseDisplayTimeLabel("22:37"))
        assertEquals("06:05", formatDisplayTimeLabel(6, 5))
        assertNull(parseDisplayTimeLabel("24:00"))
    }

    @Test
    fun breedOptionsFollowSelectedSpeciesAndAllowAUsefulDefault() {
        assertEquals("Mixed breed", defaultBreed(PetSpecies.DOG))
        assertTrue("Golden Retriever" in petBreedOptions(PetSpecies.DOG))
        assertEquals("Domestic Shorthair", defaultBreed(PetSpecies.CAT))
        assertTrue("Maine Coon" in petBreedOptions(PetSpecies.CAT))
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

        assertTrue(pdf.fileName.endsWith("-report.pdf"))
        assertEquals("application/pdf", pdf.mimeType)
        assertTrue(header.startsWith("%PDF-1.4"))
        assertTrue(body.contains("CareLog Pets"))
        assertTrue(body.contains(report.title))
        assertTrue(body.contains("Owner-recorded observations"))
        assertTrue(body.contains("Page 1 of"))
        assertTrue(body.contains("xref"))
        assertTrue(body.contains("%%EOF"))
    }

    @Test
    fun detailedReportDoesNotTruncateEpisodeRecords() {
        val now = currentEpochMinutes()
        val episode = Episode(
            id = "episode-long-report",
            title = "Digestive monitoring",
            startEpochMinutes = now - 20_000,
            endEpochMinutes = null,
            status = EpisodeStatus.ACTIVE,
            notes = "Monitor appetite and hydration.",
            createdAtEpochMinutes = now - 20_000,
            updatedAtEpochMinutes = now
        )
        val symptoms = (1..12).map { index ->
            defaultSymptomRecord().copy(
                id = "symptom-$index",
                subtitle = "Observation $index • Severity: Medium",
                note = "Detailed observation note $index with enough text to exercise report wrapping.",
                occurredAtEpochMinutes = now - (12 - index) * 180L,
                episodeId = episode.id
            )
        }
        val medications = (1..6).map { index ->
            defaultMedicationRecord().copy(
                id = "medication-$index",
                occurredAtEpochMinutes = now - (6 - index) * 240L,
                dateTime = formatDisplayDateTimeLabel(now - (6 - index) * 240L),
                episodeId = episode.id,
                note = "Dose note $index"
            )
        }
        val allCareRecords = symptoms + medications.map { it.toCareRecord() }

        val report = buildReportViewState(
            petProfile = defaultPetProfile(),
            careRecords = allCareRecords,
            medicationRecords = medications,
            episodes = listOf(episode)
        ).preview

        assertEquals(allCareRecords.size, report.timeline.sumOf { it.items.size })
        assertEquals(12, report.observations.single { it.typeLabel == "Symptom" }.recordedValues.size)
        assertEquals(6, report.medications.single().administrations.size)
        assertEquals(allCareRecords.size, report.notes.size)

        val pdfBody = SimplePdfGenerator().generate(report).bytes.decodeToString()
        val pageCount = Regex("/Type /Page ").findAll(pdfBody).count()
        assertTrue(pageCount > 5)
        assertTrue(pdfBody.contains("Observation 12"))
        assertTrue(pdfBody.contains("Detailed observation note 12"))
        assertTrue(pdfBody.contains("Page $pageCount of $pageCount"))
    }
}
