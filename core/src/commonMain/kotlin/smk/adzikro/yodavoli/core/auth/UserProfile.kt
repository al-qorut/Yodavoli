package smk.adzikro.yodavoli.core.auth

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    val email: String,
    val fullName: String,
    val role: UserRole,
    val clubId: String? = null
)