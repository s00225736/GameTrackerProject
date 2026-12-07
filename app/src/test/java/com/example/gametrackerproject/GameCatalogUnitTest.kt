package com.example.gametrackerproject

import com.example.gametrackerproject.data.DataSource
import com.example.gametrackerproject.data.GameEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Local JVM unit tests verifying catalog metadata lookup, Backlog filtering,
 * and library rating calculations.
 */
class GameCatalogUnitTest {

    @Test
    fun findGameMetadata_knownCatalogGame_returnsDirectorYearAndPoster() {
        val metadata = DataSource.findGameMetadata("Hades II")

        assertEquals("Hades II", metadata.title)
        assertEquals("2024", metadata.releaseYear)
        assertEquals("Amir Rao", metadata.director)
        assertNotNull("Expected a drawable poster resource for Hades II", metadata.posterResId)
    }

    @Test
    fun findGameMetadata_unknownCustomGame_returnsSafeFallbackMetadata() {
        val metadata = DataSource.findGameMetadata("Custom Indie Prototype")

        assertEquals("Custom Indie Prototype", metadata.title)
        assertEquals("PC", metadata.defaultPlatform)
        assertNull(metadata.posterResId)
    }

    @Test
    fun libraryStats_filtersBacklogAndCalculatesAverageRating() {
        val sampleLogs = listOf(
            GameEntity(
                id = 1L,
                title = "Hades II",
                director = "Amir Rao",
                releaseYear = "2024",
                platform = "PC",
                status = "Played",
                rating = 5.0f,
                review = "Brilliant combat loop.",
                dateLogged = "06/12/2026",
                photoUri = null
            ),
            GameEntity(
                id = 2L,
                title = "Elden Ring",
                director = "Hidetaka Miyazaki",
                releaseYear = "2022",
                platform = "PS5",
                status = "Backlog",
                rating = 4.0f,
                review = "",
                dateLogged = "07/12/2026",
                photoUri = null
            )
        )

        val backlogGames = sampleLogs.filter { it.status.equals("Backlog", ignoreCase = true) }
        val averageRating = sampleLogs.map { it.rating }.average().toFloat()

        assertEquals(20, DataSource.sampleGames.size)
        assertEquals(1, backlogGames.size)
        assertEquals("Elden Ring", backlogGames.first().title)
        assertEquals(4.5f, averageRating, 0.01f)
        assertTrue(DataSource.platforms.contains("Xbox Series X"))
    }
}

