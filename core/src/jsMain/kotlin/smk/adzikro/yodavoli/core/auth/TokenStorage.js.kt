package smk.adzikro.yodavoli.core.auth

import kotlinx.browser.window

actual object TokenStorage {
    actual fun saveToken(token: String) {
        try {
            window.localStorage.setItem("auth_token", token)
        } catch (_: Exception) {}
    }

    actual fun getToken(): String? {
        return try {
            window.localStorage.getItem("auth_token")
        } catch (_: Exception) {
            null
        }
    }

    actual fun saveUser(id: String, email: String, fullName: String, role: String, clubId: String?) {
        try {
            window.localStorage.setItem("user_id", id)
            window.localStorage.setItem("user_email", email)
            window.localStorage.setItem("user_fullname", fullName)
            window.localStorage.setItem("user_role", role)
            if (clubId != null) window.localStorage.setItem("user_clubid", clubId) else window.localStorage.removeItem("user_clubid")
        } catch (_: Exception) {}
    }

    actual fun getUser(): UserProfile? {
        return try {
            val id = window.localStorage.getItem("user_id") ?: return null
            val email = window.localStorage.getItem("user_email") ?: ""
            val fullName = window.localStorage.getItem("user_fullname") ?: ""
            val roleStr = window.localStorage.getItem("user_role") ?: "PEMANDU_BAKAT"
            val clubId = window.localStorage.getItem("user_clubid")
            val role = try { UserRole.valueOf(roleStr) } catch (_: Exception) { UserRole.PEMANDU_BAKAT }
            UserProfile(id = id, email = email, fullName = fullName, role = role, clubId = clubId)
        } catch (_: Exception) {
            null
        }
    }

    actual fun clearToken() {
        try {
            window.localStorage.removeItem("auth_token")
            window.localStorage.removeItem("user_id")
            window.localStorage.removeItem("user_email")
            window.localStorage.removeItem("user_fullname")
            window.localStorage.removeItem("user_role")
            window.localStorage.removeItem("user_clubid")
        } catch (_: Exception) {}
    }
}
