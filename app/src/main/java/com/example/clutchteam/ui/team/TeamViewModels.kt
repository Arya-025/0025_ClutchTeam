package com.example.clutchteam.ui.team

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clutchteam.data.local.LocalFileStore
import com.example.clutchteam.data.local.SaveResult
import com.example.clutchteam.data.remote.ApiResult
import com.example.clutchteam.data.remote.MemberDto
import com.example.clutchteam.data.remote.TeamDto
import com.example.clutchteam.data.remote.TeamRequest
import com.example.clutchteam.data.remote.dataOrNull
import com.example.clutchteam.data.remote.errorOrNull
import com.example.clutchteam.data.repository.TeamRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ---------------------------------------------------------------- Daftar tim

data class TeamListState(
    val loading: Boolean = true,
    val query: String = "",
    val teams: List<TeamDto> = emptyList(),
    val myTeam: TeamDto? = null,
    val error: String? = null
)

class TeamListViewModel(private val repo: TeamRepository) : ViewModel() {

    private val _state = MutableStateFlow(TeamListState())
    val state: StateFlow<TeamListState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val query = _state.value.query
            val teams = repo.teams(query.ifBlank { null })
            val mine = repo.myTeam()
            _state.update {
                it.copy(
                    loading = false,
                    teams = teams.dataOrNull()?.teams ?: it.teams,
                    myTeam = mine.dataOrNull()?.team,
                    error = teams.errorOrNull() ?: mine.errorOrNull()
                )
            }
        }
    }

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            load()
        }
    }
}

// ---------------------------------------------------------------- Detail tim

data class TeamDetailState(
    val loading: Boolean = true,
    val team: TeamDto? = null,
    val members: List<MemberDto> = emptyList(),
    val query: String = "",
    val error: String? = null,
    val teamDeleted: Boolean = false
)

class TeamDetailViewModel(
    private val teamId: Long,
    private val repo: TeamRepository,
    private val fileStore: LocalFileStore
) : ViewModel() {

    private val _state = MutableStateFlow(TeamDetailState())
    val state: StateFlow<TeamDetailState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun load() {
        viewModelScope.launch {
            val query = _state.value.query
            val team = repo.team(teamId)
            val members = repo.members(teamId, query.ifBlank { null })
            _state.update {
                it.copy(
                    loading = false,
                    team = team.dataOrNull()?.team ?: it.team,
                    members = members.dataOrNull()?.members ?: it.members,
                    error = team.errorOrNull() ?: members.errorOrNull()
                )
            }
        }
    }

    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            load()
        }
    }

    fun deleteMember(memberId: Long) {
        viewModelScope.launch {
            val result = repo.deleteMember(teamId, memberId)
            if (result is ApiResult.Failure) _state.update { it.copy(error = result.message) } else load()
        }
    }

    fun deleteTeam() {
        viewModelScope.launch {
            val logo = _state.value.team?.logoPath
            val result = repo.deleteTeam(teamId)
            if (result is ApiResult.Success) {
                fileStore.delete(LocalFileStore.FOLDER_LOGOS, logo) // SRS REQ-FILE-04
                _state.update { it.copy(teamDeleted = true) }
            } else {
                _state.update { it.copy(error = result.errorOrNull()) }
            }
        }
    }
}

// ---------------------------------------------------------------- Form tim

data class TeamFormState(
    val loading: Boolean = false,
    val saving: Boolean = false,
    val nama: String = "",
    val game: String = "",
    val deskripsi: String = "",
    val logoName: String? = null,
    val oldLogoName: String? = null,
    val namaError: String? = null,
    val gameError: String? = null,
    val deskripsiError: String? = null,
    val message: String? = null,
    val saved: Boolean = false
)

