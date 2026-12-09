package dev.samandar.uzpost.smart_safe_drop_feature.presentation.order.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.order.viewmodel.StatusHistoryItem

val UzPostPrimaryBlue = Color(0xFF153B8C)

@Composable
fun OrderStatusTimeline(
    history: List<StatusHistoryItem>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        history.forEachIndexed { index, item ->
            TimelineNode(
                item = item,
                isLastItem = index == history.size - 1
            )
        }
    }
}

@Composable
private fun TimelineNode(
    item: StatusHistoryItem,
    isLastItem: Boolean
) {
    val nodeColor = if (item.isCompleted) UzPostPrimaryBlue else Color.LightGray

    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        // Chiziq va tugun qismi
        Column(
            modifier = Modifier.width(40.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (item.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = null,
                tint = nodeColor,
                modifier = Modifier.size(24.dp).padding(top = 2.dp)
            )

            if (!isLastItem) {
                Canvas(modifier = Modifier.weight(1f).width(2.dp).padding(vertical = 4.dp)) {
                    if (item.isCompleted) {
                        // To'liq qattiq chiziq
                        drawLine(color = nodeColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = 4f)
                    } else {
                        // Uzilgan chiziq (Kelajakdagi statuslar uchun)
                        drawLine(
                            color = nodeColor, start = Offset(0f, 0f), end = Offset(0f, size.height),
                            strokeWidth = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp)) // Oxirgi element tagidan joy tashlash
            }
        }

        // Matn qismi
        Column(modifier = Modifier.weight(1f).padding(start = 8.dp, bottom = 24.dp)) {
            Text(
                text = item.status.label,
                fontSize = 15.sp,
                fontWeight = if (item.isCompleted) FontWeight.Bold else FontWeight.Normal,
                color = if (item.isCompleted) Color.Black else Color.Gray
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.status.description,
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.timestamp,
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}