package smk.adzikro.yodavoli.shared.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.usecase.IdentifyTalentUseCase
import smk.adzikro.yodavoli.core.usecase.TalentIdentificationResult

/**
 * State untuk proses identifikasi keberbakatan.
 */
sealed interface IdentifyTalentState {
    data object Idle : IdentifyTalentState
    data object Loading : IdentifyTalentState
    data class Success(val result: TalentIdentificationResult) : IdentifyTalentState
    data class Error(val message: String) : IdentifyTalentState
}

/**
 * ViewModel orkestrasi identifikasi bakat.
 * Siap di-inject via Koin.
 */
class IdentifyTalentViewModel(
    private val identifyTalentUseCase: IdentifyTalentUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<IdentifyTalentState>(IdentifyTalentState.Idle)
    val state: StateFlow<IdentifyTalentState> = _state.asStateFlow()

    /**
     * Menjalankan proses identifikasi.
     */
    fun identify(
        athleteId: String,
        position: PlayerPosition = PlayerPosition.UNIVERSAL
    ) {
        if (athleteId.isBlank()) {
            _state.value = IdentifyTalentState.Error("ID Atlet tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            _state.value = IdentifyTalentState.Loading

            identifyTalentUseCase(
                athleteId = athleteId,
                preferredPosition = position
            ).fold(
                onSuccess = { result ->
                    _state.value = IdentifyTalentState.Success(result)
                },
                onFailure = { throwable ->
                    _state.value = IdentifyTalentState.Error(
                        throwable.message ?: "Terjadi kesalahan saat identifikasi"
                    )
                }
            )
        }
    }

    /**
     * Mengembalikan state ke Idle (misalnya setelah dialog ditutup).
     */
    fun reset() {
        _state.value = IdentifyTalentState.Idle
    }
}
