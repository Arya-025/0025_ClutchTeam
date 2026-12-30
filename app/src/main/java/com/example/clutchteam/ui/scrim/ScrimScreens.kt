package com.example.clutchteam.ui.scrim

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import com.example.clutchteam.data.remote.NoteDto
import com.example.clutchteam.data.remote.ResultHistoryDto
import com.example.clutchteam.data.remote.ScrimDto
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
import com.example.clutchteam.ui.common.capitalize
import com.example.clutchteam.ui.common.hasilColor
import com.example.clutchteam.ui.common.statusColor

// ---------------------------------------------------------------- Daftar jadwal dan riwayat hasil

@Composable
fun ScrimListScreen(
    viewModel: ScrimListViewModel,
    isKapten: Boolean,
    onOpenScrim: (Long) -> Unit,
    onCreateScrim: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ScreenHeader("Jadwal")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = state.tab == 0, onClick = { viewModel.onTabChange(0) }, label = { Text("Jadwal") })
            FilterChip(selected = state.tab == 1, onClick = { viewModel.onTabChange(1) }, label = { Text("Riwayat Hasil") })
        }
        AppTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            label = "Cari nama tim lawan",
            imeAction = ImeAction.Search,
            modifier = Modifier.padding(top = 8.dp)
        )
        if (state.tab == 0 && isKapten) AppButton("Tambah Jadwal", onClick = onCreateScrim)
        ErrorMessage(state.error)

        if (state.tab == 0) {
            if (state.loading && state.scrims.isEmpty()) {
                LoadingScreen()
            } else if (state.scrims.isEmpty()) {
                EmptyState("Belum ada jadwal scrim.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    items(state.scrims, key = { it.id }) { scrim -> ScrimCard(scrim) { onOpenScrim(scrim.id) } }
                }
            }
        } else {
            if (state.loading && state.results.isEmpty()) {
                LoadingScreen()
            } else if (state.results.isEmpty()) {
                EmptyState("Belum ada hasil pertandingan.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    items(state.results, key = { it.id }) { r -> ResultCard(r) { onOpenScrim(r.scrimId) } }
                }
            }
        }
    }
}

@Composable
fun ScrimCard(scrim: ScrimDto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("vs ${scrim.timLawan}", style = MaterialTheme.typography.titleMedium)
            Text(
                "${scrim.tanggal}, ${scrim.jam} WIB",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(scrim.format, MaterialTheme.colorScheme.secondary)
                StatusBadge(capitalize(scrim.status), statusColor(scrim.status))
                if (scrim.hasil != null) {
                    StatusBadge("${scrim.skorTim} - ${scrim.skorLawan} ${capitalize(scrim.hasil)}", hasilColor(scrim.hasil))
                }
            }
        }
    }
}

@Composable
fun ResultCard(result: ResultHistoryDto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("vs ${result.timLawan}", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${result.tanggal}, ${result.jam} WIB",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text("${result.skorTim} - ${result.skorLawan}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(end = 8.dp))
            StatusBadge(capitalize(result.hasil), hasilColor(result.hasil))
        }
    }
}

// ---------------------------------------------------------------- Detail jadwal

@Composable
fun ScrimDetailScreen(
    viewModel: ScrimDetailViewModel,
    fileStore: LocalFileStore,
    isKapten: Boolean,
    onBack: () -> Unit,
    onEditScrim: (Long) -> Unit,
    onResultForm: (Long) -> Unit,
    onAddNote: (Long) -> Unit,
    onEditNote: (Long, Long) -> Unit,
    onScrimDeleted: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmDeleteScrim by remember { mutableStateOf(false) }
    var confirmDeleteResult by remember { mutableStateOf(false) }
    var noteToDelete by remember { mutableStateOf<NoteDto?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.scrimDeleted) { if (state.scrimDeleted) onScrimDeleted() }

    val scrim = state.scrim
    val result = state.result

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        ScreenHeader("Detail Jadwal", onBack)

        if (scrim == null) {
            if (state.loading) LoadingScreen() else ErrorMessage(state.error ?: "Jadwal tidak ditemukan")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("vs ${scrim.timLawan}", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${scrim.tanggal}, ${scrim.jam} WIB",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(scrim.format, MaterialTheme.colorScheme.secondary)
                                StatusBadge(capitalize(scrim.status), statusColor(scrim.status))
                            }
                        }
                    }
                }
                if (isKapten) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppOutlinedButton("Ubah Jadwal", onClick = { onEditScrim(scrim.id) })
                            AppOutlinedButton("Hapus Jadwal", onClick = { confirmDeleteScrim = true })
                        }
                    }
                }

                // ----- Hasil pertandingan
                item {
                    SectionTitle("Hasil Pertandingan")
                    if (result == null) {
                        Text("Hasil belum dicatat.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("${result.skorTim} - ${result.skorLawan}", style = MaterialTheme.typography.headlineMedium)
                            StatusBadge(capitalize(result.hasil), hasilColor(result.hasil))
                        }
                        if (result.screenshotPath != null) {
                            val file = fileStore.file(LocalFileStore.FOLDER_SCREENSHOTS, result.screenshotPath)
                            LocalImage(
                                file = file,
                                label = "Screenshot hasil",
                                placeholder = "Screenshot tidak tersedia di perangkat ini",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .padding(top = 8.dp)
                            )
                        }
                    }
                    if (isKapten) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                            AppOutlinedButton(
                                if (result == null) "Input Hasil" else "Ubah Hasil",
                                onClick = { onResultForm(scrim.id) }
                            )
                            if (result != null) AppOutlinedButton("Hapus Hasil", onClick = { confirmDeleteResult = true })
                        }
                    }
                }

                // ----- Catatan evaluasi
                item {
                    SectionTitle("Catatan Evaluasi")
                    if (isKapten) AppButton("Tambah Catatan", onClick = { onAddNote(scrim.id) })
                    AppTextField(
                        value = state.noteQuery,
                        onValueChange = viewModel::onNoteQueryChange,
                        label = "Cari judul atau isi catatan",
                        imeAction = ImeAction.Search,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    ErrorMessage(state.error)
                }
                if (state.notes.isEmpty()) {
                    item { EmptyState("Belum ada catatan evaluasi.") }
                } else {
                    items(state.notes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            canManage = isKapten,
                            onEdit = { onEditNote(scrim.id, note.id) },
                            onDelete = { noteToDelete = note }
                        )
                    }
                }
            }
        }
    }

    if (confirmDeleteScrim) {
        ConfirmDialog(
            title = "Hapus jadwal?",
            text = "Hasil dan catatan evaluasi jadwal ini ikut terhapus.",
            onConfirm = {
                confirmDeleteScrim = false
                viewModel.deleteScrim()
            },
            onDismiss = { confirmDeleteScrim = false }
        )
    }
    if (confirmDeleteResult) {
        ConfirmDialog(
            title = "Hapus hasil?",
            text = "Status jadwal akan kembali menjadi Terjadwal.",
            onConfirm = {
                confirmDeleteResult = false
                viewModel.deleteResult()
            },
            onDismiss = { confirmDeleteResult = false }
        )
    }
    val deletingNote = noteToDelete
    if (deletingNote != null) {
        ConfirmDialog(
            title = "Hapus catatan?",
            text = "Catatan \"${deletingNote.judul}\" akan dihapus.",
            onConfirm = {
                noteToDelete = null
                viewModel.deleteNote(deletingNote.id)
            },
            onDismiss = { noteToDelete = null }
        )
    }
}

