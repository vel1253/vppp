package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LiveTvChannel
import com.example.data.TvCatalogRepository
import com.example.data.TvMediaItem
import com.example.data.TvNavSection
import com.example.data.TvPreferencesStore
import com.example.data.TvUserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TvScreenDestination {
    data object Browse : TvScreenDestination
    data class Details(val mediaItem: TvMediaItem) : TvScreenDestination
    data class VideoPlayer(
        val mediaId: String,
        val title: String,
        val subtitle: String,
        val streamUrl: String,
        val initialPositionMs: Long = 0L,
        val isLiveStream: Boolean = false
    ) : TvScreenDestination
}

data class NovaTvUiState(
    val selectedSection: TvNavSection = TvNavSection.HOME,
    val currentDestination: TvScreenDestination = TvScreenDestination.Browse,
    val featuredHeroIndex: Int = 0,
    val focusedPreviewItem: TvMediaItem = TvCatalogRepository.featuredItems.first(),
    val searchQuery: String = "",
    val selectedCategoryFilter: String = "All",
    val selectedLiveChannel: LiveTvChannel = TvCatalogRepository.liveChannels.first(),
    val userSettings: TvUserSettings = TvUserSettings(),
    val allMedia: List<TvMediaItem> = TvCatalogRepository.allMediaItems,
    val featuredMedia: List<TvMediaItem> = TvCatalogRepository.featuredItems,
    val liveChannels: List<LiveTvChannel> = TvCatalogRepository.liveChannels
) {
    val continueWatchingItems: List<Pair<TvMediaItem, Long>>
        get() = userSettings.playbackPositionsMs.entries.mapNotNull { (id, posMs) ->
            TvCatalogRepository.getItemById(id)?.let { it to posMs }
        }

    val watchlistItems: List<TvMediaItem>
        get() = allMedia.filter { userSettings.watchlistIds.contains(it.id) }

    val filteredSearchResults: List<TvMediaItem>
        get() {
            val q = searchQuery.trim().lowercase()
            return allMedia.filter { item ->
                val matchesCategory = selectedCategoryFilter == "All" ||
                    item.category.equals(selectedCategoryFilter, ignoreCase = true)
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.subtitle.lowercase().contains(q) ||
                    item.category.lowercase().contains(q) ||
                    item.director.lowercase().contains(q) ||
                    item.cast.any { it.lowercase().contains(q) }
                matchesCategory && matchesQuery
            }
        }
}

class NovaTvViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesStore = TvPreferencesStore(application.applicationContext)

    private val _selectedSection = MutableStateFlow(TvNavSection.HOME)
    private val _destinationStack = MutableStateFlow<List<TvScreenDestination>>(
        listOf(TvScreenDestination.Browse)
    )
    private val _featuredHeroIndex = MutableStateFlow(0)
    private val _focusedPreviewItem = MutableStateFlow(TvCatalogRepository.featuredItems.first())
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategoryFilter = MutableStateFlow("All")
    private val _selectedLiveChannel = MutableStateFlow(TvCatalogRepository.liveChannels.first())

    val uiState: StateFlow<NovaTvUiState> = combine(
        _selectedSection,
        _destinationStack,
        _featuredHeroIndex,
        _focusedPreviewItem,
        _searchQuery,
        _selectedCategoryFilter,
        _selectedLiveChannel,
        preferencesStore.userSettingsFlow
    ) { args: Array<Any?> ->
        val section = args[0] as TvNavSection
        @Suppress("UNCHECKED_CAST")
        val stack = args[1] as List<TvScreenDestination>
        val heroIndex = args[2] as Int
        val focusedItem = args[3] as TvMediaItem
        val query = args[4] as String
        val categoryFilter = args[5] as String
        val liveChannel = args[6] as LiveTvChannel
        val settings = args[7] as TvUserSettings

        NovaTvUiState(
            selectedSection = section,
            currentDestination = stack.lastOrNull() ?: TvScreenDestination.Browse,
            featuredHeroIndex = heroIndex,
            focusedPreviewItem = focusedItem,
            searchQuery = query,
            selectedCategoryFilter = categoryFilter,
            selectedLiveChannel = liveChannel,
            userSettings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NovaTvUiState()
    )

    fun selectNavSection(section: TvNavSection) {
        _selectedSection.value = section
        _destinationStack.value = listOf(TvScreenDestination.Browse)
    }

    fun updateFeaturedHeroIndex(index: Int) {
        val featured = TvCatalogRepository.featuredItems
        if (featured.isNotEmpty()) {
            val safeIndex = ((index % featured.size) + featured.size) % featured.size
            _featuredHeroIndex.value = safeIndex
            _focusedPreviewItem.value = featured[safeIndex]
        }
    }

    fun stepFeaturedHero(delta: Int) {
        updateFeaturedHeroIndex(_featuredHeroIndex.value + delta)
    }

    fun onMediaItemFocused(item: TvMediaItem) {
        _focusedPreviewItem.value = item
    }

    fun openMediaDetails(item: TvMediaItem) {
        _focusedPreviewItem.value = item
        _destinationStack.update { stack ->
            stack + TvScreenDestination.Details(item)
        }
    }

    fun playMedia(item: TvMediaItem, resumeFromSaved: Boolean = true) {
        val savedPos = if (resumeFromSaved) {
            uiState.value.userSettings.playbackPositionsMs[item.id] ?: 0L
        } else {
            0L
        }
        _destinationStack.update { stack ->
            stack + TvScreenDestination.VideoPlayer(
                mediaId = item.id,
                title = item.title,
                subtitle = "${item.year} • ${item.videoQualityBadge} • ${item.audioBadge}",
                streamUrl = item.streamUrl,
                initialPositionMs = savedPos,
                isLiveStream = false
            )
        }
    }

    fun playLiveChannel(channel: LiveTvChannel) {
        _selectedLiveChannel.value = channel
        _destinationStack.update { stack ->
            stack + TvScreenDestination.VideoPlayer(
                mediaId = channel.id,
                title = "${channel.channelNumber} • ${channel.channelName}",
                subtitle = "LIVE: ${channel.currentProgramTitle}",
                streamUrl = channel.streamUrl,
                initialPositionMs = 0L,
                isLiveStream = true
            )
        }
    }

    fun selectLiveChannelPreview(channel: LiveTvChannel) {
        _selectedLiveChannel.value = channel
    }

    fun navigateBack(): Boolean {
        val currentStack = _destinationStack.value
        return if (currentStack.size > 1) {
            _destinationStack.value = currentStack.dropLast(1)
            true
        } else if (_selectedSection.value != TvNavSection.HOME) {
            _selectedSection.value = TvNavSection.HOME
            true
        } else {
            false
        }
    }

    fun toggleWatchlist(mediaId: String) {
        viewModelScope.launch {
            preferencesStore.toggleWatchlist(mediaId)
        }
    }

    fun savePlaybackPosition(mediaId: String, positionMs: Long) {
        viewModelScope.launch {
            preferencesStore.savePlaybackPosition(mediaId, positionMs)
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

    fun selectCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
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

    fun setPreferredQuality(quality: String) {
        viewModelScope.launch {
            preferencesStore.setPreferredQuality(quality)
        }
    }

    fun setAudioOutputMode(mode: String) {
        viewModelScope.launch {
            preferencesStore.setAudioOutputMode(mode)
        }
    }
}
