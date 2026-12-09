package dev.samandar.uzpost.presentation.screen

import android.R
import android.content.Intent
import android.net.Uri
import android.view.HapticFeedbackConstants
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import dev.samandar.uzpost.auth.presentation.ClientAuthScreen
import dev.samandar.uzpost.domain.model.ClientUser
import dev.samandar.uzpost.order.presentation.view.decodeBase64ToImage
import dev.samandar.uzpost.presentation.profile.DynamicQrPochtaIdCard
import dev.samandar.uzpost.presentation.profile.ProfileViewModel
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.ParcelOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val UzPostBlue = Color(0xFF153B8C)
private val UzPostLightBlue = Color(0xFFF0F4FA)
private val SuccessGreen = Color(0xFF059669)
private val WarningOrange = Color(0xFFD97706)
private val BackgroundGray = Color(0xFFF8FAFC)
private val CardBorderColor = Color(0xFFE2E8F0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateToOrderDetails: (String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val currentUser by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser) }
    var isLoggedIn by remember { mutableStateOf(currentUser != null) }

    var showQrDialog by remember { mutableStateOf(false) }


    if (!isLoggedIn) {
        ClientAuthScreen(
            onAuthSuccess = {
                isLoggedIn = true
            }
        )
    } else {
        val state by viewModel.state.collectAsState()
        val context = LocalContext.current
        var selectedTabIndex by remember { mutableIntStateOf(0) }

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Mening Profilim",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Orqaga"
                            )
                        }
                    },
                    // 🔥 Tizimdan chiqish tugmasi (Logout)
                    actions = {
                        IconButton(onClick = {
                            FirebaseAuth.getInstance().signOut()
                            isLoggedIn = false
                        }) {
                            Icon(Icons.Default.ExitToApp, "Chiqish", tint = Color.Red)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
                )
            },
            bottomBar = {
                PremiumBottomNavBar(
                    currentRoute = "profile",
                    onNavigate = { route ->
                        if (route == "home") onBackClick()
                    }
                )
            },
            containerColor = BackgroundGray
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ProfileHeader(
                    // 🔥 Bo'sh qator ("") kelib qolishidan himoya
                    name = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Samandar",
                    phone = currentUser?.phoneNumber ?: "Raqam yo'q",
                    onShowQrClick = {
                        showQrDialog = true
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                OrderTabs(
                    selectedIndex = selectedTabIndex,
                    onTabSelected = { selectedTabIndex = it })

                if (state.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = UzPostBlue)
                    }
                } else {
                    Crossfade(targetState = selectedTabIndex, label = "Tab Animation") { index ->
                        when (index) {
                            0 -> ActiveOrdersList(
                                orders = state.activeOrders,
                                onClick = onNavigateToOrderDetails
                            )

                            1 -> DeliveredOrdersList(
                                orders = state.deliveredOrders,
                                onClick = onNavigateToOrderDetails
                            )
                        }
                    }
                }
            }


            // 🔥 OYNA CHAQIRILISHI (Scaffold ichida, Column tugaganidan keyin qo'ying)
            if (showQrDialog) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { showQrDialog = false },
                    properties = androidx.compose.ui.window.DialogProperties(
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true
                    )
                ) {
                    // Null safety xatosini chetlab o'tib, kafolatlangan user ma'lumotini yig'amiz
                    val uid = currentUser?.uid ?: "NOMA'LUM_ID"
                    val phone = currentUser?.phoneNumber ?: ""
                    val name = currentUser?.displayName ?: "Foydalanuvchi"

                    val safeUserForQr = ClientUser(
                        uid = uid,
                        phoneNumber = phone,
                        fullName = name,
                        pochtaId = uid // QR kod ichiga shu UID yashirinadi
                    )

                    // Endi oyna 100% bo'sh bo'lmaydi va chiziladi!
                    DynamicQrPochtaIdCard(clientUser = safeUserForQr)
                }
            }
        }
    }
}



