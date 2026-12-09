package dev.samandar.uzpost.smart_safe_drop_feature.presentation.screens

import android.location.Geocoder
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

// 🔥 1. UiSettings'ni tashqarida xotiraga (remember) olinadi (Memory Leak va Qotishning oldini oladi)
@Composable
fun rememberMapUiSettings(): MapUiSettings {
    return remember {
        MapUiSettings(
            zoomControlsEnabled = false,
            compassEnabled = false,
            myLocationButtonEnabled = true,
            mapToolbarEnabled = false, // Kuryerga keraksiz Google tugmalari olib tashlanadi
            tiltGesturesEnabled = false // 3D aylanishni o'chiramiz (tezlik uchun)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapPickerScreen(
    isSender: Boolean = true,
    onBackClick: () -> Unit,
    onLocationConfirmed: (addressText: String, lat: Double, lng: Double) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // 📍 Joriy Toshkent lokatsiyasi: 2026-yil
    val defaultLocation = remember { LatLng(41.311081, 69.240562) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 15f)
    }

    // 🔥 2. State'larni alohida saqlash (DerivedState bilan optimallashgan)
    var currentAddress by remember { mutableStateOf("Manzil qidirilmoqda...") }
    val mapUiSettings = rememberMapUiSettings()

    // Qotmaslik uchun isMoving ni bevosita if ichiga emas, DerivedState ga olamiz
    val isMoving by remember { derivedStateOf { cameraPositionState.isMoving } }

    // 🔥 3. Debounce mantiqi (Geocoder har millisoniyada emas, kamera TO'LA to'xtagandan keyin ishlaydi)
    var geocoderJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(isMoving) {
        if (isMoving) {
            currentAddress = "Xarita siljimoqda..."
            geocoderJob?.cancel() // Eski qidiruvni to'xtatamiz
        } else {
            // Kamera to'xtadi. Ammo darhol qidirmaymiz (kuryer barmog'ini qayta qo'yishi mumkin)
            // 300ms kutamiz (Debounce). Bu xaritani silliq qiladi.
            geocoderJob = coroutineScope.launch(Dispatchers.IO) {
                delay(300)

                val latLng = cameraPositionState.position.target
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                    val addressText = if (!addresses.isNullOrEmpty()) {
                        addresses[0].getAddressLine(0) ?: "Noma'lum manzil"
                    } else {
                        "Manzil topilmadi"
                    }

                    withContext(Dispatchers.Main) {
                        currentAddress = addressText
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        currentAddress = "Tarmoqda xatolik yuz berdi"
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // --- 1. GOOGLE MAPS ---
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = mapUiSettings, // 🔥 Static obyekt berildi (Tezlik!)
            properties = MapProperties(isMyLocationEnabled = false) // Agar Permission bo'lmasa true qilmang!
        )

        // --- 2. MARKAZDAGI PIN (IGNA) ---
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Pin",
                tint = Color(0xFF1E3A8A),
                modifier = Modifier
                    .size(48.dp)
                    .offset(y = (-24).dp)
            )
        }

        // --- 3. TEPADAGI ORQAGA TUGMASI ---
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .padding(top = 48.dp, start = 16.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.9f))
        ) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Orqaga", tint = Color.Black)
        }

        // --- 4. PASTKI MA'LUMOT VA TASDIQLASH KARTASI ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .padding(bottom = 24.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isSender) "Jo'natuvchi manzilini belgilang" else "Yetkazish manzilini belgilang",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = currentAddress,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1E293B),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Tasdiqlash tugmasi
                    AnimatedVisibility(
                        visible = !isMoving, // 🔥 Xarita siljiyotganda yo'qoladi
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Button(
                            onClick = {
                                val target = cameraPositionState.position.target
                                onLocationConfirmed(currentAddress, target.latitude, target.longitude)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A))
                        ) {
                            Text("Shu yerdan tasdiqlash", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}