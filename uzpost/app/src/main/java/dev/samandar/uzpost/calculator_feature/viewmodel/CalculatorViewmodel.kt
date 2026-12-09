package dev.samandar.uzpost.calculator_feature.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationRequest
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelCalculationResult
import dev.samandar.uzpost.calculator_feature.domain.model.ParcelType
import dev.samandar.uzpost.calculator_feature.domain.usecase.CalculateParcelPriceUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── UI State ─────────────────────────────────────────────────────────────────

data class CalculatorUiState(
    val fromAddress      : String               = "Узбекистан, Тошкент",
    val toAddress        : String               = "",
    val toAddressError   : String?              = null,
    val weightInput      : String               = "",
    val weightError      : String?              = null,
    val selectedType     : ParcelType = ParcelType.POSILKA,
    // AR measured dimensions (cm) – null until AR is used
    val arLengthCm       : Float?               = null,
    val arWidthCm        : Float?               = null,
    val arHeightCm       : Float?               = null,
    val isArMeasured     : Boolean              = false,
    // Calculation result
    val result           : ParcelCalculationResult? = null,
    val isLoading        : Boolean              = false,
    val errorMessage     : String?              = null,
    val showResultSheet  : Boolean              = false
)

// ─── ViewModel ────────────────────────────────────────────────────────────────

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val calculatePriceUseCase: CalculateParcelPriceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    // ── Input handlers ────────────────────────────────────────────────────────

    fun onFromAddressChange(value: String) =
        _uiState.update { it.copy(fromAddress = value) }

    fun onToAddressChange(value: String) =
        _uiState.update { it.copy(toAddress = value, toAddressError = null) }

    fun onWeightChange(value: String) {
        // Allow only digits, max 6 chars
        val filtered = value.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(weightInput = filtered, weightError = null) }
    }

    fun onParcelTypeSelected(type: ParcelType) =
        _uiState.update { it.copy(selectedType = type) }

    // ── AR result callback ────────────────────────────────────────────────────

    fun onArMeasurementComplete(lengthCm: Float, widthCm: Float, heightCm: Float) {
        _uiState.update {
            it.copy(
                arLengthCm   = lengthCm,
                arWidthCm    = widthCm,
                arHeightCm   = heightCm,
                isArMeasured = true
            )
        }
    }

    fun clearArMeasurement() =
        _uiState.update { it.copy(arLengthCm = null, arWidthCm = null, arHeightCm = null, isArMeasured = false) }

    // ── Calculate ─────────────────────────────────────────────────────────────

    fun calculate() {
        val state = _uiState.value
        if (!validate(state)) return

        val weightGram = state.weightInput.toIntOrNull() ?: 0
        val request = ParcelCalculationRequest(
            fromAddress = state.fromAddress,
            toAddress = state.toAddress,
            weightGram = weightGram,
            parcelType = state.selectedType,
            lengthCm = state.arLengthCm,
            widthCm = state.arWidthCm,
            heightCm = state.arHeightCm
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            calculatePriceUseCase(request)
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            result          = result,
                            isLoading       = false,
                            showResultSheet = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading    = false,
                            errorMessage = error.message ?: "Xato yuz berdi"
                        )
                    }
                }
        }
    }

    fun dismissResultSheet() =
        _uiState.update { it.copy(showResultSheet = false) }

    // ── Validation ────────────────────────────────────────────────────────────

    private fun validate(state: CalculatorUiState): Boolean {
        var valid = true
        if (state.toAddress.isBlank()) {
            _uiState.update { it.copy(toAddressError = "Yetkazish manzilini kiriting") }
            valid = false
        }
        val weight = state.weightInput.toIntOrNull()
        when {
            weight == null || weight <= 0 -> {
                _uiState.update { it.copy(weightError = "Vaznni kiriting") }
                valid = false
            }
            weight > state.selectedType.maxWeightGram -> {
                _uiState.update {
                    it.copy(weightError = "Maksimal vazn: ${state.selectedType.maxWeightGram / 1000} kg")
                }
                valid = false
            }
        }
        return valid
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Volumetric weight in grams from AR dimensions */
    fun volumetricWeightGram(state: CalculatorUiState): Int? {
        val l = state.arLengthCm ?: return null
        val w = state.arWidthCm  ?: return null
        val h = state.arHeightCm ?: return null
        return ((l * w * h) / 5_000f * 1000).toInt()
    }
}