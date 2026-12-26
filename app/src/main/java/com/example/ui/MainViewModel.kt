package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookInfo
import com.example.data.PanchatantraDatabase
import com.example.data.PanchatantraRepository
import com.example.data.ReaderFontStyle
import com.example.data.ReaderPreferences
import com.example.data.ReaderSettings
import com.example.data.ReaderThemeMode
import com.example.data.StoryEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class MainUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val bookInfo: BookInfo? = null,
    val allStories: List<StoryEntity> = emptyList(),
    val lastReadStory: StoryEntity? = null,
    val selectedTantraFilter: Int? = null, // null = All
    val searchQuery: String = "",
    val offlineTabFilter: OfflineFilterTab = OfflineFilterTab.OFFLINE,
    val readerSettings: ReaderSettings = ReaderSettings(),
    val isOfflineBusy: Boolean = false,
    val statusSnackbar: String? = null
) {
    val offlineStories: List<StoryEntity>
        get() = allStories.filter { it.isSavedOffline }

    val bookmarkedStories: List<StoryEntity>
        get() = allStories.filter { it.isBookmarked }

    val readStories: List<StoryEntity>
        get() = allStories.filter { it.isRead }

    val offlineBytesTotal: Long
        get() = offlineStories.sumOf { it.offlineSizeBytes }

    val moralOfDayStory: StoryEntity?
        get() {
            if (allStories.isEmpty()) return null
            val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            return allStories[dayOfYear % allStories.size]
        }

    val filteredChapterStories: List<StoryEntity>
        get() {
            val q = searchQuery.trim().lowercase()
            return allStories.filter { story ->
                val matchesTantra = selectedTantraFilter == null || story.tantraNumber == selectedTantraFilter
                val matchesQuery = q.isEmpty() ||
                    story.title.lowercase().contains(q) ||
                    story.code.contains(q) ||
                    story.moral.lowercase().contains(q) ||
                    story.preview.lowercase().contains(q)
                matchesTantra && matchesQuery
            }
        }
}

enum class OfflineFilterTab(val label: String) {
    OFFLINE("ऑफ़लाइन"),
    BOOKMARKS("बुकमार्क"),
    COMPLETED("पढ़ी गई")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PanchatantraDatabase.getInstance(application)
    private val preferences = ReaderPreferences(application)
    private val repository = PanchatantraRepository(
        context = application,
        dao = database.panchatantraDao(),
        preferences = preferences
    )

    private val _bookInfo = MutableStateFlow<BookInfo?>(null)
    private val _isLoading = MutableStateFlow(true)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _selectedTantraFilter = MutableStateFlow<Int?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _offlineTabFilter = MutableStateFlow(OfflineFilterTab.OFFLINE)
    private val _isOfflineBusy = MutableStateFlow(false)
    private val _snackbar = MutableStateFlow<String?>(null)

    val snackbarMessage: StateFlow<String?> = _snackbar.asStateFlow()

    val uiState: StateFlow<MainUiState> = combine(
        _bookInfo,
        _isLoading,
        _errorMessage,
        repository.allStories,
        repository.lastReadStory,
    ) { info, loading, error, stories, lastRead ->
        PartialCore(info, loading, error, stories, lastRead)
    }.combine(
        combine(
            _selectedTantraFilter,
            _searchQuery,
            _offlineTabFilter,
            preferences.settingsFlow,
            _isOfflineBusy
        ) { tantra, query, offTab, settings, busy ->
            PartialUi(tantra, query, offTab, settings, busy)
        }
    ) { core, ui ->
        MainUiState(
            isLoading = core.loading,
            errorMessage = core.error,
            bookInfo = core.info,
            allStories = core.stories,
            lastReadStory = core.lastRead,
            selectedTantraFilter = ui.tantra,
            searchQuery = ui.query,
            offlineTabFilter = ui.offTab,
            readerSettings = ui.settings,
            isOfflineBusy = ui.busy
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    private data class PartialCore(
        val info: BookInfo?,
        val loading: Boolean,
        val error: String?,
        val stories: List<StoryEntity>,
        val lastRead: StoryEntity?
    )

    private data class PartialUi(
        val tantra: Int?,
        val query: String,
        val offTab: OfflineFilterTab,
        val settings: ReaderSettings,
        val busy: Boolean
    )

    init {
        initializeBook()
    }

    private fun initializeBook() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            runCatching {
                repository.ensureSeeded()
            }.onSuccess { info ->
                _bookInfo.value = info
                _isLoading.value = false
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "पुस्तक लोड करने में त्रुटि हुई।"
                _isLoading.value = false
            }
        }
    }

