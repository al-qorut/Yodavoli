package smk.adzikro.yodavoli.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import smk.adzikro.yodavoli.core.athlete.PlayerPosition
import smk.adzikro.yodavoli.core.data.remote.AnalysisApi
import smk.adzikro.yodavoli.core.fuzzy.TalentCategory
import smk.adzikro.yodavoli.core.usecase.IdentifyTalentUseCase
import smk.adzikro.yodavoli.core.usecase.ResultRepository
import smk.adzikro.yodavoli.core.usecase.TalentIdentificationResult
import smk.adzikro.yodavoli.theme.PrimaryBlue
import smk.adzikro.yodavoli.theme.SecondaryAmber
import smk.adzikro.yodavoli.theme.SibatvoliTheme
import smk.adzikro.yodavoli.theme.SuccessGreen
import smk.adzikro.yodavoli.theme.SurfaceWhite
import smk.adzikro.yodavoli.theme.TextSecondary

@Composable
fun HasilAnalisisRoute(
    athleteId: String,
    onSelesai: () -> Unit,
    onEditPengukuran: (String) -> Unit
) {
    val analysisApi: AnalysisApi = koinInject()
    val resultRepository: ResultRepository = koinInject()
    val identifyTalentUseCase: IdentifyTalentUseCase = koinInject()

    var result by remember { mutableStateOf<TalentIdentificationResult?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    val loadResult = {
        coroutineScope.launch {
            isLoading = true
            analysisApi.getLatestResult(athleteId).onSuccess { res ->
                if (res != null) {
                    result = res
                } else {
                    resultRepository.getLatestByAthlete(athleteId).onSuccess { localRes ->
                        result = localRes ?: identifyTalentUseCase(athleteId).getOrNull()
                    }
                }
            }.onFailure {
                resultRepository.getLatestByAthlete(athleteId).onSuccess { localRes ->
                    result = localRes ?: identifyTalentUseCase(athleteId).getOrNull()
                }.onFailure {
                    result = identifyTalentUseCase(athleteId).getOrNull()
                }
            }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        loadResult()
    }

    HasilAnalisisScreen(
        result = result,
        isLoading = isLoading,
        onSelesai = onSelesai,
        onAnalisisUlang = {
            coroutineScope.launch {
                isLoading = true
                analysisApi.identify(athleteId).onSuccess {
                    result = it
                }.onFailure {
                    identifyTalentUseCase(athleteId).onSuccess { res ->
                        result = res
                    }
                }
                isLoading = false
            }
        },
        onEditPengukuran = { onEditPengukuran(athleteId) }
    )
}

@Composable
fun HasilAnalisisScreen(
    result: TalentIdentificationResult? = null,
    isLoading: Boolean = false,
    onSelesai: () -> Unit = {},
    onAnalisisUlang: () -> Unit = {},
    onEditPengukuran: () -> Unit = {}
) {
    val skorKeberbakatan = result?.finalScore?.toFloat() ?: 0.0f
    val rawCategory = result?.category?.toString() ?: "Belum Dianalisis"
    val kategori = rawCategory.substringAfterLast(".").replace("Object", "").replace("object", "")
    val rekomendasiPosisi = listOf(result?.recommendedPosition?.name ?: "UNIVERSAL")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hasil Analisis") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = "Skor Keberbakatan",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(220.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { skorKeberbakatan / 100f },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 16.dp,
                        color = SecondaryAmber,
                        trackColor = Color(0xFFE2E8F0)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${skorKeberbakatan.toInt()}%",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                        Text(kategori, color = TextSecondary)
                    }
                }

                // Kategori Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Kategori", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Text(
                            text = kategori,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }
                }

                // Rekomendasi Posisi
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Rekomendasi Posisi", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        rekomendasiPosisi.forEach { posisi ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen)
                                Spacer(Modifier.width(8.dp))
                                Text(posisi, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                Button(
                    onClick = onSelesai,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryAmber),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Selesai & Kembali ke Dashboard", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onAnalisisUlang,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Analisis Ulang", fontWeight = FontWeight.SemiBold, color = PrimaryBlue)
                }

                OutlinedButton(
                    onClick = onEditPengukuran,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Edit Pengukuran", fontWeight = FontWeight.SemiBold, color = PrimaryBlue)
                }
            }
        }
    }
}

@Preview
@Composable
fun HasilAnalisisScreenPreview() {
    SibatvoliTheme {
        HasilAnalisisScreen(
            result = TalentIdentificationResult(
                athleteId = "1",
                finalScore = 85.0,
                category = TalentCategory.SangatBerbakat,
                indicatorScores = emptyMap(),
                recommendedPosition = PlayerPosition.OUTSIDE_HITTER,
                timestamp = kotlinx.datetime.Instant.fromEpochMilliseconds(0L),
                isConsistentAhp = true,
                consistencyRatio = 0.05
            ),
            isLoading = false,
            onSelesai = {},
            onAnalisisUlang = {},
            onEditPengukuran = {}
        )
    }
}
