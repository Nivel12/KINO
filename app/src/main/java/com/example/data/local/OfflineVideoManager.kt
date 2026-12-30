package com.example.data.local

import android.content.Context
import com.example.data.model.Movie
import com.example.data.model.VideoDownloadProgress
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

/**
 * Downloads only titles explicitly marked allowOfflineDownload = true into app-private storage.
 * Downloaded files are automatically prioritized by PlayerScreen for zero-data offline playback.
 */
class OfflineVideoManager(private val context: Context) {
    private val videosDir: File
        get() = File(context.filesDir, "offline_videos").apply { if (!exists()) mkdirs() }

    private val _progress = MutableStateFlow<Map<String, VideoDownloadProgress>>(emptyMap())
    val progress: StateFlow<Map<String, VideoDownloadProgress>> = _progress.asStateFlow()

    fun fileFor(movieId: String): File = File(videosDir, "$movieId.mp4")

    fun existingFileOrNull(movieId: String): File? = fileFor(movieId).takeIf { it.exists() && it.length() > 1024L }

    suspend fun download(movie: Movie): Result<File> = withContext(Dispatchers.IO) {
        val candidates = movie.allDownloadableUrls()
        if (candidates.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Offline download is not allowed for this title."))
        }

        val targetFile = fileFor(movie.id)
        val tempFile = File(videosDir, "${movie.id}.tmp")

        _progress.update {
            it + (movie.id to VideoDownloadProgress(movie.id, percent = 0, isDownloading = true))
        }

        var lastError: Exception? = null
        for (urlString in candidates) {
            var connection: HttpURLConnection? = null
            try {
                var currentUrl = urlString
                var redirects = 0
                while (redirects <= 5) {
                    val parsed = URL(currentUrl)
                    require(parsed.protocol.equals("https", ignoreCase = true)) {
                        "Only HTTPS downloads are allowed"
                    }
                    connection = (parsed.openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = false
                        connectTimeout = 15_000
                        readTimeout = 25_000
                        setRequestProperty("User-Agent", "Kino/1.0 (Linux; Android)")
                    }
                    val code = connection.responseCode
                    if (code in 301..308) {
                        val location = connection.getHeaderField("Location")
                            ?: error("Redirect missing location")
                        currentUrl = URL(parsed, location).toString()
                        connection.disconnect()
                        connection = null
                        redirects++
                    } else {
                        break
                    }
                }

                val conn = connection ?: error("Too many redirects")
                if (conn.responseCode !in 200..299) {
                    error("Server returned HTTP ${conn.responseCode}")
                }

                val totalBytes = conn.contentLengthLong
                var downloadedBytes = 0L
                var lastReportedPct = -1

                conn.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            if (totalBytes > 0L) {
                                val pct = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 99)
                                if (pct != lastReportedPct) {
                                    lastReportedPct = pct
                                    _progress.update {
                                        it + (movie.id to VideoDownloadProgress(movie.id, pct, isDownloading = true))
                                    }
                                }
                            }
                        }
                        output.flush()
                    }
                }

                if (downloadedBytes <= 1024L) {
                    error("Downloaded file was incomplete")
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                _progress.update { it - movie.id }
                return@withContext Result.success(targetFile)
            } catch (ce: CancellationException) {
                tempFile.delete()
                _progress.update { it - movie.id }
                throw ce
            } catch (e: Exception) {
                tempFile.delete()
                lastError = e
            } finally {
                connection?.disconnect()
            }
        }

        _progress.update {
            it + (movie.id to VideoDownloadProgress(movie.id, 0, isDownloading = false, error = lastError?.message))
        }
        Result.failure(lastError ?: IllegalStateException("Download failed"))
    }

    fun delete(movieId: String) {
        fileFor(movieId).delete()
        File(videosDir, "$movieId.tmp").delete()
        _progress.update { it - movieId }
    }
}
