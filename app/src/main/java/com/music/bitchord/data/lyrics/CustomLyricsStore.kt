package com.music.bitchord.data.lyrics

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * Local storage for user-authored or manually synchronized `.lrc` lyrics.
 * Files live in `filesDir/custom_lyrics/` so they are automatically included
 * in Android Auto Backup and survive app restarts.
 */
object CustomLyricsStore {

    private fun dir(context: Context): File =
        File(context.filesDir, "custom_lyrics").apply { if (!exists()) mkdirs() }

    private fun fileFor(context: Context, key: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(key.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(32)
        return File(dir(context), "$digest.lrc")
    }

    suspend fun loadRaw(context: Context, videoId: String): String? = withContext(Dispatchers.IO) {
        val file = fileFor(context, videoId)
        if (!file.isFile) return@withContext null
        runCatching { file.readText(Charsets.UTF_8) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    fun parseLines(rawLrc: String): List<LyricLine>? =
        EmbeddedLyrics.linesOf(rawLrc)?.withBackgroundVocals()

    suspend fun loadLines(context: Context, videoId: String): List<LyricLine>? = withContext(Dispatchers.IO) {
        val raw = loadRaw(context, videoId) ?: return@withContext null
        parseLines(raw)
    }

    suspend fun save(context: Context, videoId: String, rawLrc: String) = withContext(Dispatchers.IO) {
        val file = fileFor(context, videoId)
        val trimmed = rawLrc.trim()
        if (trimmed.isEmpty()) {
            file.delete()
        } else {
            file.writeText(trimmed, Charsets.UTF_8)
        }
    }

    suspend fun delete(context: Context, videoId: String) = withContext(Dispatchers.IO) {
        fileFor(context, videoId).delete()
    }

    fun formatAsLrc(lines: List<LyricLine>): String = lines.joinToString("\n") { line ->
        if (line.timeMs > 0L) {
            val totalSec = line.timeMs / 1000L
            val min = totalSec / 60L
            val sec = totalSec % 60L
            val cs = (line.timeMs % 1000L) / 10L
            "[%02d:%02d.%02d]%s".format(min, sec, cs, line.text)
        } else {
            line.text
        }
    }
}
