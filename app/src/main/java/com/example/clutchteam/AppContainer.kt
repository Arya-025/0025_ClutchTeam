package com.example.clutchteam

import android.content.Context
import com.example.clutchteam.data.local.LocalFileStore
import com.example.clutchteam.data.local.Session
import com.example.clutchteam.data.local.TokenStore
import com.example.clutchteam.data.remote.ApiFactory
import com.example.clutchteam.data.remote.ApiService
import com.example.clutchteam.data.repository.AuthRepository
import com.example.clutchteam.data.repository.ScrimRepository
import com.example.clutchteam.data.repository.TeamRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Status sesi login: dipakai untuk menentukan layar awal dan kembali ke Login saat sesi berakhir */
sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val session: Session) : SessionState
}

private fun toSessionState(session: Session?): SessionState =
    if (session == null) SessionState.LoggedOut else SessionState.LoggedIn(session)

/** Penyedia objek bersama (tanpa library injeksi) agar mudah dijelaskan */
class AppContainer(context: Context) {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val tokenStore = TokenStore(context.applicationContext)
    val api: ApiService = ApiFactory.create(tokenStore)
    val authRepository = AuthRepository(api, tokenStore)
    val teamRepository = TeamRepository(api, authRepository)
    val scrimRepository = ScrimRepository(api)
    val fileStore = LocalFileStore(context.applicationContext)

    val sessionState: StateFlow<SessionState> = tokenStore.session
        .map { toSessionState(it) }
        .stateIn(appScope, SharingStarted.Eagerly, SessionState.Loading)
}
