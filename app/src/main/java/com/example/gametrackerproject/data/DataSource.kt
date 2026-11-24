package com.example.gametrackerproject.data
data class GameSuggestion(
    val title: String,
    val defaultPlatform: String
)

object DataSource {
    val platforms = listOf(
        "PC",
        "Xbox Series X",
        "Nintendo Switch 2",
        "PlayStation 5"
    )

    val statuses = listOf(
        "Played",
        "Playing",
        "Backlog"
    )

    val sampleGames = listOf(
        GameSuggestion("Control", "Playstation 5"),
        GameSuggestion("Control Resonant", "PC"),
        GameSuggestion("Hades II", "Nintendo Switch 2"),
        GameSuggestion("The Legend of Zelda: Tears of the Kingdom", "Nintendo Switch 2"),
        GameSuggestion("The Legend of Zelda: Breath of the Wild", "Nintendo Switch 2"),
        GameSuggestion("Red Dead Redemption 2", "Xbox Series X"),
        GameSuggestion("Kingdom Come: Deliverance", "PC"),
        GameSuggestion("Halo Infinite", "Xbox Series X"),
        GameSuggestion("Elden Ring", "PlayStation 5"),
        GameSuggestion("The Witcher 3: Wild Hunt", "PC")
    )
}