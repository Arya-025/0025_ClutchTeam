package com.example.clutchteam.data.remote

import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.Response
import java.io.IOException

/** Hasil pemanggilan API yang sudah dirapikan untuk dipakai ViewModel */
sealed class ApiResult<out T> {
    data class Success<out T>(val data: T?, val message: String) : ApiResult<T>()
    data class Failure(
        val message: String,
        val code: Int? = null,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : ApiResult<Nothing>()
}

private val gson = Gson()

suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): ApiResult<T> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            ApiResult.Success(body.data, body.message)
        } else {
            val raw = response.errorBody()?.string()
            val parsed = runCatching { gson.fromJson(raw, ErrorBody::class.java) }.getOrNull()
            ApiResult.Failure(
                message = parsed?.message ?: "Terjadi kesalahan (kode ${response.code()})",
                code = response.code(),
                fieldErrors = parsed?.data?.errors ?: emptyMap()
            )
        }
    } catch (e: IOException) {
        ApiResult.Failure("Tidak dapat terhubung ke server. Periksa koneksi Anda.")

    } catch (e: JsonParseException) {
        ApiResult.Failure("Respons server tidak dapat dibaca.")
    }
}
