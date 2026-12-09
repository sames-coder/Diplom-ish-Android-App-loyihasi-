package dev.samandar.uzpostCourier.presentation.dashboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.uzpostCourier.domain.CourierParcel
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.SafeDropTeal
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.TextMuted
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.bounceClick


// =====================================================================
// FAOL JO'NATMA KARTASI (ACTIVE CARD)
// =====================================================================
@Composable
fun ActiveParcelCard(
    parcel: CourierParcel,
    onClick: () -> Unit,
) {
    val isSafeDrop = parcel.isSafeDropAllowed

    // 🔥 ALPHA O'RNIGA SOLID RANGLAR (Toza va Tiniq UI uchun)
    // SafeDropTeal (0xFF0D9488) ning oq fondagi 5% va 20% li ko'rinishlari (Solid Hex)
    val primaryColor = if (isSafeDrop) Color(0xFF0D9488) else Color(0xFF1E3A8A)
    val bgColor =
        if (isSafeDrop) Color(0xFFF0FDFA) else Color.White // Alpha o'rniga Tailwind Teal 50
    val borderColor = if (isSafeDrop) Color(0xFFCCFBF1) else Color(0xFFE2E8F0) // Tailwind Teal 100

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick { onClick() }, // Card butunlay bosiluvchan
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 4.dp // Fon solid bo'lgani uchun soya endi "iflos" bo'lmaydi
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // --- 1. YON TOMONDAGI STATUS CHIZIG'I ---
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(primaryColor)
            )

            // --- 2. ASOSIY KONTENT ---
            Column(
                modifier = Modifier
                    .padding(vertical = 18.dp, horizontal = 16.dp)
                    .weight(1f)
            ) {
                // Trek-kod va Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween, // 🔥 Elementlarni chap va o'ngga yopishtiradi
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // --- 1. CHAP TOMON (Ikonka va Trek-kod) ---
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2, // Toza outline ikonka ishlatamiz
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = parcel.trackCode,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A),
                            letterSpacing = 0.5.sp
                        )
                    }

                    // --- 2. O'NG TOMON (Premium Status Badge) ---
                    // Alpha o'rniga aniq (Solid) ranglar beramiz (Ifloslanmasligi uchun)
                    val badgeBgColor = if (isSafeDrop) Color(0xFFCCFBF1) else Color(0xFFF1F5F9)
                    val badgeContentColor = if (isSafeDrop) SafeDropTeal else TextMuted

                    Surface(
                        color = badgeBgColor,
                        shape = RoundedCornerShape(6.dp) // Kichik elementlar uchun 6-8dp optimal
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSafeDrop) Icons.Outlined.Security else Icons.Outlined.Person,
                                contentDescription = null,
                                tint = badgeContentColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                // Kichik yozuvlarda KATTA HARFLAR ishlatish premium ko'rinadi
                                text = if (isSafeDrop) "SAFEDROP" else "ODDIY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = badgeContentColor,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = parcel.receiverName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = parcel.receiverPhone,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF475569) // Muted lekin o'qiladigan raqam
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier
                            .size(14.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = parcel.address,
                        fontSize = 13.sp,
                        color = Color(0xFF64748B),
                        lineHeight = 18.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // --- 3. HARAKAT BELGISI (O'ng Tomon) ---
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Alpha o'rniga tayyor solid ranglar aralashmasi
                val iconBgColor = if (isSafeDrop) Color(0xFFCCFBF1) else Color(0xFFDBEAFE)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Tafsilotlar",
                        tint = primaryColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}