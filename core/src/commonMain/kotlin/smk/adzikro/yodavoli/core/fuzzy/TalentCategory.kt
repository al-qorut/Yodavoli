package smk.adzikro.yodavoli.core.fuzzy

/**
 * Kategori keberbakatan akhir.
 */
sealed interface TalentCategory {
    data object TidakBerbakat : TalentCategory
    data object KurangBerbakat : TalentCategory
    data object Berbakat : TalentCategory
    data object SangatBerbakat : TalentCategory
    data object LuarBiasa : TalentCategory

    companion object {
        fun fromScore(score: Double): TalentCategory = when {
            score < 40.0 -> TidakBerbakat
            score < 55.0 -> KurangBerbakat
            score < 70.0 -> Berbakat
            score < 85.0 -> SangatBerbakat
            else -> LuarBiasa
        }
    }
}