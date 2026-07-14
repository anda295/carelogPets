package co.betafocus.carelog.pets

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIPrintInfo
import platform.UIKit.UIPrintInteractionController
import platform.UIKit.UIViewController

class IosReportShareHandler(
    private val viewControllerProvider: () -> UIViewController
) : ReportShareHandler {
    private val shareReportUseCase = ShareReportUseCase()

    override fun sharePdf(report: ReportModel) {
        val reportFile = shareReportUseCase.buildPdf(report)
        val url = writeTempFile(reportFile)
        presentActivitySheet(listOf(url))
    }

    override fun shareText(report: ReportModel) {
        presentActivitySheet(listOf(shareReportUseCase.buildText(report)))
    }

    override fun printReport(report: ReportModel) {
        val reportFile = shareReportUseCase.buildPdf(report)
        val url = writeTempFile(reportFile)
        val controller = UIPrintInteractionController.sharedPrintController()
        controller.printInfo = UIPrintInfo.printInfo().apply {
            jobName = report.title
        }
        controller.printingItem = url
        controller.presentAnimated(true, completionHandler = null)
    }

    private fun presentActivitySheet(items: List<Any>) {
        val controller = UIActivityViewController(
            activityItems = items,
            applicationActivities = null
        )
        viewControllerProvider().presentViewController(controller, animated = true, completion = null)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun writeTempFile(file: GeneratedReportFile): NSURL {
        val path = NSTemporaryDirectory().trimEnd('/') + "/" + file.fileName
        val url = NSURL.fileURLWithPath(path)
        val data = file.bytes.toNSData()
        NSFileManager.defaultManager.createFileAtPath(path, data, null)
        return url
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData =
    usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
    }
