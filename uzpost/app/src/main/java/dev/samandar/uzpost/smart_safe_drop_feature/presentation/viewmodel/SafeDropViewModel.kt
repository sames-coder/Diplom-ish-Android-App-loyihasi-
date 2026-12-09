package dev.samandar.uzpost.smart_safe_drop_feature.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.uzpost.smart_safe_drop_feature.domain.model.SafeDropInfo
import dev.samandar.uzpost.smart_safe_drop_feature.domain.repository.OrderRepository
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.event.SafeDropEvent
import dev.samandar.uzpost.smart_safe_drop_feature.presentation.state.SafeDropState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class SafeDropViewModel @Inject constructor(
    private val repository: OrderRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SafeDropState())
    val state: StateFlow<SafeDropState> = _state.asStateFlow()

    fun onEvent(event: SafeDropEvent) {
        when (event) {
            // 📤 Jo'natuvchi
            is SafeDropEvent.OnSenderNameChanged -> _state.update { it.copy(senderName = event.name) }
            is SafeDropEvent.OnSenderPhoneChanged -> _state.update { it.copy(senderPhone = event.phone) }
            is SafeDropEvent.OnSenderAddressSelected -> _state.update {
                it.copy(senderAddress = event.address, senderLat = event.lat, senderLng = event.lng)
            }

            // 📥 Qabul qiluvchi
            is SafeDropEvent.OnReceiverNameChanged -> _state.update { it.copy(receiverName = event.name) }
            is SafeDropEvent.OnReceiverPhoneChanged -> _state.update { it.copy(receiverPhone = event.phone) }
            is SafeDropEvent.OnReceiverAddressSelected -> _state.update {
                it.copy(receiverAddress = event.address, receiverLat = event.lat, receiverLng = event.lng)
            }

            // 🔥 Safe Drop asosiy
            is SafeDropEvent.OnSafeDropToggled -> _state.update {
                it.copy(
                    isAllowed = event.isAllowed,
                    instruction = if (event.isAllowed) it.instruction else "",
                    instructionError = null,
                    isLeaveWithPerson = if (event.isAllowed) it.isLeaveWithPerson else false,
                    contactName = if (event.isAllowed) it.contactName else "",
                    contactPhone = if (event.isAllowed) it.contactPhone else ""
                )
            }
            is SafeDropEvent.OnInstructionChanged -> _state.update {
                if (event.text.length <= it.maxCharCount) {
                    it.copy(instruction = event.text, instructionError = null)
                } else {
                    it.copy(instructionError = "Maksimal harflar soniga yetdingiz")
                }
            }

            // 👤 Qo'shimcha shaxsga qoldirish
            is SafeDropEvent.OnToggleLeaveWithPerson -> _state.update {
                it.copy(
                    isLeaveWithPerson = event.isEnabled,
                    contactName = if (event.isEnabled) it.contactName else "",
                    contactPhone = if (event.isEnabled) it.contactPhone else ""
                )
            }
            is SafeDropEvent.OnContactNameChanged -> _state.update { it.copy(contactName = event.name) }
            is SafeDropEvent.OnContactPhoneChanged -> _state.update { it.copy(contactPhone = event.phone) }
        }
    }

    fun createOrder(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val currentState = _state.value

        // 🔥 1. Toza Validatsiya qismi
        if (!isOrderValid(currentState)) {
            onError("Jo'natuvchi yoki Qabul qiluvchi ma'lumotlari to'liq emas.")
            return
        }

        viewModelScope.launch {
            // 🔥 2. Kompleks matnlarni yig'ish (buildString bilan)
            val finalInstruction = buildString {
                append(currentState.instruction)
                if (currentState.isLeaveWithPerson) {
                    append("\nQo'shimcha shaxs: ${currentState.contactName}")
                    append("\nTel: ${formatPhone(currentState.contactPhone)}")
                }
            }

            val safeDropInfo = SafeDropInfo(
                isAllowed = currentState.isAllowed,
                instruction = finalInstruction
            )

            // 🔥 3. Repozitoriyga yuborish
            repository.createParcelOrder(
                trackCode = generateTrackCode(),
                senderName = currentState.senderName,
                senderPhone = formatPhone(currentState.senderPhone),

                // 🔥 MANZILLAR VA KOORDINATALAR (Shu yerdan Repozitoriyga uzatiladi)
                senderAddress = currentState.senderAddress,
                senderLat = currentState.senderLat ?: 0.0,
                senderLng = currentState.senderLng ?: 0.0,

                receiverName = currentState.receiverName,
                receiverPhone = formatPhone(currentState.receiverPhone),

                // 🔥 QABUL QILUVCHI MANZILLARI
                receiverAddress = currentState.receiverAddress,
                receiverLat = currentState.receiverLat ?: 0.0,
                receiverLng = currentState.receiverLng ?: 0.0,

                safeDropInfo = safeDropInfo,
                receiverPochtaId = currentState.receiverPochtaId
            ).onSuccess {
                onSuccess()
            }.onFailure { error ->
                onError(error.localizedMessage ?: "Server xatosi yuz berdi. Iltimos qayta urinib ko'ring.")
            }
        }
    }

    // =====================================================================
    // YORDAMCHI (HELPER) FUNKSIYALAR
    // =====================================================================

    private fun isOrderValid(state: SafeDropState): Boolean {
        return state.senderName.isNotBlank() && state.senderPhone.length >= 9 &&
                state.receiverName.isNotBlank() && state.receiverPhone.length >= 9
    }

    private fun generateTrackCode(): String {
        val randomId = UUID.randomUUID().toString().substring(0, 8).uppercase()
        return "CA${randomId}UZ"
    }

    private fun formatPhone(rawPhone: String): String {
        return if (rawPhone.startsWith("+998")) rawPhone else "+998$rawPhone"
    }
}