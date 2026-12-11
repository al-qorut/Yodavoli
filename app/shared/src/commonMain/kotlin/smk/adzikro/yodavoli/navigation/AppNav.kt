package smk.adzikro.yodavoli.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.koin.compose.viewmodel.koinViewModel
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

// navigation/AppNav.kt
sealed class NavScreen {
    data object Login : NavScreen()
    data object Register : NavScreen()
    data object Dashboard : NavScreen()
    data object AddAthlete : NavScreen()
    data class InputPengukuran(val athleteId: String = "ath_1") : NavScreen()
    data class HasilAnalisis(val athleteId: String = "ath_1") : NavScreen()
}

@Composable
fun SibatvoliApp() {
    var currentScreen by remember { mutableStateOf<NavScreen>(NavScreen.Login) }

    SibatvoliTheme {
        when (val screen = currentScreen) {
            is NavScreen.Login -> {
                val loginViewModel: LoginViewModel = koinViewModel()
                LoginRoute(
                    viewModel = loginViewModel,
                    onLoginSuccess = { currentScreen = NavScreen.Dashboard },
                    onNavigateToRegister = { currentScreen = NavScreen.Register }
                )
            }
            is NavScreen.Register -> {
                val registerViewModel: RegisterViewModel = koinViewModel()
                RegisterRoute(
                    viewModel = registerViewModel,
                    onRegisterSuccess = { currentScreen = NavScreen.Dashboard },
                    onNavigateToLogin = { currentScreen = NavScreen.Login }
                )
            }
            is NavScreen.Dashboard -> {
                val athleteViewModel: AthleteListViewModel = koinViewModel()
                DashboardRoute(
                    viewModel = athleteViewModel,
                    onMulaiIdentifikasi = { athleteId ->
                        currentScreen = NavScreen.InputPengukuran(athleteId)
                    },
                    onLihatHasil = { athleteId ->
                        currentScreen = NavScreen.HasilAnalisis(athleteId)
                    },
                    onTambahAtlet = { currentScreen = NavScreen.AddAthlete },
                    onLogout = { currentScreen = NavScreen.Login }
                )
            }
            is NavScreen.AddAthlete -> {
                val addAthleteViewModel: AddAthleteViewModel = koinViewModel()
                AddAthleteRoute(
                    viewModel = addAthleteViewModel,
                    onSaveSuccess = { currentScreen = NavScreen.Dashboard },
                    onBack = { currentScreen = NavScreen.Dashboard }
                )
            }
            is NavScreen.InputPengukuran -> {
                val viewModel: InputPengukuranViewModel = koinViewModel()
                InputPengukuranRoute(
                    athleteId = screen.athleteId,
                    onNavigateToHasil = { athleteId -> currentScreen = NavScreen.HasilAnalisis(athleteId) },
                    onBack = { currentScreen = NavScreen.Dashboard },
                    viewModel = viewModel
                )
            }
            is NavScreen.HasilAnalisis -> {
                HasilAnalisisRoute(
                    athleteId = screen.athleteId,
                    onSelesai = { currentScreen = NavScreen.Dashboard },
                    onEditPengukuran = { athleteId -> currentScreen = NavScreen.InputPengukuran(athleteId) }
                )
            }
        }
    }
}
