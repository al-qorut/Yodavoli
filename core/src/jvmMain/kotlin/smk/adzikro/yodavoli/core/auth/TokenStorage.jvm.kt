package smk.adzikro.yodavoli.core.auth

import java.util.prefs.Preferences

actual object TokenStorage {
    private val prefs = Preferences.userNodeForPackage(TokenStorage::class.java)

    actual fun saveToken(token: String) {
        prefs.put("auth_token", token)
    }

    actual fun getToken(): String? {
        return prefs.get("auth_token", null)
    }

    actual fun saveUser(id: String, email: String, fullName: String, role: String, clubId: String?) {
        prefs.put("user_id", id)
        prefs.put("user_email", email)
        prefs.put("user_fullname", fullName)
        prefs.put("user_role", role)
        if (clubId != null) prefs.put("user_clubid", clubId) else prefs.remove("user_clubid")
    }

    actual fun getUser(): UserProfile? {
        val id = prefs.get("user_id", null) ?: return null
        val email = prefs.get("user_email", "")
        val fullName = prefs.get("user_fullname", "")
        val roleStr = prefs.get("user_role", "PEMANDU_BAKAT")
        val clubId = prefs.get("user_clubid", null)
        val role = try { UserRole.valueOf(roleStr) } catch (_: Exception) { UserRole.PEMANDU_BAKAT }
        return UserProfile(id = id, email = email, fullName = fullName, role = role, clubId = clubId)
    }

    actual fun clearToken() {
        prefs.remove("auth_token")
        prefs.remove("user_id")
        prefs.remove("user_email")
        prefs.remove("user_fullname")
        prefs.remove("user_role")
        prefs.remove("user_clubid")
    }
}
