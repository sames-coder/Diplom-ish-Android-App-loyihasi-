package dev.samandar.uzpostCourier.presentation.delivery.Delivery_screen

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.location.LocationServices
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import dev.samandar.uzpostCourier.presentation.delivery.cameraScreen.PremiumCameraScreen
import dev.samandar.uzpostCourier.presentation.delivery.components.DeliveryHeader
import dev.samandar.uzpostCourier.presentation.delivery.components.ReceiverCard
import dev.samandar.uzpostCourier.presentation.delivery.components.SafeDropInstruction
import dev.samandar.uzpostCourier.presentation.delivery.viewmodel.DeliveryState
import dev.samandar.uzpostCourier.presentation.delivery.viewmodel.DeliveryViewModel
import kotlinx.coroutines.delay

// 🔥 UzPost Premium Design System
val UzPostBlue = Color(0xFF1E3A8A)
val SafeDropTeal = Color(0xFF0D9488)
val TextMuted = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryActionScreen(
    trackCode: String,
    onBackClick: () -> Unit,
    onSuccessFinish: () -> Unit,
    viewModel: DeliveryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var currentView by remember { mutableStateOf(DeliveryView.DETAILS) }

    LaunchedEffect(trackCode) { viewModel.loadParcelDetails(trackCode) }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            Toast.makeText(context, "Muvaffaqiyatli yakunlandi!", Toast.LENGTH_SHORT).show()
            onSuccessFinish()
        }
    }


    var showResultDialog by remember { mutableStateOf(false) }

    val isSuccess = state.isSuccess
    val error = state.error

    if (isSuccess || error != null) {
        showResultDialog = true
    }

    LaunchedEffect(state.isSuccess, state.error) {
        if (state.isSuccess || state.error != null) {
            showResultDialog = true
        }
    }

    if (showResultDialog) {
        VerificationResultDialog(
            isSuccess = state.isSuccess,
            errorMessage = state.error,
            onDismiss = {
                // ❌ Xato bo'lsa yoki kuryer o'zi ekranni chetiga bossa ishlaydi
                viewModel.clearDeliveryState()
                showResultDialog = false
                currentView = DeliveryView.DETAILS
            },
            onAutoDismiss = {
                // ✅ Muvaffaqiyatli bo'lib, taymer tugaganda yoki kuryer o'zi "Davom etish"ni bosganda ishlaydi
                viewModel.clearDeliveryState()
                showResultDialog = false
                onSuccessFinish() // Asosiy ekranga qaytaradi
            }
        )
    }


    // Xatoliklarni ko'rsatish
    LaunchedEffect(state.error) {
        state.error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }

    // Ruxsatlarni tekshirish va tegishli oynani ochish
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] == true
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

        if (cameraGranted) {
            val isSafeDrop = state.parcel?.isSafeDropAllowed == true
            currentView = if (isSafeDrop) DeliveryView.CAMERA else DeliveryView.SCANNER
        } else {
            Toast.makeText(context, "Kamera ruxsati zarur!", Toast.LENGTH_SHORT).show()
        }
    }

    // 🔥 Orqaga tugmasini boshqarish
    BackHandler(currentView != DeliveryView.DETAILS) {
        currentView = DeliveryView.DETAILS
    }

    AnimatedContent(
        targetState = currentView,
        label = "ScreenTransition",
        transitionSpec = { fadeIn() togetherWith fadeOut() }
    ) { viewType ->
        when (viewType) {
            DeliveryView.CAMERA -> {
                PremiumCameraScreen(
                    trackCode = trackCode,
                    isUploading = state.isUploading,
                    onClose = { currentView = DeliveryView.DETAILS },
                    onCapture = { uri ->
                        getCurrentLocation(context) { lat, lng ->
                            viewModel.completeSafeDrop(trackCode, uri, lat, lng)
                        }
                    }
                )
            }

            DeliveryView.SCANNER -> {
                // 🔥 PREMIUM SKANER (Standard jo'natmalar uchun)
                PremiumScannerScreen(
                    onClose = { currentView = DeliveryView.DETAILS },
                    onDetected = { scannedId ->
                        viewModel.verifyAndCompleteStandardDelivery(trackCode, scannedId)
                    }
                )
            }

            DeliveryView.DETAILS -> {
                DetailsContent(
                    state = state,
                    trackCode = trackCode,
                    onBackClick = onBackClick,
                    onActionClick = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.CAMERA,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    }
                )
            }
        }
    }
}

