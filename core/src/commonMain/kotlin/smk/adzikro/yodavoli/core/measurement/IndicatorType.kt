package smk.adzikro.yodavoli.core.measurement

import kotlinx.serialization.Serializable

@Serializable
enum class IndicatorType {
    ANTHROPOMETRIC,   // Antropometrik
    PHYSIOLOGICAL,    // Fisiologi
    BIOMOTOR,         // Biomotorik
    PSYCHOLOGICAL,    // Psikologi
    TECHNICAL         // Teknik
}