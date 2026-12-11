package smk.adzikro.yodavoli.core.auth

/**
 * Validator sederhana untuk input autentikasi.
 */
object AuthValidator {

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    /**
     * Memvalidasi format email.
     */
    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && EMAIL_REGEX.matches(email.trim())
    }

    /**
     * Memvalidasi password (minimal 8 karakter).
     */
    fun isValidPassword(password: String): Boolean {
        return password.length >= 8
    }

    /**
     * Validasi gabungan untuk login.
     * @return null jika valid, atau pesan error jika tidak valid.
     */
    fun validateLogin(email: String, password: String): String? {
        return when {
            email.isBlank() -> "Email tidak boleh kosong"
            !isValidEmail(email) -> "Format email tidak valid"
            password.isBlank() -> "Password tidak boleh kosong"
            !isValidPassword(password) -> "Password minimal 8 karakter"
            else -> null
        }
    }
}