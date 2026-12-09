package dev.samandar.uzpost.calculator_feature.screen

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.ar.core.Config
import com.google.ar.core.Plane
import com.google.ar.core.TrackingState
import dev.samandar.uzpost.calculator_feature.viewmodel.ArMeasureViewModel
import dev.samandar.uzpost.calculator_feature.viewmodel.ArTapStep
import dev.samandar.uzpost.ui.theme.*
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.math.Position
import io.github.sceneview.node.SphereNode
import kotlinx.coroutines.delay

@Composable
fun ArMeasureScreen(
    onBack        : () -> Unit,
    onMeasureDone : (lengthCm: Float, widthCm: Float, heightCm: Float) -> Unit,
    viewModel     : ArMeasureViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state   by viewModel.uiState.collectAsStateWithLifecycle()
    var sceneViewRef by remember { mutableStateOf<ARSceneView?>(null) }

    // Chiroqni boshqarish
    LaunchedEffect(state.isFlashlightOn) {
        sceneViewRef?.session?.let { session ->
            try {
                val config = session.config
                config.flashMode = if (state.isFlashlightOn) Config.FlashMode.TORCH else Config.FlashMode.OFF
                session.configure(config)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            Toast.makeText(context, state.errorMessage, Toast.LENGTH_SHORT).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory  = { ctx ->
                ARSceneView(ctx).apply {
                    sceneViewRef = this

                    configureSession { session, config ->
                        config.depthMode = Config.DepthMode.AUTOMATIC
                        config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL
                        config.focusMode = Config.FocusMode.AUTO
                        config.flashMode = Config.FlashMode.OFF
                    }

                    onSessionUpdated = { _, frame ->
                        val hasPlane = frame.getUpdatedTrackables(Plane::class.java).any {
                            it.trackingState == TrackingState.TRACKING
                        }
                        if (hasPlane) viewModel.onPlaneDetected()
                    }

                    // Ekranga bosish orqali 4 ta nuqtani belgilash
                    setOnTouchListener { view, event ->
                        if (event.action == android.view.MotionEvent.ACTION_UP && state.step != ArTapStep.DONE) {
                            val arView = view as ARSceneView
                            val frame = arView.frame

                            val hitResult = frame?.hitTest(event.x, event.y)?.firstOrNull { hit ->
                                hit.trackable is Plane
                            }

                            hitResult?.let { hit ->
                                val pose = hit.hitPose
                                viewModel.onTapPoint(pose.tx(), pose.ty(), pose.tz())
                                placeMarker(arView, hit) // Qizil sharcha qo'yish
                            }
                        }
                        true
                    }
                }
            }
        )

        AnimatedVisibility(
            visible = state.step == ArTapStep.WAITING_SURFACE,
            enter   = fadeIn(), exit = fadeOut()
        ) {
            ScanDotOverlay()
        }

        ArTopBar(
            onBack = onBack,
            isFlashlightOn = state.isFlashlightOn,
            onToggleFlashlight = viewModel::toggleFlashlight
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp)
        ) {
            when (state.step) {
                ArTapStep.WAITING_SURFACE -> ScanSurfacePrompt()
                ArTapStep.TAP_BASE_1 -> TapPrompt("1", "1-burchak", "Qutining birinchi pastki burchagini bosing")
                ArTapStep.TAP_BASE_2 -> TapPrompt("2", "Uzunligi", "Qutining shu qirrasi bo'ylab 2-burchagini bosing")
                ArTapStep.TAP_BASE_3 -> TapPrompt("3", "Kengligi", "Qutining yon tomonini bosing")
                ArTapStep.TAP_HEIGHT -> TapPrompt("4", "Balandligi", "Qutining eng tepa qismiga bosing")
                ArTapStep.DONE -> DonePanel(
                    lengthCm = state.lengthCm, widthCm = state.widthCm, heightCm = state.heightCm,
                    onReset = {
                        viewModel.reset()
                        sceneViewRef?.let { sv ->
                            sv.childNodes.filterIsInstance<AnchorNode>().forEach { sv.removeChildNode(it) }
                        }
                    },
                    onConfirm = {
                        if (state.isFlashlightOn) viewModel.toggleFlashlight()
                        val l = state.lengthCm ?: return@DonePanel
                        val w = state.widthCm ?: return@DonePanel
                        val h = state.heightCm ?: return@DonePanel
                        onMeasureDone(l, w, h)
                    }
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Marker (Qizil shar) qo'yish
// ═══════════════════════════════════════════════════════════════════════════════
private fun placeMarker(sceneView: ARSceneView, hit: com.google.ar.core.HitResult) {
    val anchorNode = AnchorNode(engine = sceneView.engine, anchor = hit.createAnchor())
    val sphereNode = SphereNode(
        engine = sceneView.engine,
        radius = 0.015f, // ~1.5 cm shar
        materialInstance = sceneView.materialLoader.createColorInstance(
            color = androidx.compose.ui.graphics.Color(1f, 0.2f, 0.2f, 1f),
            metallic = 0.3f, roughness = 0.4f, reflectance = 0.5f
        )
    )
    sphereNode.position = Position(0f, 0f, 0f)
    anchorNode.addChildNode(sphereNode)
    sceneView.addChildNode(anchorNode)
}

// ═══════════════════════════════════════════════════════════════════════════════
// UI Qismlari
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun ArTopBar(onBack: () -> Unit, isFlashlightOn: Boolean, onToggleFlashlight: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)).align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Orqaga", tint = Color.White)
        }
        Text("AR O'lchov", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Center))
        IconButton(
            onClick = onToggleFlashlight,
            modifier = Modifier.clip(CircleShape).background(if (isFlashlightOn) UzPostBlueMid else Color.Black.copy(alpha = 0.45f)).align(Alignment.CenterEnd)
        ) {
            Icon(imageVector = if (isFlashlightOn) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff, contentDescription = "Chiroq", tint = Color.White)
        }
    }
}

