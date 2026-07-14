package co.betafocus.carelog.pets

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.NSUUID
import platform.Foundation.writeToURL
import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.UIKit.UIImage
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleCancel
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleActionSheet
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIGraphicsBeginImageContextWithOptions
import platform.UIKit.UIGraphicsEndImageContext
import platform.UIKit.UIGraphicsGetImageFromCurrentImageContext
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import kotlin.math.max

@OptIn(ExperimentalForeignApi::class)
fun MainViewController(): UIViewController {
    lateinit var controller: UIViewController
    val reportShareHandler = IosReportShareHandler { controller }
    var pendingPhotoCallback: ((String) -> Unit)? = null
    var activePickerDelegate: NSObject? = null
    
    fun presentImagePicker(
        sourceType: UIImagePickerControllerSourceType,
        onPhotoPicked: (String) -> Unit
    ) {
        pendingPhotoCallback = onPhotoPicked
        val picker = UIImagePickerController()
        picker.sourceType = sourceType
        val delegate = object : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {
            override fun imagePickerController(
                picker: UIImagePickerController,
                didFinishPickingMediaWithInfo: Map<Any?, *>
            ) {
                val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
                val selectedUrl = image?.saveToTemporaryFileUrl()
                picker.dismissViewControllerAnimated(true) {
                    selectedUrl?.absoluteString?.let { path ->
                        pendingPhotoCallback?.invoke(path)
                    }
                    pendingPhotoCallback = null
                    activePickerDelegate = null
                }
            }

            override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                picker.dismissViewControllerAnimated(true) {
                    pendingPhotoCallback = null
                    activePickerDelegate = null
                }
            }
        }
        activePickerDelegate = delegate
        picker.delegate = delegate
        controller.presentViewController(picker, animated = true, completion = null)
    }
    
    fun launchPhotoPicker(onPhotoPicked: (String) -> Unit) {
        val actionSheet = UIAlertController.alertControllerWithTitle(
            title = "Add photo",
            message = "Choose a photo source",
            preferredStyle = UIAlertControllerStyleActionSheet
        )
        if (
            UIImagePickerController.isSourceTypeAvailable(
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
            )
        ) {
            actionSheet.addAction(
                UIAlertAction.actionWithTitle(
                    title = "Camera",
                    style = UIAlertActionStyleDefault
                ) { _: UIAlertAction? ->
                    presentImagePicker(
                        UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera,
                        onPhotoPicked
                    )
                }
            )
        }
        actionSheet.addAction(
            UIAlertAction.actionWithTitle(
                title = "Photo Library",
                style = UIAlertActionStyleDefault
            ) { _: UIAlertAction? ->
                presentImagePicker(
                    UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary,
                    onPhotoPicked
                )
            }
        )
        actionSheet.addAction(
            UIAlertAction.actionWithTitle(
                title = "Cancel",
                style = UIAlertActionStyleCancel,
                handler = null
            )
        )
        controller.presentViewController(actionSheet, animated = true, completion = null)
    }

    controller = ComposeUIViewController {
        App(
            medicationRecordStore = IosMedicationRecordStore(),
            careRecordStore = IosCareRecordStore(),
            episodeStore = IosEpisodeStore(),
            petStore = IosPetStore(),
            appSettingsStore = IosAppSettingsStore(),
            reportShareHandler = reportShareHandler,
            onPickPetPhoto = ::launchPhotoPicker,
            onPickEntryPhoto = ::launchPhotoPicker
        )
    }
    return controller
}

@OptIn(ExperimentalForeignApi::class)
private fun UIImage.saveToTemporaryFileUrl(): NSURL? {
    val preparedImage = resizedForUpload(maxDimension = 1600.0)
    val jpegData = UIImageJPEGRepresentation(preparedImage, 0.82) ?: UIImagePNGRepresentation(preparedImage) ?: return null
    val fileName = "carelog-photo-${NSUUID().UUIDString}.jpg"
    val path = NSTemporaryDirectory().trimEnd('/') + "/" + fileName
    val url = NSURL.fileURLWithPath(path)
    return if (jpegData.writeToURL(url, atomically = true)) url else null
}

@OptIn(ExperimentalForeignApi::class)
private fun UIImage.resizedForUpload(maxDimension: Double): UIImage {
    val imageWidth = size.useContents { width }
    val imageHeight = size.useContents { height }
    val longestSide = max(imageWidth, imageHeight)
    if (longestSide <= maxDimension) {
        return this
    }

    val scaleRatio = maxDimension / longestSide
    val targetWidth = imageWidth * scaleRatio
    val targetHeight = imageHeight * scaleRatio
    val targetSize = CGSizeMake(
        width = targetWidth,
        height = targetHeight
    )

    UIGraphicsBeginImageContextWithOptions(targetSize, false, 1.0)
    drawInRect(
        CGRectMake(
            x = 0.0,
            y = 0.0,
            width = targetWidth,
            height = targetHeight
        )
    )
    val resizedImage = UIGraphicsGetImageFromCurrentImageContext()
    UIGraphicsEndImageContext()
    return resizedImage ?: this
}
