package com.example.clutchteam.data.local

import android.content.Context
import android.net.Uri
import java.io.File

/** Hasil penyimpanan gambar: nama file jika berhasil, atau pesan kesalahan */
sealed class SaveResult {
    data class Saved(val fileName: String) : SaveResult()
    data class Error(val message: String) : SaveResult()
}

/**
 * Menyimpan dan membaca gambar (logo tim dan screenshot hasil) di penyimpanan internal aplikasi
 * (SRS fitur F-08). Server hanya menerima nama file-nya.
 */
class LocalFileStore(private val context: Context) {

    companion object {
        const val FOLDER_LOGOS = "logos"
        const val FOLDER_SCREENSHOTS = "screenshots"
        private const val MAX_BYTES = 5L * 1024 * 1024 // maksimal 5 MB (REQ-HSL-05)
    }

    /** Menyalin gambar pilihan pengguna (JPEG atau PNG, maksimal 5 MB) ke folder aplikasi */
    fun save(uri: Uri, folder: String): SaveResult {
        val mime = context.contentResolver.getType(uri)
        val extension = when (mime) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            else -> return SaveResult.Error("Gambar harus berformat JPEG atau PNG")
        }
        return try {
            val dir = File(context.filesDir, folder)
            dir.mkdirs()
            val fileName = "${folder}_${System.currentTimeMillis()}.$extension"
            val target = File(dir, fileName)
            val input = context.contentResolver.openInputStream(uri)
                ?: return SaveResult.Error("Gambar tidak dapat dibuka")
            input.use { source -> target.outputStream().use { out -> source.copyTo(out) } }
            if (target.length() > MAX_BYTES) {
                target.delete()
                SaveResult.Error("Ukuran gambar maksimal 5 MB")
            } else {
                SaveResult.Saved(fileName)
            }
        } catch (e: Exception) {
            SaveResult.Error("Gambar gagal disimpan")
        }
    }

    /** File lokal jika ada di perangkat ini, null jika tidak (misalnya diunggah dari perangkat lain) */
    fun file(folder: String, fileName: String?): File? {
        if (fileName.isNullOrBlank()) return null
        val file = File(File(context.filesDir, folder), fileName)
        return if (file.exists()) file else null
    }

    fun delete(folder: String, fileName: String?) {
        file(folder, fileName)?.delete()
    }
}
