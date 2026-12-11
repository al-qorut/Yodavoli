package smk.adzikro.yodavoli.core.auth

import android.content.Context
import android.content.SharedPreferences

actual object TokenStorage {
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences("yodavoli_auth_prefs", Context.MODE_PRIVATE)
    }

    actual fun saveToken(token: String) {
        prefs?.edit()?.putString("auth_token", token)?.apply()
    }

    actual fun getToken(): String? {
        return prefs?.getString("auth_token", null)
    }

    actual fun saveUser(id: String, email: String, fullName: String, role: String, clubId: String?) {
        prefs?.edit()?.apply {
            putString("user_id", id)
            putString("user_email", email)
            putString("user_fullname", fullName)
            putString("user_role", role)
            putString("user_clubid", clubId)
            apply()
        }
    }

    actual fun getUser(): UserProfile? {
        val id = prefs?.getString("user_id", null) ?: return null
        val email = prefs?.getString("user_email", "") ?: ""
        val fullName = prefs?.getString("user_fullname", "") ?: ""
        val roleStr = prefs?.getString("user_role", "PEMANDU_BAKAT") ?: "PEMANDU_BAKAT"
        val clubId = prefs?.getString("user_clubid", null)
        val role = try { UserRole.valueOf(roleStr) } catch (_: Exception) { UserRole.PEMANDU_BAKAT }
        return UserProfile(id = id, email = email, fullName = fullName, role = role, clubId = clubId)
    }

    actual fun clearToken() {
        prefs?.edit()?.clear()?.apply()
    }
}
