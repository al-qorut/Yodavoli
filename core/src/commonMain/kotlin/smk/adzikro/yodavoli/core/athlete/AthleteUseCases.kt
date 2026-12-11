package smk.adzikro.yodavoli.core.athlete

/**
 * Kumpulan Use Case untuk manajemen atlet.
 */
class AthleteUseCases(
    private val repository: AthleteRepository
) {

    /**
     * Mengambil daftar atlet.
     */
    suspend fun getAthletes(clubId: String? = null): Result<List<Athlete>> {
        return repository.getAll(clubId)
    }

    /**
     * Mengambil detail atlet.
     */
    suspend fun getAthleteById(id: String): Result<Athlete> {
        return repository.getById(id)
    }

    /**
     * Membuat atlet baru (dengan validasi).
     */
    suspend fun createAthlete(draft: AthleteDraft): Result<Athlete> {
        val error = AthleteValidator.validate(draft)
        if (error != null) {
            return Result.failure(IllegalArgumentException(error))
        }
        return repository.create(draft)
    }

    /**
     * Memperbarui data atlet (dengan validasi).
     */
    suspend fun updateAthlete(id: String, draft: AthleteDraft): Result<Athlete> {
        val error = AthleteValidator.validate(draft)
        if (error != null) {
            return Result.failure(IllegalArgumentException(error))
        }
        return repository.update(id, draft)
    }

    /**
     * Menghapus atlet.
     */
    suspend fun deleteAthlete(id: String): Result<Unit> {
        return repository.delete(id)
    }

    /**
     * Mencari atlet berdasarkan kata kunci.
     */
    suspend fun searchAthletes(query: String): Result<List<Athlete>> {
        if (query.isBlank()) {
            return Result.success(emptyList())
        }
        return repository.search(query.trim())
    }
}