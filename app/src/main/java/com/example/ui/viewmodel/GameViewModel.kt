package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.GameDatabase
import com.example.data.model.CharacterItem
import com.example.data.model.MissionItem
import com.example.data.model.UserStats
import com.example.data.repository.GameRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class ScreenState {
    MENU, PLAYING, PAUSED, GAME_OVER, SHOP, CHARACTERS, MISSIONS
}

enum class ObstacleType {
    LOW_BARRIER, HIGH_BARRIER, TRAIN, TRAIN_RAMP
}

enum class PowerUpType {
    MAGNET, JETPACK, MULTIPLIER, SHIELD
}

data class GameObstacle(
    val id: Int,
    val lane: Int, // -1, 0, 1
    var z: Float,  // 0 to 120
    val type: ObstacleType,
    val height: Float = when (type) {
        ObstacleType.LOW_BARRIER -> 1.5f
        ObstacleType.HIGH_BARRIER -> 3.2f
        ObstacleType.TRAIN -> 4.5f
        ObstacleType.TRAIN_RAMP -> 4.5f
    },
    val length: Float = when (type) {
        ObstacleType.TRAIN, ObstacleType.TRAIN_RAMP -> 24.0f
        else -> 1.5f
    }
)

data class GameCoin(
    val id: Int,
    val lane: Int,
    var z: Float,
    var y: Float,
    var collected: Boolean = false
)

