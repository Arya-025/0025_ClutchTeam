package com.example.clutchteam.data.remote

import com.example.clutchteam.data.local.TokenStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

private fun isPublicAuthPath(path: String): Boolean =
    path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")

/** Menambahkan header Authorization: Bearer <access token> pada setiap request terlindungi */
class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (isPublicAuthPath(request.url.encodedPath)) return chain.proceed(request)

        val token = runBlocking { tokenStore.session.first() }?.accessToken
        val newRequest = if (token != null) {
            request.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            request
        }
        return chain.proceed(newRequest)
    }
}

/**
 * Dipanggil OkHttp saat server menjawab 401: meminta token baru memakai refresh token,
 * lalu mengulang request satu kali. Jika refresh gagal, sesi dihapus sehingga
 * aplikasi kembali ke layar Login (SRS REQ-AUTH-08).
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val refreshApi: RefreshApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (isPublicAuthPath(response.request.url.encodedPath)) return null
        if (responseCount(response) >= 2) return null // hanya satu kali percobaan ulang

        synchronized(lock) {
            val session = runBlocking { tokenStore.session.first() } ?: return null

            // Request lain sudah memperbarui token saat kita menunggu giliran
            val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            if (sentToken != null && sentToken != session.accessToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer ${session.accessToken}")
                    .build()
            }

            return try {
                val refreshed = refreshApi.refresh(RefreshRequest(session.refreshToken)).execute()
                val data = refreshed.body()?.data
                if (refreshed.isSuccessful && data != null) {
                    runBlocking { tokenStore.save(data.accessToken, data.refreshToken, data.user) }
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${data.accessToken}")
                        .build()
                } else {
                    if (refreshed.code() == 401 || refreshed.code() == 422) {
                        runBlocking { tokenStore.clear() }
                    }
                    null
                }
            } catch (e: IOException) {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
