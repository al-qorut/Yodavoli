package smk.adzikro.yodavoli.core.usecase

/**
 * Membandingkan beberapa atlet sekaligus.
 * Mengembalikan daftar hasil identifikasi terurut dari skor tertinggi.
 */
class CompareAthletesUseCase(
    private val identifyTalentUseCase: IdentifyTalentUseCase,
    private val resultRepository: ResultRepository
) {

    /**
     * @param athleteIds daftar ID atlet yang ingin dibandingkan
     * @param forceRecalculate true = hitung ulang, false = ambil hasil terbaru dari repository
     */
    suspend operator fun invoke(
        athleteIds: List<String>,
        forceRecalculate: Boolean = false
    ): Result<List<TalentIdentificationResult>> {

        if (athleteIds.isEmpty()) {
            return Result.success(emptyList())
        }

        val results = mutableListOf<TalentIdentificationResult>()

        for (id in athleteIds.distinct()) {
            val result = if (forceRecalculate) {
                identifyTalentUseCase(id).getOrElse {
                    return Result.failure(it)
                }
            } else {
                // Coba ambil yang sudah tersimpan dulu
                val latest = resultRepository.getLatestByAthlete(id).getOrNull()
                latest ?: identifyTalentUseCase(id).getOrElse {
                    return Result.failure(it)
                }
            }
            results.add(result)
        }

        // Urutkan skor tertinggi → terendah
        val sorted = results.sortedByDescending { it.finalScore }

        return Result.success(sorted)
    }
}