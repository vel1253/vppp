package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tvDataStore by preferencesDataStore(name = "nova_tv_preferences")

data class TvUserSettings(
    val watchlistIds: Set<String> = setOf("cyber_odyssey", "emerald_wilds"),
    val playbackPositionsMs: Map<String, Long> = mapOf("solaris_prime" to 145_000L),
    val showRemoteSimulator: Boolean = true,
    val ambientGlowEnabled: Boolean = true,
    val autoPlayNextTrail: Boolean = true,
    val preferredQuality: String = "4K HDR10+",
    val audioOutputMode: String = "Dolby Atmos Pass-Through",
    val overscanSafeAreaDp: Int = 24
)

class TvPreferencesStore(private val context: Context) {

    private object Keys {
        val WATCHLIST = stringSetPreferencesKey("watchlist_ids")
        val PLAYBACK_POSITIONS = stringPreferencesKey("playback_positions_encoded")
        val SHOW_REMOTE_SIMULATOR = booleanPreferencesKey("show_remote_simulator")
        val AMBIENT_GLOW = booleanPreferencesKey("ambient_glow_enabled")
        val AUTO_PLAY_TRAILER = booleanPreferencesKey("auto_play_trailer")
        val PREFERRED_QUALITY = stringPreferencesKey("preferred_quality")
        val AUDIO_OUTPUT = stringPreferencesKey("audio_output_mode")
        val OVERSCAN_DP = intPreferencesKey("overscan_safe_area_dp")
    }

    val userSettingsFlow: Flow<TvUserSettings> = context.tvDataStore.data.map { prefs ->
        val defaultWatchlist = setOf("cyber_odyssey", "emerald_wilds")
        val watchlist = prefs[Keys.WATCHLIST] ?: defaultWatchlist
        val encodedPositions = prefs[Keys.PLAYBACK_POSITIONS] ?: "solaris_prime:145000"
        val positionsMap = decodePositions(encodedPositions)

        TvUserSettings(
            watchlistIds = watchlist,
            playbackPositionsMs = positionsMap,
            showRemoteSimulator = prefs[Keys.SHOW_REMOTE_SIMULATOR] ?: true,
            ambientGlowEnabled = prefs[Keys.AMBIENT_GLOW] ?: true,
            autoPlayNextTrail = prefs[Keys.AUTO_PLAY_TRAILER] ?: true,
            preferredQuality = prefs[Keys.PREFERRED_QUALITY] ?: "4K HDR10+",
            audioOutputMode = prefs[Keys.AUDIO_OUTPUT] ?: "Dolby Atmos Pass-Through",
            overscanSafeAreaDp = prefs[Keys.OVERSCAN_DP] ?: 24
        )
    }

    suspend fun toggleWatchlist(mediaId: String) {
        context.tvDataStore.edit { prefs ->
            val current = prefs[Keys.WATCHLIST] ?: setOf("cyber_odyssey", "emerald_wilds")
            prefs[Keys.WATCHLIST] = if (current.contains(mediaId)) {
                current - mediaId
            } else {
                current + mediaId
            }
        }
    }

    suspend fun savePlaybackPosition(mediaId: String, positionMs: Long) {
        context.tvDataStore.edit { prefs ->
            val currentMap = decodePositions(prefs[Keys.PLAYBACK_POSITIONS] ?: "").toMutableMap()
            if (positionMs > 3_000L) {
                currentMap[mediaId] = positionMs
            } else {
                currentMap.remove(mediaId)
            }
            prefs[Keys.PLAYBACK_POSITIONS] = encodePositions(currentMap)
        }
    }

    suspend fun setShowRemoteSimulator(show: Boolean) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.SHOW_REMOTE_SIMULATOR] = show
        }
    }

    suspend fun setAmbientGlow(enabled: Boolean) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.AMBIENT_GLOW] = enabled
        }
    }

    suspend fun setPreferredQuality(quality: String) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_QUALITY] = quality
        }
    }

    suspend fun setAudioOutputMode(mode: String) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.AUDIO_OUTPUT] = mode
        }
    }

    private fun decodePositions(raw: String): Map<String, Long> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val id = parts[0]
                val ms = parts[1].toLongOrNull()
                if (id.isNotBlank() && ms != null) id to ms else null
            } else null
        }.toMap()
    }

    private fun encodePositions(map: Map<String, Long>): String {
        return map.entries.joinToString(";") { "${it.key}:${it.value}" }
    }
}