@Composable
private fun NoteCard(note: NoteDto, canManage: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(note.judul, style = MaterialTheme.typography.titleSmall)
                Text(note.isi, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Ditulis oleh ${note.penulis}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (canManage) {
                Column {
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Ubah catatan") }
                    IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Hapus catatan") }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Form jadwal

@Composable
fun ScrimFormScreen(
    viewModel: ScrimFormViewModel,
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
        ScreenHeader(if (viewModel.isEdit) "Ubah Jadwal" else "Tambah Jadwal", onBack)
        if (state.loading) {
            LoadingScreen()
        } else {
            AppTextField(state.timLawan, viewModel::onTimLawanChange, "Tim lawan", error = state.timLawanError)
            AppTextField(
                state.tanggal, viewModel::onTanggalChange, "Tanggal (YYYY-MM-DD, contoh 2026-12-31)",
                error = state.tanggalError
            )
            AppTextField(
                state.jam, viewModel::onJamChange, "Jam WIB (HH:MM, contoh 19:00)",
                error = state.jamError
            )
            Text("Format", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("BO1", "BO3", "BO5").forEach { f ->
                    FilterChip(selected = state.format == f, onClick = { viewModel.onFormatChange(f) }, label = { Text(f) })
                }
            }
            ErrorMessage(state.formatError)
            if (viewModel.isEdit && state.status != "selesai") {
                Text("Status", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("terjadwal", "dibatalkan").forEach { st ->
                        FilterChip(
                            selected = state.status == st,
                            onClick = { viewModel.onStatusChange(st) },
                            label = { Text(capitalize(st)) }
                        )
                    }
                }
            }
            ErrorMessage(state.message)
            AppButton("Simpan", onClick = viewModel::save, loading = state.saving)
        }
    }
}

// ---------------------------------------------------------------- Form hasil

@Composable
fun ResultFormScreen(
    viewModel: ResultFormViewModel,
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
        ScreenHeader(if (state.hasExisting) "Ubah Hasil" else "Input Hasil", onBack)
        if (state.loading) {
            LoadingScreen()
        } else {
            AppTextField(
                state.skorTim, viewModel::onSkorTimChange, "Skor tim kamu (0-99)",
                error = state.skorTimError, keyboardType = KeyboardType.Number
            )
            AppTextField(
                state.skorLawan, viewModel::onSkorLawanChange, "Skor lawan (0-99)",
                error = state.skorLawanError, keyboardType = KeyboardType.Number
            )
            Text("Screenshot hasil (opsional)", style = MaterialTheme.typography.labelLarge)
            LocalImage(
                file = fileStore.file(LocalFileStore.FOLDER_SCREENSHOTS, state.screenshotName),
                label = "Screenshot",
                placeholder = "Belum ada screenshot",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )
            ImagePickerButton("Pilih screenshot", onPicked = viewModel::onImagePicked)
            ErrorMessage(state.message)
            AppButton("Simpan", onClick = viewModel::save, loading = state.saving)
        }
    }
}

// ---------------------------------------------------------------- Form catatan

@Composable
fun NoteFormScreen(
    viewModel: NoteFormViewModel,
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
        ScreenHeader(if (viewModel.isEdit) "Ubah Catatan" else "Tambah Catatan", onBack)
        if (state.loading) {
            LoadingScreen()
        } else {
            AppTextField(state.judul, viewModel::onJudulChange, "Judul", error = state.judulError)
            AppTextField(
                state.isi, viewModel::onIsiChange, "Isi catatan (maksimal 1000 karakter)",
                error = state.isiError, singleLine = false, minLines = 5
            )
            ErrorMessage(state.message)
            AppButton("Simpan", onClick = viewModel::save, loading = state.saving)
        }
    }
}