class TeamFormViewModel(
    private val teamId: Long?,
    private val repo: TeamRepository,
    private val fileStore: LocalFileStore
) : ViewModel() {

    private val _state = MutableStateFlow(TeamFormState(loading = teamId != null))
    val state: StateFlow<TeamFormState> = _state.asStateFlow()

    val isEdit: Boolean = teamId != null

    init {
        if (teamId != null) {
            viewModelScope.launch {
                val team = repo.team(teamId).dataOrNull()?.team
                _state.update {
                    if (team == null) {
                        it.copy(loading = false, message = "Data tim tidak dapat dimuat")
                    } else {
                        it.copy(
                            loading = false,
                            nama = team.nama,
                            game = team.game,
                            deskripsi = team.deskripsi.orEmpty(),
                            logoName = team.logoPath,
                            oldLogoName = team.logoPath
                        )
                    }
                }
            }
        }
    }

    fun onNamaChange(v: String) = _state.update { it.copy(nama = v, namaError = null, message = null) }
    fun onGameChange(v: String) = _state.update { it.copy(game = v, gameError = null, message = null) }
    fun onDeskripsiChange(v: String) = _state.update { it.copy(deskripsi = v, deskripsiError = null, message = null) }

    /** Gambar dipilih lewat Photo Picker lalu disalin ke penyimpanan internal aplikasi */
    fun onImagePicked(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { fileStore.save(uri, LocalFileStore.FOLDER_LOGOS) }
            when (result) {
                is SaveResult.Saved -> {
                    val previous = _state.value.logoName
                    val old = _state.value.oldLogoName
                    if (previous != null && previous != old) fileStore.delete(LocalFileStore.FOLDER_LOGOS, previous)
                    _state.update { it.copy(logoName = result.fileName, message = null) }
                }
                is SaveResult.Error -> _state.update { it.copy(message = result.message) }
            }
        }
    }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val namaError = when {
            s.nama.isBlank() -> "Nama tim wajib diisi"
            s.nama.trim().length > 50 -> "Nama tim maksimal 50 karakter"
            else -> null
        }
        val gameError = when {
            s.game.isBlank() -> "Game wajib diisi"
            s.game.trim().length > 50 -> "Game maksimal 50 karakter"
            else -> null
        }
        val deskripsiError = if (s.deskripsi.trim().length > 255) "Deskripsi maksimal 255 karakter" else null
        if (namaError != null || gameError != null || deskripsiError != null) {
            _state.update { it.copy(namaError = namaError, gameError = gameError, deskripsiError = deskripsiError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(saving = true, message = null) }
            val body = TeamRequest(s.nama.trim(), s.game.trim(), s.deskripsi.trim().ifBlank { null }, s.logoName)
            val result = if (teamId == null) repo.createTeam(body) else repo.updateTeam(teamId, body)
            when (result) {
                is ApiResult.Success -> {
                    val old = s.oldLogoName
                    if (old != null && old != s.logoName) fileStore.delete(LocalFileStore.FOLDER_LOGOS, old)
                    _state.update { it.copy(saving = false, saved = true) }
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(
                        saving = false,
                        message = if (result.fieldErrors.isEmpty()) result.message else null,
                        namaError = result.fieldErrors["nama"],
                        gameError = result.fieldErrors["game"],
                        deskripsiError = result.fieldErrors["deskripsi"]
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Form anggota

data class MemberFormState(
    val loading: Boolean = false,
    val saving: Boolean = false,
    val namaAnggota: String = "",
    val email: String = "",
    val posisi: String = "",
    val emailError: String? = null,
    val posisiError: String? = null,
    val message: String? = null,
    val saved: Boolean = false
)

class MemberFormViewModel(
    private val teamId: Long,
    private val memberId: Long?,
    private val repo: TeamRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MemberFormState(loading = memberId != null))
    val state: StateFlow<MemberFormState> = _state.asStateFlow()

    val isEdit: Boolean = memberId != null

    init {
        if (memberId != null) {
            viewModelScope.launch {
                val member = repo.members(teamId, null).dataOrNull()?.members?.firstOrNull { it.id == memberId }
                _state.update {
                    if (member == null) {
                        it.copy(loading = false, message = "Data anggota tidak dapat dimuat")
                    } else {
                        it.copy(loading = false, namaAnggota = member.nama, posisi = member.posisi)
                    }
                }
            }
        }
    }

    fun onEmailChange(v: String) = _state.update { it.copy(email = v, emailError = null, message = null) }
    fun onPosisiChange(v: String) = _state.update { it.copy(posisi = v, posisiError = null, message = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val emailError = if (memberId == null && s.email.isBlank()) "Email wajib diisi" else null
        val posisiError = when {
            s.posisi.isBlank() -> "Posisi wajib diisi"
            s.posisi.trim().length > 30 -> "Posisi maksimal 30 karakter"
            else -> null
        }
        if (emailError != null || posisiError != null) {
            _state.update { it.copy(emailError = emailError, posisiError = posisiError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(saving = true, message = null) }
            val result = if (memberId == null) {
                repo.addMember(teamId, s.email, s.posisi)
            } else {
                repo.updateMember(teamId, memberId, s.posisi)
            }
            when (result) {
                is ApiResult.Success -> _state.update { it.copy(saving = false, saved = true) }
                is ApiResult.Failure -> _state.update {
                    it.copy(
                        saving = false,
                        message = if (result.fieldErrors.isEmpty()) result.message else null,
                        emailError = result.fieldErrors["email"],
                        posisiError = result.fieldErrors["posisi"]
                    )
                }
            }
        }
    }
}
