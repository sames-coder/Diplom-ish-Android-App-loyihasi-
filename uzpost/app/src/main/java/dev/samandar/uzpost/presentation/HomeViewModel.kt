package dev.samandar.uzpost.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.samandar.uzpost.calculator_feature.domain.usecase.CalculateParcelPriceUseCase
import dev.samandar.uzpost.domain.CardInfo
import dev.samandar.uzpost.domain.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val trackInput     : String       = "",
    val cards          : List<CardInfo> = emptyList(),
    val isCardsLoading : Boolean      = false,
    val trackError     : String?      = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val trackParcelUseCase : CalculateParcelPriceUseCase,
    private val financeRepository  : FinanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { loadCards() }

    fun onTrackInputChange(value: String) {
        _uiState.update { it.copy(trackInput = value, trackError = null) }
    }

    fun onTrackSubmit(onNavigate: (String) -> Unit) {
        val code = _uiState.value.trackInput.trim()
        if (code.isBlank()) {
            _uiState.update { it.copy(trackError = "Track kodni kiriting") }
            return
        }
        onNavigate(code)
    }

    private fun loadCards() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCardsLoading = true) }
            financeRepository.getCards()
                .onSuccess { cards -> _uiState.update { it.copy(cards = cards, isCardsLoading = false) } }
                .onFailure { _uiState.update { it.copy(isCardsLoading = false) } }
        }
    }
}