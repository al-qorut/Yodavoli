package smk.adzikro.yodavoli.core.measurement

data class Norm(
    val min: Double,
    val max: Double,
    val ideal: Double, // Rata-rata atlet elit (Sesuai Disertasi)
    val unit: String
)

/**
 * Kumpulan norma sub-indikator lengkap (31 Sub-Indikator).
 * Mengacu pada Disertasi Yopi Kusdinar (2022) - Tabel 3.4, 4.1, dan 4.14.
 * Rentang Min & Max dihitung berdasarkan (Rata-rata ± 3 * Standar Deviasi)
 * agar selaras dengan batas bawah dan atas fungsi keanggotaan Fuzzy (MFs).
 */
object NormRange {

    val norms: Map<String, Norm> = mapOf(
        // ==========================================
        // 1. ANTROPOMETRIK (8 Sub-Indikator)
        // ==========================================
        "ANT_TB" to Norm(          // Tinggi Badan (192.5 ± 3)
            min = 183.5,
            max = 201.5,
            ideal = 192.5,
            unit = "cm"
        ),
        "ANT_PT" to Norm(          // Panjang Tungkai Kaki (Estimasi ± 45% TB)
            min = 80.0,
            max = 110.0,
            ideal = 95.0,
            unit = "cm"
        ),
        "ANT_PL" to Norm(          // Panjang Lengan (75 ± 3)
            min = 66.0,
            max = 84.0,
            ideal = 75.0,
            unit = "cm"
        ),
        "ANT_LT" to Norm(          // Lemak Tubuh (Estimasi Atlet Voli Putra)
            min = 8.0,
            max = 20.0,
            ideal = 14.0,
            unit = "%"
        ),
        "ANT_LP" to Norm(          // Lingkar Panggul / Lingkar Paha
            min = 45.0,
            max = 65.0,
            ideal = 55.0,
            unit = "cm"
        ),
        "ANT_PP" to Norm(          // Panjang Paha
            min = 40.0,
            max = 55.0,
            ideal = 47.5,
            unit = "cm"
        ),
        "ANT_TL" to Norm(          // Tinggi Lutut
            min = 40.0,
            max = 55.0,
            ideal = 47.5,
            unit = "cm"
        ),
        "ANT_BB" to Norm(          // Berat Badan
            min = 65.0,
            max = 95.0,
            ideal = 80.0,
            unit = "kg"
        ),

        // ==========================================
        // 2. BIOMOTORIK (2 Sub-Indikator)
        // ==========================================
        "BIO_FPI" to Norm(         // Fleksibilitas Panggul (Sit & Reach: 9 ± 3)
            min = 0.0,
            max = 18.0,
            ideal = 9.0,
            unit = "cm"
        ),
        "BIO_FPU" to Norm(         // Fleksibilitas Punggung (Trunk Lift: 17.78 ± 5.08)
            min = 2.54,
            max = 33.02,
            ideal = 17.78,
            unit = "cm"
        ),

        // ==========================================
        // 3. PSIKOLOGI (5 Sub-Indikator)
        // ==========================================
        "PSI_PD" to Norm(          // Percaya Diri / Self Confidence (43 ± 3)
            min = 31.0,
            max = 49.0,
            ideal = 43.0,
            unit = "skor"
        ),
        "PSI_MV" to Norm(          // Motivasi / Motivation (42 ± 4)
            min = 26.0,
            max = 50.0,
            ideal = 42.0,
            unit = "skor"
        ),
        "PSI_FK" to Norm(          // Fokus / Konsentrasi
            min = 30.0,
            max = 50.0,
            ideal = 40.0,
            unit = "skor"
        ),
        "PSI_PT" to Norm(          // Pencapaian Tujuan / Goal-directed behavior
            min = 30.0,
            max = 50.0,
            ideal = 40.0,
            unit = "skor"
        ),
        "PSI_IM" to Norm(          // Imajinasi
            min = 30.0,
            max = 50.0,
            ideal = 40.0,
            unit = "skor"
        ),

        // ==========================================
        // 4. FISIOLOGI (10 Sub-Indikator)
        // ==========================================
        "FIS_VO2" to Norm(         // Aerobic Endurance / VO2Max (Bleep Test)
            min = 45.0,
            max = 65.0,
            ideal = 55.0,
            unit = "ml/kg/min"
        ),
        "FIS_AE" to Norm(          // Anaerobic Endurance (20 meter run)
            min = 3.0,
            max = 5.0,
            ideal = 4.0,
            unit = "m/sec"
        ),
        "FIS_KR" to Norm(          // Kecepatan Reaksi
            min = 0.15,
            max = 0.35,
            ideal = 0.25,
            unit = "detik"
        ),
        "FIS_KL" to Norm(          // Kelincahan (Side Step Test / Illinois)
            min = 30.0,
            max = 50.0,
            ideal = 40.0,
            unit = "rep/detik"
        ),
        "FIS_PT" to Norm(          // Power Tungkai (Vertical Jump: 53.25 ± 9)
            min = 26.25,
            max = 80.25,
            ideal = 53.25,
            unit = "cm"
        ),
        "FIS_PL" to Norm(          // Power Lengan (Medicine Ball: 5.78 ± 0.84)
            min = 3.26,
            max = 8.30,
            ideal = 5.78,
            unit = "m"
        ),
        "FIS_CS" to Norm(          // Core Stability (12 level)
            min = 1.0,
            max = 12.0,
            ideal = 6.5,
            unit = "level"
        ),
        "FIS_DTL" to Norm(         // Daya Tahan Otot Lengan (Push Up)
            min = 20.0,
            max = 60.0,
            ideal = 40.0,
            unit = "kali"
        ),
        "FIS_DTT" to Norm(         // Daya Tahan Otot Tungkai (Half Squat Jump)
            min = 20.0,
            max = 60.0,
            ideal = 40.0,
            unit = "kali"
        ),
        "FIS_WR" to Norm(          // Waktu Reaksi
            min = 0.15,
            max = 0.35,
            ideal = 0.25,
            unit = "detik"
        ),

        // ==========================================
        // 5. TEKNIK (6 Sub-Indikator Utama)
        // ==========================================
        "TEK_SPIKE" to Norm(       // Spike (49.43 ± 12.21)
            min = 12.8,
            max = 86.06,
            ideal = 49.43,
            unit = "%"
        ),
        "TEK_SERVE" to Norm(       // Serve (82.73 ± 5.74)
            min = 65.51,
            max = 99.95,
            ideal = 82.73,
            unit = "%"
        ),
        "TEK_FP" to Norm(          // Forearm Pass (39.87 ± 11.20)
            min = 6.27,
            max = 73.47,
            ideal = 39.87,
            unit = "%"
        ),
        "TEK_OP" to Norm(          // Overhead Pass (99.04 ± 0.09)
            min = 98.77,
            max = 99.31,
            ideal = 99.04,
            unit = "%"
        ),
        "TEK_BLOCK" to Norm(       // Blocking (Asumsi rata-rata persentase sukses)
            min = 10.0,
            max = 50.0,
            ideal = 30.0,
            unit = "%"
        ),
        "TEK_DIG" to Norm(         // Dig (71.09 ± 2.55)
            min = 63.44,
            max = 78.74,
            ideal = 71.09,
            unit = "%"
        )
    )

    /**
     * Konversi kode legasi / alias ke kode resmi.
     */
    fun normalizeCode(code: String): String = when (code) {
        "ANT_HEIGHT" -> "ANT_TB"
        "ANT_ARM_SPAN" -> "ANT_PL"
        "BIO_LEG_POWER" -> "FIS_PT"
        else -> code
    }

    /**
     * Mendapatkan norma berdasarkan kode sub-indikator.
     */
    fun get(code: String): Norm? = norms[normalizeCode(code)]
}
