package smk.adzikro.yodavoli.core.data

import kotlinx.datetime.LocalDate
import smk.adzikro.yodavoli.core.athlete.Athlete
import smk.adzikro.yodavoli.core.athlete.AthleteDraft
import smk.adzikro.yodavoli.core.athlete.AthleteRepository
import smk.adzikro.yodavoli.core.athlete.Gender
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.measurement.Measurement
import smk.adzikro.yodavoli.core.measurement.MeasurementRepository
import smk.adzikro.yodavoli.core.measurement.MeasurementSessionDraft
import smk.adzikro.yodavoli.core.usecase.ResultRepository
import smk.adzikro.yodavoli.core.usecase.TalentIdentificationResult
import kotlin.time.Clock

class InMemoryAthleteRepository : AthleteRepository {
    private val athletes = mutableListOf(
        Athlete("ath_1", "Rizky Pratama", LocalDate(2006, 5, 12), Gender.MALE, PlayerPosition.OUTSIDE_HITTER, "Klub A"),
        Athlete("ath_2", "Siti Aulia", LocalDate(2007, 8, 20), Gender.FEMALE, PlayerPosition.SETTER, "Klub A"),
        Athlete("ath_3", "Dimas Wijaya", LocalDate(2005, 2, 10), Gender.MALE, PlayerPosition.LIBERO, "Klub B")
    )

    override suspend fun getAll(clubId: String?): Result<List<Athlete>> {
        val list = if (clubId != null) athletes.filter { it.clubId == clubId } else athletes
        return Result.success(list)
    }

    override suspend fun getById(id: String): Result<Athlete> {
        val athlete = athletes.firstOrNull { it.id == id }
            ?: return Result.failure(IllegalArgumentException("Atlet tidak ditemukan"))
        return Result.success(athlete)
    }

    override suspend fun create(draft: AthleteDraft): Result<Athlete> {
        val newAthlete = Athlete(
            id = "ath_${athletes.size + 1}",
            name = draft.name,
            birthDate = draft.birthDate,
            gender = draft.gender,
            position = draft.position,
            clubId = draft.clubId,
            photoUrl = draft.photoUrl
        )
        athletes.add(newAthlete)
        return Result.success(newAthlete)
    }

    override suspend fun update(id: String, draft: AthleteDraft): Result<Athlete> {
        val index = athletes.indexOfFirst { it.id == id }
        if (index == -1) return Result.failure(IllegalArgumentException("Atlet tidak ditemukan"))
        val updated = athletes[index].copy(
            name = draft.name,
            birthDate = draft.birthDate,
            gender = draft.gender,
            position = draft.position,
            clubId = draft.clubId,
            photoUrl = draft.photoUrl
        )
        athletes[index] = updated
        return Result.success(updated)
    }

    override suspend fun delete(id: String): Result<Unit> {
     //   athletes.removeIf { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun search(query: String): Result<List<Athlete>> {
        val filtered = athletes.filter { it.name.contains(query, ignoreCase = true) }
        return Result.success(filtered)
    }
}

class InMemoryMeasurementRepository : MeasurementRepository {
    private val measurements = mutableListOf<Measurement>()

    override suspend fun saveSession(session: MeasurementSessionDraft): Result<List<Measurement>> {
        val newMeasurements = session.items.mapIndexed { index, item ->
            Measurement(
                id = "meas_${Clock.System.now().toEpochMilliseconds()}_$index",
                athleteId = session.athleteId,
                indicatorType = item.indicatorType,
                subIndicatorCode = item.subIndicatorCode,
                value = item.value,
                unit = item.unit,
                date = session.date
            )
        }
        measurements.addAll(newMeasurements)
        return Result.success(newMeasurements)
    }

    override suspend fun getHistory(athleteId: String): Result<List<Measurement>> {
        return Result.success(measurements.filter { it.athleteId == athleteId })
    }

    override suspend fun getLatest(athleteId: String): Result<List<Measurement>> {
        val latestMap = measurements
            .filter { it.athleteId == athleteId }
            .groupBy { it.subIndicatorCode }
            .mapValues { (_, list) -> list.maxByOrNull { it.date } }
            .values
            .filterNotNull()
        return Result.success(latestMap)
    }
}
/*
class FakeAuthRepository : AuthRepository {
    override suspend fun login(email: String, password: String): Result<UserProfile> {
        return Result.success(
            UserProfile(
                id = "coach_1",
                email = email,
                fullName = "Pelatih Utama",
                role = UserRole.PELATIH,
                clubId = "Klub A"
            )
        )
    }

    override suspend fun register(
        email: String,
        password: String,
        fullName: String,
        role: String,
        clubId: String?
    ): Result<UserProfile> {
        return Result.success(
            UserProfile(
                id = "coach_new",
                email = email,
                fullName = fullName,
                role = try { UserRole.valueOf(role) } catch (e: Exception) { UserRole.PELATIH },
                clubId = clubId
            )
        )
    }

    override suspend fun logout(): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun getCurrentSession(): UserProfile? {
        return UserProfile(
            id = "coach_1",
            email = "pelatih@yodavoli.com",
            fullName = "Pelatih Utama",
            role = UserRole.PELATIH,
            clubId = "Klub A"
        )
    }
} */

class InMemoryResultRepository : ResultRepository {
    private val results = mutableListOf<TalentIdentificationResult>()

    override suspend fun save(result: TalentIdentificationResult): Result<Unit> {
        results.add(result)
        return Result.success(Unit)
    }

    override suspend fun getByAthlete(athleteId: String): Result<List<TalentIdentificationResult>> {
        return Result.success(results.filter { it.athleteId == athleteId })
    }

    override suspend fun getLatestByAthlete(athleteId: String): Result<TalentIdentificationResult?> {
        return Result.success(results.filter { it.athleteId == athleteId }.maxByOrNull { it.timestamp })
    }

    override suspend fun getRanking(clubId: String?, limit: Int): Result<List<TalentIdentificationResult>> {
        return Result.success(results.sortedByDescending { it.finalScore }.take(limit))
    }
}
