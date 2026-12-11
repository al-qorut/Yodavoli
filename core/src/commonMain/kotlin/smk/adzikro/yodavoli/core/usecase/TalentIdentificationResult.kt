package smk.adzikro.yodavoli.core.usecase

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.fuzzy.TalentCategory
import smk.adzikro.yodavoli.core.measurement.IndicatorType

/**
 * Hasil akhir identifikasi keberbakatan seorang atlet.
 */
@Serializable
data class TalentIdentificationResult(
    val athleteId: String,
    val finalScore: Double,                             // 0..100
    val category: TalentCategory,
    val indicatorScores: Map<IndicatorType, Double>,    // skor per indikator (hasil Fuzzy)
    val recommendedPosition: PlayerPosition,
    val timestamp: Instant,
    val isConsistentAhp: Boolean = true,                // info tambahan dari AHP
    val consistencyRatio: Double = 0.0
)
