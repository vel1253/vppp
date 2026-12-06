package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatMessage
import com.example.ai.NovaGeminiService
import com.example.data.GlassBackdropTheme
import com.example.data.GlassThemeCatalog
import com.example.data.InstalledAppRepository
import com.example.data.InstalledTvApp
import com.example.data.TvNavSection
import com.example.data.TvPreferencesStore
import com.example.data.TvUserSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "NovaTvViewModel"

data class NovaTvUiState(
    val selectedSection: TvNavSection = TvNavSection.APPS,
    val installedApps: List<InstalledTvApp> = emptyList(),
    val isLoadingApps: Boolean = true,
    val focusedApp: InstalledTvApp? = null,
    val searchQuery: String = "",
    val statusNotice: String? = null,
    val userSettings: TvUserSettings = TvUserSettings(),
    val aiMessages: List<AiChatMessage> = emptyList(),
    val aiInputQuery: String = "",
    val isAiResponding: Boolean = false
) {
    val activeBackdropTheme: GlassBackdropTheme
        get() = GlassThemeCatalog.themes.getOrElse(userSettings.backdropThemeIndex) {
            GlassThemeCatalog.themes.first()
        }

    val sortedInstalledApps: List<InstalledTvApp>
        get() = if (userSettings.sortAlphabetical) {
            installedApps.sortedBy { it.label.lowercase() }
        } else {
            installedApps.sortedWith(
                compareByDescending<InstalledTvApp> { it.isLeanbackApp }
                    .thenBy { it.label.lowercase() }
            )
        }

    val pinnedApps: List<InstalledTvApp>
        get() {
            val map = installedApps.associateBy { it.packageName }
            return userSettings.pinnedPackageNames.mapNotNull { pkg -> map[pkg] }
        }

    val filteredSearchApps: List<InstalledTvApp>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return sortedInstalledApps
            return sortedInstalledApps.filter { app ->
                app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q)
            }
        }
}

class NovaTvViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesStore = TvPreferencesStore(application.applicationContext)
    private val geminiService = NovaGeminiService()

    private val _selectedSection = MutableStateFlow(TvNavSection.APPS)
    private val _installedApps = MutableStateFlow<List<InstalledTvApp>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _focusedApp = MutableStateFlow<InstalledTvApp?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _statusNotice = MutableStateFlow<String?>(null)

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    private val _aiInputQuery = MutableStateFlow("")
    private val _isAiResponding = MutableStateFlow(false)

    private var chatJob: Job? = null
    private var noticeJob: Job? = null

    val uiState: StateFlow<NovaTvUiState> = combine(
        _selectedSection,
        _installedApps,
        _isLoadingApps,
        _focusedApp,
        _searchQuery,
        _statusNotice,
        preferencesStore.userSettingsFlow,
        _aiMessages,
        _aiInputQuery,
        _isAiResponding
    ) { args: Array<Any?> ->
        val section = args[0] as TvNavSection
        @Suppress("UNCHECKED_CAST")
        val apps = args[1] as List<InstalledTvApp>
        val loading = args[2] as Boolean
        val focused = args[3] as InstalledTvApp?
        val query = args[4] as String
        val notice = args[5] as String?
        val settings = args[6] as TvUserSettings
        @Suppress("UNCHECKED_CAST")
        val aiMsgs = args[7] as List<AiChatMessage>
        val aiInput = args[8] as String
        val aiBusy = args[9] as Boolean

        NovaTvUiState(
            selectedSection = section,
            installedApps = apps,
            isLoadingApps = loading,
            focusedApp = focused ?: apps.firstOrNull(),
            searchQuery = query,
            statusNotice = notice,
            userSettings = settings,
            aiMessages = aiMsgs,
            aiInputQuery = aiInput,
            isAiResponding = aiBusy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NovaTvUiState()
    )

    init {
        refreshInstalledApps()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            val loaded = InstalledAppRepository.loadInstalledApps(getApplication())
            _installedApps.value = loaded
            if (_focusedApp.value == null || loaded.none { it.packageName == _focusedApp.value?.packageName }) {
                _focusedApp.value = loaded.firstOrNull()
            }
            _isLoadingApps.value = false
        }
    }

    fun selectNavSection(section: TvNavSection) {
        _selectedSection.value = section
    }

    fun navigateBack(): Boolean {
        return if (_selectedSection.value != TvNavSection.APPS) {
            _selectedSection.value = TvNavSection.APPS
            true
        } else {
            false
        }
    }

    fun onAppFocused(app: InstalledTvApp) {
        _focusedApp.value = app
    }

    fun launchApp(app: InstalledTvApp) {
        val result = InstalledAppRepository.launchApp(getApplication(), app.packageName)
        if (result.isFailure) {
            showNotice("Unable to open ${app.label}")
        }
    }

    fun openAppInfo(app: InstalledTvApp) {
        val result = InstalledAppRepository.openAppInfo(getApplication(), app.packageName)
        if (result.isFailure) {
            showNotice("Unable to open settings for ${app.label}")
        }
    }

    fun openSystemSettings() {
        val result = InstalledAppRepository.openSystemSettings(getApplication())
        if (result.isFailure) {
            showNotice("Unable to open Android Settings")
        }
    }

    fun togglePinApp(app: InstalledTvApp) {
        val wasPinned = uiState.value.userSettings.pinnedPackageNames.contains(app.packageName)
        viewModelScope.launch {
            preferencesStore.togglePinnedApp(app.packageName)
            showNotice(if (wasPinned) "Removed ${app.label} from Favorites" else "Pinned ${app.label} to Favorites")
        }
    }

    fun movePinnedApp(packageName: String, delta: Int) {
        viewModelScope.launch {
            preferencesStore.movePinnedApp(packageName, delta)
        }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch {
            preferencesStore.setGridColumns(columns)
        }
    }

    fun setSortAlphabetical(alphabetical: Boolean) {
        viewModelScope.launch {
            preferencesStore.setSortAlphabetical(alphabetical)
        }
    }

    fun setShowAppLabels(show: Boolean) {
        viewModelScope.launch {
            preferencesStore.setShowAppLabels(show)
        }
    }

    fun setShowRemoteSimulator(show: Boolean) {
        viewModelScope.launch {
            preferencesStore.setShowRemoteSimulator(show)
        }
    }

    fun setAmbientGlow(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setAmbientGlow(enabled)
        }
    }

    fun setBackdropThemeIndex(index: Int) {
        viewModelScope.launch {
            preferencesStore.setBackdropThemeIndex(index)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun appendSearchChar(ch: String) {
        _searchQuery.update { it + ch }
    }

    fun backspaceSearchQuery() {
        _searchQuery.update { if (it.isNotEmpty()) it.dropLast(1) else it }
    }

    fun clearSearchQuery() {
        _searchQuery.value = ""
    }

    private fun showNotice(message: String) {
        noticeJob?.cancel()
        _statusNotice.value = message
        noticeJob = viewModelScope.launch {
            delay(2600L)
            _statusNotice.value = null
        }
    }

    // --- Gemini AI Assistant ---

    fun updateAiInputQuery(text: String) {
        _aiInputQuery.value = text
    }

    fun clearAiChat() {
        chatJob?.cancel()
        _aiMessages.value = emptyList()
        _isAiResponding.value = false
    }

    fun sendAiPrompt(promptOverride: String? = null) {
        val prompt = (promptOverride ?: _aiInputQuery.value).trim()
        if (prompt.isEmpty() || _isAiResponding.value) return

        if (promptOverride == null) {
            _aiInputQuery.value = ""
        }

        val historySnapshot = _aiMessages.value
        val userMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = prompt
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val loadingPlaceholder = AiChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )

        _aiMessages.value = historySnapshot + userMsg + loadingPlaceholder
        _isAiResponding.value = true

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            try {
                val finalReply = geminiService.streamChatTurn(
                    history = historySnapshot,
                    userPrompt = prompt
                ) { partialText ->
                    _aiMessages.update { msgs ->
                        msgs.map {
                            if (it.id == assistantMsgId) {
                                it.copy(text = partialText, isStreaming = true)
                            } else it
                        }
                    }
                }

                if (finalReply.isNotBlank()) {
                    _aiMessages.update { msgs ->
                        msgs.map {
                            if (it.id == assistantMsgId) {
                                it.copy(text = finalReply, isStreaming = false, isError = false)
                            } else it
                        }
                    }
                } else {
                    _aiMessages.update { msgs ->
                        msgs.map {
                            if (it.id == assistantMsgId) {
                                it.copy(
                                    text = "Gemini returned an empty response. Please try again.",
                                    isStreaming = false,
                                    isError = true
                                )
                            } else it
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out after fallback attempt", e)
                _aiMessages.update { msgs ->
                    msgs.map {
                        if (it.id == assistantMsgId) {
                            it.copy(
                                text = "Request timed out. Please check your connection and try again.",
                                isStreaming = false,
                                isError = true
                            )
                        } else it
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini chat failed", e)
                _aiMessages.update { msgs ->
                    msgs.map {
                        if (it.id == assistantMsgId) {
                            it.copy(
                                text = e.localizedMessage ?: "Failed to reach Gemini AI.",
                                isStreaming = false,
                                isError = true
                            )
                        } else it
                    }
                }
            } finally {
                _isAiResponding.value = false
            }
        }
    }
}
