package smk.adzikro.yodavoli.core.athlete

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Domain model Atlet
 */
@Serializable
data class Athlete(
    val id: String,
    val name: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val position: PlayerPosition,
    val clubId: String?,
    val photoUrl: String? = null
)

/**
 * Data class yang merepresentasikan baris di tabel Supabase (atau JSON).
 * Digunakan untuk serialisasi/deserialisasi.
 */
@Serializable
data class AthleteRow(
    val id: String,
    val name: String,
    @SerialName("birth_date")
    val birthDate: String,               // disimpan sebagai ISO-8601 string
    val gender: String,
    val position: String,
    @SerialName("club_id")
    val clubId: String? = null,
    @SerialName("photo_url")
    val photoUrl: String? = null
)

/**
 * Mapper: Domain → Row (untuk dikirim ke Supabase)
 */
fun Athlete.toRow(): AthleteRow {
    return AthleteRow(
        id = id,
        name = name,
        birthDate = birthDate.toString(),          // LocalDate → "YYYY-MM-DD"
        gender = gender.name,
        position = position.name,
        clubId = clubId,
        photoUrl = photoUrl
    )
}

/**
 * Mapper: Row → Domain (dari hasil query Supabase)
 */
fun AthleteRow.toDomain(): Athlete {
    return Athlete(
        id = id,
        name = name,
        birthDate = LocalDate.parse(birthDate),
        gender = Gender.valueOf(gender),
        position = PlayerPosition.valueOf(position),
        clubId = clubId,
        photoUrl = photoUrl
    )
}

/**
 * Draft untuk create / update (tanpa id)
 */
@Serializable
data class AthleteDraft(
    val name: String,
    val birthDate: LocalDate,
    val gender: Gender,
    val position: PlayerPosition = PlayerPosition.UNIVERSAL,
    val clubId: String? = null,
    val photoUrl: String? = null
)