package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Song
import com.example.data.SongRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SongViewModel(private val repository: SongRepository) : ViewModel() {

    // Primary list of songs
    private val allSongs: StateFlow<List<Song>> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Settings
    private val _isPremiumUnlocked = MutableStateFlow(false)
    val isPremiumUnlocked: StateFlow<Boolean> = _isPremiumUnlocked.asStateFlow()

    private val _fontSize = MutableStateFlow(18f)
    val fontSize: StateFlow<Float> = _fontSize.asStateFlow()

    private val _isSerifFont = MutableStateFlow(true)
    val isSerifFont: StateFlow<Boolean> = _isSerifFont.asStateFlow()

    private val _currentThemeStr = MutableStateFlow("Warm Ivory")
    val currentThemeStr: StateFlow<String> = _currentThemeStr.asStateFlow()

    // UI filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedLetter = MutableStateFlow<String?>(null)
    val selectedLetter: StateFlow<String?> = _selectedLetter.asStateFlow()

    private val _showOnlyFavorites = MutableStateFlow(false)
    val showOnlyFavorites: StateFlow<Boolean> = _showOnlyFavorites.asStateFlow()

    // Side tab config (Kannada ಅ-ಹ vs English A-Z)
    private val _isKannadaAlphabet = MutableStateFlow(true)
    val isKannadaAlphabet: StateFlow<Boolean> = _isKannadaAlphabet.asStateFlow()

    // Active components within single-screen structure
    private val _selectedSong = MutableStateFlow<Song?>(null)
    val selectedSong: StateFlow<Song?> = _selectedSong.asStateFlow()

    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val _editingSong = MutableStateFlow<Song?>(null)
    val editingSong: StateFlow<Song?> = _editingSong.asStateFlow()

    private val _showPremiumDialog = MutableStateFlow(false)
    val showPremiumDialog: StateFlow<Boolean> = _showPremiumDialog.asStateFlow()

    // Passcode prompting and bypass
    private val _showPasswordPrompt = MutableStateFlow(false)
    val showPasswordPrompt: StateFlow<Boolean> = _showPasswordPrompt.asStateFlow()

    private var pendingAdminAction: (() -> Unit)? = null

    fun requestAdminAction(action: () -> Unit) {
        pendingAdminAction = action
        _showPasswordPrompt.value = true
    }

    fun bypassPassword() {
        _showPasswordPrompt.value = false
        pendingAdminAction?.invoke()
        pendingAdminAction = null
    }

    fun verifyPassword(pass: String): Boolean {
        if (pass == "1234" || pass == "1008" || pass.trim() == "admin") {
            _showPasswordPrompt.value = false
            pendingAdminAction?.invoke()
            pendingAdminAction = null
            return true
        }
        return false
    }

    fun dismissPasswordPrompt() {
        _showPasswordPrompt.value = false
        pendingAdminAction = null
    }

    init {
        // Run database safety prepopulation check on start
        viewModelScope.launch {
            repository.ensurePrepopulated()
        }

        // Collect custom settings persistently from standard local database values
        viewModelScope.launch {
            repository.getSettingFlow("premium_unlocked").collect { setting ->
                _isPremiumUnlocked.value = setting?.value == "true"
            }
        }
        viewModelScope.launch {
            repository.getSettingFlow("font_size").collect { setting ->
                _fontSize.value = setting?.value?.toFloatOrNull() ?: 20f
            }
        }
        viewModelScope.launch {
            repository.getSettingFlow("font_serif").collect { setting ->
                _isSerifFont.value = setting?.value ?: "true" == "true"
            }
        }
        viewModelScope.launch {
            repository.getSettingFlow("theme_choice").collect { setting ->
                _currentThemeStr.value = setting?.value ?: "Warm Ivory"
            }
        }
    }

    // Reactive filter combining search query, alphabetical side indexes, and favorite filters
    val filteredSongs: StateFlow<List<Song>> = combine(
        allSongs,
        _searchQuery,
        _selectedLetter,
        _showOnlyFavorites
    ) { songsList, query, letter, onlyFavs ->
        songsList.filter { song ->
            val matchesFav = !onlyFavs || song.isFavorite

            val matchesLetter = letter == null || 
                song.firstLetter.equals(letter, ignoreCase = true) ||
                song.englishTitle.take(1).equals(letter, ignoreCase = true)

            val matchesQuery = query.isEmpty() ||
                song.title.contains(query, ignoreCase = true) ||
                song.englishTitle.contains(query, ignoreCase = true) ||
                song.lyrics.contains(query, ignoreCase = true) ||
                song.category.contains(query, ignoreCase = true)

            matchesFav && matchesLetter && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All distinct categories present in DB for helpful tagging
    val allCategories: StateFlow<List<String>> = allSongs.map { list ->
        list.map { it.category }.distinct().filter { it.isNotEmpty() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // State updaters
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedLetter(letter: String?) {
        if (_selectedLetter.value == letter) {
            _selectedLetter.value = null
        } else {
            _selectedLetter.value = letter
        }
    }

    fun setShowOnlyFavorites(show: Boolean) {
        _showOnlyFavorites.value = show
    }

    fun selectSong(song: Song?) {
        _selectedSong.value = song
        // If selecting a song, ensure we are not hiding details in edit panel
        if (song != null) {
            _isAdminMode.value = false
            _editingSong.value = null
        }
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            val nextState = !song.isFavorite
            repository.setFavorite(song.id, nextState)
            if (_selectedSong.value?.id == song.id) {
                _selectedSong.value = song.copy(isFavorite = nextState)
            }
        }
    }

    fun setAdminMode(enabled: Boolean) {
        _isAdminMode.value = enabled
        if (enabled) {
            _selectedSong.value = null
        } else {
            _editingSong.value = null
        }
    }

    fun startEditing(song: Song) {
        _editingSong.value = song
        _isAdminMode.value = true
        _selectedSong.value = null
    }

    fun startNewSong() {
        _editingSong.value = null
        _isAdminMode.value = true
        _selectedSong.value = null
    }

    fun saveSong(title: String, englishTitle: String, category: String, lyrics: String, lyricsEnglish: String, firstLetter: String) {
        viewModelScope.launch {
            // Pick a reasonable first letter if empty
            val resolvedLetter = if (firstLetter.trim().isEmpty()) {
                if (title.isNotEmpty()) title.take(1) else "ಅ"
            } else {
                firstLetter.trim()
            }

            val currentEdit = _editingSong.value
            val songToSave = currentEdit?.copy(
                title = title.trim(),
                englishTitle = englishTitle.trim(),
                category = category.trim(),
                lyrics = lyrics.trim(),
                lyricsEnglish = lyricsEnglish.trim(),
                firstLetter = resolvedLetter
            ) ?: Song(
                title = title.trim(),
                englishTitle = englishTitle.trim(),
                category = category.trim(),
                lyrics = lyrics.trim(),
                lyricsEnglish = lyricsEnglish.trim(),
                firstLetter = resolvedLetter
            )

            if (songToSave.id == 0) {
                val newId = repository.insertSong(songToSave)
                // Select and read the newly created song!
                _selectedSong.value = songToSave.copy(id = newId.toInt())
            } else {
                repository.updateSong(songToSave)
                _selectedSong.value = songToSave
            }

            _editingSong.value = null
            _isAdminMode.value = false
        }
    }

    fun deleteSong(song: Song) {
        viewModelScope.launch {
            repository.deleteSong(song)
            if (_selectedSong.value?.id == song.id) {
                _selectedSong.value = null
            }
            _editingSong.value = null
            _isAdminMode.value = false
        }
    }

    fun unlockPremium(unlocked: Boolean) {
        viewModelScope.launch {
            repository.saveSetting("premium_unlocked", unlocked.toString())
        }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch {
            repository.saveSetting("font_size", size.toString())
        }
    }

    fun setSerifFont(isSerif: Boolean) {
        viewModelScope.launch {
            repository.saveSetting("font_serif", isSerif.toString())
        }
    }

    fun setThemeChoice(theme: String) {
        viewModelScope.launch {
            repository.saveSetting("theme_choice", theme)
        }
    }

    fun toggleAlphabetLanguage() {
        _isKannadaAlphabet.value = !_isKannadaAlphabet.value
        _selectedLetter.value = null
    }

    fun setShowPremiumDialog(show: Boolean) {
        _showPremiumDialog.value = show
    }
}

class SongViewModelFactory(private val repository: SongRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SongViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SongViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
