package smk.adzikro.yodavoli.core.data.dto

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import smk.adzikro.yodavoli.core.athlete.Athlete
import smk.adzikro.yodavoli.core.athlete.AthleteDraft
import smk.adzikro.yodavoli.core.athlete.Gender
import smk.adzikro.yodavoli.core.athlete.PlayerPosition

@Serializable
data class AthleteDto(
    val id: String,
    val name: String,
    @SerialName("birthDate") val birthDate: String,
    val gender: String,
    val position: String,
    @SerialName("clubId") val clubId: String? = null,
    @SerialName("photoUrl") val photoUrl: String? = null
)

@Serializable
data class AthleteDraftDto(
    val name: String,
    @SerialName("birthDate") val birthDate: String,
    val gender: String,
    val position: String,
    @SerialName("clubId") val clubId: String? = null,
    @SerialName("photoUrl") val photoUrl: String? = null
)

fun AthleteDto.toDomain(): Athlete = Athlete(
    id = id,
    name = name,
    birthDate = LocalDate.parse(birthDate),
    gender = Gender.valueOf(gender),
    position = PlayerPosition.valueOf(position),
    clubId = clubId,
    photoUrl = photoUrl
)

fun AthleteDraft.toDto(): AthleteDraftDto = AthleteDraftDto(
    name = name,
    birthDate = birthDate.toString(),
    gender = gender.name,
    position = position.name,
    clubId = clubId,
    photoUrl = photoUrl
)