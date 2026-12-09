package dev.samandar.uzpost.presentation.screen

import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.uzpost.presentation.HomeViewModel

// 🔥 Premium FinTech Ranglar Palitrasi
private val UzPostBlue = Color(0xFF1E3A8A) // Asosiy to'q ko'k
private val UzPostBlueMid = Color(0xFF1E3A8A)
private val UzPostBlueLight = Color(0xFFEFF6FF)
private val UzPostOrange = Color(0xFFF59E0B)
private val UzPostOrangeMid = Color(0xFFFBBF24)
private val NeutralBackground = Color(0xFFF8FAFC) // Toza fon
private val NeutralWhite = Color(0xFFFFFFFF)
private val NeutralText = Color(0xFF1E293B)
private val NeutralTextSub = Color(0xFF64748B)
private val NeutralBorder = Color(0xFFE2E8F0)
private val GradientStart = Color(0xFF1E3A8A)
private val GradientMid = Color(0xFF3B82F6)
private val GradientEnd = Color(0xFF60A5FA)

// ═══════════════════════════════════════════════════════════════════════════════
//  HomeScreen
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun HomeScreen(
    onNavigateToCalculator: () -> Unit,
    onNavigateToCreateParcel: () -> Unit,
    onNavigateToIndexSearch: () -> Unit,
    onNavigateToTrack: (String) -> Unit,
    onNavigateToTransfers: () -> Unit,
    onNavigateToPayments: () -> Unit,
    onNavigateToRequisites: () -> Unit,
    onNavigateToAddCard: () -> Unit,
    onNavigateToProfile: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    // Profilaktika holatida chiqadigan chiroyli Toast
    val showMaintenanceToast = {
        Toast.makeText(
            context,
            "Ushbu bo'limda profilaktika ishlari olib borilmoqda 🛠",
            Toast.LENGTH_SHORT
        ).show()
    }
    val PremiumBackground = Color(0xFFF8FAFC)

    Scaffold(
        containerColor = PremiumBackground,
        // 🔥 Orqa fon elementlari panel ostiga to'liq kirishi uchun insets ni nol qilamiz
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            PremiumBottomNavBar(
                currentRoute = "home",
                onNavigate = { route ->
                    when (route) {
                        "profile" -> onNavigateToProfile()
                        "home" -> { /* Allaqachon shu yerdamiz */ }
                        else -> showMaintenanceToast()
                    }
                }
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // 🔥 1. Avtomatik oraliq masofa (Qo'lda Spacer yozishdan qutulamiz!)
            verticalArrangement = Arrangement.spacedBy(28.dp),
            contentPadding = PaddingValues(
                // Tepadan tizimning status bari va ozgina bo'shliq qoldiramiz
                top = innerPadding.calculateTopPadding() + 16.dp,
                // 🔥 Panel (72dp) + uning yostig'i (24dp) + nafas olish uchun joy = 130dp
                bottom = 130.dp
            )
        ) {
            // ── Header ────────────────────────────────────────────────────────
            item {
                HomeHeader(onNotificationClick = showMaintenanceToast)
            }

            // ── Track Input (Qidiruv) ──────────────────────────────────────────
            item {
                TrackInputRow(
                    value = uiState.trackInput,
                    errorMessage = uiState.trackError,
                    onValueChange = viewModel::onTrackInputChange,
                    onScannerClick = showMaintenanceToast,
                    onSearch = {
                        focusManager.clearFocus()
                        if (uiState.trackInput.isNotBlank()) {
                            viewModel.onTrackSubmit(onNavigateToTrack)
                        } else {
                            Toast.makeText(context, "Trek kodni kiriting", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // ── Pochta xizmatlari ─────────────────────────────────────────────
            item {
                // Sarlavha va kontentni bitta item ichiga olamiz
                SectionTitle(
                    title = "Pochta xizmatlari",
                    modifier = Modifier
                        .padding(horizontal = 16.dp) // Gorizontal chetlar uchun
                        .padding(bottom = 16.dp)     // 🔥 Va alohida pastki qism uchun
                )
                PostalServicesRow(
                    onCreateParcel = onNavigateToCreateParcel,
                    onIndexSearch = showMaintenanceToast,
                    onCalculator = onNavigateToCalculator,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // ── Moliya xizmatlari ─────────────────────────────────────────────
            item {
                SectionTitle(
                    title = "Moliya xizmatlari",
                    modifier = Modifier
                        .padding(horizontal = 16.dp) // Gorizontal chetlar uchun
                        .padding(bottom = 16.dp)     // 🔥 Va alohida pastki qism uchun
                )
                AddCardBanner(
                    onClick = showMaintenanceToast,
                    modifier = Modifier
                        .padding(horizontal = 16.dp) // Gorizontal chetlar uchun
                        .padding(bottom = 16.dp)     // 🔥 Va alohida pastki qism uchun
                )
                FinanceServicesRow(
                    onTransfers = showMaintenanceToast,
                    onPayments = showMaintenanceToast,
                    onRequisites = showMaintenanceToast,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  ANIMASIYA MODIFIERI (Bounce Effect) - TUGMALAR UCHUN
// ═══════════════════════════════════════════════════════════════════════════════

fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.94f else 1f, label = "bounce")

    this
        .scale(scale)
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    val upEvent = waitForUpOrCancellation()
                    isPressed = false
                    if (upEvent != null) {
                        onClick()
                    }
                }
            }
        }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Header
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun HomeHeader(onNotificationClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NeutralWhite)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        UzPostLogo()

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(UzPostBlueLight)
                .bounceClick { onNotificationClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Bildirishnomalar",
                tint = UzPostBlueMid,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun UzPostLogo() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(end = 8.dp)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height((14 + index * 4).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index < 2) UzPostOrange else UzPostOrangeMid)
                )
            }
        }
        Text(
            text = "UZPOST",
            color = UzPostBlue,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Track Input Row (Kuzatuv)
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun TrackInputRow(
    value: String,
    errorMessage: String?,
    onValueChange: (String) -> Unit,
    onScannerClick: () -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = "Trek kod: CC123...UZ",
                    color = NeutralTextSub,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Inventory2,
                    null,
                    tint = UzPostBlueMid,
                    modifier = Modifier.size(24.dp)
                )
            },
            singleLine = true,
            isError = errorMessage != null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            shape = RoundedCornerShape(16.dp), // Premium radius
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = UzPostBlueMid,
                unfocusedContainerColor = NeutralWhite,
                focusedContainerColor = NeutralWhite,
            ),
            modifier = Modifier
                .weight(1f)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0x1A000000)
                )
        )

        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = Color(0x1A000000)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(UzPostBlueMid)
                .bounceClick { onScannerClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.QrCodeScanner,
                null,
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Yordamchi komponentlar
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        fontSize = 19.sp,
        fontWeight = FontWeight.ExtraBold,
        color = NeutralText,
        modifier = modifier
    )
}

