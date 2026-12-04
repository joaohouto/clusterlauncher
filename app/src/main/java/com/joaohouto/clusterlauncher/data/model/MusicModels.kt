package com.joaohouto.clusterlauncher.data.model

import android.net.Uri
import androidx.compose.runtime.Immutable
import java.util.Locale

@Immutable
data class Folder(
    val path: String,
    val name: String,
    val trackCount: Int,
    val coverPath: String? = null
) {
    val isUsbOrExternal: Boolean
        get() {
            val lower = path.lowercase(Locale.ROOT)
            if (lower.startsWith("/storage/emulated") || lower.startsWith("/sdcard")) {
                return false
            }
            return lower.startsWith("/mnt/usb") ||
                lower.startsWith("/mnt/udisk") ||
                lower.startsWith("/mnt/extsd") ||
                lower.startsWith("/mnt/external_sd") ||
                lower.startsWith("/mnt/media_rw") ||
                lower.startsWith("/storage/")
        }
}

@Immutable
data class Track(
    val id: Long = 0,
    val uri: String,
    val path: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val folderPath: String,
    val trackNumber: Int = 0,
    val isVideo: Boolean = false
) {
    val contentUri: Uri
        get() = Uri.parse(uri)

    companion object {
        val AUDIO_EXTENSIONS = setOf("mp3", "flac", "wav", "m4a", "aac", "ogg", "opus")
        val VIDEO_EXTENSIONS = setOf("mp4", "mkv", "webm", "mov", "m4v", "avi", "3gp")

        fun isVideoPath(pathOrName: String?): Boolean {
            if (pathOrName.isNullOrBlank()) return false
            val clean = pathOrName.substringBefore('?').substringBefore('#')
            val lastSegment = clean.substringAfterLast('/').substringAfterLast('\\')
            if (!lastSegment.contains('.')) return false
            val ext = lastSegment.substringAfterLast('.').lowercase(Locale.ROOT)
            return ext in VIDEO_EXTENSIONS
        }
    }
}
