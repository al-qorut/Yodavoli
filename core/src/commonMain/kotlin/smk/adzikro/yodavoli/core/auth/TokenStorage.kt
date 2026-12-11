package smk.adzikro.yodavoli.core.auth

expect object TokenStorage {
    fun saveToken(token: String)
    fun getToken(): String?
    fun saveUser(id: String, email: String, fullName: String, role: String, clubId: String?)
    fun getUser(): UserProfile?
    fun clearToken()
}
