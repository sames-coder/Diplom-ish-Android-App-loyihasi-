package dev.samandar.uzpost.tracking_feature.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.samandar.uzpost.order.presentation.view.decodeBase64ToImage
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.SafeDropInfo
import java.text.SimpleDateFormat
import java.util.*

val UzPostSuccessGreen = Color(0xFF2E7D32)
val UzPostLightGreen = Color(0xFFE8F5E9)
val UzPostPrimaryBlue = Color(0xFF153B8C)

@Composable
fun SafeDropResultCard(
    safeDropInfo: SafeDropInfo,
    onMapClick: (lat: Double, lng: Double) -> Unit, // Xaritani ochish uchun
    onImageClick: (url: String) -> Unit             // Rasmni kattalashtirib ko'rish uchun
) {
    val decodedImage = remember(safeDropInfo.proofImageUrl) {
        safeDropInfo.proofImageUrl?.decodeBase64ToImage() ?: ""
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // 1. Sarlavha (Muvaffaqiyat)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UzPostLightGreen)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Success",
                    tint = UzPostSuccessGreen,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Xavfsiz joyga qoldirildi",
                        fontWeight = FontWeight.Bold,
                        color = UzPostSuccessGreen,
                        fontSize = 15.sp
                    )
                    // Vaqtni formatlash
                    val timeString = safeDropInfo.droppedAtTimestamp?.let {
                        val sdf = SimpleDateFormat("dd-MMM, HH:mm", Locale.getDefault())
                        sdf.format(Date(it))
                    } ?: "Vaqt noma'lum"

                    Text(
                        text = timeString,
                        color = UzPostSuccessGreen.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }

            // 2. Rasm va Tafsilotlar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Kuryer olgan Rasm (Coil yordamida)
                safeDropInfo.proofImageUrl?.let { imageUrl ->
                    AsyncImage(
                        model = decodedImage,
                        contentDescription = "Posilka qoldirilgan joy",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onImageClick(imageUrl) } // Bosganda rasmni kattalashtirish
                    )
                } ?: Box( // Agar rasm yuklanmay qolsa yoki yo'q bo'lsa (Placeholder)
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEEEEEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Rasm yo'q", fontSize = 12.sp, color = Color.Gray)
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Tafsilotlar
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sizning ko'rsatmangiz:",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = safeDropInfo.instruction ?: "Ko'rsatma berilmagan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // GPS Koordinata tugmasi (Xaritaga yo'naltirish)
                    if (safeDropInfo.dropLatitude != null && safeDropInfo.dropLongitude != null) {
                        OutlinedButton(
                            onClick = { onMapClick(safeDropInfo.dropLatitude, safeDropInfo.dropLongitude) },
                            modifier = Modifier.height(36.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = UzPostPrimaryBlue)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = "Map",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Xaritada ko'rish", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}