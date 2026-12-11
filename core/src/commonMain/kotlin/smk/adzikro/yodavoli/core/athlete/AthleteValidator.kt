package smk.adzikro.yodavoli.core.athlete

import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/**
 * Validator input data atlet.
 */
object AthleteValidator {

    /**
     * Validasi untuk create / update.
     * @return null jika valid, atau pesan error jika tidak valid.
     */
    fun validate(draft: AthleteDraft): String? {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

        return when {
            draft.name.isBlank() -> "Nama atlet tidak boleh kosong"
            draft.name.trim().length < 3 -> "Nama atlet minimal 3 karakter"
            draft.birthDate > today -> "Tanggal lahir tidak boleh di masa depan"
            draft.birthDate.year < 1990 -> "Tanggal lahir tidak valid"
            else -> null
        }
    }
}