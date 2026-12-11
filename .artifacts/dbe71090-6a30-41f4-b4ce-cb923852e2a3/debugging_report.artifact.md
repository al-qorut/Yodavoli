# Debugging Report: Input Pengukuran Feature

This report analyzes the implementation of `InputPengukuranScreen`, `InputPengukuranViewModel`, `SaveMeasurementSessionUseCase`, and `MeasurementValidator` to identify potential bugs, edge cases, and architectural considerations.

## 1. ViewModel Auto-Fill Behavior (`completeInputs`)

> [!WARNING]
> **Implicit Auto-Filling of Unfilled Fields**

In `InputPengukuranViewModel.kt`:
```kotlin
val completeInputs = NormRange.norms.mapKeys { it.key }.mapValues { (code, norm) ->
    inputs[code] ?: norm.ideal
}
```

### Observation
- If an athletic tester leaves measurement fields blank (e.g. filling only 3 out of 31 fields), `inputs[code]` will be `null`.
- The ViewModel automatically populates all remaining un-entered fields with their respective **`norm.ideal`** values.

### Impact & Recommendation
- **Impact**: Testers might be unaware that skipped/blank fields are recorded as "ideal" elite athlete benchmarks rather than zeroes or omitted data, which could skew talent identification results.
- **Recommendation**: Clarify in the UI whether partial measurements are permitted, or modify the UseCase/ViewModel to only require/save actually entered measurements if partial entry is intended.

---

## 2. State Persistence Bug in `InputPengukuranRoute`

> [!IMPORTANT]
> **`uiState.isSuccess` Is Never Reset**

In `InputPengukuranViewModel.kt`, `isSuccess` is set to `true` upon successful save:
```kotlin
_uiState.update {
    it.copy(
        isSaving = false,
        isSuccess = true,
        warnings = saveResult.warnings
    )
}
```

### Observation
- `isSuccess` is never reset to `false` (e.g., after navigation or dialog dismissal).
- If the user navigates to the result screen and later presses back to return to `InputPengukuranRoute`, `uiState.isSuccess` remains `true`, causing the success/warning dialog or navigation trigger to fire repeatedly.

### Recommendation
Add a `resetState()` or `clearSuccess()` function in `InputPengukuranViewModel` and invoke it after handling navigation.

---

## 3. Decimal Input Validation Regex

In `InputPengukuranScreen.kt`:
```kotlin
onValueChange = { newValue ->
    if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
        values[code] = newValue
    }
}
```

### Observation
- The regex `^\\d*\\.?\\d*$` strictly matches positive numbers and decimals (including empty string and single dot).
- It does **not** allow negative signs (`-`). While most athletic measurements (height, weight, times, scores) are positive, ensure no future sub-indicator requires negative values.

---

## 4. UI Error State vs. Validation Logic

In `TabContentWrapper`:
```kotlin
val isOutOfRange = currentValue.isNotEmpty() &&
        currentValue.toDoubleOrNull()?.let { it < normMin || it > normMax } == true
...
OutlinedTextField(
    isError = isOutOfRange,
    ...
)
```

### Observation
- `isError` highlights the text field when a value is **out of range** (compared against `normMin` and `normMax`).
- However, according to `MeasurementValidator`, `OutOfRange` values are **valid for saving** (they trigger warnings, not validation errors).
- This is functioning as designed (allowing athletes with exceptional or sub-par measurements to be saved with a warning note), but testers should understand that red borders indicate a warning (out of normal range), not a blocking input error.
