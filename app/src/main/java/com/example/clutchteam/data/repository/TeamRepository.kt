package com.example.clutchteam.data.repository

import com.example.clutchteam.data.remote.ApiResult
import com.example.clutchteam.data.remote.ApiService
import com.example.clutchteam.data.remote.MemberData
import com.example.clutchteam.data.remote.MemberRequest
import com.example.clutchteam.data.remote.MembersData
import com.example.clutchteam.data.remote.TeamData
import com.example.clutchteam.data.remote.TeamRequest
import com.example.clutchteam.data.remote.TeamsData
import com.example.clutchteam.data.remote.safeApiCall

class TeamRepository(
    private val api: ApiService,
    private val authRepository: AuthRepository
) {
    suspend fun teams(query: String?): ApiResult<TeamsData> = safeApiCall { api.teams(query) }

    suspend fun myTeam(): ApiResult<TeamData> = safeApiCall { api.myTeam() }

    suspend fun team(id: Long): ApiResult<TeamData> = safeApiCall { api.team(id) }

    /** Setelah tim dibuat, peran pengguna berubah menjadi Kapten, jadi data pengguna disegarkan */
    suspend fun createTeam(body: TeamRequest): ApiResult<TeamData> {
        val result = safeApiCall { api.createTeam(body) }
        if (result is ApiResult.Success) authRepository.refreshProfile()
        return result
    }

    suspend fun updateTeam(id: Long, body: TeamRequest): ApiResult<TeamData> =
        safeApiCall { api.updateTeam(id, body) }

    /** Setelah tim dihapus, Kapten kembali menjadi Anggota */
    suspend fun deleteTeam(id: Long): ApiResult<Any> {
        val result = safeApiCall { api.deleteTeam(id) }
        if (result is ApiResult.Success) authRepository.refreshProfile()
        return result
    }

    suspend fun members(teamId: Long, query: String?): ApiResult<MembersData> =
        safeApiCall { api.members(teamId, query) }

    suspend fun addMember(teamId: Long, email: String, posisi: String): ApiResult<MemberData> =
        safeApiCall { api.addMember(teamId, MemberRequest(email.trim(), posisi.trim())) }

    suspend fun updateMember(teamId: Long, memberId: Long, posisi: String): ApiResult<MemberData> =
        safeApiCall { api.updateMember(teamId, memberId, MemberRequest(null, posisi.trim())) }

    suspend fun deleteMember(teamId: Long, memberId: Long): ApiResult<Any> =
        safeApiCall { api.deleteMember(teamId, memberId) }
}
