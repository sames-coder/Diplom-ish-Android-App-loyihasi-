package dev.samandar.uzpost.smart_safe_drop_feature.presentation.screens.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.event.SafeDropEvent
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.state.SafeDropState

// 🔥 Premium FinTech Ranglar
private val PrimaryBlue = Color(0xFF1E3A8A)
private val LightBlueBg = Color(0xFFEFF6FF)
private val SurfaceGray = Color(0xFFF8FAFC)
private val BorderGray = Color(0xFFE2E8F0)
private val TextDark = Color(0xFF1E293B)
private val TextMuted = Color(0xFF64748B)

// ⚠️ Ogohlantirish bloki uchun maxsus ranglar
private val WarningBg = Color(0xFFFFFBEB) // Amber 50
private val WarningBorder = Color(0xFFFEF3C7) // Amber 100
private val WarningIcon = Color(0xFFD97706) // Amber 600
private val WarningText = Color(0xFF92400E) // Amber 900

@Composable
fun SafeDropCard(
    state: SafeDropState,
    onEvent: (SafeDropEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBorder = if (state.isAllowed) PrimaryBlue.copy(alpha = 0.3f) else BorderGray
    val cardBg = if (state.isAllowed) Color.White else SurfaceGray

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = if (state.isAllowed) 8.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            SafeDropHeader(
                isAllowed = state.isAllowed,
                onToggle = { onEvent(SafeDropEvent.OnSafeDropToggled(it)) }
            )
            AnimatedVisibility(
                visible = state.isAllowed,
                enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
                exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            ) {
                Column(modifier = Modifier.padding(top = 20.dp)) {
                    HorizontalDivider(color = BorderGray, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Qoldirish manzili va ko'rsatmalar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                    )

                    // Aqlli Ko'rsatma Maydoni
                    OutlinedTextField(
                        value = state.instruction,
                        onValueChange = { onEvent(SafeDropEvent.OnInstructionChanged(it)) },
                        placeholder = { Text("Masalan: Eshik yonidagi gilamcha ostiga...", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = BorderGray,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = SurfaceGray
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        minLines = 2,
                        maxLines = 3
                    )

                    val charCountColor = if (state.instruction.length > state.maxCharCount - 10) Color.Red else TextMuted
                    Text(
                        text = "${state.instruction.length} / ${state.maxCharCount}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = charCountColor,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = 6.dp, end = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // 3. QO'SHIMCHA SHAXS (Aqlli blok)
                    PersonContactSection(state = state, onEvent = onEvent)

                    Spacer(modifier = Modifier.height(24.dp))

                    // 🔥 4. YURIDIK JAVOBGARLIK ESLATMASI (Liability Disclaimer)
                    LiabilityDisclaimer()
                }
            }
        }
    }
}

// =====================================================================
// YURIDIK JAVOBGARLIK ESLATMASI
// =====================================================================
@Composable
private fun LiabilityDisclaimer() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WarningBg)
            .border(1.dp, WarningBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = "Diqqat",
            tint = WarningIcon,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = "Javobgarlikni o'z zimmangizga olasiz",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = WarningText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ushbu xizmatni yoqish orqali, jo'natma ko'rsatilgan joyga qoldirilgandan so'ng uning xavfsizligi uchun javobgarlikni o'z zimmangizga olasiz. Kuryer yetkazilganligini rasm orqali tasdiqlaydi.",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = WarningText.copy(alpha = 0.85f),
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun SafeDropHeader(isAllowed: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(if (isAllowed) LightBlueBg else BorderGray.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Security,
                contentDescription = null,
                tint = if (isAllowed) PrimaryBlue else TextMuted,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Aqlli Yetkazish", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
            Text("Kuryer posilkani ko'rsatilgan xavfsiz joyga qoldiradi", fontSize = 13.sp, color = TextMuted, lineHeight = 18.sp)
        }
        Switch(
            checked = isAllowed,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCBD5E1)
            )
        )
    }
}

@Composable
private fun PersonContactSection(state: SafeDropState, onEvent: (SafeDropEvent) -> Unit) {
    val sectionBg = if (state.isLeaveWithPerson) LightBlueBg else SurfaceGray
    val sectionBorder = if (state.isLeaveWithPerson) PrimaryBlue.copy(alpha = 0.4f) else BorderGray

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(sectionBg)
            .border(1.dp, sectionBorder, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onEvent(SafeDropEvent.OnToggleLeaveWithPerson(!state.isLeaveWithPerson)) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Boshqa shaxsga qoldirish",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isLeaveWithPerson) PrimaryBlue else TextDark
                )
                Text("Qo'shni, qorovul yoki qarindoshga", fontSize = 12.sp, color = TextMuted)
            }
            Checkbox(
                checked = state.isLeaveWithPerson,
                onCheckedChange = { onEvent(SafeDropEvent.OnToggleLeaveWithPerson(it)) },
                colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue, uncheckedColor = BorderGray)
            )
        }

        AnimatedVisibility(
            visible = state.isLeaveWithPerson,
            enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessLow)),
            exit = shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessLow))
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
                OutlinedTextField(
                    value = state.contactName,
                    onValueChange = { onEvent(SafeDropEvent.OnContactNameChanged(it)) },
                    label = { Text("Qabul qiluvchining ismi", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Outlined.Badge, null, tint = PrimaryBlue.copy(alpha = 0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = BorderGray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.contactPhone,
                    onValueChange = {
                        val rawNumber = it.filter { char -> char.isDigit() }.take(9)
                        onEvent(SafeDropEvent.OnContactPhoneChanged(rawNumber))
                    },
                    label = { Text("Telefon raqami", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Outlined.Phone, null, tint = PrimaryBlue.copy(alpha = 0.7f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = BorderGray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                    visualTransformation = UzbPhoneVisualTransformation()
                )
            }
        }
    }
}

// =====================================================================
// AQLLI TELEFON FORMATLASH (VISUAL TRANSFORMATION)
// =====================================================================
class UzbPhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 9) text.text.substring(0..8) else text.text
        var out = "+998 "

        for (i in trimmed.indices) {
            if (i == 0) out += "("
            out += trimmed[i]
            if (i == 1) out += ") "
            if (i == 4 || i == 6) out += "-"
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 5
                if (offset <= 2) return offset + 6
                if (offset <= 5) return offset + 8
                if (offset <= 7) return offset + 9
                if (offset <= 9) return offset + 10
                return 19
            }
            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 5) return 0
                if (offset <= 8) return offset - 6
                if (offset <= 13) return offset - 8
                if (offset <= 16) return offset - 9
                if (offset <= 19) return offset - 10
                return 9
            }
        }
        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}