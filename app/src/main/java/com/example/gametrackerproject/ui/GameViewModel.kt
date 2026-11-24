package com.example.gametrackerproject.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gametrackerproject.data.AppDatabase
import com.example.gametrackerproject.data.GameEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel connecting the Room database to the Jetpack Compose UI.
 * Survives configuration changes such as rotating the screen to landscape.
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {

    // Reference to the Room DAO for CRUD database operations
    private val gameDao = AppDatabase.getDatabase(application).gameDao()

    // Live stream of all games in Room; updates the UI automatically on changes
    val allGames: StateFlow<List<GameEntity>> = gameDao.getAllGames()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    // Current search query typed on SearchScreen
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Automatically queries Room whenever _searchQuery changes
    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: StateFlow<List<GameEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) gameDao.getAllGames() else gameDao.searchGames(query)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    // Tracks Light/Dark mode across the app
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleTheme(dark: Boolean) {
        _isDarkTheme.value = dark
    }

    fun updateSearchQuery(newQuery: String) {
        _searchQuery.value = newQuery
    }

    // READ a single game by ID
    fun getGameById(id: Int): Flow<GameEntity?> = gameDao.getGameById(id)

    // CREATE a new game entry in Room on a background coroutine
    fun addGame(game: GameEntity) {
        viewModelScope.launch {
            gameDao.insertGame(game)
        }
    }

    // UPDATE an existing game entry in Room
    fun updateGame(game: GameEntity) {
        viewModelScope.launch {
            gameDao.updateGame(game)
        }
    }

    // DELETE a game entry from Room
    fun deleteGame(game: GameEntity) {
        viewModelScope.launch {
            gameDao.deleteGame(game)
        }
    }
}