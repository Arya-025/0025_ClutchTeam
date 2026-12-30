package com.example.clutchteam.ui.scrim

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clutchteam.data.local.LocalFileStore
import com.example.clutchteam.data.local.SaveResult
import com.example.clutchteam.data.remote.ApiResult
import com.example.clutchteam.data.remote.NoteDto
import com.example.clutchteam.data.remote.ResultDto
import com.example.clutchteam.data.remote.ResultHistoryDto
import com.example.clutchteam.data.remote.ResultRequest
import com.example.clutchteam.data.remote.ScrimDto
import com.example.clutchteam.data.remote.ScrimRequest
import com.example.clutchteam.data.remote.dataOrNull
import com.example.clutchteam.data.remote.errorOrNull
import com.example.clutchteam.data.repository.ScrimRepository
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

// ---------------------------------------------------------------- Beranda

data class HomeState(
    val loading: Boolean = true,
    val hasTeam: Boolean = false,
    val next: ScrimDto? = null,
    val results: List<ResultHistoryDto> = emptyList(),
    val error: String? = null
)

class HomeViewModel(
    private val teamRepo: TeamRepository,
    private val scrimRepo: ScrimRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    /** SRS REQ-JDW-06: satu scrim terjadwal terdekat dan maksimal lima hasil terakhir */
    fun load() {
        viewModelScope.launch {
            val mine = teamRepo.myTeam()
            val hasTeam = mine.dataOrNull()?.team != null
            if (!hasTeam) {
                _state.update { HomeState(loading = false, hasTeam = false, error = mine.errorOrNull()) }
                return@launch
            }
            val next = scrimRepo.scrims(null, "terjadwal", upcoming = true, limit = 1)
            val results = scrimRepo.results(null, 5)
            _state.update {
                HomeState(
                    loading = false,
                    hasTeam = true,
                    next = next.dataOrNull()?.scrims?.firstOrNull(),
                    results = results.dataOrNull()?.results.orEmpty(),
                    error = next.errorOrNull() ?: results.errorOrNull()
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Daftar jadwal dan riwayat hasil

data class ScrimListState(
    val loading: Boolean = true,
    val tab: Int = 0, // 0 = Jadwal, 1 = Riwayat Hasil
    val query: String = "",
    val scrims: List<ScrimDto> = emptyList(),
    val results: List<ResultHistoryDto> = emptyList(),
    val error: String? = null
)

class ScrimListViewModel(private val repo: ScrimRepository) : ViewModel() {

    private val _state = MutableStateFlow(ScrimListState())
    val state: StateFlow<ScrimListState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val s = _state.value
            val q = s.query.ifBlank { null }
            if (s.tab == 0) {
                val result = repo.scrims(q)
                _state.update {
                    it.copy(loading = false, scrims = result.dataOrNull()?.scrims ?: it.scrims, error = result.errorOrNull())
                }
            } else {
                val result = repo.results(q)
                _state.update {
                    it.copy(loading = false, results = result.dataOrNull()?.results ?: it.results, error = result.errorOrNull())
                }
            }
        }
    }

    fun onTabChange(tab: Int) {
        _state.update { it.copy(tab = tab, query = "") }
        load()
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

// ---------------------------------------------------------------- Detail jadwal (hasil dan catatan)

data class ScrimDetailState(
    val loading: Boolean = true,
    val scrim: ScrimDto? = null,
    val result: ResultDto? = null,
    val notes: List<NoteDto> = emptyList(),
    val noteQuery: String = "",
    val error: String? = null,
    val scrimDeleted: Boolean = false
)

class ScrimDetailViewModel(
    private val scrimId: Long,
    private val repo: ScrimRepository,
    private val fileStore: LocalFileStore
) : ViewModel() {

    private val _state = MutableStateFlow(ScrimDetailState())
    val state: StateFlow<ScrimDetailState> = _state.asStateFlow()
    private var searchJob: Job? = null

    fun load() {
        viewModelScope.launch {
            val scrim = repo.scrim(scrimId)
            val result = repo.result(scrimId)
            val query = _state.value.noteQuery
            val notes = if (query.isBlank()) {
                repo.scrimNotes(scrimId)
            } else {
                repo.searchNotes(query)
            }
            val noteList = notes.dataOrNull()?.notes?.filter { it.scrimId == scrimId }
            _state.update {
                it.copy(
                    loading = false,
                    scrim = scrim.dataOrNull()?.scrim ?: it.scrim,
                    result = result.dataOrNull()?.result,
                    notes = noteList ?: it.notes,
                    error = scrim.errorOrNull() ?: notes.errorOrNull()
                )
            }
        }
    }

    fun onNoteQueryChange(value: String) {
        _state.update { it.copy(noteQuery = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            load()
        }
    }

    fun deleteScrim() {
        viewModelScope.launch {
            val screenshot = _state.value.result?.screenshotPath
            val result = repo.deleteScrim(scrimId)
            if (result is ApiResult.Success) {
                fileStore.delete(LocalFileStore.FOLDER_SCREENSHOTS, screenshot)
                _state.update { it.copy(scrimDeleted = true) }
            } else {
                _state.update { it.copy(error = result.errorOrNull()) }
            }
        }
    }

    fun deleteResult() {
        viewModelScope.launch {
            val screenshot = _state.value.result?.screenshotPath
            val result = repo.deleteResult(scrimId)
            if (result is ApiResult.Success) {
                fileStore.delete(LocalFileStore.FOLDER_SCREENSHOTS, screenshot)
                load()
            } else {
                _state.update { it.copy(error = result.errorOrNull()) }
            }
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            val result = repo.deleteNote(noteId)
            if (result is ApiResult.Success) load() else _state.update { it.copy(error = result.errorOrNull()) }
        }
    }
}

// ---------------------------------------------------------------- Form jadwal

data class ScrimFormState(
    val loading: Boolean = false,
    val saving: Boolean = false,
    val timLawan: String = "",
    val tanggal: String = "",
    val jam: String = "",
    val format: String = "BO1",
    val status: String = "terjadwal",
    val timLawanError: String? = null,
    val tanggalError: String? = null,
    val jamError: String? = null,
    val formatError: String? = null,
    val message: String? = null,
    val saved: Boolean = false
)

class ScrimFormViewModel(
    private val scrimId: Long?,
    private val repo: ScrimRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ScrimFormState(loading = scrimId != null))
    val state: StateFlow<ScrimFormState> = _state.asStateFlow()

    val isEdit: Boolean = scrimId != null

    init {
        if (scrimId != null) {
            viewModelScope.launch {
                val scrim = repo.scrim(scrimId).dataOrNull()?.scrim
                _state.update {
                    if (scrim == null) {
                        it.copy(loading = false, message = "Data jadwal tidak dapat dimuat")
                    } else {
                        it.copy(
                            loading = false,
                            timLawan = scrim.timLawan,
                            tanggal = scrim.tanggal,
                            jam = scrim.jam,
                            format = scrim.format,
                            status = scrim.status
                        )
                    }
                }
            }
        }
    }

    fun onTimLawanChange(v: String) = _state.update { it.copy(timLawan = v, timLawanError = null, message = null) }
    fun onTanggalChange(v: String) = _state.update { it.copy(tanggal = v, tanggalError = null, message = null) }
    fun onJamChange(v: String) = _state.update { it.copy(jam = v, jamError = null, message = null) }
    fun onFormatChange(v: String) = _state.update { it.copy(format = v, formatError = null) }
    fun onStatusChange(v: String) = _state.update { it.copy(status = v) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val timLawanError = when {
            s.timLawan.isBlank() -> "Tim lawan wajib diisi"
            s.timLawan.trim().length > 50 -> "Tim lawan maksimal 50 karakter"
            else -> null
        }
        val tanggalError = if (s.tanggal.isBlank()) "Tanggal wajib diisi (YYYY-MM-DD)" else null
        val jamError = if (s.jam.isBlank()) "Jam wajib diisi (HH:MM)" else null
        if (timLawanError != null || tanggalError != null || jamError != null) {
            _state.update { it.copy(timLawanError = timLawanError, tanggalError = tanggalError, jamError = jamError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(saving = true, message = null) }
            val status = if (scrimId != null && s.status != "selesai") s.status else null
            val body = ScrimRequest(s.timLawan.trim(), s.tanggal.trim(), s.jam.trim(), s.format, status)
            val result = if (scrimId == null) repo.createScrim(body) else repo.updateScrim(scrimId, body)
            when (result) {
                is ApiResult.Success -> _state.update { it.copy(saving = false, saved = true) }
                is ApiResult.Failure -> _state.update {
                    it.copy(
                        saving = false,
                        message = if (result.fieldErrors.isEmpty()) result.message else null,
                        timLawanError = result.fieldErrors["tim_lawan"],
                        tanggalError = result.fieldErrors["tanggal"],
                        jamError = result.fieldErrors["jam"],
                        formatError = result.fieldErrors["format"]
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Form hasil

data class ResultFormState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val hasExisting: Boolean = false,
    val skorTim: String = "",
    val skorLawan: String = "",
    val screenshotName: String? = null,
    val oldScreenshotName: String? = null,
    val skorTimError: String? = null,
    val skorLawanError: String? = null,
    val message: String? = null,
    val saved: Boolean = false
)

class ResultFormViewModel(
    private val scrimId: Long,
    private val repo: ScrimRepository,
    private val fileStore: LocalFileStore
) : ViewModel() {

    private val _state = MutableStateFlow(ResultFormState())
    val state: StateFlow<ResultFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = repo.result(scrimId).dataOrNull()?.result
            _state.update {
                if (existing == null) {
                    it.copy(loading = false)
                } else {
                    it.copy(
                        loading = false,
                        hasExisting = true,
                        skorTim = existing.skorTim.toString(),
                        skorLawan = existing.skorLawan.toString(),
                        screenshotName = existing.screenshotPath,
                        oldScreenshotName = existing.screenshotPath
                    )
                }
            }
        }
    }

    fun onSkorTimChange(v: String) = _state.update { it.copy(skorTim = v.filter { c -> c.isDigit() }.take(2), skorTimError = null, message = null) }
    fun onSkorLawanChange(v: String) = _state.update { it.copy(skorLawan = v.filter { c -> c.isDigit() }.take(2), skorLawanError = null, message = null) }

    fun onImagePicked(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { fileStore.save(uri, LocalFileStore.FOLDER_SCREENSHOTS) }
            when (result) {
                is SaveResult.Saved -> {
                    val previous = _state.value.screenshotName
                    val old = _state.value.oldScreenshotName
                    if (previous != null && previous != old) fileStore.delete(LocalFileStore.FOLDER_SCREENSHOTS, previous)
                    _state.update { it.copy(screenshotName = result.fileName, message = null) }
                }
                is SaveResult.Error -> _state.update { it.copy(message = result.message) }
            }
        }
    }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val skorTim = s.skorTim.toIntOrNull()
        val skorLawan = s.skorLawan.toIntOrNull()
        val timError = if (skorTim == null || skorTim !in 0..99) "Skor harus bilangan bulat 0 sampai 99" else null
        val lawanError = if (skorLawan == null || skorLawan !in 0..99) "Skor harus bilangan bulat 0 sampai 99" else null
        if (timError != null || lawanError != null || skorTim == null || skorLawan == null) {
            _state.update { it.copy(skorTimError = timError, skorLawanError = lawanError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(saving = true, message = null) }
            val body = ResultRequest(skorTim, skorLawan, s.screenshotName)
            val result = if (s.hasExisting) repo.updateResult(scrimId, body) else repo.createResult(scrimId, body)
            when (result) {
                is ApiResult.Success -> {
                    val old = s.oldScreenshotName
                    if (old != null && old != s.screenshotName) fileStore.delete(LocalFileStore.FOLDER_SCREENSHOTS, old)
                    _state.update { it.copy(saving = false, saved = true) }
                }
                is ApiResult.Failure -> _state.update {
                    it.copy(
                        saving = false,
                        message = if (result.fieldErrors.isEmpty()) result.message else null,
                        skorTimError = result.fieldErrors["skor_tim"],
                        skorLawanError = result.fieldErrors["skor_lawan"]
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Form catatan

data class NoteFormState(
    val loading: Boolean = false,
    val saving: Boolean = false,
    val judul: String = "",
    val isi: String = "",
    val judulError: String? = null,
    val isiError: String? = null,
    val message: String? = null,
    val saved: Boolean = false
)

class NoteFormViewModel(
    private val scrimId: Long,
    private val noteId: Long?,
    private val repo: ScrimRepository
) : ViewModel() {

    private val _state = MutableStateFlow(NoteFormState(loading = noteId != null))
    val state: StateFlow<NoteFormState> = _state.asStateFlow()

    val isEdit: Boolean = noteId != null

    init {
        if (noteId != null) {
            viewModelScope.launch {
                val note = repo.scrimNotes(scrimId).dataOrNull()?.notes?.firstOrNull { it.id == noteId }
                _state.update {
                    if (note == null) {
                        it.copy(loading = false, message = "Catatan tidak dapat dimuat")
                    } else {
                        it.copy(loading = false, judul = note.judul, isi = note.isi)
                    }
                }
            }
        }
    }

    fun onJudulChange(v: String) = _state.update { it.copy(judul = v, judulError = null, message = null) }
    fun onIsiChange(v: String) = _state.update { it.copy(isi = v, isiError = null, message = null) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        val judulError = when {
            s.judul.isBlank() -> "Judul wajib diisi"
            s.judul.trim().length > 100 -> "Judul maksimal 100 karakter"
            else -> null
        }
        val isiError = when {
            s.isi.isBlank() -> "Isi wajib diisi"
            s.isi.trim().length > 1000 -> "Isi maksimal 1000 karakter"
            else -> null
        }
        if (judulError != null || isiError != null) {
            _state.update { it.copy(judulError = judulError, isiError = isiError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(saving = true, message = null) }
            val result = if (noteId == null) repo.createNote(scrimId, s.judul, s.isi) else repo.updateNote(noteId, s.judul, s.isi)
            when (result) {
                is ApiResult.Success -> _state.update { it.copy(saving = false, saved = true) }
                is ApiResult.Failure -> _state.update {
                    it.copy(
                        saving = false,
                        message = if (result.fieldErrors.isEmpty()) result.message else null,
                        judulError = result.fieldErrors["judul"],
                        isiError = result.fieldErrors["isi"]
                    )
                }
            }
        }
    }
}
