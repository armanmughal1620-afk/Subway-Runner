package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CharacterItem
import com.example.data.model.MissionItem
import com.example.data.model.UserStats
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    // User Stats
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStatsFlow(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStats(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)

    @Update
    suspend fun updateUserStats(stats: UserStats)

    // Characters
    @Query("SELECT * FROM characters")
    fun getAllCharactersFlow(): Flow<List<CharacterItem>>

    @Query("SELECT * FROM characters WHERE id = :id LIMIT 1")
    suspend fun getCharacterById(id: String): CharacterItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<CharacterItem>)

    @Update
    suspend fun updateCharacter(character: CharacterItem)

    // Missions
    @Query("SELECT * FROM missions")
    fun getAllMissionsFlow(): Flow<List<MissionItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<MissionItem>)

    @Update
    suspend fun updateMission(mission: MissionItem)
}
