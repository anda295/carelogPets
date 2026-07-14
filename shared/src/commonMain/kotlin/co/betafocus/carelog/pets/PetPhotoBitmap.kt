package co.betafocus.carelog.pets

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

@Composable
expect fun rememberPetPhotoBitmap(photoPath: String): ImageBitmap?
