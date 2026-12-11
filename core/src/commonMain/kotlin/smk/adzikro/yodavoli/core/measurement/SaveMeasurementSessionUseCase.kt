package smk.adzikro.yodavoli.core.measurement

/**
 * Hasil proses penyimpanan sesi pengukuran.
 */
data class SaveMeasurementResult(
    val measurements: List<Measurement>,
    val warnings: List<String>          // OutOfRange yang tetap disimpan
)

/**
 * Use case menyimpan sesi pengukuran.
 *
 * Aturan:
 * - Jika ada item Invalid → gagal total (tidak disimpan).
 * - Jika hanya OutOfRange → tetap disimpan + kembalikan warning.
 */
class SaveMeasurementSessionUseCase(
    private val repository: MeasurementRepository
) {

    suspend operator fun invoke(
        session: MeasurementSessionDraft
    ): Result<SaveMeasurementResult> {

        if (session.items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Sesi pengukuran tidak boleh kosong"))
        }

        if (session.athleteId.isBlank()) {
            return Result.failure(IllegalArgumentException("athleteId tidak boleh kosong"))
        }

        // Validasi semua item
        val (invalids, warnings) = MeasurementValidator.validateSession(session.items)

        // Jika ada yang Invalid → gagal
        if (invalids.isNotEmpty()) {
            val message = buildString {
                append("Terdapat data tidak valid:\n")
                invalids.forEach { append("• $it\n") }
            }
            return Result.failure(IllegalArgumentException(message.trim()))
        }

        // Simpan (meskipun ada OutOfRange)
        return repository.saveSession(session).map { savedList ->
            SaveMeasurementResult(
                measurements = savedList,
                warnings = warnings
            )
        }
    }
}