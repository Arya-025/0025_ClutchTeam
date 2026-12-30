# ClutchTeam Mobile

Aplikasi Android **ClutchTeam: Aplikasi Manajemen Tim dan Jadwal Latihan Esports Berbasis Android Menggunakan Jetpack Compose**.

Aplikasi membantu tim esports mengelola tim, anggota, jadwal latihan (scrim), hasil pertandingan, dan catatan evaluasi. Kapten mengelola data, Anggota memantau jadwal dan hasil. Aplikasi terhubung ke REST API ClutchTeam (repositori terpisah).

Project Akhir mata kuliah Pengembangan Aplikasi Mobile (PAM) 2026.

## 1. Teknologi

| Komponen | Teknologi |
|---|---|
| Bahasa dan UI | Kotlin, Jetpack Compose (Material 3) |
| Arsitektur | MVVM (ViewModel dan StateFlow) |
| Navigasi | Navigation Compose |
| REST API | Retrofit, OkHttp, Gson |
| Penyimpanan sesi | DataStore (token dan data pengguna) |
| Gambar lokal | Coil |
| Minimal Android | 8.0 (API 26) |

## 2. Struktur Paket

```
com.example.clutchteam
  data/
    local/        TokenStore (DataStore)
    remote/       Retrofit: model, ApiService, interceptor token, refresh otomatis
    repository/   Repository per fitur
  ui/
    auth/         Login dan Registrasi
    profile/      Profil
    navigation/   Rute dan NavHost
    common/       Komponen UI bersama
    theme/        Tema
  AppContainer.kt, ClutchTeamApplication.kt, MainActivity.kt
```

## 3. Cara Menjalankan

1. Jalankan REST API ClutchTeam (repositori API) di komputer: `npm run dev` (port 3000).
2. Buka project ini di Android Studio, tunggu sinkronisasi Gradle selesai.
3. Jalankan di emulator. Alamat API diatur di `ApiConfig.BASE_URL` (`data/remote/ApiFactory.kt`). Emulator memakai `http://10.0.2.2:3000/api/`. Untuk HP asli, ganti dengan IP komputer yang satu jaringan Wi-Fi.

### Jika aplikasi tidak dapat terhubung ke server

Pada sebagian komputer, alamat `10.0.2.2` tidak dapat dijangkau dari emulator (muncul pesan "Tidak dapat terhubung ke server"). Gunakan terowongan ADB sebagai gantinya:

1. Pastikan API berjalan dan database MySQL aktif. Cek dengan membuka `http://localhost:3000/api/health` di browser, yang harus menampilkan `database: terhubung`.
2. Jalankan perintah berikut setelah emulator menyala:
   ```
   adb reverse tcp:3000 tcp:3000
   ```
3. Ubah `BASE_URL` di `data/remote/ApiFactory.kt` menjadi `http://localhost:3000/api/`, lalu jalankan ulang aplikasi.

Terowongan ADB hilang setiap emulator dimulai ulang, sehingga perintah pada langkah 2 perlu dijalankan lagi.

## 4. Status Fitur

- [x] Setup project, Retrofit, DataStore, dan arsitektur MVVM
- [x] Autentikasi: registrasi, login, logout, profil, token tersimpan, dan refresh token otomatis
- [x] Navigasi (Navigation Compose) dengan bottom navigation dan tampilan sesuai peran (Kapten dan Anggota)
- [x] Tim dan anggota tim (tambah, lihat, ubah, hapus, cari)
- [x] Jadwal scrim dan Beranda (tambah, lihat, ubah, hapus, cari)
- [x] Hasil pertandingan dan riwayat hasil (tambah, lihat, ubah, hapus, cari)
- [x] Catatan evaluasi (tambah, lihat, ubah, hapus, cari)
- [x] Penyimpanan file lokal (logo tim dan screenshot hasil)

## 5. Progress Mingguan (Weekly Progress)

Pada minggu 1 sampai 3, pengembangan difokuskan pada SRS dan REST API. Pengembangan aplikasi Android dimulai pada minggu 4.

### Minggu 4 (24 Desember 2026 - 29 Desember 2026)

- **Inisialisasi & Setup Lingkungan** (`5111744`, `b9d96ec`): Membuat project Android dengan Jetpack Compose, menambah dependensi Navigation, Retrofit, DataStore, dan Coil, serta izin internet pada manifest.
- **Lapisan Data** (`477b3f4`, `ddf32ae`, `d9d20bf`, `a164d47`, `321355b`, `b4ad3de`, `422415f`, `781d301`, `aebbdf3`, `37b5851`, `ca98cfe`, `7068168`, `a864342`): Model data dan endpoint API, penyimpanan sesi (DataStore) dan file lokal, klien Retrofit dengan interceptor token dan refresh token otomatis, repository, dan container aplikasi.
- **Tema & Komponen UI** (`217eabd`, `4fc8e2b`): Tema gelap sesuai mockup serta komponen UI bersama (form, dialog konfirmasi, gambar lokal).
- **Autentikasi** (`d2727e9`, `f78c5ac`, `57d2786`): Layar Login, Registrasi, dan Profil beserta ViewModel dengan validasi input.
- **Fitur Tim & Anggota** (`7c35052`, `c8189b7`): Daftar tim dengan pencarian, detail tim, form tim dengan logo lokal, serta tambah, ubah, dan hapus anggota (khusus Kapten).
- **Fitur Jadwal, Hasil & Catatan** (`24df8aa`, `39c2876`): Daftar jadwal, riwayat hasil, form jadwal, input hasil dengan screenshot lokal, dan catatan evaluasi dengan pencarian.
- **Beranda** (`df2dd3f`): Scrim terjadwal terdekat dan hasil terbaru.
- **Navigasi** (`0967282`, `ca11fe3`, `2527653`): Seluruh rute fitur dengan argumen, bottom navigation, dan navigasi otomatis mengikuti status sesi.
