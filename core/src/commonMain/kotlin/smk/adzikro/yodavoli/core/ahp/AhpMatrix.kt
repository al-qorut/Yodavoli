package smk.adzikro.yodavoli.core.ahp

/**
 * Matriks perbandingan berpasangan n x n.
 * [criteria] = nama kriteria (urutan baris/kolom harus sama).
 * [values] = matriks nilai (harus simetris: a_ji = 1 / a_ij).
 */
data class AhpMatrix(
    val criteria: List<String>,
    val values: Array<DoubleArray>
) {
    val size: Int get() = criteria.size

    init {
        require(criteria.isNotEmpty()) { "Kriteria tidak boleh kosong" }
        require(values.size == size) { "Jumlah baris matriks tidak sesuai jumlah kriteria" }
        values.forEachIndexed { i, row ->
            require(row.size == size) { "Jumlah kolom pada baris $i tidak sesuai" }
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as AhpMatrix
        if (criteria != other.criteria) return false
        if (!values.contentDeepEquals(other.values)) return false
        return true
    }

    override fun hashCode(): Int {
        var result = criteria.hashCode()
        result = 31 * result + values.contentDeepHashCode()
        return result
    }
}