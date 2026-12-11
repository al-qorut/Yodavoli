@file:OptIn(ExperimentalWasmJsInterop::class)

package smk.adzikro.yodavoli.core.auth

@JsFun("(key, value) => { localStorage.setItem(key, value); }")
private external fun jsSetItem(key: String, value: String)

@JsFun("(key) => localStorage.getItem(key)")
private external fun jsGetItem(key: String): String?

@JsFun("(key) => { localStorage.removeItem(key); }")
private external fun jsRemoveItem(key: String)

actual object TokenStorage {
    actual fun saveToken(token: String) {
        try {
            jsSetItem("auth_token", token)
        } catch (_: Throwable) {}
    }

    actual fun getToken(): String? {
        return try {
            jsGetItem("auth_token")
        } catch (_: Throwable) {
            null
        }
    }

    actual fun saveUser(
        id: String,
        email: String,
        fullName: String,
        role: String,
        clubId: String?
    ) {
        try {
            jsSetItem("user_id", id)
            jsSetItem("user_email", email)
            jsSetItem("user_fullname", fullName)
            jsSetItem("user_role", role)
            if (clubId != null) {
                jsSetItem("user_clubid", clubId)
            } else {
                jsRemoveItem("user_clubid")
            }
        } catch (_: Throwable) {}
    }

    actual fun getUser(): UserProfile? {
        return try {
            val id = jsGetItem("user_id") ?: return null
            val email = jsGetItem("user_email") ?: ""
            val fullName = jsGetItem("user_fullname") ?: ""
            val roleStr = jsGetItem("user_role") ?: "PEMANDU_BAKAT"
            val clubId = jsGetItem("user_clubid")
            val role = try {
                UserRole.valueOf(roleStr)
            } catch (_: Throwable) {
                UserRole.PEMANDU_BAKAT
            }
            UserProfile(id = id, email = email, fullName = fullName, role = role, clubId = clubId)
        } catch (_: Throwable) {
            null
        }
    }

    actual fun clearToken() {
        try {
            jsRemoveItem("auth_token")
            jsRemoveItem("user_id")
            jsRemoveItem("user_email")
            jsRemoveItem("user_fullname")
            jsRemoveItem("user_role")
            jsRemoveItem("user_clubid")
        } catch (_: Throwable) {}
    }
}


