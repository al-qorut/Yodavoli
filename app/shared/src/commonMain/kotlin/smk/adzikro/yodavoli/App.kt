package smk.adzikro.yodavoli

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import smk.adzikro.yodavoli.core.auth.AuthRepository
import smk.adzikro.yodavoli.screens.AddAthleteRoute
import smk.adzikro.yodavoli.screens.DashboardRoute
import smk.adzikro.yodavoli.screens.HasilAnalisisRoute
import smk.adzikro.yodavoli.screens.InputPengukuranRoute
import smk.adzikro.yodavoli.screens.LoginRoute
import smk.adzikro.yodavoli.screens.RegisterRoute
import smk.adzikro.yodavoli.shared.viewmodel.AddAthleteViewModel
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
            val authRepository: AuthRepository = koinInject()
            val coroutineScope = rememberCoroutineScope()
            var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
            var isCheckingSession by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                val session = authRepository.getCurrentSession()
                if (session != null) {
                    currentScreen = Screen.Dashboard
                }
                isCheckingSession = false
            }

            if (isCheckingSession) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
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
                            onLihatHasil = { athleteId ->
                                currentScreen = Screen.HasilAnalisis(athleteId)
                            },
                            onTambahAtlet = { currentScreen = Screen.AddAthlete },
                            onLogout = {
                                coroutineScope.launch {
                                    authRepository.logout()
                                }
                                currentScreen = Screen.Login
                            }
                        )
                    }

                    is Screen.AddAthlete -> {
                        val addAthleteViewModel: AddAthleteViewModel = koinViewModel()
                        AddAthleteRoute(
                            viewModel = addAthleteViewModel,
                            onSaveSuccess = { currentScreen = Screen.Dashboard },
                            onBack = { currentScreen = Screen.Dashboard }
                        )
                    }

                    is Screen.InputPengukuran -> {
                        val viewModel: InputPengukuranViewModel = koinViewModel()
                        InputPengukuranRoute(
                            athleteId = screen.athleteId,
                            onNavigateToHasil = { athleteId -> currentScreen = Screen.HasilAnalisis(athleteId) },
                            onBack = { currentScreen = Screen.Dashboard },
                            viewModel = viewModel
                        )
                    }

                    is Screen.HasilAnalisis -> {
                        HasilAnalisisRoute(
                            athleteId = screen.athleteId,
                            onSelesai = { currentScreen = Screen.Dashboard },
                            onEditPengukuran = { athleteId -> currentScreen = Screen.InputPengukuran(athleteId) }
                        )
                    }
                }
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
    data object AddAthlete : Screen()
    data class InputPengukuran(val athleteId: String = "ath_1") : Screen()
    data class HasilAnalisis(val athleteId: String = "ath_1") : Screen()
}
