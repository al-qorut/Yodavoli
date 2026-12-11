package smk.adzikro.yodavoli.core.athlete

/**
 * Kontrak repository Atlet.
 * Implementasi (Supabase, dll) diletakkan di layer data.
 */
interface AthleteRepository {

    /**
     * Mengambil semua atlet. Jika [clubId] diisi, hanya mengembalikan atlet dari klub tersebut.
     */
    suspend fun getAll(clubId: String? = null): Result<List<Athlete>>

    /**
     * Mengambil satu atlet berdasarkan ID.
     */
    suspend fun getById(id: String): Result<Athlete>

    /**
     * Membuat atlet baru.
     * @return Atlet yang baru dibuat (beserta id yang di-generate).
     */
    suspend fun create(draft: AthleteDraft): Result<Athlete>

    /**
     * Memperbarui data atlet.
     */
    suspend fun update(id: String, draft: AthleteDraft): Result<Athlete>

    /**
     * Menghapus atlet berdasarkan ID.
     */
    suspend fun delete(id: String): Result<Unit>

    /**
     * Mencari atlet berdasarkan nama (partial match).
     */
    suspend fun search(query: String): Result<List<Athlete>>
}