package smk.adzikro.yodavoli.shared.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import smk.adzikro.yodavoli.core.auth.RegisterUseCase
import smk.adzikro.yodavoli.core.auth.UserProfile
import smk.adzikro.yodavoli.core.auth.UserRole

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val role: String = "PELATIH",
    val clubId: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val userProfile: UserProfile? = null
)

class RegisterViewModel(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFullNameChanged(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun onClubIdChanged(value: String) {
        _uiState.update { it.copy(clubId = value, errorMessage = null) }
    }

    fun register() {
        val currentState = _uiState.value
        if (currentState.isLoading) return

        if (currentState.password != currentState.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Konfirmasi password tidak cocok") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val roleEnum = try {
                UserRole.valueOf(currentState.role)
            } catch (e: Exception) {
                UserRole.PELATIH
            }

            val result = registerUseCase(
                email = currentState.email,
                password = currentState.password,
                fullName = currentState.fullName,
                role = roleEnum,
                clubId = currentState.clubId
            )

            result.onSuccess { profile ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isSuccess = true,
                        userProfile = profile
                    )
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Pendaftaran gagal. Coba lagi."
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
