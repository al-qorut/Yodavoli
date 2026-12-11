package smk.adzikro.yodavoli.core.auth

import platform.Foundation.NSUserDefaults

actual object TokenStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    actual fun saveToken(token: String) {
        defaults.setObject(token, forKey = "auth_token")
    }

    actual fun getToken(): String? {
        return defaults.stringForKey("auth_token")
    }

    actual fun saveUser(id: String, email: String, fullName: String, role: String, clubId: String?) {
        defaults.setObject(id, forKey = "user_id")
        defaults.setObject(email, forKey = "user_email")
        defaults.setObject(fullName, forKey = "user_fullname")
        defaults.setObject(role, forKey = "user_role")
        if (clubId != null) defaults.setObject(clubId, forKey = "user_clubid") else defaults.removeObjectForKey("user_clubid")
    }

    actual fun getUser(): UserProfile? {
        val id = defaults.stringForKey("user_id") ?: return null
        val email = defaults.stringForKey("user_email") ?: ""
        val fullName = defaults.stringForKey("user_fullname") ?: ""
        val roleStr = defaults.stringForKey("user_role") ?: "PEMANDU_BAKAT"
        val clubId = defaults.stringForKey("user_clubid")
        val role = try { UserRole.valueOf(roleStr) } catch (_: Exception) { UserRole.PEMANDU_BAKAT }
        return UserProfile(id = id, email = email, fullName = fullName, role = role, clubId = clubId)
    }

    actual fun clearToken() {
        defaults.removeObjectForKey("auth_token")
        defaults.removeObjectForKey("user_id")
        defaults.removeObjectForKey("user_email")
        defaults.removeObjectForKey("user_fullname")
        defaults.removeObjectForKey("user_role")
        defaults.removeObjectForKey("user_clubid")
    }
}
