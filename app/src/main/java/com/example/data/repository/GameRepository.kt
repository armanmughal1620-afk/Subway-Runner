package com.example.data.repository

import com.example.data.dao.GameDao
import com.example.data.model.CharacterItem
import com.example.data.model.MissionItem
import com.example.data.model.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(private val gameDao: GameDao) {

    val userStatsFlow: Flow<UserStats?> = gameDao.getUserStatsFlow()
    val allCharactersFlow: Flow<List<CharacterItem>> = gameDao.getAllCharactersFlow()
    val allMissionsFlow: Flow<List<MissionItem>> = gameDao.getAllMissionsFlow()

    suspend fun seedDatabaseIfNeeded() {
        // Seed UserStats
        val currentStats = gameDao.getUserStats()
        if (currentStats == null) {
            gameDao.insertUserStats(UserStats())
        }

        // Seed Characters if empty
        val characters = gameDao.getAllCharactersFlow().firstOrNull() ?: emptyList()
        if (characters.isEmpty()) {
            val defaultCharacters = listOf(
                CharacterItem("jake", "Jake", 0, true, "#00B0FF", "Classic subway street surfer"),
                CharacterItem("tricky", "Tricky", 150, false, "#00E676", "High-energy speedster"),
                CharacterItem("fresh", "Fresh", 300, false, "#FF9100", "Music-loving trendsetter"),
                CharacterItem("spike", "Spike", 600, false, "#E040FB", "Punk rocker with attitude"),
                CharacterItem("king", "King", 1200, false, "#FFD700", "Royalty of the endless rails")
            )
            gameDao.insertCharacters(defaultCharacters)
        }

        // Seed Missions if empty
        val mList = gameDao.getAllMissionsFlow().firstOrNull() ?: emptyList()
        if (mList.isEmpty()) {
            val defaultMissions = listOf(
                MissionItem("m1", "Collect 50 coins in a single run", "COINS", 50, rewardCoins = 100),
                MissionItem("m2", "Run 1000 meters", "DISTANCE", 1000, rewardCoins = 150),
                MissionItem("m3", "Jump 15 times", "JUMPS", 15, rewardCoins = 100),
                MissionItem("m4", "Roll 15 times", "ROLLS", 15, rewardCoins = 100),
                MissionItem("m5", "Collect 300 total coins", "COINS", 300, rewardCoins = 200)
            )
            gameDao.insertMissions(defaultMissions)
        }
    }

    suspend fun updateHighScore(newScore: Int) {
        val stats = gameDao.getUserStats() ?: UserStats()
        if (newScore > stats.highScore) {
            gameDao.updateUserStats(stats.copy(highScore = newScore))
        }
    }

    suspend fun addCoins(amount: Int) {
        val stats = gameDao.getUserStats() ?: UserStats()
        gameDao.updateUserStats(stats.copy(coins = stats.coins + amount))
    }

    suspend fun selectCharacter(characterId: String) {
        val stats = gameDao.getUserStats() ?: UserStats()
        gameDao.updateUserStats(stats.copy(activeCharacterId = characterId))
    }

    suspend fun unlockCharacter(characterId: String, cost: Int): Boolean {
        val stats = gameDao.getUserStats() ?: UserStats()
        if (stats.coins >= cost) {
            val character = gameDao.getCharacterById(characterId)
            if (character != null && !character.isUnlocked) {
                gameDao.updateUserStats(stats.copy(coins = stats.coins - cost))
                gameDao.updateCharacter(character.copy(isUnlocked = true))
                return true
            }
        }
        return false
    }

    suspend fun upgradePowerUp(powerUpType: String, cost: Int): Boolean {
        val stats = gameDao.getUserStats() ?: UserStats()
        if (stats.coins >= cost) {
            val updatedStats = when (powerUpType) {
                "magnet" -> {
                    if (stats.magnetLevel < 5) stats.copy(coins = stats.coins - cost, magnetLevel = stats.magnetLevel + 1) else null
                }
                "multiplier" -> {
                    if (stats.multiplierLevel < 5) stats.copy(coins = stats.coins - cost, multiplierLevel = stats.multiplierLevel + 1) else null
                }
                "jetpack" -> {
                    if (stats.jetpackLevel < 5) stats.copy(coins = stats.coins - cost, jetpackLevel = stats.jetpackLevel + 1) else null
                }
                "shield" -> {
                    if (stats.shieldLevel < 5) stats.copy(coins = stats.coins - cost, shieldLevel = stats.shieldLevel + 1) else null
                }
                else -> null
            }
            if (updatedStats != null) {
                gameDao.updateUserStats(updatedStats)
                return true
            }
        }
        return false
    }

    suspend fun updateMissionProgress(type: String, addition: Int) {
        val missions = gameDao.getAllMissionsFlow().firstOrNull() ?: return
        for (mission in missions) {
            if (mission.type == type && !mission.isCompleted) {
                val newProgress = mission.progress + addition
                val isCompleted = newProgress >= mission.targetValue
                gameDao.updateMission(
                    mission.copy(
                        progress = newProgress.coerceAtMost(mission.targetValue),
                        isCompleted = isCompleted
                    )
                )
            }
        }
    }

    suspend fun claimMissionReward(missionId: String) {
        val missions = gameDao.getAllMissionsFlow().firstOrNull() ?: return
        val mission = missions.find { it.id == missionId }
        if (mission != null && mission.isCompleted && !mission.isRewarded) {
            addCoins(mission.rewardCoins)
            gameDao.updateMission(mission.copy(isRewarded = true))
        }
    }
}