@Composable
private fun PostalServicesRow(
    onCreateParcel: () -> Unit,
    onIndexSearch: () -> Unit,
    onCalculator: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PostalServiceItem(
            iconVector = Icons.Default.AddBox,
            label = "Yangi\njo'natma",
            onClick = onCreateParcel,
            modifier = Modifier.weight(1f)
        )
        PostalServiceItem(
            iconVector = Icons.Default.LocationSearching,
            label = "Indeksni\naniqlash",
            onClick = onIndexSearch,
            modifier = Modifier.weight(1f)
        )
        PostalServiceItem(
            iconVector = Icons.Default.Calculate,
            label = "Pochta\nkalkulyatori",
            onClick = onCalculator,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PostalServiceItem(
    iconVector: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.bounceClick { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = NeutralWhite,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(UzPostBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = label,
                    tint = UzPostBlueMid,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = NeutralText,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun AddCardBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .bounceClick { onClick() }
            .shadow(6.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        GradientStart,
                        GradientMid,
                        GradientEnd
                    )
                )
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(x = 180.dp, y = (-40).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )
        Box(
            modifier = Modifier
                .size(100.dp)
                .offset(x = (-30).dp, y = 80.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )

        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.AccountBalanceWallet,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(
                    text = "UzPost Hamyon",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Karta qo'shish va to'lovlar",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun FinanceServicesRow(
    onTransfers: () -> Unit,
    onPayments: () -> Unit,
    onRequisites: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FinanceServiceItem(
            iconVector = Icons.Default.SwapHoriz,
            label = "O'tkazma",
            onClick = onTransfers,
            modifier = Modifier.weight(1f)
        )
        FinanceServiceItem(
            iconVector = Icons.Default.Wallet,
            label = "To'lovlar",
            onClick = onPayments,
            modifier = Modifier.weight(1f)
        )
        FinanceServiceItem(
            iconVector = Icons.Default.Receipt,
            label = "Rekvizit",
            onClick = onRequisites,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FinanceServiceItem(
    iconVector: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.bounceClick { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = NeutralWhite,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = label,
                tint = UzPostBlueMid,
                modifier = Modifier.size(28.dp)
            )
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeutralText)
        }
    }
}



// Menyular ro'yxati uchun ma'lumotlar modeli
private data class BottomNavItem(val route: String, val label: String, val icon: ImageVector)


@Composable
fun PremiumBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
) {
    val view = LocalView.current
    val UzPostBlue = Color(0xFF1E3A8A)
    val UzPostLightBlue = Color(0xFFE2EDFA)
    val NeutralTextSub = Color(0xFF94A3B8)

    val items = listOf(
        BottomNavItem("home", "Asosiy", Icons.Rounded.Home),
        BottomNavItem("finance", "Moliya", Icons.Rounded.AccountBalanceWallet),
        BottomNavItem("map", "Xarita", Icons.Rounded.Map),
        BottomNavItem("profile", "Profil", Icons.Rounded.Person)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        // 🔥 GLASSMORPHISM EFFECT: Surface fonini shaffoflashtiramiz
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp),
            shape = CircleShape,
            // ❌ Qattiq oq rang o'rniga, 80% shaffof oq rang beramiz
            color = Color.White.copy(alpha = 0.9f),
            shadowElevation = 2.dp // Soyani biroz kamaytiramiz, shaffoflik yaxshi ishlashi uchun
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentRoute == item.route

                    val backgroundColor by animateColorAsState(
                        targetValue = if (isSelected) UzPostLightBlue.copy(alpha = 0.9f) else Color.Transparent,
                        animationSpec = spring(stiffness = Spring.StiffnessLow),
                        label = "bg_color"
                    )

                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) UzPostBlue else NeutralTextSub,
                        animationSpec = spring(stiffness = Spring.StiffnessLow),
                        label = "content_color"
                    )

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(backgroundColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                onNavigate(item.route)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = contentColor,
                                modifier = Modifier.size(24.dp)
                            )

                            AnimatedVisibility(
                                visible = isSelected,
                                enter = fadeIn() + expandHorizontally(),
                                exit = fadeOut() + shrinkHorizontally()
                            ) {
                                Text(
                                    text = item.label,
                                    color = contentColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}