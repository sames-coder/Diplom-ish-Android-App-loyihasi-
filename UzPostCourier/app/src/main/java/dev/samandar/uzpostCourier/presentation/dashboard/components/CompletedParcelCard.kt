package dev.samandar.uzpostCourier.presentation.dashboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.uzpostCourier.domain.CourierParcel
import dev.samandar.uzpostCourier.domain.ParcelStatus
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.SafeDropTeal
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.TextDark
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.TextMuted


// =====================================================================
// BAJARILGAN JO'NATMA KARTASI (COMPLETED/ARCHIVED)
// =====================================================================


@Composable
fun CompletedParcelCard(parcel: CourierParcel) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(0.8f), // Bajarilganini bildirish uchun biroz xiralik
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // 1. QATOR: ID VA YETKAZISH TURI BADGE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = parcel.trackCode,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextMuted
                )

                // 🔥 YETKAZISH TURI INDIKATORI
                val isSafeDrop = parcel.status == ParcelStatus.DELIVERED_SAFE_DROP

                Surface(
                    color = if (isSafeDrop) SafeDropTeal.copy(alpha = 0.1f) else Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSafeDrop) Icons.Outlined.Security else Icons.Default.Person,
                            contentDescription = null,
                            tint = if (isSafeDrop) SafeDropTeal else TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isSafeDrop) "SafeDrop" else "Qo'lga topshirildi",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isSafeDrop) SafeDropTeal else TextMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // 2. QATOR: MIJOZ ISMI VA STATUS
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = parcel.receiverName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = parcel.address,
                        fontSize = 13.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // "YETKAZILDI" BELGISI
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF22C55E), // Yashil rang - muvaffaqiyat ramzi
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}