package dev.samandar.uzpost.calculator_feature.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AllInbox
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.MarkunreadMailbox
import androidx.compose.material.icons.outlined.MoveToInbox
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationResult
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelType
import dev.samandar.uzpost.calculator_feature.viewmodel.CalculatorViewModel
import dev.samandar.uzpost.ui.theme.NeutralBackground
import dev.samandar.uzpost.ui.theme.NeutralBorder
import dev.samandar.uzpost.ui.theme.NeutralText
import dev.samandar.uzpost.ui.theme.NeutralTextSub
import dev.samandar.uzpost.ui.theme.NeutralWhite
import dev.samandar.uzpost.ui.theme.UzPostBlue
import dev.samandar.uzpost.ui.theme.UzPostBlueLight
import dev.samandar.uzpost.ui.theme.UzPostBlueMid
import java.text.NumberFormat
import java.util.Locale

// ═══════════════════════════════════════════════════════════════════════════════
//  CalculatorScreen
// ═══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onBack: () -> Unit,
    onOpenArMeasure: () -> Unit,
    viewModel: CalculatorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val resultSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Yangi UI State: Turlarni tanlash oynasini ochish/yopish uchun
    var showParcelTypeSheet by remember { mutableStateOf(false) }

    // ── Jo'natma turlarini tanlash Bottom Sheet ────────────────────────────────
    if (showParcelTypeSheet) {
        ParcelTypeSelectionSheet(
            selectedType = state.selectedType,
            onSelect = { type ->
                viewModel.onParcelTypeSelected(type)
                showParcelTypeSheet = false
            },
            onDismiss = { showParcelTypeSheet = false }
        )
    }

    // ── Natijalar Bottom Sheet ─────────────────────────────────────────────────
    if (state.showResultSheet && state.result != null) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissResultSheet,
            sheetState = resultSheetState,
            containerColor = NeutralWhite,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = {
                Box(
                    Modifier
                        .padding(top = 12.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(NeutralBorder)
                )
            }
        ) {
            ResultSheet(
                result = state.result!!,
                isBilledByVol = state.result!!.isBilledByVolume,
                volumetricGram = state.result!!.volumetricWeightGram,
                onCreateParcel = {
                    viewModel.dismissResultSheet()
                    onBack()
                },
                onDismiss = viewModel::dismissResultSheet
            )
        }
    }

    Scaffold(
        containerColor = NeutralBackground,
        topBar = {
            CalcTopBar(onBack = onBack)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {

            Spacer(Modifier.height(20.dp))

            // ── Section: Mamlakat ──────────────────────────────────────────────
            SectionLabel("Mamlakat")
            Spacer(Modifier.height(8.dp))

            AddressCard(
                fromAddress = state.fromAddress,
                toAddress = state.toAddress,
                toError = state.toAddressError,
                onFromChange = viewModel::onFromAddressChange,
                onToChange = viewModel::onToAddressChange
            )

            Spacer(Modifier.height(8.dp))

            // Info link
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 4.dp)
            ) {
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = null,
                    tint = UzPostBlueMid,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Jo'natmalarni yuborish bo'yicha qo'llanma",
                    color = UzPostBlueMid,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(24.dp))

            // ── Section: Jo'natma turini tanlang (OPTIMALLASHTIRILGAN) ─────────
            SectionLabel("Jo'natma turini tanlang")
            Spacer(Modifier.height(8.dp))

            // Ekranda faqat tanlangan 1 ta tur ko'rinadi
            SelectedParcelTypeCard(
                selectedType = state.selectedType,
                onClick = { showParcelTypeSheet = true }
            )

            Spacer(Modifier.height(24.dp))

            // ── Section: Vazn ──────────────────────────────────────────────────
            SectionLabel("Jo'natma vazni (gr)")
            Spacer(Modifier.height(8.dp))

            WeightInputField(
                value = state.weightInput,
                error = state.weightError,
                onChange = viewModel::onWeightChange
            )

            Spacer(Modifier.height(16.dp))

            // ── AR Measure Card ────────────────────────────────────────────────
            ArMeasureCard(
                isArMeasured = state.isArMeasured,
                lengthCm = state.arLengthCm,
                widthCm = state.arWidthCm,
                heightCm = state.arHeightCm,
                volumetricGram = viewModel.volumetricWeightGram(state),
                onMeasureClick = onOpenArMeasure,
                onClear = viewModel::clearArMeasurement
            )

            Spacer(Modifier.height(28.dp))

            // ── Error message ──────────────────────────────────────────────────
            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    textAlign = TextAlign.Center
                )
            }

            // ── Calculate Button ───────────────────────────────────────────────
            Button(
                onClick = viewModel::calculate,
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = UzPostBlueMid,
                    contentColor = Color.White
                )
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Hisoblash",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  YANGI: Ekranda turadigan bitta tugma (Tanlangan tur)
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun SelectedParcelTypeCard(
    selectedType: ParcelType,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NeutralWhite,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, NeutralBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Parcel icon
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(UzPostBlueLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getIconForParcelType(selectedType),
                        contentDescription = selectedType.label,
                        tint = UzPostBlueMid,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = selectedType.label,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NeutralText
                    )
                    Text(
                        text = "Maksimal vazn: ${formatWeight(selectedType.maxWeightGram)}",
                        fontSize = 12.sp,
                        color = NeutralTextSub
                    )
                }
            }
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = NeutralTextSub
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  YANGI: Jo'natma turlari ro'yxati (Bottom Sheet)
// ═══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ParcelTypeSelectionSheet(
    selectedType: ParcelType,
    onSelect: (ParcelType) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NeutralBackground, // Ochiq kulrang fon rasmdagidek
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(NeutralBorder)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Ro'yxatni skroll qilish imkoniyati (agar turlar 10+ bo'lsa)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp) // Kartalar orasidagi joy
            ) {
                ParcelType.entries.forEach { type ->
                    val isSelected = type == selectedType

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = NeutralWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) UzPostBlueMid else NeutralBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelect(type) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Parcel icon
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) UzPostBlueMid else UzPostBlueLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getIconForParcelType(type),
                                        contentDescription = type.label,
                                        tint = if (isSelected) Color.White else UzPostBlueMid,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = type.label,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) UzPostBlueMid else NeutralText
                                    )
                                    Text(
                                        text = "Maksimal vazn: ${formatWeight(type.maxWeightGram)}",
                                        fontSize = 12.sp,
                                        color = NeutralTextSub
                                    )
                                }
                            }
                            Icon(
                                Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = if (isSelected) UzPostBlueMid else NeutralTextSub
                            )
                        }
                    }
                }
            }
        }
    }
}

