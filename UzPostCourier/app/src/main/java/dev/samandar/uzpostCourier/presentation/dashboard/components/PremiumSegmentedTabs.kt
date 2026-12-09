import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.TextMuted
import dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen.UzPostBlue

// =====================================================================
// 🔥 PREMIUM SEGMENTED TABS (Animated & Smooth)
// =====================================================================

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun PremiumSegmentedTabs(
    selectedIndex: Int,
    activeCount: Int,
    completedCount: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf("Jarayonda ($activeCount)", "Bajarildi ($completedCount)")
    val backgroundColor = Color(0xFFE2E8F0) // Premium Track rangi
    val cornerRadius = 28.dp

    // O'lchamlarni aniq hisoblash uchun BoxWithConstraints ishlatamiz
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(color = backgroundColor, shape = RoundedCornerShape(cornerRadius))
            .padding(4.dp) // Fon va ichki "Pill" orasidagi chiroyli bo'shliq
    ) {
        val tabWidth = maxWidth / tabs.size

        // 1. 🔥 Sirpanuvchi animatsiya (Sliding Indicator)
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "indicator_offset"
        )

        // 2. 💊 Harakatlanuvchi Oq Fon (Pill)
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp)) // Yengil 3D effekt
                .background(color = Color.White, shape = RoundedCornerShape(24.dp))
        )

        // 3. 📝 Matnlar va Bosish hududlari (Clickable areas)
        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedIndex == index

                // 🔥 Matn rangining silliq o'zgarishi
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) UzPostBlue else TextMuted,
                    animationSpec = tween(durationMillis = 300),
                    label = "text_color"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        // Ripple effektini olib tashlaymiz, chunki bizda sirpanuvchi fon bor
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onTabSelected(index)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                        color = textColor
                    )
                }
            }
        }
    }
}