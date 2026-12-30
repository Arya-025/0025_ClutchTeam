package com.example.clutchteam.data.remote

import com.example.clutchteam.data.local.TokenStore
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {
    /**
     * Alamat API (harus diakhiri tanda /).
     * - Emulator Android: 10.0.2.2 menunjuk ke komputer yang menjalankan API.
     * - HP asli (satu Wi-Fi dengan komputer): ganti dengan IP komputer, misalnya
     *   "http://192.168.1.10:3000/api/"
     */
    const val BASE_URL = "http://10.0.2.2:3000/api/"
}

object ApiFactory {

    fun create(tokenStore: TokenStore): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC // tidak mencetak isi request (password)
        }

        // Timeout 30 detik sesuai SRS bagian 4.4
        val plainClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        val refreshApi = Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(plainClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RefreshApi::class.java)

        val authedClient = plainClient.newBuilder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore, refreshApi))
            .build()

        return Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(authedClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
