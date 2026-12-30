package com.example.clutchteam.data.repository

import com.example.clutchteam.data.remote.ApiResult
import com.example.clutchteam.data.remote.ApiService
import com.example.clutchteam.data.remote.NoteData
import com.example.clutchteam.data.remote.NoteRequest
import com.example.clutchteam.data.remote.NotesData
import com.example.clutchteam.data.remote.ResultData
import com.example.clutchteam.data.remote.ResultRequest
import com.example.clutchteam.data.remote.ResultsData
import com.example.clutchteam.data.remote.ScrimData
import com.example.clutchteam.data.remote.ScrimRequest
import com.example.clutchteam.data.remote.ScrimsData
import com.example.clutchteam.data.remote.safeApiCall

class ScrimRepository(private val api: ApiService) {

    // ---------- Jadwal ----------
    suspend fun scrims(query: String?, status: String? = null, upcoming: Boolean = false, limit: Int? = null): ApiResult<ScrimsData> =
        safeApiCall { api.scrims(query, status, if (upcoming) "1" else null, limit) }

    suspend fun scrim(id: Long): ApiResult<ScrimData> = safeApiCall { api.scrim(id) }

    suspend fun createScrim(body: ScrimRequest): ApiResult<ScrimData> = safeApiCall { api.createScrim(body) }

    suspend fun updateScrim(id: Long, body: ScrimRequest): ApiResult<ScrimData> =
        safeApiCall { api.updateScrim(id, body) }

    suspend fun deleteScrim(id: Long): ApiResult<Any> = safeApiCall { api.deleteScrim(id) }

    // ---------- Hasil ----------
    suspend fun results(query: String?, limit: Int? = null): ApiResult<ResultsData> =
        safeApiCall { api.results(query, limit) }

    suspend fun result(scrimId: Long): ApiResult<ResultData> = safeApiCall { api.result(scrimId) }

    suspend fun createResult(scrimId: Long, body: ResultRequest): ApiResult<ResultData> =
        safeApiCall { api.createResult(scrimId, body) }

    suspend fun updateResult(scrimId: Long, body: ResultRequest): ApiResult<ResultData> =
        safeApiCall { api.updateResult(scrimId, body) }

    suspend fun deleteResult(scrimId: Long): ApiResult<Any> = safeApiCall { api.deleteResult(scrimId) }

    // ---------- Catatan ----------
    suspend fun searchNotes(query: String?): ApiResult<NotesData> = safeApiCall { api.searchNotes(query) }

    suspend fun scrimNotes(scrimId: Long): ApiResult<NotesData> = safeApiCall { api.scrimNotes(scrimId) }

    suspend fun createNote(scrimId: Long, judul: String, isi: String): ApiResult<NoteData> =
        safeApiCall { api.createNote(scrimId, NoteRequest(judul.trim(), isi.trim())) }

    suspend fun updateNote(id: Long, judul: String, isi: String): ApiResult<NoteData> =
        safeApiCall { api.updateNote(id, NoteRequest(judul.trim(), isi.trim())) }

    suspend fun deleteNote(id: Long): ApiResult<Any> = safeApiCall { api.deleteNote(id) }
}
