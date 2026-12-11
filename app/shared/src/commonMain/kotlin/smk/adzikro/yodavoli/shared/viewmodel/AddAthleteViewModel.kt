package smk.adzikro.yodavoli.shared.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import smk.adzikro.yodavoli.core.athlete.AthleteDraft
import smk.adzikro.yodavoli.core.athlete.AthleteUseCases
import smk.adzikro.yodavoli.core.athlete.Gender
import smk.adzikro.yodavoli.core.athlete.PlayerPosition

data class AddAthleteUiState(
    val name: String = "",
    val birthDateStr: String = "2006-05-12",
    val gender: Gender = Gender.MALE,
    val position: PlayerPosition = PlayerPosition.OUTSIDE_HITTER,
    val clubId: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class AddAthleteViewModel(
    private val athleteUseCases: AthleteUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddAthleteUiState())
    val uiState: StateFlow<AddAthleteUiState> = _uiState.asStateFlow()

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value, errorMessage = null) }
    }

    fun onBirthDateChanged(value: String) {
        _uiState.update { it.copy(birthDateStr = value, errorMessage = null) }
    }

    fun onGenderChanged(value: Gender) {
        _uiState.update { it.copy(gender = value, errorMessage = null) }
    }

    fun onPositionChanged(value: PlayerPosition) {
        _uiState.update { it.copy(position = value, errorMessage = null) }
    }

    fun onClubIdChanged(value: String) {
        _uiState.update { it.copy(clubId = value, errorMessage = null) }
    }

    fun saveAthlete() {
        val state = _uiState.value
        if (state.isLoading) return

        if (state.name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama atlet tidak boleh kosong") }
            return
        }

        val localDate = try {
            LocalDate.parse(state.birthDateStr.trim())
        } catch (e: Exception) {
            LocalDate(2006, 1, 1)
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val draft = AthleteDraft(
                name = state.name.trim(),
                birthDate = localDate,
                gender = state.gender,
                position = state.position,
                clubId = state.clubId.ifBlank { null }
            )

            athleteUseCases.createAthlete(draft).fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Gagal menyimpan data atlet"
                        )
                    }
                }
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
