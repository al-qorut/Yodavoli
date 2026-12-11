package smk.adzikro.yodavoli.shared.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import smk.adzikro.yodavoli.core.athlete.Athlete
import smk.adzikro.yodavoli.core.athlete.AthleteUseCases
import smk.adzikro.yodavoli.core.data.remote.AnalysisApi

/**
 * State untuk daftar atlet.
 */
data class AthleteListState(
    val athletes: List<Athlete> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedClubId: String? = null
)

/**
 * ViewModel untuk menampilkan & mengelola daftar atlet.
 */
class AthleteListViewModel(
    private val athleteUseCases: AthleteUseCases,
    private val analysisApi: AnalysisApi
) : ViewModel() {

    private val _state = MutableStateFlow(AthleteListState())
    val state: StateFlow<AthleteListState> = _state.asStateFlow()

    fun checkAthleteAnalysisStatus(
        athleteId: String,
        onHasBeenAnalyzed: (String) -> Unit,
        onNotAnalyzed: (String) -> Unit
    ) {
        viewModelScope.launch {
            analysisApi.getLatestResult(athleteId).fold(
                onSuccess = { result ->
                    if (result != null) {
                        onHasBeenAnalyzed(athleteId)
                    } else {
                        onNotAnalyzed(athleteId)
                    }
                },
                onFailure = {
                    onNotAnalyzed(athleteId)
                }
            )
        }
    }

    /**
     * Memuat daftar atlet (opsional filter klub).
     */
    fun loadAthletes(clubId: String? = null) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    selectedClubId = clubId
                )
            }

            athleteUseCases.getAthletes(clubId).fold(
                onSuccess = { list ->
                    _state.update {
                        it.copy(
                            athletes = list,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Gagal memuat data atlet"
                        )
                    }
                }
            )
        }
    }

    /**
     * Mencari atlet berdasarkan nama.
     */
    fun search(query: String) {
        _state.update { it.copy(searchQuery = query) }

        if (query.isBlank()) {
            // Kembali ke daftar penuh
            loadAthletes(_state.value.selectedClubId)
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            athleteUseCases.searchAthletes(query).fold(
                onSuccess = { list ->
                    _state.update {
                        it.copy(
                            athletes = list,
                            isLoading = false
                        )
                    }
                },
                onFailure = { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Gagal mencari atlet"
                        )
                    }
                }
            )
        }
    }

    /**
     * Menghapus atlet lalu refresh daftar.
     */
    fun deleteAthlete(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            athleteUseCases.deleteAthlete(id).fold(
                onSuccess = {
                    // Hapus dari list lokal agar UI langsung update
                    _state.update { current ->
                        current.copy(
                            athletes = current.athletes.filter { it.id != id },
                            isLoading = false
                        )
                    }
                },
                onFailure = { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Gagal menghapus atlet"
                        )
                    }
                }
            )
        }
    }

    /**
     * Membersihkan pesan error.
     */
    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }
}
