package smk.adzikro.yodavoli.shared.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.measurement.MeasurementItemDraft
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
    private val saveMeasurementSessionUseCase: SaveMeasurementSessionUseCase,
    private val identifyTalentUseCase: IdentifyTalentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InputPengukuranUiState())
    val uiState: StateFlow<InputPengukuranUiState> = _uiState.asStateFlow()

    fun saveMeasurements(athleteId: String, inputs: Map<String, Double>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, warnings = emptyList()) }

            // Auto-fill missing or empty inputs with ideal values from NormRange
            val completeInputs = NormRange.norms.mapKeys { it.key }.mapValues { (code, norm) ->
                inputs[code] ?: norm.ideal
            }

            // 1. Konversi Map dari UI ke List<MeasurementItemDraft>
            val items = completeInputs.mapNotNull { (code, value) ->
                val norm = NormRange.get(code)
                val unit = norm?.unit ?: ""

                val indicatorType = when {
                    code.startsWith("ANT_") -> IndicatorType.ANTHROPOMETRIC
                    code.startsWith("FIS_") -> IndicatorType.PHYSIOLOGICAL
                    code.startsWith("BIO_") -> IndicatorType.BIOMOTOR
                    code.startsWith("PSI_") -> IndicatorType.PSYCHOLOGICAL
                    code.startsWith("TEK_") -> IndicatorType.TECHNICAL
                    else -> null
                }

                if (indicatorType != null) {
                    MeasurementItemDraft(
                        indicatorType = indicatorType,
                        subIndicatorCode = code,
                        value = value,
                        unit = unit
                    )
                } else null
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
                // 4. Jalankan Identifikasi Bakat (Talent Identification)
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
                    onFailure = {
                        // Tetap anggap sukses simpan meskipun identifikasi ada kendala minor
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                isSuccess = true,
                                warnings = saveResult.warnings
                            )
                        }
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
