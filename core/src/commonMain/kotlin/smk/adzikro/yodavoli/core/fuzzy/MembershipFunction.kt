package smk.adzikro.yodavoli.core.fuzzy

/**
 * Jenis fungsi keanggotaan.
 */
enum class MfType {
    TRIANGLE,       // a, b, c (b = puncak)
    TRAPEZOID       // a, b, c, d (b-c = datar)
}

/**
 * Definisi satu fungsi keanggotaan.
 *
 * Triangle  : a = kaki kiri, b = puncak, c = kaki kanan (d diabaikan)
 * Trapezoid : a = kaki kiri, b = bahu kiri, c = bahu kanan, d = kaki kanan
 */
data class MembershipFunction(
    val type: MfType,
    val a: Double,
    val b: Double,
    val c: Double,
    val d: Double = c          // default untuk triangle
)