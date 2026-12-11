package smk.adzikro.yodavoli.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import smk.adzikro.yodavoli.core.measurement.NormRange
import smk.adzikro.yodavoli.shared.viewmodel.InputPengukuranViewModel
import smk.adzikro.yodavoli.theme.SibatvoliTheme
import smk.adzikro.yodavoli.utils.myDebug

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputPengukuranScreen(
    initialValues: Map<String, Double> = emptyMap(),
    onSelesai: (Map<String, Double>) -> Unit, // Mengirimkan Map<Code, Value> ke ViewModel
    onBack: () -> Unit
) {
    val tabs = listOf("Antropometrik", "Fisiologi", "Biomotorik", "Psikologi", "Teknik")
    var selectedTab by remember { mutableIntStateOf(0) }

    // State Terpusat: Menyimpan semua nilai input berdasarkan kode sub-indikator
    val inputValues = remember { mutableStateMapOf<String, String>() }

    LaunchedEffect(initialValues) {
        initialValues.forEach { (code, value) ->
            inputValues[code] = value.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit & Input Pengukuran Atlet") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E3A5F), // PrimaryBlue
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFF1E3A5F)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, maxLines = 1, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }

            // Konten Tab
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> AntropometrikTab(inputValues)
                    1 -> FisiologiTab(inputValues)
                    2 -> BiomotorikTab(inputValues)
                    3 -> PsikologiTab(inputValues)
                    4 -> TeknikTab(inputValues)
                }
            }

            // Bottom Action
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        NormRange.norms.forEach { (code, norm) ->
                            val randomValue = kotlin.random.Random.nextDouble(norm.min, norm.max)
                            val rounded = kotlin.math.round(randomValue * 100.0) / 100.0
                            inputValues[code] = rounded.toString()
                        }
                        myDebug("Dummy data filled for ${NormRange.norms.size} fields")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B7280)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Isi Data Dummy", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }

                Button(
                    onClick = {
                        // Konversi data String ke Double sebelum dikirim
                        val resultMap = inputValues.mapNotNull { (key, value) ->
                            val doubleValue = value.toDoubleOrNull()
                            if (doubleValue != null) key to doubleValue else null
                        }.toMap()
                        onSelesai(resultMap)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)), // SecondaryAmber
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Simpan & Analisis", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
    }
}

// ==========================================
// 1. TAB ANTROPOMETRIK (8 Sub-Indikator)
// ==========================================
@Composable
fun AntropometrikTab(values: SnapshotStateMap<String, String>) {
    val fields = listOf(
        "ANT_TB" to "Tinggi Badan",
        "ANT_PT" to "Panjang Tungkai Kaki",
        "ANT_PL" to "Panjang Lengan",
        "ANT_LT" to "Lemak Tubuh (%)",
        "ANT_LP" to "Lingkar Panggul/Paha",
        "ANT_PP" to "Panjang Paha",
        "ANT_TL" to "Tinggi Lutut",
        "ANT_BB" to "Berat Badan"
    )
    TabContentWrapper(fields, values)
}

// ==========================================
// 2. TAB FISIOLOGI (10 Sub-Indikator)
// ==========================================
@Composable
fun FisiologiTab(values: SnapshotStateMap<String, String>) {
    val fields = listOf(
        "FIS_VO2" to "VO2Max (Bleep Test)",
        "FIS_AE" to "Anaerobik Endurance",
        "FIS_KR" to "Kecepatan Reaksi",
        "FIS_KL" to "Kelincahan",
        "FIS_PT" to "Power Tungkai",
        "FIS_PL" to "Power Lengan",
        "FIS_CS" to "Core Stability",
        "FIS_DTL" to "Daya Tahan Otot Lengan",
        "FIS_DTT" to "Daya Tahan Otot Tungkai",
        "FIS_WR" to "Waktu Reaksi"
    )
    TabContentWrapper(fields, values)
}

// ==========================================
// 3. TAB BIOMOTORIK (2 Sub-Indikator)
// ==========================================
@Composable
fun BiomotorikTab(values: SnapshotStateMap<String, String>) {
    val fields = listOf(
        "BIO_FPI" to "Fleksibilitas Panggul (Sit & Reach)",
        "BIO_FPU" to "Fleksibilitas Punggung (Trunk Lift)"
    )
    TabContentWrapper(fields, values)
}

// ==========================================
// 4. TAB PSIKOLOGI (5 Sub-Indikator)
// ==========================================
@Composable
fun PsikologiTab(values: SnapshotStateMap<String, String>) {
    val fields = listOf(
        "PSI_PD" to "Percaya Diri",
        "PSI_MV" to "Motivasi",
        "PSI_FK" to "Fokus / Konsentrasi",
        "PSI_PT" to "Pencapaian Tujuan",
        "PSI_IM" to "Imajinasi"
    )
    TabContentWrapper(fields, values)
}

