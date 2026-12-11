package smk.adzikro.yodavoli.core.fuzzy

/**
 * Hasil akhir inferensi fuzzy.
 */
data class FuzzyResult(
    val score: Double,                 // 0..100
    val category: TalentCategory,
    val membershipDegrees: Map<FuzzySet, Double> = emptyMap()
)