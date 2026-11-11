package smk.adzikro.yodavoli.core.fuzzy

/**
 * Fuzzifier – menghitung derajat keanggotaan (μ).
 */
object Fuzzifier {

    /**
     * Menghitung μ(value) terhadap sebuah MembershipFunction.
     * Hasil selalu di-clamp ke [0.0, 1.0].
     */
    fun fuzzify(value: Double, mf: MembershipFunction): Double {
        val degree = when (mf.type) {
            MfType.TRIANGLE -> triangle(value, mf.a, mf.b, mf.c)
            MfType.TRAPEZOID -> trapezoid(value, mf.a, mf.b, mf.c, mf.d)
        }
        return degree.coerceIn(0.0, 1.0)
    }

    /**
     * Segitiga:
     *        μ
     *        /\
     *       /  \
     *    a /    \ c
     *      b (puncak)
     */
    private fun triangle(x: Double, a: Double, b: Double, c: Double): Double {
        return when {
            x <= a || x >= c -> 0.0
            x == b -> 1.0
            x < b -> (x - a) / (b - a)          // sisi naik
            else -> (c - x) / (c - b)           // sisi turun
        }
    }

    /**
     * Trapesium:
     *        μ
     *      ______
     *     /      \
     *  a /        \ d
     *    b        c
     */
    private fun trapezoid(x: Double, a: Double, b: Double, c: Double, d: Double): Double {
        return when {
            x <= a || x >= d -> 0.0
            x in b..c -> 1.0
            x < b -> (x - a) / (b - a)          // sisi naik
            else -> (d - x) / (d - c)           // sisi turun
        }
    }
}