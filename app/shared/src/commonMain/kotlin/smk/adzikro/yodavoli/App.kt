package smk.adzikro.yodavoli

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import smk.adzikro.yodavoli.screens.DashboardRoute
import smk.adzikro.yodavoli.screens.HasilAnalisisScreen
import smk.adzikro.yodavoli.screens.InputPengukuranRoute
import smk.adzikro.yodavoli.screens.LoginRoute
import smk.adzikro.yodavoli.screens.RegisterRoute
import smk.adzikro.yodavoli.shared.viewmodel.AthleteListViewModel
import smk.adzikro.yodavoli.shared.viewmodel.InputPengukuranViewModel
import smk.adzikro.yodavoli.shared.viewmodel.LoginViewModel
import smk.adzikro.yodavoli.shared.viewmodel.RegisterViewModel
import smk.adzikro.yodavoli.theme.SibatvoliTheme

@Composable
@Preview
fun App() {
    SibatvoliTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }

            when (val screen = currentScreen) {
                is Screen.Login -> {
                    val loginViewModel: LoginViewModel = koinViewModel()
                    LoginRoute(
                        viewModel = loginViewModel,
                        onLoginSuccess = { currentScreen = Screen.Dashboard },
                        onNavigateToRegister = { currentScreen = Screen.Register }
                    )
                }

                is Screen.Register -> {
                    val registerViewModel: RegisterViewModel = koinViewModel()
                    RegisterRoute(
                        viewModel = registerViewModel,
                        onRegisterSuccess = { currentScreen = Screen.Dashboard },
                        onNavigateToLogin = { currentScreen = Screen.Login }
                    )
                }

                is Screen.Dashboard -> {
                    val athleteViewModel: AthleteListViewModel = koinViewModel()
                    DashboardRoute(
                        viewModel = athleteViewModel,
                        onMulaiIdentifikasi = { athleteId ->
                            currentScreen = Screen.InputPengukuran(athleteId)
                        },
                        onLogout = { currentScreen = Screen.Login }
                    )
                }

                is Screen.InputPengukuran -> {
                    val viewModel: InputPengukuranViewModel = koinViewModel()
                    InputPengukuranRoute(
                        athleteId = screen.athleteId,
                        onNavigateToHasil = { currentScreen = Screen.HasilAnalisis },
                        onBack = { currentScreen = Screen.Dashboard },
                        viewModel = viewModel
                    )
                }

                is Screen.HasilAnalisis -> HasilAnalisisScreen(
                    onSelesai = { currentScreen = Screen.Dashboard }
                )
            }
        }
    }
}

/**
 * Sealed class untuk navigasi sederhana antar halaman
 */
sealed class Screen {
    data object Login : Screen()
    data object Register : Screen()
    data object Dashboard : Screen()
    data class InputPengukuran(val athleteId: String = "ath_1") : Screen()
    data object HasilAnalisis : Screen()
}