    fun selectTantraFilter(tantraNumber: Int?) {
        _selectedTantraFilter.value = tantraNumber
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectOfflineTab(tab: OfflineFilterTab) {
        _offlineTabFilter.value = tab
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun showMessage(message: String) {
        _snackbar.value = message
    }

    fun markStoryOpened(storyId: Int) {
        viewModelScope.launch { repository.markOpened(storyId) }
    }

    fun updateReadingProgress(storyId: Int, progress: Float) {
        viewModelScope.launch { repository.recordProgress(storyId, progress) }
    }

    fun toggleBookmark(story: StoryEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(story.id, story.isBookmarked)
            _snackbar.value = if (!story.isBookmarked) {
                "\"${story.title}\" बुकमार्क में जोड़ी गई"
            } else {
                "बुकमार्क हटाया गया"
            }
        }
    }

    fun toggleRead(story: StoryEntity) {
        viewModelScope.launch {
            repository.toggleRead(story.id, story.isRead)
            _snackbar.value = if (!story.isRead) {
                "कहानी 'पढ़ी गई' के रूप में चिह्नित"
            } else {
                "कहानी 'अपठित' के रूप में चिह्नित"
            }
        }
    }

    fun toggleOfflineSave(story: StoryEntity) {
        viewModelScope.launch {
            val saving = !story.isSavedOffline
            repository.setStoryOffline(story.id, saving)
            _snackbar.value = if (saving) {
                "\"${story.title}\" ऑफ़लाइन सहेजी गई"
            } else {
                "ऑफ़लाइन कॉपी हटाई गई"
            }
        }
    }

    fun saveTantraOffline(tantraNumber: Int, tantraTitle: String) {
        viewModelScope.launch {
            _isOfflineBusy.value = true
            repository.saveTantraOffline(tantraNumber)
            _isOfflineBusy.value = false
            _snackbar.value = "$tantraTitle की सभी कहानियाँ ऑफ़लाइन सहेजी गईं"
        }
    }

    fun removeTantraOffline(tantraNumber: Int, tantraTitle: String) {
        viewModelScope.launch {
            _isOfflineBusy.value = true
            repository.removeTantraOffline(tantraNumber)
            _isOfflineBusy.value = false
            _snackbar.value = "$tantraTitle की ऑफ़लाइन कॉपियाँ हटाई गईं"
        }
    }

    fun saveAllOffline() {
        viewModelScope.launch {
            _isOfflineBusy.value = true
            repository.saveAllOffline()
            _isOfflineBusy.value = false
            _snackbar.value = "सम्पूर्ण पंचतंत्र (67 कहानियाँ) ऑफ़लाइन सहेजी गईं"
        }
    }

    fun removeAllOffline() {
        viewModelScope.launch {
            _isOfflineBusy.value = true
            repository.removeAllOffline()
            _isOfflineBusy.value = false
            _snackbar.value = "सभी ऑफ़लाइन कॉपियाँ हटाई गईं"
        }
    }

    fun updateFontSize(sizeSp: Float) {
        viewModelScope.launch { preferences.updateFontSize(sizeSp) }
    }

    fun updateLineHeight(multiplier: Float) {
        viewModelScope.launch { preferences.updateLineHeight(multiplier) }
    }

    fun updateReaderTheme(mode: ReaderThemeMode) {
        viewModelScope.launch { preferences.updateThemeMode(mode) }
    }

    fun updateReaderFontStyle(style: ReaderFontStyle) {
        viewModelScope.launch { preferences.updateFontStyle(style) }
    }

    fun updateKeepScreenAwake(awake: Boolean) {
        viewModelScope.launch { preferences.updateKeepScreenAwake(awake) }
    }

    fun observeStory(storyId: Int) = repository.observeStory(storyId)
}
