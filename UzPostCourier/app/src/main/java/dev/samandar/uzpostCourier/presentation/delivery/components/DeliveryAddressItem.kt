package dev.samandar.uzpostCourier.presentation.delivery.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun DeliveryAddressItem(
    address: String,
    lat: Double,
    lng: Double
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                // 🔥 Universal Geo Intent: Matn va koordinatani birga uzatamiz
                val uri = Uri.parse("geo:0,0?q=$lat,$lng($address)")
                val intent = Intent(Intent.ACTION_VIEW, uri)

                // Dastur qotib qolmasligi uchun try-catch (agar telefonda xarita bo'lmasa)
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "Xarita ilovasi topilmadi", Toast.LENGTH_SHORT).show()
                }
            }
            .padding(vertical = 8.dp) // Bosish maydoni kattaroq bo'lishi uchun
    ) {
        Text(
            text = "Yetkazish manzili",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF94A3B8),
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = address,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF334155),
            lineHeight = 22.sp
        )
    }
}