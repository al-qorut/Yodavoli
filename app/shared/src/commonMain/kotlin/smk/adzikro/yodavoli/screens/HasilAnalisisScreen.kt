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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import smk.adzikro.yodavoli.theme.PrimaryBlue
import smk.adzikro.yodavoli.theme.SecondaryAmber
import smk.adzikro.yodavoli.theme.SuccessGreen
import smk.adzikro.yodavoli.theme.SurfaceWhite
import smk.adzikro.yodavoli.theme.TextSecondary

// screens/HasilAnalisisScreen.kt
@Composable
fun HasilAnalisisScreen(onSelesai: () -> Unit) {
    // Dummy data
    val skorKeberbakatan = 82.5f
    val kategori = when {
        skorKeberbakatan >= 90 -> "Luar Biasa"
        skorKeberbakatan >= 75 -> "Berbakat"
        skorKeberbakatan >= 60 -> "Potensial"
        else -> "Tidak Berbakat"
    }
    val rekomendasiPosisi = listOf("Spiker", "Setter")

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

            // Gauge Chart sederhana (bisa diganti dengan library chart)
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
        }
    }
}