package smk.adzikro.yodavoli.shared.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import smk.adzikro.yodavoli.core.data.remote.AnalysisApi
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.measurement.MeasurementItemDraft
import smk.adzikro.yodavoli.core.measurement.MeasurementRepository
import smk.adzikro.yodavoli.core.measurement.MeasurementSessionDraft
import smk.adzikro.yodavoli.core.measurement.NormRange
import smk.adzikro.yodavoli.core.measurement.SaveMeasurementSessionUseCase
import smk.adzikro.yodavoli.core.usecase.IdentifyTalentUseCase
import kotlin.time.Clock

data class InputPengukuranUiState(
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val warnings: List<String> = emptyList(),
    val isSuccess: Boolean = false
)

class InputPengukuranViewModel(
    private val measurementRepository: MeasurementRepository,
    private val saveMeasurementSessionUseCase: SaveMeasurementSessionUseCase,
    private val analysisApi: AnalysisApi,
    private val identifyTalentUseCase: IdentifyTalentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InputPengukuranUiState())
    val uiState: StateFlow<InputPengukuranUiState> = _uiState.asStateFlow()

    private val _existingMeasurements = MutableStateFlow<Map<String, Double>>(emptyMap())
    val existingMeasurements: StateFlow<Map<String, Double>> = _existingMeasurements.asStateFlow()

    fun loadExistingMeasurements(athleteId: String) {
        _uiState.update { InputPengukuranUiState() } // Reset UI state (isSuccess = false) agar tidak langsung auto-navigate
        viewModelScope.launch {
            measurementRepository.getLatest(athleteId).onSuccess { list ->
                val map = list.associate { NormRange.normalizeCode(it.subIndicatorCode) to it.value }
                _existingMeasurements.value = map
            }
        }
    }

    fun resetUiState() {
        _uiState.update { InputPengukuranUiState() }
    }

    fun saveMeasurements(athleteId: String, inputs: Map<String, Double>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, warnings = emptyList()) }

            if (inputs.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Harap isi setidaknya satu data pengukuran sebelum menyimpan."
                    )
                }
                return@launch
            }

            // 1. Konversi Map dari UI (hanya nilai yang diinput oleh user) ke List<MeasurementItemDraft>
            val items = inputs.mapNotNull { (code, value) ->
                val normalizedCode = NormRange.normalizeCode(code)
                val norm = NormRange.get(normalizedCode)
                val unit = norm?.unit ?: ""

                val indicatorType = when {
                    normalizedCode.startsWith("ANT_") -> IndicatorType.ANTHROPOMETRIC
                    normalizedCode.startsWith("FIS_") -> IndicatorType.PHYSIOLOGICAL
                    normalizedCode.startsWith("BIO_") -> IndicatorType.BIOMOTOR
                    normalizedCode.startsWith("PSI_") -> IndicatorType.PSYCHOLOGICAL
                    normalizedCode.startsWith("TEK_") -> IndicatorType.TECHNICAL
                    else -> null
                }

                if (indicatorType != null) {
                    MeasurementItemDraft(
                        indicatorType = indicatorType,
                        subIndicatorCode = normalizedCode,
                        value = value,
                        unit = unit
                    )
                } else null
            }

            if (items.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Tidak ada data pengukuran yang valid untuk disimpan."
                    )
                }
                return@launch
            }

            // 2. Buat Draft Sesi
            val sessionDraft = MeasurementSessionDraft(
                athleteId = athleteId,
                date = Clock.System.now(),
                items = items
            )

            // 3. Panggil UseCase Simpan
            val result = saveMeasurementSessionUseCase(sessionDraft)

            result.onSuccess { saveResult ->
                // 4. Panggil API Analisis di Server, jika gagal/offline gunakan fallback analisis lokal
                analysisApi.identify(athleteId = athleteId).fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                isSuccess = true,
                                warnings = saveResult.warnings
                            )
                        }
                    },
                    onFailure = {
                        identifyTalentUseCase(athleteId = athleteId).fold(
                            onSuccess = {
                                _uiState.update {
                                    it.copy(
                                        isSaving = false,
                                        isSuccess = true,
                                        warnings = saveResult.warnings
                                    )
                                }
                            },
                            onFailure = { exception ->
                                _uiState.update {
                                    it.copy(
                                        isSaving = false,
                                        errorMessage = exception.message ?: "Gagal menjalankan analisis."
                                    )
                                }
                            }
                        )
                    }
                )
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = exception.message ?: "Gagal menyimpan data."
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
