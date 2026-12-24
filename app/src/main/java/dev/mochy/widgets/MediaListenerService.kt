package dev.mochy.widgets

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.session.MediaSessionManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class MediaListenerService : NotificationListenerService() {
    private val main = Handler(Looper.getMainLooper())
    private val io = Executors.newSingleThreadExecutor()
    private var trackKey = ""
    private var lyricLines: List<Pair<Long, String>> = emptyList()
    private val refresh = object : Runnable {
        override fun run() {
            refreshSession()
            main.postDelayed(this, 1000)
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        main.post(refresh)
    }
    override fun onListenerDisconnected() {
        main.removeCallbacks(refresh)
        super.onListenerDisconnected()
    }
    override fun onDestroy() {
        main.removeCallbacks(refresh)
        io.shutdownNow()
        super.onDestroy()
    }

    private fun refreshSession() {
        val sessions = try {
            getSystemService(MediaSessionManager::class.java)
                .getActiveSessions(ComponentName(this, MediaListenerService::class.java))
        } catch (_: SecurityException) { return }
        val active = sessions.firstOrNull { it.playbackState?.state == android.media.session.PlaybackState.STATE_PLAYING }
            ?: sessions.firstOrNull()
        val metadata = active?.metadata
        val title = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = metadata?.getString(android.media.MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(android.media.MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty()
        if (title.isBlank()) {
            publish("No song playing", "Start a song to show its lyrics.")
            return
        }
        val key = "$title|$artist"
        if (key != trackKey) {
            trackKey = key
            lyricLines = emptyList()
            publish(title, "Finding lyrics…")
            lookupLyrics(title, artist, key)
        }
        val state = active?.playbackState
        val position = if (state == null) 0L else {
            val elapsed = (SystemClock.elapsedRealtime() - state.lastPositionUpdateTime).coerceAtLeast(0L)
            state.position + if (state.state == android.media.session.PlaybackState.STATE_PLAYING) (elapsed * state.playbackSpeed).toLong() else 0L
        }
        val current = lyricLines.lastOrNull { it.first <= position }?.second
            ?: if (lyricLines.isEmpty()) "Lyrics not found yet" else lyricLines.first().second
        publish(title, current)
    }

    private fun lookupLyrics(title: String, artist: String, key: String) {
        io.execute {
            try {
                val query = "track_name=${enc(title)}&artist_name=${enc(artist)}"
                val connection = URL("https://lrclib.net/api/get?$query").openConnection() as HttpURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                connection.setRequestProperty("User-Agent", "MochyWidgetsProject/0.1.0 (Android)")
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val json = JSONObject(body)
                val synced = parseLrc(json.optString("syncedLyrics"))
                val plain = json.optString("plainLyrics")
                main.post {
                    if (trackKey == key) {
                        lyricLines = synced.ifEmpty {
                            plain.lines().filter(String::isNotBlank).mapIndexed { i, line -> i * 5000L to line }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.d("MochyWidgets", "Lyric lookup failed", e)
            }
        }
    }

    private fun publish(title: String, line: String) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("title", title).putString("lyric", line).apply()
        sendBroadcast(Intent(ACTION_UPDATE).setPackage(packageName))
    }

    private fun parseLrc(lrc: String): List<Pair<Long, String>> {
        val pattern = Regex("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,3}))?]\\s*(.*)")
        return lrc.lineSequence().mapNotNull { line ->
            val m = pattern.matchEntire(line.trim()) ?: return@mapNotNull null
            val ms = m.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0L
            val time = (m.groupValues[1].toLong() * 60 + m.groupValues[2].toLong()) * 1000 + ms
            m.groupValues[4].takeIf(String::isNotBlank)?.let { time to it }
        }.sortedBy { it.first }.toList()
    }

    private fun enc(value: String) = URLEncoder.encode(value, Charsets.UTF_8.name())

    companion object {
        const val PREFS = "widget_state"
        const val ACTION_UPDATE = "dev.mochy.widgets.UPDATE_LYRICS"
    }
}
