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

data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasi: String = "",
    val loading: Boolean = false,
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val konfirmasiError: String? = null,
    val errorMessage: String? = null,
    val registered: Boolean = false
)

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onNamaChange(v: String) = _state.update { it.copy(nama = v, namaError = null, errorMessage = null) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null, errorMessage = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, passwordError = null, errorMessage = null) }
    fun onKonfirmasiChange(v: String) = _state.update { it.copy(konfirmasi = v, konfirmasiError = null, errorMessage = null) }

    /** Aturan sama dengan SRS REQ-AUTH-01 */
    private fun validate(s: RegisterUiState): RegisterUiState {
        val emailRegex = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        return s.copy(
            namaError = when {
                s.nama.isBlank() -> "Nama wajib diisi"
                s.nama.trim().length > 100 -> "Nama maksimal 100 karakter"
                else -> null
            },
            emailError = when {
                s.email.isBlank() -> "Email wajib diisi"
                !emailRegex.matches(s.email.trim()) -> "Format email tidak valid"
                else -> null
            },
            passwordError = when {
                s.password.isEmpty() -> "Password wajib diisi"
                s.password.length < 8 -> "Password minimal 8 karakter"
                else -> null
            },
            konfirmasiError = when {
                s.konfirmasi.isEmpty() -> "Konfirmasi password wajib diisi"
                s.konfirmasi != s.password -> "Konfirmasi password tidak sama"
                else -> null
            }
        )
    }

    fun register() {
        if (_state.value.loading) return
        val checked = validate(_state.value)
        _state.value = checked
        if (listOf(checked.namaError, checked.emailError, checked.passwordError, checked.konfirmasiError).any { it != null }) return

        viewModelScope.launch {
            _state.update { it.copy(loading = true, errorMessage = null) }
            val result = repository.register(checked.nama, checked.email, checked.password, checked.konfirmasi)
            when (result) {
                is ApiResult.Success -> _state.update { it.copy(loading = false, registered = true) }
                is ApiResult.Failure -> _state.update {
                    it.copy(
                        loading = false,
                        errorMessage = if (result.fieldErrors.isEmpty()) result.message else null,
                        namaError = result.fieldErrors["nama"],
                        emailError = result.fieldErrors["email"],
                        passwordError = result.fieldErrors["password"],
                        konfirmasiError = result.fieldErrors["konfirmasi_password"]
                    )
                }
            }
        }
    }
}
