package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tvDataStore by preferencesDataStore(name = "nova_tv_launcher_prefs")

data class TvUserSettings(
    val pinnedPackageNames: List<String> = emptyList(),
    val gridColumns: Int = 5,
    val sortAlphabetical: Boolean = true,
    val showAppLabels: Boolean = true,
    val showRemoteSimulator: Boolean = false,
    val ambientGlowEnabled: Boolean = true,
    val backdropThemeIndex: Int = 0
)

class TvPreferencesStore(private val context: Context) {

    private object Keys {
        val PINNED_ORDERED = stringPreferencesKey("pinned_packages_ordered")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val SORT_ALPHABETICAL = booleanPreferencesKey("sort_alphabetical")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val SHOW_REMOTE_SIMULATOR = booleanPreferencesKey("show_remote_simulator")
        val AMBIENT_GLOW = booleanPreferencesKey("ambient_glow_enabled")
        val BACKDROP_THEME_INDEX = intPreferencesKey("backdrop_theme_index")
    }

    val userSettingsFlow: Flow<TvUserSettings> = context.tvDataStore.data.map { prefs ->
        val rawPinned = prefs[Keys.PINNED_ORDERED].orEmpty()
        val pinnedList = if (rawPinned.isBlank()) {
            emptyList()
        } else {
            rawPinned.split("|").filter { it.isNotBlank() }
        }

        TvUserSettings(
            pinnedPackageNames = pinnedList,
            gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 5).coerceIn(3, 6),
            sortAlphabetical = prefs[Keys.SORT_ALPHABETICAL] ?: true,
            showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: true,
            showRemoteSimulator = prefs[Keys.SHOW_REMOTE_SIMULATOR] ?: false,
            ambientGlowEnabled = prefs[Keys.AMBIENT_GLOW] ?: true,
            backdropThemeIndex = (prefs[Keys.BACKDROP_THEME_INDEX] ?: 0)
                .coerceIn(0, GlassThemeCatalog.themes.lastIndex)
        )
    }

    suspend fun togglePinnedApp(packageName: String) {
        context.tvDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.PINNED_ORDERED])
            val updated = if (current.contains(packageName)) {
                current - packageName
            } else {
                current + packageName
            }
            prefs[Keys.PINNED_ORDERED] = updated.joinToString("|")
        }
    }

    suspend fun movePinnedApp(packageName: String, delta: Int) {
        context.tvDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.PINNED_ORDERED]).toMutableList()
            val index = current.indexOf(packageName)
            if (index >= 0) {
                val targetIndex = (index + delta).coerceIn(0, current.lastIndex)
                if (targetIndex != index) {
                    val item = current.removeAt(index)
                    current.add(targetIndex, item)
                    prefs[Keys.PINNED_ORDERED] = current.joinToString("|")
                }
            }
        }
    }

    suspend fun setGridColumns(columns: Int) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.GRID_COLUMNS] = columns.coerceIn(3, 6)
        }
    }

    suspend fun setSortAlphabetical(alphabetical: Boolean) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.SORT_ALPHABETICAL] = alphabetical
        }
    }

    suspend fun setShowAppLabels(show: Boolean) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.SHOW_APP_LABELS] = show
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

    suspend fun setBackdropThemeIndex(index: Int) {
        context.tvDataStore.edit { prefs ->
            prefs[Keys.BACKDROP_THEME_INDEX] = index.coerceIn(0, GlassThemeCatalog.themes.lastIndex)
        }
    }

    private fun decodeList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").filter { it.isNotBlank() }
    }
}