// Yordamchi funksiya: Turlarga qarab ikonkalarni belgilash
private fun getIconForParcelType(type: ParcelType) = when (type) {
    ParcelType.POSILKA -> Icons.Outlined.Inventory2           // Quti
    ParcelType.BIR_QADAM_QOPSIZ -> Icons.Outlined.LocalShipping // Tezkor yetkazish/Mashina
    ParcelType.MAYDA_PAKET -> Icons.Outlined.MarkunreadMailbox  // Paket
    ParcelType.XAT -> Icons.Outlined.Mail                       // Konvert
    ParcelType.BANDEROL -> Icons.Outlined.DynamicFeed           // O'ram/Qog'ozlar
    ParcelType.POCHTOMAT -> Icons.Outlined.AllInbox             // Yacheykalar (Pochtomat)
}

private fun formatWeight(grams: Int): String =
    if (grams >= 1000) "${grams / 1000} 000 gr" else "$grams gr"

// ═══════════════════════════════════════════════════════════════════════════════
//  Top Bar va Address Card (O'zgartirishsiz qoldi)
// ═══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalcTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Jo'natma narxini hisoblash",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = NeutralText
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Orqaga",
                    tint = NeutralText
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NeutralWhite
        )
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = UzPostBlueMid
    )
}

@Composable
private fun AddressCard(
    fromAddress: String,
    toAddress: String,
    toError: String?,
    onFromChange: (String) -> Unit,
    onToChange: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NeutralWhite,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, NeutralBorder, RoundedCornerShape(16.dp))
    ) {
        Column {
            AddressRow("Qayerdan", fromAddress, "Shahar yoki viloyat", onFromChange, showDivider = true)
            AddressRow("Qayerga", toAddress, "Angren sh.", onToChange, isError = toError != null, showDivider = false)
            if (toError != null) {
                Text(
                    text = toError,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun AddressRow(
    label: String, value: String, placeholder: String,
    onChange: (String) -> Unit, isError: Boolean = false, showDivider: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = NeutralTextSub, fontSize = 13.sp, modifier = Modifier.width(72.dp))
        Box(Modifier.width(1.dp).height(32.dp).background(NeutralBorder))
        Spacer(Modifier.width(12.dp))
        BasicTextField_Compat(value, placeholder, onChange, isError, Modifier.weight(1f))
    }
    if (showDivider) HorizontalDivider(color = NeutralBorder, thickness = 0.8.dp)
}

@Composable
private fun BasicTextField_Compat(
    value: String, placeholder: String, onChange: (String) -> Unit,
    isError: Boolean = false, modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onChange,
        textStyle = androidx.compose.ui.text.TextStyle(
            fontSize = 14.sp, color = if (isError) MaterialTheme.colorScheme.error else NeutralText
        ),
        singleLine = true,
        decorationBox = { innerTextField ->
            Box(modifier.padding(vertical = 14.dp)) {
                if (value.isEmpty()) Text(placeholder, color = NeutralTextSub, fontSize = 14.sp)
                innerTextField()
            }
        }
    )
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Weight Input Field
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun WeightInputField(
    value: String, error: String?, onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        placeholder = { Text("masalan: 500", color = NeutralTextSub.copy(0.5f)) },
        suffix = { Text("gr", color = NeutralTextSub, fontSize = 14.sp) },
        isError = error != null,
        supportingText = error?.let { msg -> { Text(msg, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true, shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = NeutralBorder, focusedBorderColor = UzPostBlueMid,
            unfocusedContainerColor = NeutralWhite, focusedContainerColor = NeutralWhite,
            errorContainerColor = NeutralWhite
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// ═══════════════════════════════════════════════════════════════════════════════
//  AR Measure Card
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun ArMeasureCard(
    isArMeasured: Boolean, lengthCm: Float?, widthCm: Float?, heightCm: Float?,
    volumetricGram: Int?, onMeasureClick: () -> Unit, onClear: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isArMeasured) UzPostBlueLight else NeutralWhite,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp, color = if (isArMeasured) UzPostBlueMid else NeutralBorder,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                            .background(if (isArMeasured) UzPostBlueMid else UzPostBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.ViewInAr, contentDescription = null,
                            tint = if (isArMeasured) Color.White else UzPostBlueMid,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text("AR orqali o'lchash", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = NeutralText)
                        Text("Kamera bilan qutini o'lchang", fontSize = 11.sp, color = NeutralTextSub)
                    }
                }
                if (isArMeasured) {
                    IconButton(onClick = onClear, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "O'chirish", tint = NeutralTextSub, modifier = Modifier.size(18.dp))
                    }
                }
            }

            AnimatedVisibility(visible = isArMeasured, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        DimensionChip("Uzunlik", lengthCm, "cm", Modifier.weight(1f))
                        DimensionChip("Kenglik", widthCm, "cm", Modifier.weight(1f))
                        DimensionChip("Balandlik", heightCm, "cm", Modifier.weight(1f))
                    }
                    if (volumetricGram != null) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp), color = UzPostBlueMid.copy(alpha = 0.10f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Hajmiy vazn:", fontSize = 12.sp, color = NeutralText)
                                Text("$volumetricGram gr", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = UzPostBlueMid)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onMeasureClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = UzPostBlueMid),
                        border = androidx.compose.foundation.BorderStroke(1.dp, UzPostBlueMid)
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Qayta o'lchash", fontSize = 13.sp)
                    }
                }
            }

            AnimatedVisibility(visible = !isArMeasured, enter = fadeIn(), exit = fadeOut()) { Spacer(Modifier.height(12.dp)) }
            if (!isArMeasured) {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onMeasureClick, modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UzPostBlueMid, contentColor = Color.White)
                ) {
                    Icon(Icons.Outlined.ViewInAr, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("AR orqali o'lchashni boshlash", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun DimensionChip(label: String, value: Float?, unit: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(10.dp), color = NeutralWhite, modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 10.sp, color = NeutralTextSub)
            Text("${value?.let { "%.1f".format(it) } ?: "--"} $unit", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NeutralText)
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
//  Result Bottom Sheet
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun ResultSheet(
    result: ParcelCalculationResult, isBilledByVol: Boolean, volumetricGram: Int?,
    onCreateParcel: () -> Unit, onDismiss: () -> Unit,
) {
    val formattedPrice = NumberFormat.getNumberInstance(Locale("uz", "UZ")).format(result.estimatedPrice)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text("Umumiy narx: (taxminan)", fontSize = 14.sp, color = NeutralTextSub, fontWeight = FontWeight.Normal)
        Spacer(Modifier.height(6.dp))
        Text("$formattedPrice UZS", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = UzPostBlueMid)
        Spacer(Modifier.height(14.dp))

        if (isBilledByVol && volumetricGram != null) {
            Surface(shape = RoundedCornerShape(10.dp), color = UzPostBlueLight, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = UzPostBlueMid, modifier = Modifier.size(16.dp))
                    Text("Hajmiy vazn ($volumetricGram gr) haqiqiy vazndan katta — narx hajm bo'yicha hisoblandi.", fontSize = 12.sp, color = UzPostBlue, lineHeight = 17.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Hisoblangan vazn:", fontSize = 13.sp, color = NeutralTextSub)
            Text("${result.billedWeightGram} gr", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = NeutralText)
        }
        Spacer(Modifier.height(12.dp))
        Text("Yakuniy narx vazn o'zgarishiga va qo'shimcha xizmatlarning qo'shilishiga qarab o'zgarishi mumkin", fontSize = 12.sp, color = NeutralTextSub, lineHeight = 17.sp)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onCreateParcel, modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = UzPostBlueMid, contentColor = Color.White)
        ) { Text("Jo'natma yaratish", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.height(8.dp))
    }
}