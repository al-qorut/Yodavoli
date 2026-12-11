package smk.adzikro.yodavoli.core.auth

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    ADMIN_FEDERASI,
    PELATIH,
    PEMANDU_BAKAT
}