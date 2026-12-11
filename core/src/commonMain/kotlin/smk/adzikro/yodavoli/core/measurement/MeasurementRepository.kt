package smk.adzikro.yodavoli.core.measurement

/**
 * Kontrak repository pengukuran.
 */
interface MeasurementRepository {

    /**
     * Menyimpan satu sesi pengukuran (banyak item sekaligus).
     * @return List Measurement yang berhasil disimpan.
     */
    suspend fun saveSession(session: MeasurementSessionDraft): Result<List<Measurement>>

    /**
     * Mengambil seluruh riwayat pengukuran seorang atlet (urut dari terbaru).
     */
    suspend fun getHistory(athleteId: String): Result<List<Measurement>>

    /**
     * Mengambil pengukuran terbaru per sub-indikator untuk seorang atlet.
     */
    suspend fun getLatest(athleteId: String): Result<List<Measurement>>
}