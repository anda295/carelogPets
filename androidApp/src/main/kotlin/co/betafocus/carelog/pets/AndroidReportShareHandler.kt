package co.betafocus.carelog.pets

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

class AndroidReportShareHandler(
    private val activity: MainActivity
) : ReportShareHandler {
    private val shareReportUseCase = ShareReportUseCase()

    override fun sharePdf(report: ReportModel) {
        val pdfFile = writeReportFile(shareReportUseCase.buildPdf(report))
        val uri = pdfFile.toContentUri()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        activity.startActivity(Intent.createChooser(intent, "Share PDF"))
    }

    override fun shareText(report: ReportModel) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareReportUseCase.buildText(report))
        }
        activity.startActivity(Intent.createChooser(intent, "Share Text"))
    }

    override fun printReport(report: ReportModel) {
        val pdfFile = writeReportFile(shareReportUseCase.buildPdf(report))
        val printManager = activity.getSystemService(PrintManager::class.java)
        printManager?.print(
            report.title,
            FilePrintDocumentAdapter(pdfFile),
            PrintAttributes.Builder().build()
        )
    }

    private fun writeReportFile(reportFile: GeneratedReportFile): File {
        val reportsDir = File(activity.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, reportFile.fileName)
        FileOutputStream(file).use { output ->
            output.write(reportFile.bytes)
        }
        return file
    }

    private fun File.toContentUri(): Uri =
        FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.fileprovider",
            this
        )
}

private class FilePrintDocumentAdapter(
    private val file: File
) : PrintDocumentAdapter() {
    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        callback.onLayoutFinished(
            PrintDocumentInfo.Builder(file.name)
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .build(),
            true
        )
    }

    override fun onWrite(
        pages: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        file.inputStream().use { input ->
            FileOutputStream(destination.fileDescriptor).use { output ->
                input.copyTo(output)
            }
        }
        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
    }
}