data class PowerUpItem(
    val id: Int,
    val lane: Int,
    var z: Float,
    var y: Float,
    val type: PowerUpType,
    var collected: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository
    val userStats: StateFlow<UserStats?>
    val characters: StateFlow<List<CharacterItem>>
    val missions: StateFlow<List<MissionItem>>

    init {
        val database = GameDatabase.getDatabase(application)
        repository = GameRepository(database.gameDao())
        userStats = repository.userStatsFlow.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), null
        )
        characters = repository.allCharactersFlow.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )
        missions = repository.allMissionsFlow.stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
        )

        viewModelScope.launch {
            repository.seedDatabaseIfNeeded()
        }
    }

    // UI States
    var currentScreen by mutableStateOf(ScreenState.MENU)
    var coinsCollectedThisRun by mutableStateOf(0)
    var distanceThisRun by mutableStateOf(0f)
    var currentScore by mutableStateOf(0)
    var finalScore by mutableStateOf(0)
    var finalCoins by mutableStateOf(0)

    // Power-up States in-game
    var isShieldActive by mutableStateOf(false)
    var isMagnetActive by mutableStateOf(false)
    var isMultiplierActive by mutableStateOf(false)
    var isJetpackActive by mutableStateOf(false)

    var magnetTimeRemaining by mutableStateOf(0f)
    var multiplierTimeRemaining by mutableStateOf(0f)
    var jetpackTimeRemaining by mutableStateOf(0f)

    // Game variables
    var activeCharacterId by mutableStateOf("jake")
    private var gameJob: Job? = null
    var gameSpeed by mutableStateOf(0.4f)
    val maxGameSpeed = 1.3f

    // Player position
    var playerLane by mutableStateOf(0) // -1, 0, 1
    var playerVisualX by mutableStateOf(0f) // For smooth sliding animation
    var playerY by mutableStateOf(0f)
    var isJumping by mutableStateOf(false)
    var jumpVelocity by mutableStateOf(0f)
    var isRolling by mutableStateOf(false)
    var rollFramesRemaining by mutableStateOf(0)

    // Lists of active entities
    val activeObstacles = mutableStateListOf<GameObstacle>()
    val activeCoins = mutableStateListOf<GameCoin>()
    val activePowerUps = mutableStateListOf<PowerUpItem>()

    // Stats for current run missions
    private var jumpsThisRun = 0
    private var rollsThisRun = 0
    private var obstaclesDodgedThisRun = 0

    // Sound/Feedback triggers
    var collisionFlashEffect by mutableStateOf(false)

    fun startGame() {
        // Initialize player status
        coinsCollectedThisRun = 0
        distanceThisRun = 0f
        currentScore = 0
        gameSpeed = 0.45f
        playerLane = 0
        playerVisualX = 0f
        playerY = 0f
        isJumping = false
        jumpVelocity = 0f
        isRolling = false
        rollFramesRemaining = 0

        jumpsThisRun = 0
        rollsThisRun = 0
        obstaclesDodgedThisRun = 0

        isShieldActive = false
        isMagnetActive = false
        isMultiplierActive = false
        isJetpackActive = false
        magnetTimeRemaining = 0f
        multiplierTimeRemaining = 0f
        jetpackTimeRemaining = 0f

        activeObstacles.clear()
        activeCoins.clear()
        activePowerUps.clear()

        // Spawn initial coins and barriers ahead
        spawnInitialTrack()

        currentScreen = ScreenState.PLAYING

        // Start 60 FPS update loop
        startGameLoop()
    }

    private fun startGameLoop() {
        gameJob?.cancel()
        gameJob = viewModelScope.launch {
            var frameCount = 0
            while (currentScreen == ScreenState.PLAYING) {
                frameCount++
                updateGame(frameCount)
                delay(16) // ~60 FPS
            }
        }
    }

    fun pauseGame() {
        if (currentScreen == ScreenState.PLAYING) {
            currentScreen = ScreenState.PAUSED
            gameJob?.cancel()
        }
    }

    fun resumeGame() {
        if (currentScreen == ScreenState.PAUSED) {
            currentScreen = ScreenState.PLAYING
            startGameLoop()
        }
    }

    fun exitToMenu() {
        gameJob?.cancel()
        currentScreen = ScreenState.MENU
    }

    // Inputs
    fun moveLeft() {
        if (currentScreen != ScreenState.PLAYING || isJetpackActive) return
        if (playerLane > -1) {
            playerLane--
        }
    }

    fun moveRight() {
        if (currentScreen != ScreenState.PLAYING || isJetpackActive) return
        if (playerLane < 1) {
            playerLane++
        }
    }

    fun jump() {
        if (currentScreen != ScreenState.PLAYING) return
        if (isJetpackActive) return
        if (!isJumping) {
            isJumping = true
            isRolling = false
            rollFramesRemaining = 0
            jumpVelocity = 0.35f
            jumpsThisRun++
            viewModelScope.launch {
                repository.updateMissionProgress("JUMPS", 1)
            }
        }
    }

    fun roll() {
        if (currentScreen != ScreenState.PLAYING) return
        if (isJetpackActive) return
        isRolling = true
        rollFramesRemaining = 25 // ~0.4 seconds
        if (isJumping) {
            // Fast fall
            isJumping = false
            playerY = 0f
            jumpVelocity = 0f
        }
        rollsThisRun++
        viewModelScope.launch {
            repository.updateMissionProgress("ROLLS", 1)
        }
    }

    // Engine updates
    private fun updateGame(frameCount: Int) {
        // 1. Move player visually towards playerLane
        val targetX = playerLane * 2.0f
        playerVisualX += (targetX - playerVisualX) * 0.25f

        // 2. Update jump/roll physical states
        if (isJumping) {
            playerY += jumpVelocity
            jumpVelocity -= 0.02f // Gravity
            if (playerY <= 0f) {
                playerY = 0f
                isJumping = false
                jumpVelocity = 0f
            }
        }

        if (isRolling) {
            rollFramesRemaining--
            if (rollFramesRemaining <= 0) {
                isRolling = false
            }
        }

        // 3. Update Jetpack, Shield, Multiplier, Magnet powerups
        val currentStats = userStats.value ?: UserStats()
        if (isJetpackActive) {
            jetpackTimeRemaining -= 0.016f
            // Jetpack hover Y target
            playerY += (11.0f - playerY) * 0.12f
            if (jetpackTimeRemaining <= 0) {
                isJetpackActive = false
                isJumping = true
                jumpVelocity = 0f // smooth descent
            }
        }

        if (isMagnetActive) {
            magnetTimeRemaining -= 0.016f
            if (magnetTimeRemaining <= 0) isMagnetActive = false
        }

        if (isMultiplierActive) {
            multiplierTimeRemaining -= 0.016f
            if (multiplierTimeRemaining <= 0) isMultiplierActive = false
        }

        // 4. Update Game speed and distance run
        distanceThisRun += gameSpeed
        gameSpeed = (0.45f + (distanceThisRun / 4000f)).coerceAtMost(maxGameSpeed)

        // 5. Calculate Score
        val baseScoreIncrease = if (isMultiplierActive) 2 else 1
        currentScore += baseScoreIncrease

        // 6. Spawn new obstacles/coins at distance (120.0) based on randomness
        if (frameCount % 45 == 0) {
            spawnTrackEntities()
        }

        // 7. Update Obstacles position, handle collision
        val obstacleIterator = activeObstacles.iterator()
        while (obstacleIterator.hasNext()) {
            val obs = obstacleIterator.next()
            obs.z -= gameSpeed

            // Collision check
            // Player is located around Z = 5.0
            val playerMinZ = 3.5f
            val playerMaxZ = 6.5f
            if (obs.z in (playerMinZ - obs.length)..playerMaxZ) {
                // Same lane or overlapping
                val playerZCenter = 5.0f
                val obstacleZFront = obs.z
                val obstacleZBack = obs.z + obs.length

                if (playerZCenter >= obstacleZFront && playerZCenter <= obstacleZBack) {
                    if (playerLane == obs.lane) {
                        // Check if player goes on top of train with ramp
                        if (obs.type == ObstacleType.TRAIN_RAMP && isJumping && playerY > 1.0f) {
                            // Run on train roof!
                            playerY = 4.5f
                            isJumping = false
                            jumpVelocity = 0f
                        } else if (playerY < 4.5f) {
                            // Standard collision checking
                            var isColliding = false
                            when (obs.type) {
                                ObstacleType.LOW_BARRIER -> {
                                    // Can jump over it, cannot roll under it
                                    if (playerY < obs.height) isColliding = true
                                }
                                ObstacleType.HIGH_BARRIER -> {
                                    // Can roll under it, cannot jump over it
                                    if (!isRolling && playerY < obs.height) isColliding = true
                                }
                                ObstacleType.TRAIN, ObstacleType.TRAIN_RAMP -> {
                                    // Cannot roll or jump over normal trains from flat ground (too high)
                                    if (playerY < obs.height) isColliding = true
                                }
                            }

                            if (isColliding && !isJetpackActive) {
                                if (isShieldActive) {
                                    // Consume shield, temporary invulnerability
                                    isShieldActive = false
                                    collisionFlashEffect = true
                                    viewModelScope.launch {
                                        delay(300)
                                        collisionFlashEffect = false
                                    }
                                    obstacleIterator.remove()
                                    continue
                                } else {
                                    // CRASH! GAME OVER
                                    gameOver()
                                    break
                                }
                            }
                        }
                    }
                }
            }

            // Remove out-of-screen obstacles
            if (obs.z < -10.0f) {
                obstaclesDodgedThisRun++
                viewModelScope.launch {
                    repository.updateMissionProgress("OBSTACLES", 1)
                }
                obstacleIterator.remove()
            }
        }

        // 8. Update Coins position, collection
        val coinIterator = activeCoins.iterator()
        while (coinIterator.hasNext()) {
            val coin = coinIterator.next()
            coin.z -= gameSpeed

            // Magnet pull
            if (isMagnetActive && coin.z in 0.0f..35.0f) {
                val targetX = playerVisualX
                val targetY = playerY
                val coinLaneX = coin.lane * 2.0f

                // Pull coin towards actual physical position
                val currentCoinX = coinLaneX + (targetX - coinLaneX) * (1.0f - (coin.z / 35.0f))
                val currentCoinY = coin.y + (targetY - coin.y) * (1.0f - (coin.z / 35.0f))

                // If close enough to player, collect
                if (coin.z in 3.5f..6.5f) {
                    coinsCollectedThisRun++
                    coin.collected = true
                    viewModelScope.launch {
                        repository.updateMissionProgress("COINS", 1)
                    }
                    coinIterator.remove()
                    continue
                }
            } else {
                // Standard overlap check
                if (coin.z in 4.0f..6.0f && playerLane == coin.lane) {
                    val heightDiff = Math.abs(playerY - coin.y)
                    if (heightDiff < 2.0f) {
                        coinsCollectedThisRun++
                        coin.collected = true
                        viewModelScope.launch {
                            repository.updateMissionProgress("COINS", 1)
                        }
                        coinIterator.remove()
                        continue
                    }
                }
            }

            if (coin.z < -2.0f) {
                coinIterator.remove()
            }
        }

        // 9. Update Power-ups position, collection
        val powerUpIterator = activePowerUps.iterator()
        while (powerUpIterator.hasNext()) {
            val item = powerUpIterator.next()
            item.z -= gameSpeed

            if (item.z in 4.0f..6.0f && playerLane == item.lane) {
                val heightDiff = Math.abs(playerY - item.y)
                if (heightDiff < 2.0f) {
                    collectPowerUp(item.type, currentStats)
                    item.collected = true
                    powerUpIterator.remove()
                    continue
                }
            }

            if (item.z < -2.0f) {
                powerUpIterator.remove()
            }
        }
    }

    private fun collectPowerUp(type: PowerUpType, stats: UserStats) {
        when (type) {
            PowerUpType.SHIELD -> {
                isShieldActive = true
            }
            PowerUpType.MAGNET -> {
                isMagnetActive = true
                magnetTimeRemaining = 5f + stats.magnetLevel * 2f
            }
            PowerUpType.MULTIPLIER -> {
                isMultiplierActive = true
                multiplierTimeRemaining = 5f + stats.multiplierLevel * 2f
            }
            PowerUpType.JETPACK -> {
                isJetpackActive = true
                jetpackTimeRemaining = 4f + stats.jetpackLevel * 2f
                playerLane = 0 // Fly in middle lane
            }
        }
    }

    private fun gameOver() {
        gameJob?.cancel()
        finalCoins = coinsCollectedThisRun
        finalScore = currentScore + (coinsCollectedThisRun * 15)

        currentScreen = ScreenState.GAME_OVER

        // Persist score & coins to Room Database
        viewModelScope.launch {
            repository.updateHighScore(finalScore)
            repository.addCoins(finalCoins)
            // Update total coins mission
            repository.updateMissionProgress("DISTANCE", distanceThisRun.toInt())
        }
    }

    // Spawning utilities
    private var entityIdCounter = 0

    private fun spawnInitialTrack() {
        // Spawn standard coins in front of player
        for (i in 1..4) {
            activeCoins.add(GameCoin(entityIdCounter++, 0, i * 15f + 20f, 0f))
        }
    }

    private fun spawnTrackEntities() {
        val rand = Random.nextFloat()
        val lane = Random.nextInt(-1, 2) // -1, 0, 1

        if (isJetpackActive) {
            // Jetpack flight lane: spawn rows of floating coins!
            val height = 11.0f
            for (offset in 0..2) {
                activeCoins.add(GameCoin(entityIdCounter++, -1, 120f + offset * 4f, height))
                activeCoins.add(GameCoin(entityIdCounter++, 0, 120f + offset * 4f, height))
                activeCoins.add(GameCoin(entityIdCounter++, 1, 120f + offset * 4f, height))
            }
            return
        }

        if (rand < 0.25f) {
            // Spawn low barrier
            activeObstacles.add(GameObstacle(entityIdCounter++, lane, 120f, ObstacleType.LOW_BARRIER))
            // Coins hovering over it
            activeCoins.add(GameCoin(entityIdCounter++, lane, 117f, 0f))
            activeCoins.add(GameCoin(entityIdCounter++, lane, 120f, 2.0f))
            activeCoins.add(GameCoin(entityIdCounter++, lane, 123f, 0f))
        } else if (rand < 0.45f) {
            // Spawn high barrier
            activeObstacles.add(GameObstacle(entityIdCounter++, lane, 120f, ObstacleType.HIGH_BARRIER))
            // Coins low on ground
            activeCoins.add(GameCoin(entityIdCounter++, lane, 120f, 0f))
        } else if (rand < 0.65f) {
            // Spawn train!
            val trainType = if (Random.nextFloat() < 0.5f) ObstacleType.TRAIN_RAMP else ObstacleType.TRAIN
            activeObstacles.add(GameObstacle(entityIdCounter++, lane, 120f, trainType))

            // Coins pattern on or around train
            if (trainType == ObstacleType.TRAIN_RAMP) {
                // Coins on the roof
                for (offset in 0..4) {
                    activeCoins.add(GameCoin(entityIdCounter++, lane, 124f + offset * 4f, 4.8f))
                }
            } else {
                // Coins leading to other lanes
                val otherLane = if (lane == 0) 1 else 0
                for (offset in 0..2) {
                    activeCoins.add(GameCoin(entityIdCounter++, otherLane, 120f + offset * 4f, 0f))
                }
            }
        } else if (rand < 0.82f) {
            // Spawn Coin Arc
            for (offset in 0..4) {
                val arcY = when (offset) {
                    0, 4 -> 0f
                    1, 3 -> 1.8f
                    else -> 2.8f
                }
                activeCoins.add(GameCoin(entityIdCounter++, lane, 120f + offset * 4f, arcY))
            }
        } else {
            // Spawn PowerUp item
            val type = PowerUpType.values()[Random.nextInt(PowerUpType.values().size)]
            activePowerUps.add(PowerUpItem(entityIdCounter++, lane, 120f, 0.5f, type))
            // Highlight coins around it
            activeCoins.add(GameCoin(entityIdCounter++, lane, 115f, 0f))
            activeCoins.add(GameCoin(entityIdCounter++, lane, 125f, 0f))
        }
    }

    // Shop actions
    fun buyCharacter(character: CharacterItem) {
        viewModelScope.launch {
            val success = repository.unlockCharacter(character.id, character.cost)
            if (success) {
                repository.selectCharacter(character.id)
                activeCharacterId = character.id
            }
        }
    }

    fun selectCharacter(characterId: String) {
        viewModelScope.launch {
            repository.selectCharacter(characterId)
            activeCharacterId = characterId
        }
    }

    fun upgradePowerUp(type: String, currentLevel: Int) {
        val cost = currentLevel * 100
        viewModelScope.launch {
            repository.upgradePowerUp(type, cost)
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            repository.claimMissionReward(missionId)
        }
    }
}
