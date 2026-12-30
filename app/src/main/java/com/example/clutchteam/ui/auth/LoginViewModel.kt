package com.example.clutchteam.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clutchteam.data.remote.ApiResult
import com.example.clutchteam.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null
)

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) =
        _state.update { it.copy(email = value, emailError = null, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null, errorMessage = null) }

    /** Setelah berhasil, token tersimpan dan navigasi ke Beranda dipicu oleh status sesi */
    fun login() {
        val current = _state.value
        if (current.loading) return

        val emailError = if (current.email.isBlank()) "Email wajib diisi" else null
        val passwordError = if (current.password.isEmpty()) "Password wajib diisi" else null
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(loading = true, errorMessage = null) }
            when (val result = repository.login(current.email, current.password)) {
                is ApiResult.Success -> _state.update { it.copy(loading = false) }
                is ApiResult.Failure -> _state.update {
                    it.copy(
                        loading = false,
                        errorMessage = result.message,
                        emailError = result.fieldErrors["email"],
                        passwordError = result.fieldErrors["password"]
                    )
                }
            }
        }
    }
}
