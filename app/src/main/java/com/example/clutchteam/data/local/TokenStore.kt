package com.example.clutchteam.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.clutchteam.data.remote.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto
)

private val Context.sessionDataStore by preferencesDataStore(name = "clutchteam_session")

/** Menyimpan token dan data pengguna di penyimpanan lokal aplikasi (DataStore) */
class TokenStore(private val context: Context) {

    private object Keys {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val USER_ID = longPreferencesKey("user_id")
        val NAMA = stringPreferencesKey("nama")
        val EMAIL = stringPreferencesKey("email")
        val ROLE = stringPreferencesKey("role")
    }

    /** null berarti belum login */
    val session: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
        val access = prefs[Keys.ACCESS]
        val refresh = prefs[Keys.REFRESH]
        val id = prefs[Keys.USER_ID]
        if (access == null || refresh == null || id == null) {
            null
        } else {
            Session(
                accessToken = access,
                refreshToken = refresh,
                user = UserDto(
                    id = id,
                    nama = prefs[Keys.NAMA].orEmpty(),
                    email = prefs[Keys.EMAIL].orEmpty(),
                    role = prefs[Keys.ROLE] ?: "anggota"
                )
            )
        }
    }

    suspend fun save(accessToken: String, refreshToken: String, user: UserDto) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS] = accessToken
            prefs[Keys.REFRESH] = refreshToken
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.NAMA] = user.nama
            prefs[Keys.EMAIL] = user.email
            prefs[Keys.ROLE] = user.role
        }
    }

    /** Memperbarui data pengguna tanpa mengubah token (misalnya setelah peran berubah) */
    suspend fun updateUser(user: UserDto) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.NAMA] = user.nama
            prefs[Keys.EMAIL] = user.email
            prefs[Keys.ROLE] = user.role
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
