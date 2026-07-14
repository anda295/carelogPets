package co.betafocus.carelog.pets

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SharedCommonTest {

    @Test
    fun example() {
        assertEquals(3, 1 + 2)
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
