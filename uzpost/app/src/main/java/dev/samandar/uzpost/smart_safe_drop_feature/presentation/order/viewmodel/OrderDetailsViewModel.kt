package dev.samandar.uzpost.smart_safe_drop_feature.presentation.order.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.OrderStatus
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.SafeDropInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class OrderDetailsState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val trackCode: String = "",
    val currentStatus: OrderStatus = OrderStatus.CREATED,
    val statusHistory: List<StatusHistoryItem> = emptyList(),
    val safeDropInfo: SafeDropInfo? = null
)

data class StatusHistoryItem(
    val status: OrderStatus,
    val timestamp: String,
    val isCompleted: Boolean
)

@HiltViewModel
class OrderDetailsViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    savedStateHandle: SavedStateHandle // Navigatsiyadan kelgan trackCode ni ushlaydi
) : ViewModel() {

    private val _state = MutableStateFlow(OrderDetailsState())
    val state: StateFlow<OrderDetailsState> = _state.asStateFlow()

    init {
        // Navigatsiyadan bosilgan aniq posilka kodini olamiz
        val trackCode = savedStateHandle.get<String>("trackCode") ?: ""
        if (trackCode.isNotEmpty()) {
            loadRealOrderDetails(trackCode)
        }
    }

    private fun loadRealOrderDetails(trackCode: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, trackCode = trackCode) }

            try {
                // 1. Firebase'dan aniq shu hujjatni o'qib kelamiz
                val document = firestore.collection("parcels").document(trackCode).get().await()

                if (document.exists()) {
                    val statusStr = document.getString("status") ?: "CREATED"
                    val createdAt = document.getLong("createdAt") ?: 0L

                    // String'ni bizning Enum'ga o'g'iramiz
                    val currentStatus = getStatusEnum(statusStr)

                    // SafeDrop ma'lumotlarini o'qish (Agar mavjud bo'lsa)
                    val safeDropMap = document.get("safeDropInfo") as? Map<String, Any>
                    val safeDropInfo = safeDropMap?.let {
                        SafeDropInfo(
                            isAllowed = it["isAllowed"] as? Boolean ?: false,
                            instruction = it["instruction"] as? String,
                            proofImageUrl = it["proofImageUrl"] as? String,
                            dropLatitude = it["dropLatitude"] as? Double,
                            dropLongitude = it["dropLongitude"] as? Double,
                            droppedAtTimestamp = it["droppedAtTimestamp"] as? Long
                        )
                    }

                    // 2. 🔥 ENG ASOSIY QISM: Xronologiyani (Galichkalarni) dinamik hisoblash
                    val dynamicTimeline = generateTimeline(currentStatus, createdAt)

                    // State'ni yangilaymiz
                    _state.update {
                        it.copy(
                            isLoading = false,
                            currentStatus = currentStatus,
                            statusHistory = dynamicTimeline,
                            safeDropInfo = safeDropInfo
                        )
                    }
                } else {
                    _state.update { it.copy(isLoading = false, error = "Jo'natma topilmadi") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.localizedMessage) }
            }
        }
    }

    // Holat (Status) matnini Enum'ga xavfsiz aylantirish
    private fun getStatusEnum(statusStr: String): OrderStatus {
        return try {
            OrderStatus.valueOf(statusStr)
        } catch (e: Exception) {
            OrderStatus.CREATED
        }
    }

    // Galichkalar va vaqtlarni mantiqiy hisoblab beruvchi funksiya
    private fun generateTimeline(currentStatus: OrderStatus, createdAt: Long): List<StatusHistoryItem> {
        // Tizimdagi standart yo'nalish
        val standardFlow = listOf(
            OrderStatus.CREATED,
            OrderStatus.AT_POST_OFFICE,
            OrderStatus.IN_TRANSIT,
            OrderStatus.OUT_FOR_DELIVERY,
            OrderStatus.DELIVERED // Asosiy yetkazilish nuqtasi
        )

        // Hozirgi holatni ro'yxatdagi indeksi (Agar Safe Drop bo'lsa, uni oxirgi nuqta deb olamiz)
        val normalizedCurrentStatus = if (currentStatus == OrderStatus.DELIVERED_SAFE_DROP) OrderStatus.DELIVERED else currentStatus
        val currentIndex = standardFlow.indexOf(normalizedCurrentStatus).takeIf { it >= 0 } ?: 0

        val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("uz", "UZ"))
        val createdDate = if (createdAt > 0) sdf.format(Date(createdAt)) else ""

        return standardFlow.mapIndexed { index, flowStatus ->
            // Agar indeks hozirgi holatdan kichik yoki teng bo'lsa, galichka yonadi!
            val isCompleted = index <= currentIndex

            val timeString = when {
                index == 0 -> createdDate // 1-qadam vaqti aniq
                isCompleted -> "Bajarildi"
                else -> "Kutilmoqda" // Hali yetib bormagan qadamlar xiralashib turadi
            }

            // Agar u oxirgi qadam bo'lsa va SafeDrop qilingan bo'lsa, UI'ga SafeDrop enumini beramiz
            val finalStatusEnum = if (flowStatus == OrderStatus.DELIVERED && currentStatus == OrderStatus.DELIVERED_SAFE_DROP) {
                OrderStatus.DELIVERED_SAFE_DROP
            } else {
                flowStatus
            }

            StatusHistoryItem(
                status = finalStatusEnum,
                timestamp = timeString,
                isCompleted = isCompleted
            )
        }
    }
}