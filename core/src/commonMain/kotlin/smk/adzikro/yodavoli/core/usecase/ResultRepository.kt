package smk.adzikro.yodavoli.core.usecase

/**
 * Kontrak penyimpanan hasil identifikasi keberbakatan.
 * Implementasi (Supabase / local) diletakkan di layer data.
 */
interface ResultRepository {

    /**
     * Menyimpan satu hasil identifikasi.
     */
    suspend fun save(result: TalentIdentificationResult): Result<Unit>

    /**
     * Mengambil seluruh riwayat hasil seorang atlet (urut terbaru).
     */
    suspend fun getByAthlete(athleteId: String): Result<List<TalentIdentificationResult>>

    /**
     * Mengambil hasil terbaru seorang atlet.
     */
    suspend fun getLatestByAthlete(athleteId: String): Result<TalentIdentificationResult?>

    /**
     * Mengambil ranking (hasil terbaru per atlet) diurutkan skor tertinggi.
     * @param clubId opsional – filter berdasarkan klub
     * @param limit  jumlah maksimal yang dikembalikan
     */
    suspend fun getRanking(clubId: String? = null, limit: Int = 50): Result<List<TalentIdentificationResult>>
}