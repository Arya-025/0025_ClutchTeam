package com.example.clutchteam.ui.navigation

object Routes {
    // Autentikasi dan tab utama
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val BERANDA = "beranda"
    const val TIM = "tim"
    const val JADWAL = "jadwal"
    const val PROFIL = "profil"

    // Tim dan anggota
    const val TEAM_DETAIL = "tim/detail/{teamId}"
    const val TEAM_CREATE = "tim/buat"
    const val TEAM_EDIT = "tim/ubah/{teamId}"
    const val MEMBER_ADD = "tim/{teamId}/anggota/tambah"
    const val MEMBER_EDIT = "tim/{teamId}/anggota/{memberId}/ubah"

    // Jadwal, hasil, dan catatan
    const val SCRIM_DETAIL = "jadwal/detail/{scrimId}"
    const val SCRIM_CREATE = "jadwal/buat"
    const val SCRIM_EDIT = "jadwal/ubah/{scrimId}"
    const val RESULT_FORM = "jadwal/{scrimId}/hasil"
    const val NOTE_ADD = "jadwal/{scrimId}/catatan/tambah"
    const val NOTE_EDIT = "jadwal/{scrimId}/catatan/{noteId}/ubah"

    fun teamDetail(id: Long) = "tim/detail/$id"
    fun teamEdit(id: Long) = "tim/ubah/$id"
    fun memberAdd(teamId: Long) = "tim/$teamId/anggota/tambah"
    fun memberEdit(teamId: Long, memberId: Long) = "tim/$teamId/anggota/$memberId/ubah"
    fun scrimDetail(id: Long) = "jadwal/detail/$id"
    fun scrimEdit(id: Long) = "jadwal/ubah/$id"
    fun resultForm(scrimId: Long) = "jadwal/$scrimId/hasil"
    fun noteAdd(scrimId: Long) = "jadwal/$scrimId/catatan/tambah"
    fun noteEdit(scrimId: Long, noteId: Long) = "jadwal/$scrimId/catatan/$noteId/ubah"

    val AUTH = listOf(LOGIN, REGISTER)
    val TABS = listOf(BERANDA, TIM, JADWAL, PROFIL)
}
