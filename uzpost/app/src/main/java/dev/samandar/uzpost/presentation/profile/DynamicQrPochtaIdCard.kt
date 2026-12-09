package dev.samandar.uzpost.presentation.profile

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import dev.samandar.uzpost.domain.model.ClientUser
import kotlinx.coroutines.delay

@Composable
fun DynamicQrPochtaIdCard(clientUser: ClientUser) {
    // QR-kod rasmi uchun state
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    // 30 soniyalik taymer uchun state
    var secondsLeft by remember { mutableIntStateOf(30) }

    // 🔥 Dinamik yangilanish mantiqi
    // 🔥 Dinamik yangilanish mantiqi
    LaunchedEffect(key1 = Unit) {
        while (true) {
            // 🔥 MUHIM O'ZGARISH: dynamicToken o'rniga pochtaId ishlatamiz
            val qrText = clientUser.pochtaId.ifEmpty { "MA'LUMOT_YO'Q" }
            qrBitmap = generateQrCode(qrText)

            secondsLeft = 30
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
        }
    }

    // Taymer animatsiyasi (silliq kamayishi uchun)
    val progressByTimer by animateFloatAsState(
        targetValue = secondsLeft / 30f,
        label = "QR Progress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Raqamli Pochta-ID",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF1E3A8A)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kuryerga skanerlash uchun ko'rsating",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- QR KOD ---
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                qrBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Pochta ID QR",
                        modifier = Modifier.fillMaxSize()
                    )
                } ?: CircularProgressIndicator(color = Color(0xFF1E3A8A))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- TAYMER VA PROGRESS ---
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Kod $secondsLeft soniyada yangilanadi",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (secondsLeft < 10) Color.Red else Color(0xFF1E3A8A)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progressByTimer },
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(6.dp),
                    color = if (secondsLeft < 10) Color.Red else Color(0xFF1E3A8A),
                    trackColor = Color(0xFFE2E8F0),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }
    }
}

/**
 * ZXing kutubxonasi orqali Bitmap formatida QR-kod yaratish.
 */
private fun generateQrCode(text: String): Bitmap? {
    return try {
        val encoder = BarcodeEncoder()
        // 512x512 o'lcham - aniq skanerlash uchun optimal
        encoder.encodeBitmap(text, BarcodeFormat.QR_CODE, 512, 512)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}