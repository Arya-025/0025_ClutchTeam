package com.example.clutchteam.data.remote

import com.google.gson.annotations.SerializedName

// ---------- Tim dan anggota ----------
data class TeamDto(
    val id: Long,
    val nama: String,
    val game: String,
    val deskripsi: String?,
    @SerializedName("logo_path") val logoPath: String?,
    @SerializedName("kapten_id") val kaptenId: Long,
    val kapten: String,
    @SerializedName("jumlah_anggota") val jumlahAnggota: Int,
    @SerializedName("is_mine") val isMine: Boolean
)

data class TeamsData(val teams: List<TeamDto>?)
data class TeamData(val team: TeamDto?)

data class MemberDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long,
    val nama: String,
    val posisi: String,
    @SerializedName("is_captain") val isCaptain: Boolean
)

data class MembersData(val members: List<MemberDto>?)
data class MemberData(val member: MemberDto?)

data class TeamRequest(
    val nama: String,
    val game: String,
    val deskripsi: String?,
    @SerializedName("logo_path") val logoPath: String?
)

data class MemberRequest(val email: String?, val posisi: String)

// ---------- Jadwal, hasil, dan catatan ----------
data class ScrimDto(
    val id: Long,
    @SerializedName("tim_lawan") val timLawan: String,
    val tanggal: String,
    val jam: String,
    val format: String,
    val status: String,
    @SerializedName("skor_tim") val skorTim: Int?,
    @SerializedName("skor_lawan") val skorLawan: Int?,
    val hasil: String?,
    @SerializedName("screenshot_path") val screenshotPath: String?,
    @SerializedName("jumlah_catatan") val jumlahCatatan: Int?
)

data class ScrimsData(val scrims: List<ScrimDto>?)
data class ScrimData(val scrim: ScrimDto?)

data class ScrimRequest(
    @SerializedName("tim_lawan") val timLawan: String,
    val tanggal: String,
    val jam: String,
    val format: String,
    val status: String?
)

data class ResultDto(
    val id: Long,
    @SerializedName("scrim_id") val scrimId: Long,
    @SerializedName("skor_tim") val skorTim: Int,
    @SerializedName("skor_lawan") val skorLawan: Int,
    val hasil: String,
    @SerializedName("screenshot_path") val screenshotPath: String?
)

data class ResultData(val result: ResultDto?)

data class ResultHistoryDto(
    val id: Long,
    @SerializedName("scrim_id") val scrimId: Long,
    @SerializedName("tim_lawan") val timLawan: String,
    val tanggal: String,
    val jam: String,
    @SerializedName("skor_tim") val skorTim: Int,
    @SerializedName("skor_lawan") val skorLawan: Int,
    val hasil: String,
    @SerializedName("screenshot_path") val screenshotPath: String?
)

data class ResultsData(val results: List<ResultHistoryDto>?)

data class ResultRequest(
    @SerializedName("skor_tim") val skorTim: Int,
    @SerializedName("skor_lawan") val skorLawan: Int,
    @SerializedName("screenshot_path") val screenshotPath: String?
)

data class NoteDto(
    val id: Long,
    @SerializedName("scrim_id") val scrimId: Long,
    @SerializedName("tim_lawan") val timLawan: String,
    val judul: String,
    val isi: String,
    val penulis: String
)

data class NotesData(val notes: List<NoteDto>?)
data class NoteData(val note: NoteDto?)

data class NoteRequest(val judul: String, val isi: String)
