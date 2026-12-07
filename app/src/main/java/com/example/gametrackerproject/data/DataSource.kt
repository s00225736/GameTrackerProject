package com.example.gametrackerproject.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.gametrackerproject.R

/**
 * Represents a game in the built-in catalog for Search and Log autocomplete.
 */
data class GameSuggestion(
    val title: String,
    val defaultPlatform: String,
    val releaseYear: String = "2024",
    val director: String = "Independent Studio",
    val description: String = "An acclaimed title logged in your personal Game Tracker library.",
    val generalRating: Float = 4.4f,
    val accentColor: Color = Color(0xFF2B4C7E),
    @DrawableRes val posterResId: Int? = null
)

/**
 * Static catalog and form options used across LogGameScreen, SearchScreen, and GameDetailScreen.
 */
object DataSource {
    val platforms = listOf(
        "PS5",
        "Xbox Series X",
        "Nintendo Switch 2",
        "PC"
    )

    val statuses = listOf(
        "Played",
        "Playing",
        "Backlog"
    )

    val sampleGames = listOf(
        // --- Original 10 Games (with custom drawable cover posters) ---
        GameSuggestion(
            title = "The Legend of Zelda: Breath of the Wild",
            defaultPlatform = "Nintendo Switch 2",
            releaseYear = "2017",
            director = "Hidemaro Fujibayashi",
            description = "Step into a world of discovery, exploration, and adventure across the ruined kingdom of Hyrule.",
            generalRating = 4.8f,
            accentColor = Color(0xFF1E5631),
            posterResId = R.drawable.poster_zelda_botw
        ),
        GameSuggestion(
            title = "Red Dead Redemption 2",
            defaultPlatform = "Xbox Series X",
            releaseYear = "2018",
            director = "Rob Nelson",
            description = "Arthur Morgan and the Van der Linde gang flee across America's rugged heartland at the dawn of the modern age.",
            generalRating = 4.9f,
            accentColor = Color(0xFF7A1C1C),
            posterResId = R.drawable.poster_red_dead_2
        ),
        GameSuggestion(
            title = "Hades II",
            defaultPlatform = "PC",
            releaseYear = "2024",
            director = "Amir Rao",
            description = "Battle beyond the Underworld using dark sorcery to take on the Titan of Time in this rogue-like dungeon crawler.",
            generalRating = 4.7f,
            accentColor = Color(0xFF1F6E5C),
            posterResId = R.drawable.poster_hades_2
        ),
        GameSuggestion(
            title = "Control",
            defaultPlatform = "PS5",
            releaseYear = "2019",
            director = "Mikael Kasurinen",
            description = "After a secretive agency in New York is invaded by an otherworldly threat, Jesse Faden becomes the new Director.",
            generalRating = 4.3f,
            accentColor = Color(0xFF8B1E24),
            posterResId = R.drawable.poster_control
        ),
        GameSuggestion(
            title = "Elden Ring",
            defaultPlatform = "PS5",
            releaseYear = "2022",
            director = "Hidetaka Miyazaki",
            description = "Rise, Tarnished, and be guided by grace to brandish the power of the Elden Ring in the Lands Between.",
            generalRating = 4.8f,
            accentColor = Color(0xFF6B5327),
            posterResId = R.drawable.poster_elden_ring
        ),
        GameSuggestion(
            title = "Halo Infinite",
            defaultPlatform = "Xbox Series X",
            releaseYear = "2021",
            director = "Joseph Staten",
            description = "When all hope is lost and humanity's fate hangs in the balance, the Master Chief confronts the Banished on Zeta Halo.",
            generalRating = 4.1f,
            accentColor = Color(0xFF2D5A3C),
            posterResId = R.drawable.poster_halo_infinite
        ),
        GameSuggestion(
            title = "Cyberpunk 2077",
            defaultPlatform = "PC",
            releaseYear = "2020",
            director = "Adam Badowski",
            description = "An open-world action-adventure RPG set in the megalopolis of Night City, obsessed with power and body modification.",
            generalRating = 4.4f,
            accentColor = Color(0xFF8C7A1E),
            posterResId = R.drawable.poster_cyberpunk_2077
        ),
        GameSuggestion(
            title = "God of War Ragnarök",
            defaultPlatform = "PS5",
            releaseYear = "2022",
            director = "Eric Williams",
            description = "Kratos and Atreus journey to each of the Nine Realms in search of answers as Asgardian forces prepare for war.",
            generalRating = 4.7f,
            accentColor = Color(0xFF244C66),
            posterResId = R.drawable.poster_god_of_war
        ),
        GameSuggestion(
            title = "Baldur's Gate 3",
            defaultPlatform = "PC",
            releaseYear = "2023",
            director = "Swen Vincke",
            description = "Gather your party and return to the Forgotten Realms in a tale of fellowship, betrayal, and survival.",
            generalRating = 4.9f,
            accentColor = Color(0xFF4A2545),
            posterResId = R.drawable.poster_baldurs_gate_3
        ),
        GameSuggestion(
            title = "Star Wars Jedi: Survivor",
            defaultPlatform = "PS5",
            releaseYear = "2023",
            director = "Stig Asmussen",
            description = "Cal Kestis stands as one of the last remaining Jedi Knights in the galaxy, pushed to the edges by the Empire.",
            generalRating = 4.3f,
            accentColor = Color(0xFF703B1E),
            posterResId = R.drawable.poster_star_wars_jedi
        ),

        GameSuggestion(
            title = "The Witcher 3: Wild Hunt",
            defaultPlatform = "PC",
            releaseYear = "2015",
            director = "Konrad Tomaszkiewicz",
            description = "Monster slayer Geralt of Rivia searches across a war-torn continent for his adopted daughter, Ciri, pursued by the Wild Hunt.",
            generalRating = 4.9f,
            accentColor = Color(0xFF5C1E1E),
            posterResId = R.drawable.poster_witcher_3
        ),
        GameSuggestion(
            title = "Ghost of Tsushima",
            defaultPlatform = "PS5",
            releaseYear = "2020",
            director = "Nate Fox",
            description = "Samurai warrior Jin Sakai must set aside tradition and forge an unconventional path to liberate Tsushima Island from Mongol invaders.",
            generalRating = 4.7f,
            accentColor = Color(0xFF2B3A4A),
            posterResId = R.drawable.poster_ghost_of_tsushima
        ),
        GameSuggestion(
            title = "Alan Wake 2",
            defaultPlatform = "PC",
            releaseYear = "2023",
            director = "Sam Lake & Kyle Rowley",
            description = "FBI agent Saga Anderson investigates ritualistic murders in Bright Falls while writer Alan Wake tries to escape a dark dimension.",
            generalRating = 4.6f,
            accentColor = Color(0xFF1F2D3D),
            posterResId = R.drawable.poster_alan_wake_2jpg
        ),
        GameSuggestion(
            title = "Kingdom Come: Deliverance II",
            defaultPlatform = "PC",
            releaseYear = "2025",
            director = "Daniel Vávra",
            description = "Henry of Skalitz navigates civil war, medieval politics, and brutal swordplay in 15th-century Bohemia.",
            generalRating = 4.7f,
            accentColor = Color(0xFF6E3B1E),
            posterResId = R.drawable.poster_kingdom_come_2
        ),
        GameSuggestion(
            title = "Astro Bot",
            defaultPlatform = "PS5",
            releaseYear = "2024",
            director = "Nicolas Doucet",
            description = "Journey across colorful galaxies with Astro to rescue scattered crewmates and rebuild the PlayStation mothership.",
            generalRating = 4.8f,
            accentColor = Color(0xFF1B5E91),
            posterResId = R.drawable.poster_astro_box
        ),
        GameSuggestion(
            title = "Marvel's Spider-Man 2",
            defaultPlatform = "PS5",
            releaseYear = "2023",
            director = "Bryan Intihar",
            description = "Peter Parker and Miles Morales swing across an expanded New York City to confront Kraven the Hunter and the Venom symbiote.",
            generalRating = 4.6f,
            accentColor = Color(0xFF8A1C24),
            posterResId = R.drawable.poster_spider_man_2
        ),
        GameSuggestion(
            title = "Indiana Jones and the Great Circle",
            defaultPlatform = "Xbox Series X",
            releaseYear = "2024",
            director = "Jerk Gustafsson",
            description = "Set between Raiders and The Last Crusade, Indy uncovers an ancient mystery spanning the Vatican, Giza, and Sukhothai.",
            generalRating = 4.5f,
            accentColor = Color(0xFF6B4C2A),
            posterResId = R.drawable.poster_indiana_jones
        ),
        GameSuggestion(
            title = "Super Mario Odyssey",
            defaultPlatform = "Nintendo Switch 2",
            releaseYear = "2017",
            director = "Kenta Motokura",
            description = "Team up with Cappy to possess enemies and explore globe-trotting kingdoms to rescue Princess Peach from Bowser.",
            generalRating = 4.8f,
            accentColor = Color(0xFF9E2323),
            posterResId = R.drawable.poster_super_mario
        ),
        GameSuggestion(
            title = "Hollow Knight",
            defaultPlatform = "Nintendo Switch 2",
            releaseYear = "2017",
            director = "Ari Gibson & William Pellen",
            description = "Descend into the ruined insect kingdom of Hallownest in a hand-drawn subterranean action-adventure.",
            generalRating = 4.8f,
            accentColor = Color(0xFF283545),
            posterResId = R.drawable.poster_hollow_knight
        ),
        GameSuggestion(
            title = "Doom Eternal",
            defaultPlatform = "Xbox Series X",
            releaseYear = "2020",
            director = "Hugo Martin",
            description = "Become the Slayer in an ultra-fast, push-forward combat campaign to save humanity from Hell's invading armies.",
            generalRating = 4.6f,
            accentColor = Color(0xFF752A1B),
            posterResId = R.drawable.poster_doom_eternal
        )
    )

    /**
     * Looks up catalog metadata (year, director, description, poster) by game title
     * so both new and existing Room logs display rich Letterboxd-style details.
     */
    fun findGameMetadata(title: String): GameSuggestion {
        return sampleGames.find { it.title.equals(title.trim(), ignoreCase = true) }
            ?: GameSuggestion(
                title = title,
                defaultPlatform = "PC"
            )
    }
}