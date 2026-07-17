package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 0,
    val highScore: Int = 0,
    val activeCharacterId: String = "jake",
    val magnetLevel: Int = 1,
    val multiplierLevel: Int = 1,
    val jetpackLevel: Int = 1,
    val shieldLevel: Int = 1
)

@Entity(tableName = "characters")
data class CharacterItem(
    @PrimaryKey val id: String,
    val name: String,
    val cost: Int,
    val isUnlocked: Boolean,
    val colorHex: String,
    val description: String
)

@Entity(tableName = "missions")
data class MissionItem(
    @PrimaryKey val id: String,
    val description: String,
    val type: String, // "COINS", "DISTANCE", "JUMPS", "ROLLS", "OBSTACLES"
    val targetValue: Int,
    val progress: Int = 0,
    val isCompleted: Boolean = false,
    val isRewarded: Boolean = false,
    val rewardCoins: Int
)
