package com.example.gametrackerproject

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.gametrackerproject.data.AppDatabase
import com.example.gametrackerproject.data.GameDao
import com.example.gametrackerproject.data.GameEntity
import com.example.gametrackerproject.ui.GameTrackerApp
import com.example.gametrackerproject.ui.GameViewModel
import com.example.gametrackerproject.ui.theme.GameTrackerProjectTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests verifying:
 * 1. Room Database CRUD operations (Create, Read, Update, Delete) in memory.
 * 2. Jetpack Compose UI rendering, form validation, and bottom bar navigation.
 */
@RunWith(AndroidJUnit4::class)
class GameTrackerInstrumentedTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: AppDatabase
    private lateinit var gameDao: GameDao

    @Before
    fun setupInMemoryDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        gameDao = database.gameDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun roomDao_insertUpdateAndDeleteGame_persistsAccurately() = runBlocking {
        val newGame = GameEntity(
            id = 0L,
            title = "Control",
            director = "Mikael Kasurinen",
            releaseYear = "2019",
            platform = "PS5",
            status = "Backlog",
            rating = 4.0f,
            review = "Atmospheric supernatural action.",
            dateLogged = "07/12/2026",
            photoUri = null
        )

        // Create & Read
        gameDao.insertGame(newGame)
        val afterInsert = gameDao.getAllGames().first()
        assertEquals(1, afterInsert.size)
        assertEquals("Control", afterInsert.first().title)

        // Update
        val updatedGame = afterInsert.first().copy(status = "Played", rating = 5.0f)
        gameDao.updateGame(updatedGame)
        val afterUpdate = gameDao.getAllGames().first()
        assertEquals("Played", afterUpdate.first().status)
        assertEquals(5.0f, afterUpdate.first().rating, 0.01f)

        // Delete
        gameDao.deleteGame(afterUpdate.first())
        val afterDelete = gameDao.getAllGames().first()
        assertTrue(afterDelete.isEmpty())
    }

    @Test
    fun composeUi_homeFormValidationAndProfileNavigation_worksEndToEnd() {
        composeTestRule.setContent {
            val appViewModel: GameViewModel = viewModel()
            GameTrackerProjectTheme {
                GameTrackerApp(viewModel = appViewModel)
            }
        }

        // 1. Verify Home screen loads with title and Shake-to-Pick card
        composeTestRule.onNodeWithText("Game Tracker").assertIsDisplayed()
        composeTestRule.onNodeWithText("What to Play Next").assertIsDisplayed()

        // 2. Open Log Game screen via FAB, scroll to Save button, and verify validation error
        composeTestRule.onNodeWithContentDescription("Log a Game").performClick()
        composeTestRule.onNodeWithText("Log a Game").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Game Log").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Game title is required").assertExists()

        // 3. Navigate back to Home and switch to Profile & Settings tab
        composeTestRule.onNodeWithContentDescription("Navigate Back").performClick()
        composeTestRule.onNodeWithText("Profile").performClick()
        composeTestRule.onNodeWithText("Profile & Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dark Mode").assertIsDisplayed()
    }
}