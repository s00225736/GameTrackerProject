package com.example.gametrackerproject.data
import android.media.Rating
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val platform: String,
    val status: String,
    val rating: Float,
    val review: String,
    val dateLogged: String,
    val releaseYear: String,
    val director: String,
    val photoUri: String? = null // stores cameraX image path
)
