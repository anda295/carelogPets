package co.betafocus.carelog.pets

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            AndroidApp()
        }
    }

    @Composable
    private fun AndroidApp() {
        var pendingPhotoCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }
        val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val callback = pendingPhotoCallback
            pendingPhotoCallback = null
            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                callback?.invoke(uri.toString())
            }
        }

        App(
            medicationRecordStore = AndroidMedicationRecordStore(this),
            careRecordStore = AndroidCareRecordStore(this),
            episodeStore = AndroidEpisodeStore(this),
            petStore = AndroidPetStore(this),
            appSettingsStore = AndroidAppSettingsStore(this),
            reportShareHandler = AndroidReportShareHandler(this),
            onPickPetPhoto = { onPhotoPicked ->
                pendingPhotoCallback = onPhotoPicked
                photoLauncher.launch(arrayOf("image/*"))
            }
        )
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
