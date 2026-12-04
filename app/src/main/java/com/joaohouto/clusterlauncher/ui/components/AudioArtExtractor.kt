package com.joaohouto.clusterlauncher.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.SystemClock
import android.util.Log
import android.util.LruCache
import com.joaohouto.clusterlauncher.BuildConfig
import com.joaohouto.clusterlauncher.lyrics.LrcLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class PreloadedTrackMetadata(
    val uri: String,
    val filePath: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val lyricsLines: List<LrcLine>? = null
)

object AudioArtExtractor {
    private const val TAG = "AudioArtExtractor"
    const val DISPLAY_ART_SIZE_PX = 1024

    val FOLDER_COVER_NAMES = listOf(
        "cover.jpg", "cover.jpeg", "cover.png", "cover.webp",
        "folder.jpg", "folder.jpeg", "folder.png", "folder.webp",
        "album.jpg", "album.jpeg", "album.png", "album.webp",
        "front.jpg", "front.jpeg", "front.png", "front.webp",
        "artwork.jpg", "artwork.jpeg", "artwork.png", "artwork.webp",
        "thumb.jpg", "thumb.jpeg", "thumb.png", "thumb.webp"
    )

    private const val MIN_COVER_BYTES = 1024L
    private const val MAX_COVER_BYTES = 12L * 1024L * 1024L

    fun findFolderCoverFile(folderDir: File?): File? {
        if (folderDir == null || !folderDir.exists() || !folderDir.isDirectory) return null
        val dirFiles = try {
            folderDir.listFiles()
        } catch (_: Exception) {
            null
        } ?: return null

        val candidatesByLowerName = mutableMapOf<String, File>()
        for (file in dirFiles) {
            if (!file.isFile) continue
            val size = try {
                file.length()
            } catch (_: Exception) {
                0L
            }
            if (size !in MIN_COVER_BYTES..MAX_COVER_BYTES) continue
            val lowerName = file.name.lowercase(Locale.ROOT)
            if (lowerName in FOLDER_COVER_NAMES && !candidatesByLowerName.containsKey(lowerName)) {
                candidatesByLowerName[lowerName] = file
            }
        }

        if (candidatesByLowerName.isEmpty()) return null
        for (preferredName in FOLDER_COVER_NAMES) {
            candidatesByLowerName[preferredName]?.let { return it }
        }
        return null
    }

    fun findFolderCoverPath(folderPath: String): String? {
        if (folderPath.isBlank()) return null
        return findFolderCoverFile(File(folderPath))?.absolutePath
    }

    private val bitmapCache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }

    private val metadataCache = LruCache<String, PreloadedTrackMetadata>(64)

    private val artCache = object : LruCache<String, ByteArray>(16 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size
    }

    fun getCachedBitmap(uriOrPath: String): Bitmap? {
        if (uriOrPath.isBlank()) return null
        synchronized(bitmapCache) {
            val bmp = bitmapCache.get(uriOrPath)
            return if (bmp != null && !bmp.isRecycled) bmp else null
        }
    }

    fun getCachedMetadata(uri: String): PreloadedTrackMetadata? {
        if (uri.isBlank()) return null
        synchronized(metadataCache) {
            return metadataCache.get(uri)
        }
    }

    fun putCachedMetadata(uri: String, metadata: PreloadedTrackMetadata) {
        if (uri.isBlank()) return
        synchronized(metadataCache) {
            metadataCache.put(uri, metadata)
        }
    }

    fun getCachedArt(uriOrPath: String): ByteArray? {
        if (uriOrPath.isBlank()) return null
        synchronized(artCache) {
            return artCache.get(uriOrPath)
        }
    }

    fun decodeAndResizeBitmap(bytes: ByteArray, targetSizePx: Int = DISPLAY_ART_SIZE_PX): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return null

            var inSampleSize = 1
            while ((srcW / inSampleSize) > targetSizePx * 2 || (srcH / inSampleSize) > targetSizePx * 2) {
                inSampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
            val maxDim = max(decoded.width, decoded.height)
            if (maxDim > targetSizePx) {
                val ratio = targetSizePx.toFloat() / maxDim.toFloat()
                val w = (decoded.width * ratio).roundToInt().coerceAtLeast(1)
                val h = (decoded.height * ratio).roundToInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(decoded, w, h, true)
                if (scaled !== decoded) {
                    decoded.recycle()
                }
                scaled
            } else {
                decoded
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun preloadArtBitmap(
        context: Context,
        uriOrPath: String,
        targetSizePx: Int = DISPLAY_ART_SIZE_PX
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (uriOrPath.isBlank()) return@withContext null
        getCachedBitmap(uriOrPath)?.let { return@withContext it }

        try {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
        } catch (_: Throwable) {}

        val bytes = extractArtDirect(context, uriOrPath) ?: return@withContext null
        val bmp = decodeAndResizeBitmap(bytes, targetSizePx) ?: return@withContext null
        synchronized(bitmapCache) {
            bitmapCache.put(uriOrPath, bmp)
        }
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "[SYNC_DIAG] Preloaded high-res art (${bmp.width}x${bmp.height}) ts=${SystemClock.elapsedRealtime()} key=$uriOrPath")
        }
        bmp
    }

    fun extractArtDirect(context: Context, uriOrPath: String): ByteArray? {
        if (uriOrPath.isBlank()) return null
        synchronized(artCache) {
            val cached = artCache.get(uriOrPath)
            if (cached != null) return cached
        }

        val retriever = MediaMetadataRetriever()
        var picture: ByteArray? = null
        try {
            if (uriOrPath.startsWith("content://")) {
                retriever.setDataSource(context, Uri.parse(uriOrPath))
            } else {
                val file = File(uriOrPath)
                if (file.exists()) {
                    retriever.setDataSource(file.absolutePath)
                }
            }
            picture = retriever.embeddedPicture
            if (picture == null) {
                val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
                if (hasVideo.equals("yes", ignoreCase = true)) {
                    val frame = extractVideoFrame(retriever)
                    if (frame != null) {
                        val out = ByteArrayOutputStream()
                        frame.compress(Bitmap.CompressFormat.JPEG, 85, out)
                        frame.recycle()
                        picture = out.toByteArray()
                    }
                }
            }
        } catch (_: Exception) {
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }

        // Fallback para arquivo de capa na pasta (cover.jpg, folder.jpg, etc.)
        if (picture == null && !uriOrPath.startsWith("content://")) {
            try {
                val coverFile = findFolderCoverFile(File(uriOrPath).parentFile)
                if (coverFile != null) {
                    picture = coverFile.readBytes()
                }
            } catch (_: Exception) {}
        }

        if (picture != null) {
            synchronized(artCache) {
                artCache.put(uriOrPath, picture)
            }
        }
        return picture
    }

    private fun extractVideoFrame(retriever: MediaMetadataRetriever): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                retriever.getScaledFrameAtTime(
                    1_000_000L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    DISPLAY_ART_SIZE_PX,
                    DISPLAY_ART_SIZE_PX
                ) ?: retriever.getScaledFrameAtTime(
                    0L,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                    DISPLAY_ART_SIZE_PX,
                    DISPLAY_ART_SIZE_PX
                )
            } else {
                retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getEmbeddedArt(context: Context, uriOrPath: String): ByteArray? = withContext(Dispatchers.IO) {
        extractArtDirect(context, uriOrPath)
    }
}
