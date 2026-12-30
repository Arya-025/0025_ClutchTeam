package com.example.clutchteam.ui.team

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.clutchteam.data.local.LocalFileStore
import com.example.clutchteam.data.remote.MemberDto
import com.example.clutchteam.data.remote.TeamDto
import com.example.clutchteam.ui.common.AppButton
import com.example.clutchteam.ui.common.AppOutlinedButton
import com.example.clutchteam.ui.common.AppTextField
import com.example.clutchteam.ui.common.ConfirmDialog
import com.example.clutchteam.ui.common.EmptyState
import com.example.clutchteam.ui.common.ErrorMessage
import com.example.clutchteam.ui.common.ImagePickerButton
import com.example.clutchteam.ui.common.LoadingScreen
import com.example.clutchteam.ui.common.LocalImage
import com.example.clutchteam.ui.common.ScreenHeader
import com.example.clutchteam.ui.common.SectionTitle
import com.example.clutchteam.ui.common.StatusBadge

// ---------------------------------------------------------------- Daftar tim

@Composable
fun TeamListScreen(
    viewModel: TeamListViewModel,
    fileStore: LocalFileStore,
    onOpenTeam: (Long) -> Unit,
    onCreateTeam: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ScreenHeader("Tim")
        AppTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            label = "Cari nama tim atau game",
            imeAction = ImeAction.Search
        )
        if (!state.loading && state.myTeam == null) {
            AppButton("Buat Tim", onClick = onCreateTeam)
        }
        ErrorMessage(state.error)

        if (state.loading && state.teams.isEmpty()) {
            LoadingScreen()
        } else if (state.teams.isEmpty()) {
            EmptyState("Belum ada tim yang cocok.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                items(state.teams, key = { it.id }) { team ->
                    TeamCard(team, fileStore, onClick = { onOpenTeam(team.id) })
                }
            }
        }
    }
}

@Composable
private fun TeamCard(team: TeamDto, fileStore: LocalFileStore, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LocalImage(
                file = fileStore.file(LocalFileStore.FOLDER_LOGOS, team.logoPath),
                label = team.nama,
                modifier = Modifier.size(48.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(team.nama, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${team.game} - ${team.jumlahAnggota} anggota",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (team.isMine) StatusBadge("Tim Saya", MaterialTheme.colorScheme.secondary)
        }
    }
}

// ---------------------------------------------------------------- Detail tim

@Composable
fun TeamDetailScreen(
    viewModel: TeamDetailViewModel,
    fileStore: LocalFileStore,
    isKapten: Boolean,
    onBack: () -> Unit,
    onEditTeam: (Long) -> Unit,
    onAddMember: (Long) -> Unit,
    onEditMember: (Long, Long) -> Unit,
    onTeamDeleted: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDeleteTeam by remember { mutableStateOf(false) }
    var memberToDelete by remember { mutableStateOf<MemberDto?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.teamDeleted) { if (state.teamDeleted) onTeamDeleted() }

    val team = state.team
    val canManage = isKapten && team?.isMine == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ScreenHeader("Detail Tim", onBack)

        if (team == null) {
            if (state.loading) LoadingScreen() else ErrorMessage(state.error ?: "Tim tidak ditemukan")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LocalImage(
                            file = fileStore.file(LocalFileStore.FOLDER_LOGOS, team.logoPath),
                            label = team.nama,
                            modifier = Modifier.size(72.dp)
                        )
                        Column {
                            Text(team.nama, style = MaterialTheme.typography.titleLarge)
                            Text(team.game, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "Kapten: ${team.kapten}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (!team.deskripsi.isNullOrBlank()) {
                    item { Text(team.deskripsi, style = MaterialTheme.typography.bodyMedium) }
                }
                if (canManage) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppOutlinedButton("Ubah Tim", onClick = { onEditTeam(team.id) })
                            AppOutlinedButton("Hapus Tim", onClick = { confirmDeleteTeam = true })
                        }
                    }
                }
                item {
                    SectionTitle("Anggota Tim (${team.jumlahAnggota})")
                    if (canManage) AppButton("Tambah Anggota", onClick = { onAddMember(team.id) })
                    AppTextField(
                        value = state.query,
                        onValueChange = viewModel::onQueryChange,
                        label = "Cari nama atau posisi",
                        imeAction = ImeAction.Search,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    ErrorMessage(state.error)
                }
                if (state.members.isEmpty()) {
                    item { EmptyState("Belum ada anggota yang cocok.") }
                } else {
                    items(state.members, key = { it.id }) { member ->
                        MemberRow(
                            member = member,
                            canManage = canManage,
                            onEdit = { onEditMember(team.id, member.id) },
                            onDelete = { memberToDelete = member }
                        )
                    }
                }
            }
        }
    }

    if (confirmDeleteTeam) {
        ConfirmDialog(
            title = "Hapus tim?",
            text = "Anggota, jadwal, hasil, dan catatan tim ini ikut terhapus. Tindakan ini tidak dapat dibatalkan.",
            onConfirm = {
                confirmDeleteTeam = false
                viewModel.deleteTeam()
            },
            onDismiss = { confirmDeleteTeam = false }
        )
    }
    val deleting = memberToDelete
    if (deleting != null) {
        ConfirmDialog(
            title = "Hapus anggota?",
            text = "${deleting.nama} akan dikeluarkan dari tim.",
            onConfirm = {
                memberToDelete = null
                viewModel.deleteMember(deleting.id)
            },
            onDismiss = { memberToDelete = null }
        )
    }
}