// ==========================================
// 5. TAB TEKNIK (6 Sub-Indikator)
// ==========================================
@Composable
fun TeknikTab(values: SnapshotStateMap<String, String>) {
    val fields = listOf(
        "TEK_SPIKE" to "Spike (%)",
        "TEK_SERVE" to "Serve (%)",
        "TEK_FP" to "Forearm Pass (%)",
        "TEK_OP" to "Overhead Pass (%)",
        "TEK_BLOCK" to "Blocking (%)",
        "TEK_DIG" to "Dig (%)"
    )
    TabContentWrapper(fields, values)
}

// ==========================================
// KOMPONEN REUSABLE UNTUK MENAMPILKAN FORM
// ==========================================
@Composable
fun TabContentWrapper(
    fields: List<Pair<String, String>>, // Pair<Kode, Label>
    values: SnapshotStateMap<String, String>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        fields.forEach { (code, label) ->
            val currentValue = values[code] ?: ""

            // Ambil data norma (Ganti dengan NormRange.get(code) milik Anda)
            val norm = NormRange.get(code)
            val normMin = norm?.min?:0.0 //0.0 // Placeholder
            val normMax = norm?.max?:100.0 //100.0 // Placeholder
            val unit =  norm?.unit//"unit" // Placeholder

            val isOutOfRange = currentValue.isNotEmpty() &&
                    currentValue.toDoubleOrNull()?.let { it < normMin || it > normMax } == true

            Column {
                OutlinedTextField(
                    value = currentValue,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            values[code] = newValue
                        }
                    },
                    label = { Text(label) },
                    singleLine = true,
                    isError = isOutOfRange,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = {
                        if (isOutOfRange) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Warning",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Nilai di luar rentang norma ($normMin - $normMax $unit)",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 12.sp
                                )
                            }
                        } else {
                            Text(
                                text = "Norma: $normMin - $normMax $unit",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun InputPengukuranRoute(
    athleteId: String,
    onNavigateToHasil: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: InputPengukuranViewModel // Inject via Koin
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val existingMeasurements by viewModel.existingMeasurements.collectAsStateWithLifecycle()

    LaunchedEffect(athleteId) {
        viewModel.loadExistingMeasurements(athleteId)
    }

    // 1. Tangani Error (Data Invalid / Pemberitahuan)
    if (uiState.errorMessage != null) {
        val titleText = if (uiState.errorMessage!!.contains("Validasi") || uiState.errorMessage!!.contains("tidak valid") || uiState.errorMessage!!.contains("Harap isi")) {
            "Validasi Gagal"
        } else {
            "Pemberitahuan"
        }
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text(titleText) },
            text = { Text(uiState.errorMessage!!) },
            confirmButton = {
                Button(onClick = { viewModel.clearError() }) { Text("Tutup") }
            }
        )
    }

    // 2. Tangani Success + Warnings
    if (uiState.isSuccess) {
        if (uiState.warnings.isNotEmpty()) {
            // Tampilkan dialog peringatan (OutOfRange), lalu navigasi
            AlertDialog(
                onDismissRequest = {
                    // Saat ditutup, baru navigasi
                    onNavigateToHasil(athleteId)
                },
                title = { Text("Data Tersimpan dengan Catatan") },
                text = {
                    Column {
                        Text("Beberapa nilai berada di luar rentang norma, namun tetap disimpan:")
                        Spacer(modifier = Modifier.height(8.dp))
                        uiState.warnings.forEach { warning ->
                            Text("• $warning", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        onNavigateToHasil(athleteId)
                    }) { Text("Lanjut ke Hasil") }
                }
            )
        } else {
            // Jika tidak ada warning, langsung navigasi
            LaunchedEffect(Unit) {
                onNavigateToHasil(athleteId)
            }
        }
    }

    // 3. Overlay Loading
    if (uiState.isSaving) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Color.White)
        }
    }

    // 4. Panggil UI Utama
    InputPengukuranScreen(
        initialValues = existingMeasurements,
        onSelesai = { dataMap ->
            myDebug("ini hasil $dataMap")
            viewModel.saveMeasurements(athleteId = athleteId, inputs = dataMap)
        },
        onBack = onBack
    )
}

@Preview
@Composable
fun InputPengukuranScreenPreview() {
    SibatvoliTheme {
        InputPengukuranScreen(
            onSelesai = {},
            onBack = {}
        )
    }
}
