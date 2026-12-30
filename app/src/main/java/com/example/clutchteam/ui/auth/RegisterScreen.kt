package com.example.clutchteam.ui.auth

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.clutchteam.ui.common.AppTextField

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onRegistered: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Registrasi berhasil: tampilkan pesan lalu kembali ke layar Login (SRS bagian 3.1)
    LaunchedEffect(state.registered) {
        if (state.registered) {
            Toast.makeText(context, "Registrasi berhasil, silakan masuk", Toast.LENGTH_LONG).show()
            onRegistered()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text("Buat Akun", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Daftar untuk mulai mengelola tim esports kamu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        AppTextField(state.nama, viewModel::onNamaChange, "Nama", error = state.namaError)
        AppTextField(
            state.email, viewModel::onEmailChange, "Email",
            error = state.emailError, keyboardType = KeyboardType.Email
        )
        AppTextField(
            state.password, viewModel::onPasswordChange, "Password",
            error = state.passwordError, isPassword = true, keyboardType = KeyboardType.Password
        )
        AppTextField(
            state.konfirmasi, viewModel::onKonfirmasiChange, "Konfirmasi password",
            error = state.konfirmasiError, isPassword = true, keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done, onDone = viewModel::register
        )

        if (state.errorMessage != null) {
            Text(
                state.errorMessage.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = viewModel::register,
            enabled = !state.loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (state.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Daftar")
            }
        }

        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Sudah punya akun? Masuk")
        }
    }
}