@Composable
private fun ScanSurfacePrompt() {
    Surface(shape = RoundedCornerShape(20.dp), color = Color.Black.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.ScreenRotation, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
            Text("Yuzani skaner qiling", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("Telefonni sekin harakat qilib, gorizontal sirtni toping", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun TapPrompt(stepNumber: String, title: String, subtitle: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = Color.Black.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(UzPostBlueMid), contentAlignment = Alignment.Center) {
                Text(stepNumber, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DonePanel(lengthCm: Float?, widthCm: Float?, heightCm: Float?, onReset: () -> Unit, onConfirm: () -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = NeutralWhite, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("O'lchov natijalari", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NeutralText)
            Spacer(Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DimensionChip("Uzunlik", lengthCm, Modifier.weight(1f))
                DimensionChip("Kenglik", widthCm, Modifier.weight(1f))
                DimensionChip("Balandlik", heightCm, Modifier.weight(1f))
            }

            if (lengthCm != null && widthCm != null && heightCm != null) {
                val volGram = ((lengthCm * widthCm * heightCm) / 5_000f * 1000).toInt()
                Spacer(Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = UzPostBlueLight, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Hajmiy vazn:", fontSize = 13.sp, color = NeutralText)
                        Text("$volGram gr", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = UzPostBlueMid)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, NeutralBorder)) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = NeutralText)
                    Spacer(Modifier.width(6.dp))
                    Text("Qayta", fontSize = 13.sp, color = NeutralText)
                }
                Button(onClick = onConfirm, modifier = Modifier.weight(2f).height(48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = UzPostBlueMid, contentColor = Color.White)) {
                    Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tasdiqlash", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun DimensionChip(label: String, valueCm: Float?, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(10.dp), color = NeutralBackground, modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 10.sp, color = NeutralTextSub)
            Spacer(Modifier.height(4.dp))
            Text(text = "${valueCm?.let { "%.1f".format(it) } ?: "--"} cm", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = NeutralText)
        }
    }
}

@Composable
private fun ScanDotOverlay() {
    var offset by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            offset = (offset + 1.5f) % 40f
        }
    }
    Canvas(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        val spacing = 40f
        val dotColor = Color.White.copy(alpha = 0.22f)
        var x = 0f
        while (x <= size.width) {
            var y = offset - spacing
            while (y <= size.height) {
                drawCircle(color = dotColor, radius = 2.5f, center = Offset(x, y))
                y += spacing
            }
            x += spacing
        }
    }
}