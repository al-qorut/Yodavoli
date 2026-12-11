package smk.adzikro.yodavoli.core.auth

class RegisterUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        fullName: String,
        role: UserRole = UserRole.PEMANDU_BAKAT,
        clubId: String? = null
    ): Result<UserProfile> {
        if (fullName.isBlank()) {
            return Result.failure(IllegalArgumentException("Nama lengkap tidak boleh kosong"))
        }
        val validationError = AuthValidator.validateLogin(email, password)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        return authRepository.register(
            email = email.trim(),
            password = password,
            fullName = fullName.trim(),
            role = role,
            clubId = clubId?.ifBlank { null }
        )
    }
}
