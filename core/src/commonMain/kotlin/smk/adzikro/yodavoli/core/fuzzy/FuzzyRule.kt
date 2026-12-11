package smk.adzikro.yodavoli.core.fuzzy

/**
 * Satu aturan fuzzy (IF ... AND ... THEN ...).
 *
 * @param antecedents Daftar (namaVariabel to FuzzySet)
 * @param consequent  FuzzySet pada variabel output
 */
data class FuzzyRule(
    val antecedents: List<Pair<String, FuzzySet>>,
    val consequent: FuzzySet
)