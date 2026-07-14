package co.betafocus.carelog.pets

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberPetPhotoBitmap(photoPath: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(photoPath) {
        if (photoPath.isBlank()) {
            null
        } else {
            runCatching {
                context.contentResolver
                    .openInputStream(Uri.parse(photoPath))
                    ?.use(BitmapFactory::decodeStream)
                    ?.asImageBitmap()
            }.getOrNull()
        }
    }
}
