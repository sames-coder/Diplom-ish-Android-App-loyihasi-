package dev.samandar.uzpost.auth.presentation


import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

private val UzPostBlue = Color(0xFF1E3A8A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientAuthScreen(
    onAuthSuccess: () -> Unit, // Muvaffaqiyatli kirsak Asosiy ekranga o'tish uchun
    viewModel: ClientAuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity // Firebase uchun kerak

    var phone by remember { mutableStateOf("+998") }
    var smsCode by remember { mutableStateOf("") }

    // Xatoliklar yoki Muvaffaqiyatni kuzatish
    LaunchedEffect(state) {
        if (state.error != null) {
            Toast.makeText(context, state.error, Toast.LENGTH_LONG).show()
        }
        if (state.successUser != null) {
            Toast.makeText(context, "Muvaffaqiyatli kirdingiz!", Toast.LENGTH_SHORT).show()
            onAuthSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ... (Logotip qismi o'zgarmaydi) ...
                Box(
                    modifier = Modifier.size(80.dp).background(Color(0xFFEFF6FF), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("UP", color = UzPostBlue, fontSize = 28.sp, fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Xush kelibsiz!", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E293B))
                Text("UzPost raqamli logistika tizimi", fontSize = 14.sp, color = Color(0xFF64748B))

                Spacer(modifier = Modifier.height(32.dp))

                // Telefon Raqam Maydoni
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 13) phone = it },
                    label = { Text("Telefon raqamingiz") },
                    leadingIcon = { Icon(Icons.Outlined.Phone, null, tint = UzPostBlue) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !state.isCodeSent && !state.isLoading, // Kod ketgach raqam o'zgarmaydi
                    singleLine = true
                )

                // SMS Kod Maydoni (Faqat kod jo'natilgandan keyin chiqadi)
                AnimatedVisibility(visible = state.isCodeSent) {
                    Column {
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = smsCode,
                            onValueChange = { if (it.length <= 6) smsCode = it },
                            label = { Text("6 xonali SMS kod") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = UzPostBlue) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            enabled = !state.isLoading,
                            singleLine = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // 🔥 ASOSIY TUGMA (ViewModel'ga ulangan)
                Button(
                    onClick = {
                        if (activity != null) {
                            if (!state.isCodeSent) {
                                // 1. Telefonni jo'natish
                                viewModel.sendCode(phone, activity)
                            } else {
                                // 2. SMS kodni jo'natish
                                viewModel.verifyCode(smsCode)
                            }
                        } else {
                            Toast.makeText(context, "Tizim xatosi: Ekran topilmadi", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !state.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = UzPostBlue)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = if (state.isCodeSent) "Tasdiqlash" else "SMS Kod Olish",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}