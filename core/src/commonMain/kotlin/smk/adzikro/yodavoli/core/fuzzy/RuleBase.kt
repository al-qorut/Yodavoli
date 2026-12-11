package smk.adzikro.yodavoli.core.fuzzy

/**
 * Basis aturan fuzzy.
 * Saat ini berisi contoh lengkap 25 rule untuk Antropometrik (TB × PL)
 * dan skeleton untuk Fisiologi & Teknik.
 */
object RuleBase {

    private val sets = FuzzySet.entries

    /**
     * 25 aturan untuk Antropometrik (Tinggi Badan × Panjang Lengan).
     * Matriks 5×5 → 25 kombinasi.
     */
    val anthropometricRules: List<FuzzyRule> = buildList {
        // Baris = Tinggi Badan, Kolom = Panjang Lengan
        // Nilai consequent ditentukan secara heuristik (bisa disesuaikan dengan pakar)
        val matrix = listOf(
            // TB\PL     LEMAH          KURANG         BAIK           SANGAT_BAIK    ISTIMEWA
            listOf(FuzzySet.LEMAH,   FuzzySet.LEMAH,  FuzzySet.KURANG, FuzzySet.KURANG, FuzzySet.BAIK),
            listOf(FuzzySet.LEMAH,   FuzzySet.KURANG, FuzzySet.KURANG, FuzzySet.BAIK,   FuzzySet.BAIK),
            listOf(FuzzySet.KURANG,  FuzzySet.KURANG, FuzzySet.BAIK,   FuzzySet.BAIK,   FuzzySet.SANGAT_BAIK),
            listOf(FuzzySet.KURANG,  FuzzySet.BAIK,   FuzzySet.BAIK,   FuzzySet.SANGAT_BAIK, FuzzySet.SANGAT_BAIK),
            listOf(FuzzySet.BAIK,    FuzzySet.BAIK,   FuzzySet.SANGAT_BAIK, FuzzySet.SANGAT_BAIK, FuzzySet.ISTIMEWA)
        )

        for (i in sets.indices) {
            for (j in sets.indices) {
                add(
                    FuzzyRule(
                        antecedents = listOf(
                            "TINGGI_BADAN" to sets[i],
                            "PANJANG_LENGAN" to sets[j]
                        ),
                        consequent = matrix[i][j]
                    )
                )
            }
        }
    }

    /** Skeleton 25 rule Fisiologi (nanti diisi pakar) */
    val physiologicalRules: List<FuzzyRule> = emptyList()

    /** Skeleton 25 rule Teknik */
    val technicalRules: List<FuzzyRule> = emptyList()

    /** Gabungan semua rule yang sudah aktif */
    val allActiveRules: List<FuzzyRule>
        get() = anthropometricRules + physiologicalRules + technicalRules
}