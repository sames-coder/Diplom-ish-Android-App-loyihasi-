package dev.samandar.uzpostCourier.presentation.dashboard.components


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.TextDark
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.TextMuted
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.UzPostBlue
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumDeliveryTopBar(
    isLoading: Boolean,
    activeCount: Int,
    onNotificationClick: () -> Unit = {}
) {
    // 1. 🔥 Dinamik salomlashish (Vaqtga qarab)
    val greeting = rememberDynamicGreeting()

    TopAppBar(
        title = {
            Column {
                Text(
                    text = "$greeting, Kuryer \uD83D\uDC4B", // Emoji bilan jonlantiramiz
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )

                // 2. 🔥 Status o'zgarishidagi silliq animatsiya (Crossfade)
                AnimatedContent(
                    targetState = isLoading,
                    transitionSpec = {
                        fadeIn(tween(400)) togetherWith fadeOut(tween(400))
                    },
                    label = "status_animation"
                ) { loading ->
                    if (loading) {
                        // 3. 🔥 Pulsatsiya qiluvchi "Loading" effekti
                        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                        val alpha by infiniteTransition.animateFloat(
                            initialValue = 0.4f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(800, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "alpha"
                        )

                        Text(
                            text = "Ma'lumotlar yangilanmoqda...",
                            fontSize = 14.sp,
                            color = TextMuted,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.alpha(alpha) // Yonib-o'chish effekti
                        )
                    } else {
                        Text(
                            text = if (activeCount > 0) "Sizda $activeCount ta yangi vazifa bor" else "Barcha vazifalar bajarildi \uD83C\uDF89",
                            fontSize = 14.sp,
                            color = if (activeCount > 0) UzPostBlue else Color(0xFF16A34A), // Yashil rang (hamma ish bitganda)
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        actions = {
            // 4. 🔥 Premium Bildirishnoma (Notification) tugmasi
            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .clip(CircleShape)
            ) {
                BadgedBox(
                    badge = {
                        // Agar vazifa bo'lsa, qizil nuqta yonib turadi
                        if (activeCount > 0) {
                            Badge(
                                containerColor = Color(0xFFEF4444),
                                modifier = Modifier.offset(x = (-4).dp, y = 4.dp)
                            )
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Bildirishnomalar",
                        tint = TextDark
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            scrolledContainerColor = Color.White // Pastga tushganda rang o'zgarib qolmasligi uchun
        )
    )
}

/**
 * Vaqtga qarab dinamik salomlashish funksiyasi
 */
@Composable
private fun rememberDynamicGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "Xayrli tong"
        in 12..16 -> "Xayrli kun"
        in 17..21 -> "Xayrli kech"
        else -> "Xayrli tun"
    }
}