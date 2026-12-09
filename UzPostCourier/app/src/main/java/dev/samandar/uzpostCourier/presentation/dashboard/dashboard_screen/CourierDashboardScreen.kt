package dev.samandar.uzpostCourier.presentation.dashboard.dashboard_screen

import PremiumSegmentedTabs
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.samandar.uzpostCourier.presentation.dashboard.components.ActiveParcelCard
import dev.samandar.uzpostCourier.presentation.dashboard.components.CompletedParcelCard
import dev.samandar.uzpostCourier.presentation.dashboard.components.PremiumDeliveryTopBar
import dev.samandar.uzpostCourier.presentation.dashboard.viewmodel.DashboardViewModel


fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.96f else 1f, label = "bounce")

    this
        .scale(scale)
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    val upEvent = waitForUpOrCancellation()
                    isPressed = false
                    if (upEvent != null) onClick()
                }
            }
        }
}

// 🔥 UzPost Premium Ranglar
val UzPostBlue = Color(0xFF1E3A8A)
val SafeDropTeal = Color(0xFF0D9488)
val BackgroundGray = Color(0xFFF1F5F9)
val TextDark = Color(0xFF0F172A)
val TextMuted = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourierDashboardScreen(
    onNavigateToDeliveryOptions: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            PremiumDeliveryTopBar(
                isLoading = state.isLoading,
                activeCount = state.activeParcels.size, // Yoki sizdagi ro'yxatning nomi
                onNotificationClick = {
                    // TODO: Bildirishnomalar (Notification) ekraniga o'tish mantiqi
                    Toast.makeText(context, "Bildirishnomalar ochilmoqda...", Toast.LENGTH_SHORT).show()
                }
            )
        },
        containerColor = BackgroundGray
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            // 1. Premium Tab Menu
            PremiumSegmentedTabs(
                selectedIndex = selectedTab,
                activeCount = state.activeParcels.size,
                completedCount = state.completedParcels.size,
                onTabSelected = { selectedTab = it },
                modifier = Modifier.padding(16.dp)
            )

            // 2. Kontent
            Crossfade(targetState = selectedTab, label = "TabSwitch") { tabIndex ->
                if (state.isLoading) {
                    LoadingScreen()
                } else {
                    val parcels = if (tabIndex == 0) state.activeParcels else state.completedParcels

                    if (parcels.isEmpty()) {
                        EmptyStateMessage(if (tabIndex == 0) "Hozircha vazifalar yo'q" else "Arxiv bo'sh")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(parcels) { parcel ->
                                if (tabIndex == 0) {
                                    // 🔥 FAOL CARD
                                    ActiveParcelCard(
                                        parcel = parcel,
                                        onClick = { onNavigateToDeliveryOptions(parcel.trackCode) },
                                    )
                                } else {
                                    // 🔒 ARXIVLANGAN CARD (DISABLED)
                                    CompletedParcelCard(parcel = parcel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun LoadingScreen() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = UzPostBlue)
    }
}

@Composable
private fun EmptyStateMessage(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 100.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.Inventory2,
                null,
                modifier = Modifier.size(64.dp),
                tint = Color.LightGray
            )
            Spacer(Modifier.height(16.dp))
            Text(message, color = TextMuted, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}