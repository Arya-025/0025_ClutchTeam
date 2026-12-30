package com.example.clutchteam.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clutchteam.data.local.TokenStore
import com.example.clutchteam.data.remote.UserDto
import com.example.clutchteam.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    tokenStore: TokenStore,
    private val repository: AuthRepository
) : ViewModel() {

    val user: StateFlow<UserDto?> = tokenStore.session
        .map { it?.user }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        // Menyegarkan data pengguna dari server (misalnya peran setelah membuat tim)
        viewModelScope.launch { repository.refreshProfile() }
    }

    /** Setelah sesi dihapus, navigasi ke Login dipicu oleh status sesi */
    fun logout() {
        viewModelScope.launch { repository.logout() }
    }
}
