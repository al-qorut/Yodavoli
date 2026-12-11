package smk.adzikro.yodavoli.core.athlete

import kotlinx.serialization.Serializable

@Serializable
enum class PlayerPosition {
    SETTER,
    OUTSIDE_HITTER,
    OPPOSITE,
    MIDDLE_BLOCKER,
    LIBERO,
    UNIVERSAL          // untuk atlet yang masih dalam tahap identifikasi
}