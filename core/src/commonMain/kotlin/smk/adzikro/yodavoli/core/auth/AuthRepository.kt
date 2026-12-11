package smk.adzikro.yodavoli.core.auth

/**
 * Kontrak autentikasi.
 * Implementasi (Supabase, dummy, dll) diletakkan di layer data.
 */
interface AuthRepository {

    /**
     * Melakukan login menggunakan email dan password.
     * @return [Result] berisi [UserProfile] jika berhasil, atau exception jika gagal.
     */
    suspend fun login(email: String, password: String): Result<UserProfile>

    /**
     * Melakukan pendaftaran akun baru.
     */
    suspend fun register(
        email: String,
        password: String,
        fullName: String,
        role: UserRole = UserRole.PEMANDU_BAKAT,
        clubId: String? = null
    ): Result<UserProfile>

    /**
     * Menghapus sesi pengguna saat ini.
     */
    suspend fun logout(): Result<Unit>

    /**
     * Mengambil profil pengguna yang sedang login (jika ada sesi aktif).
     * @return [UserProfile] atau null jika tidak ada sesi.
     */
    suspend fun getCurrentSession(): UserProfile?
}