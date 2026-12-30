package com.example.clutchteam.data.remote

import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint yang memerlukan access token (ditambahkan otomatis oleh AuthInterceptor) */
interface ApiService {

    // ---------- Autentikasi ----------
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<RegisterData>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<TokenData>>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<ApiResponse<Any>>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<MeData>>

    // ---------- Tim ----------
    @GET("teams")
    suspend fun teams(@Query("q") q: String?): Response<ApiResponse<TeamsData>>

    @GET("teams/me")
    suspend fun myTeam(): Response<ApiResponse<TeamData>>

    @GET("teams/{id}")
    suspend fun team(@Path("id") id: Long): Response<ApiResponse<TeamData>>

    @POST("teams")
    suspend fun createTeam(@Body body: TeamRequest): Response<ApiResponse<TeamData>>

    @PUT("teams/{id}")
    suspend fun updateTeam(@Path("id") id: Long, @Body body: TeamRequest): Response<ApiResponse<TeamData>>

    @DELETE("teams/{id}")
    suspend fun deleteTeam(@Path("id") id: Long): Response<ApiResponse<Any>>

    // ---------- Anggota ----------
    @GET("teams/{id}/members")
    suspend fun members(@Path("id") teamId: Long, @Query("q") q: String?): Response<ApiResponse<MembersData>>

    @POST("teams/{id}/members")
    suspend fun addMember(@Path("id") teamId: Long, @Body body: MemberRequest): Response<ApiResponse<MemberData>>

    @PUT("teams/{id}/members/{mid}")
    suspend fun updateMember(
        @Path("id") teamId: Long,
        @Path("mid") memberId: Long,
        @Body body: MemberRequest
    ): Response<ApiResponse<MemberData>>

    @DELETE("teams/{id}/members/{mid}")
    suspend fun deleteMember(@Path("id") teamId: Long, @Path("mid") memberId: Long): Response<ApiResponse<Any>>

    // ---------- Jadwal ----------
    @GET("scrims")
    suspend fun scrims(
        @Query("q") q: String?,
        @Query("status") status: String?,
        @Query("upcoming") upcoming: String?,
        @Query("limit") limit: Int?
    ): Response<ApiResponse<ScrimsData>>

    @GET("scrims/{id}")
    suspend fun scrim(@Path("id") id: Long): Response<ApiResponse<ScrimData>>

    @POST("scrims")
    suspend fun createScrim(@Body body: ScrimRequest): Response<ApiResponse<ScrimData>>

    @PUT("scrims/{id}")
    suspend fun updateScrim(@Path("id") id: Long, @Body body: ScrimRequest): Response<ApiResponse<ScrimData>>

    @DELETE("scrims/{id}")
    suspend fun deleteScrim(@Path("id") id: Long): Response<ApiResponse<Any>>

    // ---------- Hasil ----------
    @GET("results")
    suspend fun results(@Query("q") q: String?, @Query("limit") limit: Int?): Response<ApiResponse<ResultsData>>

    @GET("scrims/{id}/result")
    suspend fun result(@Path("id") scrimId: Long): Response<ApiResponse<ResultData>>

    @POST("scrims/{id}/result")
    suspend fun createResult(@Path("id") scrimId: Long, @Body body: ResultRequest): Response<ApiResponse<ResultData>>

    @PUT("scrims/{id}/result")
    suspend fun updateResult(@Path("id") scrimId: Long, @Body body: ResultRequest): Response<ApiResponse<ResultData>>

    @DELETE("scrims/{id}/result")
    suspend fun deleteResult(@Path("id") scrimId: Long): Response<ApiResponse<Any>>

    // ---------- Catatan evaluasi ----------
    @GET("notes")
    suspend fun searchNotes(@Query("q") q: String?): Response<ApiResponse<NotesData>>

    @GET("scrims/{id}/notes")
    suspend fun scrimNotes(@Path("id") scrimId: Long): Response<ApiResponse<NotesData>>

    @POST("scrims/{id}/notes")
    suspend fun createNote(@Path("id") scrimId: Long, @Body body: NoteRequest): Response<ApiResponse<NoteData>>

    @PUT("notes/{id}")
    suspend fun updateNote(@Path("id") id: Long, @Body body: NoteRequest): Response<ApiResponse<NoteData>>

    @DELETE("notes/{id}")
    suspend fun deleteNote(@Path("id") id: Long): Response<ApiResponse<Any>>
}

/** Dipakai khusus oleh TokenAuthenticator (tanpa authenticator agar tidak berputar) */
interface RefreshApi {
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<ApiResponse<TokenData>>
}
