package smk.adzikro.yodavoli.core.auth

/**
 * Use case untuk proses login.
 * Bertanggung jawab melakukan validasi input sebelum memanggil repository.
 */
class LoginUseCase(
    private val authRepository: AuthRepository
) {

    /**
     * Menjalankan proses login.
     *
     * @param email Email pengguna
     * @param password Password pengguna
     * @return [Result] berisi [UserProfile] jika berhasil
     */
    suspend operator fun invoke(email: String, password: String): Result<UserProfile> {
        // Validasi input
        val validationError = AuthValidator.validateLogin(email, password)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        // Panggil repository
        return authRepository.login(
            email = email.trim(),
            password = password
        )
    }
}