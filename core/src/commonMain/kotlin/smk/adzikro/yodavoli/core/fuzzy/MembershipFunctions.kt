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
    // TINGGI BADAN (cm) – contoh untuk putra junior/senior
    // -------------------------------------------------------------------------
    val tinggiBadan: Map<FuzzySet, MembershipFunction> = mapOf(
        FuzzySet.LEMAH to MembershipFunction(MfType.TRAPEZOID, 150.0, 150.0, 165.0, 172.0),
        FuzzySet.KURANG to MembershipFunction(MfType.TRIANGLE, 168.0, 175.0, 182.0),
        FuzzySet.BAIK to MembershipFunction(MfType.TRIANGLE, 178.0, 185.0, 192.0),
        FuzzySet.SANGAT_BAIK to MembershipFunction(MfType.TRIANGLE, 188.0, 195.0, 202.0),
        FuzzySet.ISTIMEWA to MembershipFunction(MfType.TRAPEZOID, 198.0, 205.0, 220.0, 220.0)
    )

    // -------------------------------------------------------------------------
    // PANJANG LENGAN / ARM SPAN (cm)
    // -------------------------------------------------------------------------
    val panjangLengan: Map<FuzzySet, MembershipFunction> = mapOf(
        FuzzySet.LEMAH to MembershipFunction(MfType.TRAPEZOID, 150.0, 150.0, 168.0, 175.0),
        FuzzySet.KURANG to MembershipFunction(MfType.TRIANGLE, 170.0, 178.0, 186.0),
        FuzzySet.BAIK to MembershipFunction(MfType.TRIANGLE, 182.0, 190.0, 198.0),
        FuzzySet.SANGAT_BAIK to MembershipFunction(MfType.TRIANGLE, 194.0, 202.0, 210.0),
        FuzzySet.ISTIMEWA to MembershipFunction(MfType.TRAPEZOID, 206.0, 215.0, 230.0, 230.0)
    )

    // -------------------------------------------------------------------------
    // POWER TUNGKAI – Vertical Jump (cm)
    // -------------------------------------------------------------------------
    val powerTungkai: Map<FuzzySet, MembershipFunction> = mapOf(
        FuzzySet.LEMAH to MembershipFunction(MfType.TRAPEZOID, 20.0, 20.0, 35.0, 42.0),
        FuzzySet.KURANG to MembershipFunction(MfType.TRIANGLE, 38.0, 48.0, 58.0),
        FuzzySet.BAIK to MembershipFunction(MfType.TRIANGLE, 54.0, 62.0, 70.0),
        FuzzySet.SANGAT_BAIK to MembershipFunction(MfType.TRIANGLE, 66.0, 74.0, 82.0),
        FuzzySet.ISTIMEWA to MembershipFunction(MfType.TRAPEZOID, 78.0, 88.0, 100.0, 100.0)
    )
}