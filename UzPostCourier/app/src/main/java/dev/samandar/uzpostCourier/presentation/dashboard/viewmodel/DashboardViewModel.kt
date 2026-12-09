package dev.samandar.uzpostCourier.presentation.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.uzpostCourier.domain.CourierParcel
import dev.samandar.uzpostCourier.domain.CourierRepository
import dev.samandar.uzpostCourier.domain.ParcelStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardState(
    val isLoading: Boolean = true, // Boshida doim yuklanish bo'ladi
    val activeParcels: List<CourierParcel> = emptyList(),
    val completedParcels: List<CourierParcel> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: CourierRepository // Firebase bilan gaplashuvchi interfeys
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        fetchRealTimeParcels()
    }

    private fun fetchRealTimeParcels() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                repository.getAssignedParcels().collect { allParcels ->
                    _state.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            // 🔥 O'ZGARTIRILDI: Barcha tugatilmagan posilkalar ro'yxatda chiqadi!
                            activeParcels = allParcels.filter {
                                it.status != ParcelStatus.DELIVERED && it.status != ParcelStatus.DELIVERED_SAFE_DROP
                            },
                            completedParcels = allParcels.filter {
                                it.status == ParcelStatus.DELIVERED || it.status == ParcelStatus.DELIVERED_SAFE_DROP
                            }
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.localizedMessage) }
            }
        }
    }
}