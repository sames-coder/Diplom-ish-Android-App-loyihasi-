package dev.samandar.uzpostCourier.presentation.delivery.components

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.uzpostCourier.presentation.delivery.Delivery_screen.SafeDropTeal
import dev.samandar.uzpostCourier.presentation.delivery.Delivery_screen.TextMuted
import dev.samandar.uzpostCourier.presentation.delivery.Delivery_screen.UzPostBlue


@Composable
fun DeliveryHeader(trackCode: String, isSafeDrop: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                "Jo'natma raqami",
                fontSize = 13.sp,
                color = TextMuted,
                fontWeight = FontWeight.Medium
            )
            Text(trackCode, fontSize = 28.sp, fontWeight = FontWeight.Black, color = UzPostBlue)

            if (isSafeDrop) {
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(SafeDropTeal.copy(0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Outlined.Security,
                        null,
                        tint = SafeDropTeal,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "SAFEDROP REJIMIDA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = SafeDropTeal
                    )
                }
            }
        }
    }
}