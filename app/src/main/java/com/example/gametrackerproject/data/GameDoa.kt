package com.example.gametrackerproject.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDoa {

    //Create
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity)

    //Read (All gamed for Home, Activity, and Profile)
    @Query("SELECT * FROM games ORDER BY id DESC")
    fun getAllGames(): Flow<List<GameEntity>>

    //Read (Single game for Profile)
    @Query("SELECT * FROM games WHERE id = :gameId")
    fun getGameById(gameId: Int): Flow<GameEntity?>

    //Read(Filtered search for SearchPage)
    @Query("SELECT * FROM games WHERE title LIKE '%' || :searchQuery || '%' ORDER BY title ASC ")
    fun searchGames(searchQuery: String): Flow<List<GameEntity>>

    //Update
    @Update
    suspend fun updateGame(game: GameEntity)

    //Delete
    @Delete
    suspend fun deleteGame(game: GameEntity)
}