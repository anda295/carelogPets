package co.betafocus.carelog.pets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.posix.memcpy

@OptIn(BetaInteropApi::class)
@Composable
actual fun rememberPetPhotoBitmap(photoPath: String): ImageBitmap? =
    remember(photoPath) {
        if (photoPath.isBlank()) {
            null
        } else {
            runCatching {
                val url = NSURL.URLWithString(photoPath) ?: NSURL.fileURLWithPath(photoPath)
                val data = NSData.create(contentsOfURL = url) ?: return@runCatching null
                Image.makeFromEncoded(data.toByteArray()).toComposeImageBitmap()
            }.getOrNull()
        }
    }

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun NSData.toByteArray(): ByteArray {
    val byteArray = ByteArray(length.toInt())
    byteArray.usePinned { pinned ->
        memcpy(pinned.addressOf(0), bytes, length)
    }
    return byteArray
}
