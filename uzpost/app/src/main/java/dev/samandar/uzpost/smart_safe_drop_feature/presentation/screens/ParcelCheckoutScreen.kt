package dev.samandar.uzpost.smart_safe_drop_feature.presentation.screens

import android.os.Parcelable
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.event.SafeDropEvent
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.screens.components.SafeDropCard
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.screens.components.UzbPhoneVisualTransformation
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.state.SafeDropState
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.viewmodel.SafeDropViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.parcelize.Parcelize

// 🔥 Premium FinTech Ranglar Palitrasi
private val UzPostPrimaryBlue = Color(0xFF1E3A8A)
private val LightBlueBg = Color(0xFFEFF6FF)
private val BackgroundGray = Color(0xFFF8FAFC)
private val SurfaceGray = Color(0xFFF1F5F9)
private val BorderGray = Color(0xFFE2E8F0)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)

// Bounce Animatsiyasi
fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.97f else 1f, label = "bounce")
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



@Parcelize
data class AddressResult(
    val isSender: Boolean,
    val addressText: String,
    val lat: Double,
    val lng: Double
) : Parcelable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParcelCheckoutScreen(
    safeDropViewModel: SafeDropViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onCompleteOrderClick: () -> Unit,
    onOpenMapPicker: (isSender: Boolean) -> Unit,
    navController: NavHostController
) {
    val safeDropState by safeDropViewModel.state.collectAsState()
    val context = LocalContext.current


    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    val addressResult by (
            savedStateHandle?.getStateFlow<AddressResult?>("selected_address", null)
                ?: MutableStateFlow(null)
            ).collectAsState()

    LaunchedEffect(addressResult) {
        addressResult?.let { result ->
            if (result.isSender) {
                safeDropViewModel.onEvent(
                    SafeDropEvent.OnSenderAddressSelected(
                        address = result.addressText,
                        lat = result.lat,
                        lng = result.lng
                    )
                )
            } else {
                safeDropViewModel.onEvent(
                    SafeDropEvent.OnReceiverAddressSelected(
                        address = result.addressText,
                        lat = result.lat,
                        lng = result.lng
                    )
                )
            }

            // 🔥 3. Natijani tozalab yuboramiz (Memory Leak va Qayta chaqirilishni oldini olish)
            savedStateHandle?.remove<AddressResult>("selected_address")
        }
    }


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Jo'natmani rasmiylashtirish",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundGray)
            )
        },
        containerColor = BackgroundGray
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            // 🔥 1. JO'NATUVCHI VA QABUL QILUVCHI MA'LUMOTLARI 🔥
            SectionTitle("Jo'natma ma'lumotlari")
            Spacer(modifier = Modifier.height(12.dp))
            SenderReceiverFormCard(
                state = safeDropState,
                onEvent = safeDropViewModel::onEvent,
                onOpenMapPicker = onOpenMapPicker
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 🔥 2. TO'LOV USULI 🔥
            SectionTitle("To'lov usuli")
            Spacer(modifier = Modifier.height(12.dp))
            PaymentMethodCard()

            Spacer(modifier = Modifier.height(32.dp))

            // 🔥 3. AQLLI YETKAZISH (SAFE DROP) BLOKI 🔥
            SafeDropCard(state = safeDropState, onEvent = safeDropViewModel::onEvent)

            Spacer(modifier = Modifier.height(48.dp))

            // 🔥 4. YAKUNIY HISOB VA TUGMA 🔥
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Jami to'lov:",
                        fontSize = 14.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "42 000 UZS",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = UzPostPrimaryBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // Validatsiya
                    if (safeDropState.senderName.isBlank() || safeDropState.senderPhone.length < 9 ||
                        safeDropState.receiverName.isBlank() || safeDropState.receiverPhone.length < 9
                    ) {
                        Toast.makeText(
                            context,
                            "Iltimos, barcha ism va telefon raqamlarni to'liq kiriting!",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    safeDropViewModel.createOrder(
                        onSuccess = {
                            Toast.makeText(
                                context,
                                "Jo'natma muvaffaqiyatli yaratildi!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onCompleteOrderClick()
                        },
                        onError = { errorMessage ->
                            Toast.makeText(context, "Xatolik: $errorMessage", Toast.LENGTH_LONG)
                                .show()
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .bounceClick { },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UzPostPrimaryBlue)
            ) {
                Text(
                    "Tasdiqlash va Jo'natish",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ====================================================================================
// YORDAMCHI KOMPONENTLAR (PREMIUM UI)
// ====================================================================================

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 17.sp,
        fontWeight = FontWeight.ExtraBold,
        color = TextDark,
        modifier = Modifier.padding(start = 4.dp)
    )
}

// 🔥 MUTLAQO YANGI VA AQLLI KARD: JO'NATUVCHI VA QABUL QILUVCHI 🔥
@Composable
private fun SenderReceiverFormCard(
    state: SafeDropState,
    onEvent: (SafeDropEvent) -> Unit,
    onOpenMapPicker: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            // --- KIMDAN (JO'NATUVCHI) ---
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(LightBlueBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "1",
                        color = UzPostPrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Kimdan (Jo'natuvchi)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = UzPostPrimaryBlue
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            PremiumTextField(
                value = state.senderName,
                onValueChange = { onEvent(SafeDropEvent.OnSenderNameChanged(it)) },
                label = "Ism va Familiya",
                icon = Icons.Outlined.Person,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
            Spacer(modifier = Modifier.height(12.dp))
            PremiumTextField(
                value = state.senderPhone,
                onValueChange = {
                    val raw = it.filter { c -> c.isDigit() }.take(9); onEvent(
                    SafeDropEvent.OnSenderPhoneChanged(raw)
                )
                },
                label = "Telefon raqami",
                icon = Icons.Outlined.Phone,
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Next,
                visualTransformation = UzbPhoneVisualTransformation()
            )
            Spacer(modifier = Modifier.height(12.dp))
            // 🔥 YUKNI OLIB KETISH MANZILI
            AddressSelectorField(
                value = state.senderAddress,
                label = "Olib ketish manzili (Xaritadan tanlang)",
                onClick = {
                    onOpenMapPicker(true) // true = Sender uchun xarita ochiladi
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = BorderGray, thickness = 1.dp)
            Spacer(modifier = Modifier.height(24.dp))

            // --- KIMGA (QABUL QILUVCHI) ---
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFFBEB)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "2",
                        color = Color(0xFFD97706),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Kimga (Qabul qiluvchi)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD97706)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            PremiumTextField(
                value = state.receiverName,
                onValueChange = { onEvent(SafeDropEvent.OnReceiverNameChanged(it)) },
                label = "Ism va Familiya",
                icon = Icons.Outlined.Person,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
            Spacer(modifier = Modifier.height(12.dp))
            PremiumTextField(
                value = state.receiverPhone,
                onValueChange = {
                    val raw = it.filter { c -> c.isDigit() }.take(9); onEvent(
                    SafeDropEvent.OnReceiverPhoneChanged(raw)
                )
                },
                label = "Telefon raqami",
                icon = Icons.Outlined.Phone,
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done,
                visualTransformation = UzbPhoneVisualTransformation()
            )
            Spacer(modifier = Modifier.height(12.dp))

            AddressSelectorField(
                value = state.receiverAddress,
                label = "Yetkazib berish manzili (Xaritadan tanlang)",
                onClick = {
                    onOpenMapPicker(false) // false = Receiver uchun xarita ochiladi
                }
            )
        }
    }
}

// 🔥 Kengaytirilgan, Zamonaviy TextField (Hamma joyda bir xil premium ko'rinish uchun) 🔥
@Composable
private fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(label, color = TextMuted, fontSize = 14.sp) },
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                tint = UzPostPrimaryBlue.copy(alpha = 0.8f),
                modifier = Modifier.size(22.dp)
            )
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp), // Premium radius
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = UzPostPrimaryBlue,
            unfocusedBorderColor = BorderGray,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = SurfaceGray, // Yozilmaganda biroz xira fon
            cursorColor = UzPostPrimaryBlue
        ),
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction,
            capitalization = KeyboardCapitalization.Words
        ),
        visualTransformation = visualTransformation
    )
}

// To'lov usuli (Yangi dizaynga moslashtirildi)
@Composable
private fun PaymentMethodCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(SurfaceGray, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.CreditCard, contentDescription = "Card", tint = TextDark)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    "Onlayn to'lov",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text("Uzcard **** 1234", color = TextMuted, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            RadioButton(
                selected = true,
                onClick = { },
                colors = RadioButtonDefaults.colors(selectedColor = UzPostPrimaryBlue)
            )
        }
    }
}


@Composable
private fun AddressSelectorField(
    value: String,
    label: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceGray,
        border = BorderStroke(1.dp, BorderGray),
        onClick = onClick // Bosilganda xarita ochiladi
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = if (value.isBlank()) TextMuted else UzPostPrimaryBlue,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = value.ifBlank { label },
                color = if (value.isBlank()) TextMuted else TextDark,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}