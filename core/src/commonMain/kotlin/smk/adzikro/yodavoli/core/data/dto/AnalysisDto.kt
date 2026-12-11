package smk.adzikro.yodavoli.core.data.dto

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.fuzzy.TalentCategory
import smk.adzikro.yodavoli.core.measurement.IndicatorType
import smk.adzikro.yodavoli.core.usecase.TalentIdentificationResult

@Serializable
data class IdentifyRequestDto(
    @SerialName("athlete_id") val athleteId: String,
    val position: String = "UNIVERSAL"
)

@Serializable
data class TalentIdentificationResultDto(
    @SerialName("athlete_id") val athleteId: String,
    @SerialName("final_score") val finalScore: Double,
    val category: String,
    @SerialName("indicator_scores") val indicatorScores: Map<String, Double>,
    @SerialName("recommended_position") val recommendedPosition: String,
    val timestamp: String,
    @SerialName("is_consistent_ahp") val isConsistentAhp: Boolean = true,
    @SerialName("consistency_ratio") val consistencyRatio: Double = 0.0
)

fun TalentIdentificationResultDto.toDomain(): TalentIdentificationResult {
    return TalentIdentificationResult(
        athleteId = athleteId,
        finalScore = finalScore,
        category = when (category) {
            "TidakBerbakat" -> TalentCategory.TidakBerbakat
            "KurangBerbakat" -> TalentCategory.KurangBerbakat
            "Berbakat" -> TalentCategory.Berbakat
            "SangatBerbakat" -> TalentCategory.SangatBerbakat
            "LuarBiasa" -> TalentCategory.LuarBiasa
            else -> TalentCategory.TidakBerbakat
        },
        indicatorScores = indicatorScores.mapKeys { IndicatorType.valueOf(it.key) },
        recommendedPosition = PlayerPosition.valueOf(recommendedPosition),
        timestamp = Instant.parse(timestamp),
        isConsistentAhp = isConsistentAhp,
        consistencyRatio = consistencyRatio
    )
}