/**
 * 🔥 DETAILS CONTENT (Kod toza bo'lishi uchun alohida funksiya)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailsContent(
    state: DeliveryState,
    trackCode: String,
    onBackClick: () -> Unit,
    onActionClick: () -> Unit,
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Topshirish tafsiloti",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = Color(0xFF0F172A))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF1F5F9)
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = UzPostBlue)
            }
        } else {
            state.parcel?.let { parcel ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    DeliveryHeader(trackCode, parcel.isSafeDropAllowed)

                    Column(modifier = Modifier.padding(16.dp)) {
                        ReceiverCard(
                            name = parcel.receiverName,
                            phone = parcel.receiverPhone,
                            address = parcel.receiverAddress,
                            lat = parcel.receiverLat ?: 0.0,
                            lng = parcel.receiverLng ?: 0.0,
                            onCall = {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_DIAL,
                                        Uri.parse("tel:${parcel.receiverPhone}")
                                    )
                                )
                            }
                        )

                        Spacer(Modifier.height(24.dp))

                        if (parcel.isSafeDropAllowed) {
                            SafeDropInstruction(parcel.safeDropInstruction ?: "Ko'rsatma yo'q")
                        }

                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(Modifier.height(40.dp))

                        MainDeliveryButton(
                            isSafeDrop = parcel.isSafeDropAllowed,
                            isLoading = state.isUploading,
                            onClick = onActionClick
                        )
                    }
                }
            }
        }
    }
}

// Holatlar uchun enum
enum class DeliveryView { DETAILS, CAMERA, SCANNER }


@Composable
private fun MainDeliveryButton(
    isSafeDrop: Boolean,
    isLoading: Boolean, // 🔥 Bu parametr qo'shildi
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = !isLoading, // Yuklanayotgan vaqtda tugma bosilmaydi
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        // .bounceClick { } // Agar bounceClick extensioningiz bo'lsa qoldiring
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSafeDrop) SafeDropTeal else UzPostBlue,
            contentColor = Color.White,
            disabledContainerColor = Color.Gray // Yuklanishda tugma rangi o'zgaradi
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
    ) {
        if (isLoading) {
            // 🔥 Yuklanish vaqtida aylanuvchi indikator chiqadi
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 3.dp
            )
        } else {
            // 🔥 SafeDrop bo'lsa Kamera, Standard bo'lsa Skaner ikonasi
            Icon(
                imageVector = if (isSafeDrop) Icons.Outlined.CameraAlt else Icons.Outlined.QrCodeScanner,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = if (isSafeDrop) "SAFEDROP: RASMGA OLISH" else "QR-KODNI SKANERLASH",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

// =====================================================================
// LOKATSIYANI OLISH
// =====================================================================
@SuppressLint("MissingPermission")
private fun getCurrentLocation(context: Context, onLocationResult: (Double, Double) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fusedLocationClient.getCurrentLocation(
        com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
        null
    )
        .addOnSuccessListener { location ->
            if (location != null) onLocationResult(location.latitude, location.longitude)
            else onLocationResult(41.311081, 69.240562) // Fallback: Toshkent
        }
        .addOnFailureListener { onLocationResult(41.311081, 69.240562) }
}


@androidx.annotation.OptIn(ExperimentalGetImage::class)
@OptIn(ExperimentalGetImage::class)
@Composable
fun PremiumScannerScreen(
    onClose: () -> Unit,
    onDetected: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    // 🔥 Qayta-qayta skanerlashni oldini olish uchun flag
    var isDetected by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val executor = ContextCompat.getMainExecutor(ctx)

                // 1. ML Kit Skanerni yaratish
                val scanner = BarcodeScanning.getClient()

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    // 2. Preview (Kamera ko'rinishi)
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    // 3. ImageAnalysis (Kadrni tahlil qilish)
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    imageAnalysis.setAnalyzer(executor) { imageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage != null && !isDetected) {
                            val image = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )

                            scanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    for (barcode in barcodes) {
                                        barcode.rawValue?.let { qrValue ->
                                            isDetected = true

                                            // ✅ Vibratsiya berish (Kuryerga signal)
                                            vibratePhone(context)

                                            // ✅ Natijani yuborish
                                            onDetected(qrValue)
                                        }
                                    }
                                }
                                .addOnCompleteListener {
                                    // 🔥 MUHIM: Kadrni har doim yopish kerak, aks holda kamera qotib qoladi
                                    imageProxy.close()
                                }
                        } else {
                            imageProxy.close()
                        }
                    }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, executor)
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // 🎨 Biz chizgan chiroyli ramka (Overlay)
        ScannerOverlay(Modifier.fillMaxSize())

        // ❌ Yopish tugmasi
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}


private fun vibratePhone(context: Context) {
    try {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) { // Qurilmada vibrator borligini tekshirish
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        150,
                        VibrationEffect.DEFAULT_AMPLITUDE
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(150)
            }
        }
    } catch (e: Exception) {
        // Vibratsiya ishlamasa ham ilova crash bermaydi
        e.printStackTrace()
    }
}

@Composable
fun ScannerOverlay(modifier: Modifier = Modifier) {
    // UzPost dizayn ranglari
    val strokeColor = Color.White
    val overlayColor = Color.Black.copy(alpha = 0.6f)
    val strokeWidth = 4.dp
    val cornerLength = 40.dp
    val scannerSize = 260.dp // Skanerlash ramkasi o'lchami

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val scannerSizePx = scannerSize.toPx()

            // Markazni hisoblaym/iz
            val left = (canvasWidth - scannerSizePx) / 2
            val top = (canvasHeight - scannerSizePx) / 2
            val right = left + scannerSizePx
            val bottom = top + scannerSizePx

            // 1. Atrofni qora xiralashgan (overlay) bilan bo'yaymiz
            // BlendMode.Clear yordamida o'rtasini "teshib" qo'yamiz
            with(drawContext.canvas.nativeCanvas) {
                val checkPoint = saveLayer(null, null)

                // Butun ekranni bo'yash
                drawRect(color = overlayColor)

                // O'rtadagi kvadratni kesib tashlash (Clear)
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(left, top),
                    size = Size(scannerSizePx, scannerSizePx),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    blendMode = BlendMode.Clear
                )

                restoreToCount(checkPoint)
            }

            // 2. Burchaklardagi chiziqlarni chizamiz (L-shape chiziqlar)
            val strokePx = strokeWidth.toPx()
            val cornerPx = cornerLength.toPx()
            val radius = 20.dp.toPx()

            // Yuqori-Chap
            drawScopeCorner(left, top, cornerPx, strokePx, isTop = true, isLeft = true)
            // Yuqori-O'ng
            drawScopeCorner(right, top, cornerPx, strokePx, isTop = true, isLeft = false)
            // Pastki-Chap
            drawScopeCorner(left, bottom, cornerPx, strokePx, isTop = false, isLeft = true)
            // Pastki-O'ng
            drawScopeCorner(right, bottom, cornerPx, strokePx, isTop = false, isLeft = false)
        }
    }
}

// Burchaklarni chizish uchun yordamchi funksiya
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawScopeCorner(
    x: Float,
    y: Float,
    length: Float,
    stroke: Float,
    isTop: Boolean,
    isLeft: Boolean,
) {
    val horizontalLength = if (isLeft) length else -length
    val verticalLength = if (isTop) length else -length

    // Gorizontal chiziq
    drawLine(
        color = Color.White,
        start = Offset(x, y),
        end = Offset(x + horizontalLength, y),
        strokeWidth = stroke
    )
    // Vertikal chiziq
    drawLine(
        color = Color.White,
        start = Offset(x, y),
        end = Offset(x, y + verticalLength),
        strokeWidth = stroke
    )
}


@Composable
fun VerificationResultDialog(
    isSuccess: Boolean,
    errorMessage: String? = null,
    onDismiss: () -> Unit,      // Xato bo'lganda yoki kuryer o'zi yopganda
    onAutoDismiss: () -> Unit,   // Muvaffaqiyatli bo'lib, taymer tugaganda
) {
    // 1. 🔥 Taktil sezgi (Haptics) uchun
    val view = LocalView.current

    // 2. 🔥 Animatsiya holatini boshqarish
    var startAnimation by remember { mutableStateOf(false) }

    // 3. 🔥 HYBRID LOGIC: Avto-yopilish va Vibratsiya mantiqi
    LaunchedEffect(isSuccess) {
        startAnimation = true
        if (isSuccess) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
            // Kuryer xabarni o'qib, posilkani bergunicha 2.5 soniya kutamiz
            delay(2500)
            // Ortiqcha tugma bosilmasligi uchun silliq o'zi yopiladi
            onAutoDismiss()
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.REJECT)
            // Xatolik bo'lsa taymer yo'q, kuryer o'zi yopishi shart!
        }
    }

    // 4. 🔥 Bouncy (Sakrovchi) animatsiya qoidalari
    val iconScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "icon_scale"
    )

    // 5. 🔥 Silliq yorishish (Fade in) animatsiyasi
    val contentAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "content_alpha"
    )

    // Modern va ko'zga yoqimli ranglar palitrasi
    val primaryColor = if (isSuccess) Color(0xFF10B981) else Color(0xFFEF4444)
    val bgColor = if (isSuccess) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
    val textColor = Color(0xFF0F172A)
    val subtitleColor = Color(0xFF64748B)

    Dialog(
        onDismissRequest = onDismiss, // Ekranning chetiga bossa yopiladi
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // Ekranning yonlarida chiroyli bo'shliq qoldirish uchun Box ishlatamiz
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp), // Premium margin
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(32.dp), // Apple-style silliq burchaklar
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(contentAlpha), // Butun dialog sekin yorishadi
                elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(
                        top = 36.dp,
                        bottom = 24.dp,
                        start = 24.dp,
                        end = 24.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 💎 Markaziy Ikonka (Sakrab chiqadi)
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .scale(iconScale) // 🔥 Sakrash effekti shu yerda
                            .background(color = bgColor, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = primaryColor
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 📝 Sarlavha
                    Text(
                        text = if (isSuccess) "Muvaffaqiyatli!" else "Xatolik",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = textColor,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 📝 Tasvir matni (Line height kattalashtirildi, o'qish oson bo'lishi uchun)
                    Text(
                        text = if (isSuccess)
                            "Posilka o'z egasiga muvaffaqiyatli topshirildi va tizimda tasdiqlandi."
                        else errorMessage
                            ?: "Bu QR-kod ushbu posilkaga tegishli emas. Iltimos, qayta urinib ko'ring.",
                        textAlign = TextAlign.Center,
                        fontSize = 15.sp,
                        color = subtitleColor,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // 🔘 Dinamik Tugma
                    Button(
                        onClick = {
                            // Kuryer kutgisi kelmasa yoki xatolik bo'lsa ishlaydi
                            if (isSuccess) onAutoDismiss() else onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp), // Barmoq uchun qulay o'lcham
                        colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (isSuccess) "Davom etish" else "Qaytish",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
