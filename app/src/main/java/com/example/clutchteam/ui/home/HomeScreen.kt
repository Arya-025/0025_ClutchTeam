package com.example.clutchteam.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.clutchteam.ui.common.AppButton
import com.example.clutchteam.ui.common.EmptyState
import com.example.clutchteam.ui.common.ErrorMessage
import com.example.clutchteam.ui.common.LoadingScreen
import com.example.clutchteam.ui.common.SectionTitle
import com.example.clutchteam.ui.scrim.HomeViewModel
import com.example.clutchteam.ui.scrim.ResultCard
import com.example.clutchteam.ui.scrim.ScrimCard

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    userName: String,
    onOpenScrim: (Long) -> Unit,
    onGoToTeam: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text("Halo, $userName", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Beranda", style = MaterialTheme.typography.headlineSmall)
        ErrorMessage(state.error)

        if (state.loading) {
            LoadingScreen()
        } else if (!state.hasTeam) {
            EmptyState("Kamu belum tergabung dalam tim. Buat tim baru untuk menjadi Kapten, atau minta Kapten menambahkanmu.")
            AppButton("Lihat Tim", onClick = onGoToTeam)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { SectionTitle("Scrim berikutnya") }
                val next = state.next
                if (next == null) {
                    item { EmptyState("Belum ada jadwal scrim terdekat.") }
                } else {
                    item { ScrimCard(next) { onOpenScrim(next.id) } }
                }
                item { SectionTitle("Hasil terbaru") }
                if (state.results.isEmpty()) {
                    item { EmptyState("Belum ada hasil pertandingan.") }
                } else {
                    items(state.results, key = { it.id }) { r -> ResultCard(r) { onOpenScrim(r.scrimId) } }
                }
            }
        }
    }
}
