package dev.samandar.uzpostCourier.presentation.delivery.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.uzpostCourier.domain.CourierParcel
import dev.samandar.uzpostCourier.domain.CourierRepository
import dev.samandar.uzpostCourier.domain.DeliveryType // 🔥 Sealed Class import
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeliveryState(
    val isLoading: Boolean = true,
    val parcel: CourierParcel? = null,
    val isUploading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class DeliveryViewModel @Inject constructor(
    private val repository: CourierRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DeliveryState())
    val state: StateFlow<DeliveryState> = _state.asStateFlow()

    fun loadParcelDetails(trackCode: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            repository.getParcelDetails(trackCode).fold(
                onSuccess = { fetchedParcel ->
                    _state.update { it.copy(isLoading = false, parcel = fetchedParcel) }
                },
                onFailure = { exception ->
                    _state.update { it.copy(isLoading = false, error = exception.localizedMessage ?: "Ma'lumot yuklanmadi") }
                }
            )
        }
    }

    /**
     * ✅ Professional: Safe Drop (Aqlli yetkazish) yakunlash
     */
    fun completeSafeDrop(trackCode: String, photoUri: Uri, lat: Double, lng: Double) {
        val type = DeliveryType.SafeDrop(photoUri, lat, lng)
        executeDelivery(trackCode, type)
    }

    /**
     * ✅ Professional: Standard (Qo'lga topshirish) yakunlash
     */
    fun completeStandardDelivery(trackCode: String) {
        executeDelivery(trackCode, DeliveryType.Standard)
    }

    /**
     * 🔥 MASTER FUNCTION: Barcha turdagi yetkazib berishlarni yagona mantiqqa birlashtiradi.
     * Bu kodni qisqartiradi va xatoliklarni bitta joyda boshqarish imkonini beradi.
     */
    private fun executeDelivery(trackCode: String, deliveryType: DeliveryType) {
        viewModelScope.launch {
            _state.update { it.copy(isUploading = true, error = null) }

            val result = repository.completeDelivery(trackCode, deliveryType)

            _state.update { currentState ->
                result.fold(
                    onSuccess = {
                        currentState.copy(isUploading = false, isSuccess = true)
                    },
                    onFailure = { exception ->
                        currentState.copy(
                            isUploading = false,
                            error = exception.localizedMessage ?: "Tizimda xatolik yuz berdi"
                        )
                    }
                )
            }
        }
    }


    // DeliveryViewModel.kt ichiga qo'shing

    /**
     * Oddiy jo'natmalarni mijoz QR-kodi orqali tasdiqlash
     */
    fun verifyAndCompleteStandardDelivery(trackCode: String, scannedPochtaId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isUploading = true) }

            // Repository orqali IDni tekshiramiz va yakunlaymiz
            val result = repository.verifyAndCompleteDelivery(trackCode, scannedPochtaId)

            _state.update { currentState ->
                result.fold(
                    onSuccess = { currentState.copy(isUploading = false, isSuccess = true) },
                    onFailure = { currentState.copy(isUploading = false, error = it.message) }
                )
            }
        }
    }

    // DeliveryViewModel.kt ichiga qo'shing
    fun clearDeliveryState() {
        _state.update { it.copy(isSuccess = false, error = null) }
    }
}