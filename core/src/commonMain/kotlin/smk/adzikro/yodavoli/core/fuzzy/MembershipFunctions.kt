package smk.adzikro.yodavoli.core.fuzzy

/**
 * Definisi Membership Function untuk sub-indikator prioritas
 * dan untuk variabel output (skor keberbakatan 0-100).
 */
object MembershipFunctions {

    // -------------------------------------------------------------------------
    // OUTPUT (Skor Keberbakatan 0..100)
    // -------------------------------------------------------------------------
    val output: Map<FuzzySet, MembershipFunction> = mapOf(
        FuzzySet.LEMAH to MembershipFunction(MfType.TRAPEZOID, 0.0, 0.0, 20.0, 35.0),
        FuzzySet.KURANG to MembershipFunction(MfType.TRIANGLE, 25.0, 40.0, 55.0),
        FuzzySet.BAIK to MembershipFunction(MfType.TRIANGLE, 45.0, 60.0, 75.0),
        FuzzySet.SANGAT_BAIK to MembershipFunction(MfType.TRIANGLE, 65.0, 80.0, 90.0),
        FuzzySet.ISTIMEWA to MembershipFunction(MfType.TRAPEZOID, 85.0, 95.0, 100.0, 100.0)
    )

    // -------------------------------------------------------------------------
    // TINGGI BADAN (cm) – norma voli putra (min 183.5, ideal 192.5, max 201.5)
    // -------------------------------------------------------------------------
    val tinggiBadan: Map<FuzzySet, MembershipFunction> = mapOf(
        FuzzySet.LEMAH to MembershipFunction(MfType.TRAPEZOID, 150.0, 150.0, 165.0, 172.0),
        FuzzySet.KURANG to MembershipFunction(MfType.TRIANGLE, 168.0, 175.0, 182.0),
        FuzzySet.BAIK to MembershipFunction(MfType.TRIANGLE, 178.0, 185.0, 192.0),
        FuzzySet.SANGAT_BAIK to MembershipFunction(MfType.TRIANGLE, 188.0, 195.0, 202.0),
        FuzzySet.ISTIMEWA to MembershipFunction(MfType.TRAPEZOID, 198.0, 205.0, 220.0, 220.0)
    )

    // -------------------------------------------------------------------------
    // PANJANG LENGAN / ARM SPAN (cm) – norma voli (min 66.0, ideal 75.0, max 84.0)
    // -------------------------------------------------------------------------
    val panjangLengan: Map<FuzzySet, MembershipFunction> = mapOf(
        FuzzySet.LEMAH to MembershipFunction(MfType.TRAPEZOID, 50.0, 50.0, 64.0, 68.0),
        FuzzySet.KURANG to MembershipFunction(MfType.TRIANGLE, 66.0, 70.0, 74.0),
        FuzzySet.BAIK to MembershipFunction(MfType.TRIANGLE, 72.0, 75.0, 78.0),
        FuzzySet.SANGAT_BAIK to MembershipFunction(MfType.TRIANGLE, 76.0, 80.0, 84.0),
        FuzzySet.ISTIMEWA to MembershipFunction(MfType.TRAPEZOID, 82.0, 85.0, 100.0, 100.0)
    )

    // -------------------------------------------------------------------------
    // POWER TUNGKAI – Vertical Jump (cm) – norma (min 26.25, ideal 53.25, max 80.25)
    // -------------------------------------------------------------------------
    val powerTungkai: Map<FuzzySet, MembershipFunction> = mapOf(
        FuzzySet.LEMAH to MembershipFunction(MfType.TRAPEZOID, 20.0, 20.0, 35.0, 42.0),
        FuzzySet.KURANG to MembershipFunction(MfType.TRIANGLE, 38.0, 48.0, 58.0),
        FuzzySet.BAIK to MembershipFunction(MfType.TRIANGLE, 54.0, 62.0, 70.0),
        FuzzySet.SANGAT_BAIK to MembershipFunction(MfType.TRIANGLE, 66.0, 74.0, 82.0),
        FuzzySet.ISTIMEWA to MembershipFunction(MfType.TRAPEZOID, 78.0, 88.0, 100.0, 100.0)
    )
}
