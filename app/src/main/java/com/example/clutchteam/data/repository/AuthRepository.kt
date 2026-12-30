package com.example.clutchteam.data.repository

import com.example.clutchteam.data.local.TokenStore
import com.example.clutchteam.data.remote.ApiResult
import com.example.clutchteam.data.remote.ApiService
import com.example.clutchteam.data.remote.LoginRequest
import com.example.clutchteam.data.remote.RefreshRequest
import com.example.clutchteam.data.remote.RegisterData
import com.example.clutchteam.data.remote.RegisterRequest
import com.example.clutchteam.data.remote.TokenData
import com.example.clutchteam.data.remote.safeApiCall
import kotlinx.coroutines.flow.first

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        konfirmasi: String
    ): ApiResult<RegisterData> =
        safeApiCall { api.register(RegisterRequest(nama.trim(), email.trim(), password, konfirmasi)) }

    /** Jika berhasil, token dan data pengguna langsung disimpan di perangkat */
    suspend fun login(email: String, password: String): ApiResult<TokenData> {
        val result = safeApiCall { api.login(LoginRequest(email.trim(), password)) }
        if (result is ApiResult.Success) {
            val data = result.data
            if (data != null) tokenStore.save(data.accessToken, data.refreshToken, data.user)
        }
        return result
    }

    /** Mengambil data pengguna terbaru dari server (misalnya peran setelah membuat tim) */
    suspend fun refreshProfile() {
        val result = safeApiCall { api.me() }
        if (result is ApiResult.Success) {
            val user = result.data?.user
            if (user != null) tokenStore.updateUser(user)
        }
    }

    /** Mencabut refresh token di server, lalu menghapus token lokal (SRS REQ-AUTH-10) */
    suspend fun logout() {
        val session = tokenStore.session.first()
        if (session != null) {
            safeApiCall { api.logout(RefreshRequest(session.refreshToken)) }
        }
        tokenStore.clear()
    }
}
