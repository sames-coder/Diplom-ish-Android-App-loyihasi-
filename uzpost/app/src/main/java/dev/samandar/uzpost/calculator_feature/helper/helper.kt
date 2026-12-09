package dev.samandar.uzpost.calculator_feature.helper


import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import dev.samandar.uzpost.calculator_feature.screen.ArMeasureScreen
import dev.samandar.uzpost.ui.theme.NeutralText
import dev.samandar.uzpost.ui.theme.UzPostBlueMid

/**
 * Wraps ArMeasureScreen with camera permission handling.
 * Call this composable from NavGraph instead of ArMeasureScreen directly.
 */
@Composable
fun ArMeasureScreenWithPermission(
    onBack       : () -> Unit,
    onMeasureDone: (Float, Float, Float) -> Unit
) {
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var showRationale by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (!granted) showRationale = true
    }

    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (showRationale) {
        AlertDialog(
            onDismissRequest = onBack,
            title   = { Text("Kamera ruxsati kerak", color = NeutralText) },
            text    = { Text("AR o'lchov funksiyasi uchun kameraga ruxsat bering.") },
            confirmButton = {
                TextButton(onClick = {
                    showRationale = false
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }) { Text("Ruxsat berish", color = UzPostBlueMid) }
            },
            dismissButton = {
                TextButton(onClick = onBack) { Text("Bekor qilish") }
            }
        )
        return
    }

    if (permissionGranted) {
        ArMeasureScreen(
            onBack        = onBack,
            onMeasureDone = onMeasureDone
        )
    }
}