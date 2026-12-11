package smk.adzikro.yodavoli.core.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import smk.adzikro.yodavoli.core.auth.UserProfile
import smk.adzikro.yodavoli.core.auth.UserRole

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequestDto(
    val email: String,
    val password: String,
    @SerialName("full_name") val fullName: String,
    val role: String = "PELATIH",
    @SerialName("club_id") val clubId: String? = null
)

@Serializable
data class LoginResponseDto(
    val token: String,
    val user: UserProfileDto
)

@Serializable
data class UserProfileDto(
    val id: String,
    val email: String,
    @SerialName("fullName") val fullName: String,
    val role: String,
    @SerialName("clubId") val clubId: String? = null
)

fun UserProfileDto.toDomain(): UserProfile = UserProfile(
    id = id,
    email = email,
    fullName = fullName,
    role = UserRole.valueOf(role),
    clubId = clubId
)