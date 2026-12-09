package dev.samandar.uzpost.order.presentation.view

import android.content.Intent
import android.net.Uri
import android.util.Base64
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.OrderStatus
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.order.view.components.OrderStatusTimeline
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.order.viewmodel.OrderDetailsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// 🔥 Premium FinTech Ranglar Palitrasi
private val UzPostPrimaryBlue = Color(0xFF1E3A8A)
private val SuccessGreen = Color(0xFF059669)
private val BackgroundGray = Color(0xFFF8FAFC)
private val CardBorderColor = Color(0xFFE2E8F0)
private val SurfaceGray = Color(0xFFF1F5F9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailsScreen(
    onBackClick: () -> Unit,
    viewModel: OrderDetailsViewModel = hiltViewModel()
) {
    var fullScreenImageData by remember { mutableStateOf<Any?>(null) }
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val isSafeDropDelivered = state.currentStatus == OrderStatus.DELIVERED_SAFE_DROP

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Jo'natma tafsilotlari", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E293B)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Orqaga"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundGray)
            )
        },
        containerColor = BackgroundGray
    ) { paddingValues ->

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = UzPostPrimaryBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // 🔥 1. DINAMIK STATUS BANNERI
                DynamicStatusBanner(
                    trackCode = state.trackCode,
                    status = state.currentStatus
                )

                Spacer(modifier = Modifier.height(28.dp))

                // 🔥 2. AQLLI YETKAZISH (SAFE DROP) HISOBOTI
                AnimatedVisibility(
                    visible = isSafeDropDelivered && state.safeDropInfo != null,
                    enter = fadeIn() + expandVertically()
                ) {
                    Column {
                        SectionTitleWithIcon(
                            title = "SafeDrop xizmati",
                            icon = Icons.Outlined.Security,
                            iconTint = UzPostPrimaryBlue
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val imageData = remember(state.safeDropInfo?.proofImageUrl) {
                            state.safeDropInfo?.proofImageUrl?.decodeBase64ToImage()
                        }

                        PremiumCourierReportCard(
                            instruction = state.safeDropInfo?.instruction,
                            imageData = imageData,
                            timestamp = state.safeDropInfo?.droppedAtTimestamp,
                            onMapClick = {
                                val lat = state.safeDropInfo?.dropLatitude ?: 41.2995
                                val lng = state.safeDropInfo?.dropLongitude ?: 69.2401
                                val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(UzPost+SafeDrop)")
                                val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                if (mapIntent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(mapIntent)
                                } else {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=$lat,$lng")))
                                }
                            },
                            onImageClick = {
                                fullScreenImageData = imageData ?: state.safeDropInfo?.proofImageUrl
                            }
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }

                // 🔥 3. XRONOLOGIYA (Timeline)
                SectionTitle(if (isSafeDropDelivered) "Harakatlar tarixi" else "Kuzatuv jarayoni")
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, CardBorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(24.dp)) {
                        OrderStatusTimeline(history = state.statusHistory)
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        // Full Screen Image Dialog
        if (fullScreenImageData != null) {
            FullScreenImageDialog(
                onDismiss = { fullScreenImageData = null },
                imageData = fullScreenImageData!!
            )
        }
    }
}

// =====================================================================
// YORDAMCHI UI KOMPONENTLARI (PREMIUM)
// =====================================================================

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFF1E293B),
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
fun SectionTitleWithIcon(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconTint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E293B))
    }
}

@Composable
fun PremiumCourierReportCard(
    instruction: String?,
    imageData: Any?,
    timestamp: Long?,
    onMapClick: () -> Unit,
    onImageClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            // Vaqt va Holat indikatori
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(UzPostPrimaryBlue.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(UzPostPrimaryBlue))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Xavfsiz joyda qoldirildi", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = UzPostPrimaryBlue)
                }

                if (timestamp != null && timestamp > 0L) {
                    val dateString = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(timestamp))
                    Text(dateString, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Kuryer izohi (Agar mijoz ko'rsatma yozgan yoki kuryer izoh qoldirgan bo'lsa)
            if (!instruction.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceGray)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FormatQuote,
                        contentDescription = null,
                        tint = UzPostPrimaryBlue.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = instruction,
                        fontSize = 14.sp,
                        color = Color(0xFF334155),
                        fontWeight = FontWeight.Medium,
                        lineHeight = 22.sp
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Rasm va Xarita harakatlari
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Kuryer yuklagan rasm
                AsyncImage(
                    model = imageData,
                    contentDescription = "Safe Drop Proof",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, CardBorderColor, RoundedCornerShape(16.dp))
                        .clickable { onImageClick() },
                    placeholder = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery),
                    error = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_report_image)
                )

                // Lokatsiya tugmasi
                OutlinedButton(
                    onClick = onMapClick,
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = UzPostPrimaryBlue,
                        containerColor = Color.White
                    ),
                    border = BorderStroke(1.5.dp, UzPostPrimaryBlue.copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Outlined.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Xaritada joylashuv", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DynamicStatusBanner(trackCode: String, status: OrderStatus) {
    val isSafeDrop = status == OrderStatus.DELIVERED_SAFE_DROP
    val isDelivered = status == OrderStatus.DELIVERED_SAFE_DROP || status.name.contains("DELIVERED")

    // Aqlli yetkazish uchun maxsus ranglar
    val bgColor = when {
        isSafeDrop -> UzPostPrimaryBlue.copy(alpha = 0.08f)
        isDelivered -> SuccessGreen.copy(alpha = 0.08f)
        else -> UzPostPrimaryBlue.copy(alpha = 0.05f)
    }
    val contentColor = when {
        isSafeDrop -> UzPostPrimaryBlue
        isDelivered -> SuccessGreen
        else -> UzPostPrimaryBlue
    }
    val iconBgColor = contentColor.copy(alpha = 0.15f)

    val icon = when {
        isSafeDrop -> Icons.Outlined.Security
        isDelivered -> Icons.Outlined.CheckCircle
        else -> Icons.Outlined.LocalShipping
    }

    val statusText = when {
        isSafeDrop -> "SafeDrop xizmati orqali qoldirildi"
        isDelivered -> "Muvaffaqiyatli yetkazildi"
        else -> "Jo'natma yo'lda"
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(30.dp))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(text = "Trek-kod: $trackCode", fontSize = 13.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = statusText, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = contentColor, lineHeight = 22.sp)
            }
        }
    }
}

@Composable
fun FullScreenImageDialog(imageData: Any, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
                .clickable { onDismiss() }
        ) {
            AsyncImage(
                model = imageData,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                contentScale = ContentScale.Fit
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 24.dp)
                    .size(48.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(Icons.Outlined.Close, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
    }
}

fun String.decodeBase64ToImage(): Any {
    return if (this.startsWith("data:image")) {
        try {
            val base64String = this.substringAfter("base64,")
            Base64.decode(base64String, Base64.DEFAULT)
        } catch (e: Exception) {
            this
        }
    } else {
        this
    }
}