@Composable
fun ProfileHeader(
    name: String,
    phone: String,
    onShowQrClick: () -> Unit,
) {
    val view = LocalView.current
    val UzPostBlue = Color(0xFF1E3A8A)
    val UzPostLightBlue = Color(0xFFEFF6FF)
    val TextDark = Color(0xFF0F172A)
    val TextMuted = Color(0xFF64748B)

    // 🔥 Muallaq turuvchi Karta (Floating Widget uslubi)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp), // Premium silliq burchaklar
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp) // Yumshoq 3D soya
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 1. 🔥 Foydalanuvchi ma'lumotlari (Joyni tejash uchun Yotiq - Horizontal)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Zamonaviy Avatar (Squircle shaklida)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(UzPostLightBlue, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = UzPostBlue,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Ism va Raqam (Chapga surilgan, aniq iyerarxiya)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark,
                        letterSpacing = (-0.5).sp // Zamonaviy matn stili
                    )
                    Text(
                        text = phone,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. 🔥 Ixcham va chiroyli QR Tugma
            Button(
                onClick = {
                    // Bosilganda engil taktil sezgi (Premium feedback)
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onShowQrClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp), // Eski 50+ dp o'rniga ixchamroq, qulay balandlik
                colors = ButtonDefaults.buttonColors(containerColor = UzPostBlue),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    // Icons.Default emas, Rounded ishlatamiz (zamonaviyroq)
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = "QR",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "QR Kodni ko'rsatish",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrderTabs(selectedIndex: Int, onTabSelected: (Int) -> Unit) {
    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.White,
        contentColor = UzPostBlue,
        indicator = { tabPositions ->
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedIndex]),
                color = UzPostBlue,
                height = 3.dp
            )
        }
    ) {
        Tab(
            selected = selectedIndex == 0,
            onClick = { onTabSelected(0) },
            text = {
                Text(
                    "Jarayonda",
                    fontSize = 15.sp,
                    fontWeight = if (selectedIndex == 0) FontWeight.Bold else FontWeight.Medium
                )
            }
        )
        Tab(
            selected = selectedIndex == 1,
            onClick = { onTabSelected(1) },
            text = {
                Text(
                    "Tarix",
                    fontSize = 15.sp,
                    fontWeight = if (selectedIndex == 1) FontWeight.Bold else FontWeight.Medium
                )
            }
        )
    }
}

// =====================================================================
// FAOL JO'NATMALAR RO'YXATI (Active Orders)
// =====================================================================

@Composable
private fun ActiveOrdersList(orders: List<ParcelOrder>, onClick: (String) -> Unit) {
    if (orders.isEmpty()) {
        EmptyStateMessage("Hozircha faol jo'natmalar yo'q")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders) { order ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick(order.trackCode) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(UzPostLightBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = UzPostBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            order.trackCode,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            order.status,
                            fontSize = 14.sp,
                            color = WarningOrange,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatDate(order.createdAt), fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.LightGray
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
// YETKAZILGAN JO'NATMALAR RO'YXATI (Delivered Orders) - TOZALANGAN UI
// =====================================================================

@Composable
private fun DeliveredOrdersList(orders: List<ParcelOrder>, onClick: (String) -> Unit) {
    val context = LocalContext.current

    if (orders.isEmpty()) {
        EmptyStateMessage("Yetkazib berilgan jo'natmalar yo'q")
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(orders) { order ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick(order.trackCode) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {

                    // 1. Status Paneli
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SuccessGreen.copy(alpha = 0.08f))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.CheckCircle,
                                null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (order.status == "DELIVERED_SAFE_DROP") "Xavfsiz joyda qoldirildi" else "Qo'lga topshirildi",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        }
                        Text(
                            formatDate(order.createdAt),
                            fontSize = 12.sp,
                            color = SuccessGreen.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // 2. Asosiy Ma'lumotlar
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Inventory2,
                                null,
                                tint = Color.Gray,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                order.trackCode,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                        }

                        if (order.imageUrl != null) {
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = BackgroundGray, thickness = 2.dp)
                            Spacer(modifier = Modifier.height(16.dp))

                            // 🔥 INNOVATSIYA: Kuryer hisoboti (Instruction) endi qisqarmaydi, alohida blokda turadi
                            if (!order.instruction.isNullOrBlank()) {
                                Surface(
                                    color = BackgroundGray,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            "Kuryer hisoboti:",
                                            fontSize = 12.sp,
                                            color = Color.Gray,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = order.instruction,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.DarkGray,
                                            lineHeight = 20.sp // Qatorlar orasidagi ochiqlik
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            // 3. Rasm va Xarita tugmasi yonma-yon (Professional ko'rinish)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                val decodedImageData =
                                    remember(order.imageUrl) { order.imageUrl.decodeBase64ToImage() }

                                AsyncImage(
                                    model = decodedImageData,
                                    contentDescription = "Safe Drop Proof",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(100.dp) // Rasm biroz kattalashtirildi
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, CardBorderColor, RoundedCornerShape(12.dp)),
                                    placeholder = painterResource(id = R.drawable.ic_menu_gallery),
                                    error = painterResource(id = R.drawable.ic_menu_report_image)
                                )

                                if (order.lat != null && order.lng != null) {
                                    Button(
                                        onClick = {
                                            val uri =
                                                Uri.parse("geo:${order.lat},${order.lng}?q=${order.lat},${order.lng}")
                                            val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                                                setPackage("com.google.android.apps.maps")
                                            }
                                            context.startActivity(mapIntent)
                                        },
                                        modifier = Modifier.height(42.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = UzPostBlue)
                                    ) {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            null,
                                            modifier = Modifier.size(16.dp),
                                            tint = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Xaritalar",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Bo'sh ro'yxat uchun yordamchi UI
@Composable
private fun EmptyStateMessage(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.Inventory2,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Color.LightGray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(message, color = Color.Gray, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// Vaqtni formatlash yordamchisi
private fun formatDate(timestamp: Long): String {
    if (timestamp == 0L) return ""
    return SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(timestamp))
}