@Composable
private fun MemberRow(member: MemberDto, canManage: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(member.nama, style = MaterialTheme.typography.titleSmall)
                Text(
                    member.posisi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (member.isCaptain) StatusBadge("Kapten", MaterialTheme.colorScheme.secondary)
            if (canManage) {
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Ubah posisi") }
                if (!member.isCaptain) {
                    IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Hapus anggota") }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Form tim

@Composable
fun TeamFormScreen(
    viewModel: TeamFormViewModel,
    fileStore: LocalFileStore,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onSaved() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ScreenHeader(if (viewModel.isEdit) "Ubah Tim" else "Buat Tim", onBack)
        if (state.loading) {
            LoadingScreen()
        } else {
            AppTextField(state.nama, viewModel::onNamaChange, "Nama tim", error = state.namaError)
            AppTextField(state.game, viewModel::onGameChange, "Game", error = state.gameError)
            AppTextField(
                state.deskripsi, viewModel::onDeskripsiChange, "Deskripsi (opsional)",
                error = state.deskripsiError, singleLine = false, minLines = 3
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LocalImage(
                    file = fileStore.file(LocalFileStore.FOLDER_LOGOS, state.logoName),
                    label = state.nama.ifBlank { "T" },
                    modifier = Modifier.size(72.dp)
                )
                ImagePickerButton("Pilih logo", onPicked = viewModel::onImagePicked)
            }
            ErrorMessage(state.message)
            AppButton("Simpan", onClick = viewModel::save, loading = state.saving)
        }
    }
}

// ---------------------------------------------------------------- Form anggota

@Composable
fun MemberFormScreen(
    viewModel: MemberFormViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onSaved() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ScreenHeader(if (viewModel.isEdit) "Ubah Posisi Anggota" else "Tambah Anggota", onBack)
        if (state.loading) {
            LoadingScreen()
        } else {
            if (viewModel.isEdit) {
                Text(state.namaAnggota, style = MaterialTheme.typography.titleMedium)
            } else {
                AppTextField(
                    state.email, viewModel::onEmailChange, "Email pengguna terdaftar",
                    error = state.emailError, keyboardType = KeyboardType.Email
                )
            }
            AppTextField(
                state.posisi, viewModel::onPosisiChange, "Posisi (misalnya Jungler)",
                error = state.posisiError, imeAction = ImeAction.Done, onDone = viewModel::save
            )
            ErrorMessage(state.message)
            AppButton("Simpan", onClick = viewModel::save, loading = state.saving)
        }
    }
}
