package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CharacterItem
import com.example.data.model.MissionItem
import com.example.data.model.UserStats
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameCoin
import com.example.ui.viewmodel.GameObstacle
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.ObstacleType
import com.example.ui.viewmodel.PowerUpItem
import com.example.ui.viewmodel.PowerUpType
import com.example.ui.viewmodel.ScreenState
import kotlin.math.abs

@Composable
fun GameAppContent(viewModel: GameViewModel) {
    val stats by viewModel.userStats.collectAsState()
    val characters by viewModel.characters.collectAsState()
    val missions by viewModel.missions.collectAsState()

    val currentStats = stats ?: UserStats()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RailDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Crossfade(targetState = viewModel.currentScreen, label = "ScreenTransition") { screen ->
            when (screen) {
                ScreenState.MENU -> MainMenuScreen(viewModel, currentStats)
                ScreenState.PLAYING -> GamePlayingScreen(viewModel)
                ScreenState.PAUSED -> PauseScreen(viewModel)
                ScreenState.GAME_OVER -> GameOverScreen(viewModel)
                ScreenState.SHOP -> ShopScreen(viewModel, currentStats)
                ScreenState.CHARACTERS -> CharacterSelectScreen(viewModel, characters, currentStats)
                ScreenState.MISSIONS -> MissionsScreen(viewModel, missions, currentStats)
            }
        }
    }
}

@Composable
fun MainMenuScreen(viewModel: GameViewModel, stats: UserStats) {
    var titleRotation by remember { mutableStateOf(0f) }
    val infiniteTransition = rememberInfiniteTransition(label = "title_floating")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "title_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // TOP HUD: COINS & HIGH SCORE
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(RailSlate, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Coins",
                    tint = SurfYellow,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${stats.coins}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(RailSlate, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "High Score",
                    tint = SurfPink,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "BEST: ${stats.highScore}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        // HERO TITLE & LOGO
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .graphicsLayer(scaleX = scale, scaleY = scale)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(listOf(SurfPink, SurfBlue)),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .border(3.dp, SurfYellow, RoundedCornerShape(24.dp))
                    .shadow(12.dp, RoundedCornerShape(24.dp))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SURF RUNNER",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "3D ENDLESS METRO",
                        color = SurfYellow,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 4.sp
                    )
                }
            }
        }

        // 3D PREVIEW CARD
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(180.dp)
                .background(RailSlate, RoundedCornerShape(20.dp))
                .border(2.dp, SurfBlue.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .clip(RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Draw a cartoon rails background
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Vanishing point in the center back
                val v = Offset(w / 2f, h * 0.1f)
                val lines = listOf(
                    Offset(0f, h), Offset(w * 0.3f, h),
                    Offset(w * 0.7f, h), Offset(w, h)
                )
                for (pt in lines) {
                    drawLine(
                        color = Color(0x3300B0FF),
                        start = v,
                        end = pt,
                        strokeWidth = 3f
                    )
                }
            }

            // Spinning Character Avatar Preview
            val avatarRotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing)
                ), label = "avatar_spin"
            )

            val activeCharColor = when (stats.activeCharacterId) {
                "jake" -> SurfBlue
                "tricky" -> SurfGreen
                "fresh" -> SunsetOrange
                "spike" -> SurfPink
                "king" -> SurfYellow
                else -> SurfBlue
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .rotate(avatarRotation)
                        .background(
                            Brush.sweepGradient(listOf(activeCharColor, Color.White)),
                            CircleShape
                        )
                        .padding(6.dp)
                        .background(RailDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = "Character Avatar",
                        tint = activeCharColor,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stats.activeCharacterId.uppercase(),
                    color = activeCharColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
            }
        }

        // ARCADE NAVIGATION & PLAY BUTTON
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { viewModel.startGame() },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(64.dp)
                    .testTag("play_button")
                    .shadow(8.dp, RoundedCornerShape(32.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurfGreen,
                    contentColor = RailDark
                ),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "START RUN",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Characters Screen
                IconButtonWithLabel(
                    icon = Icons.Default.Group,
                    label = "SKINS",
                    tag = "characters_btn",
                    color = SurfBlue
                ) {
                    viewModel.currentScreen = ScreenState.CHARACTERS
                }

                // Missions Screen
                IconButtonWithLabel(
                    icon = Icons.Default.Assignment,
                    label = "MISSIONS",
                    tag = "missions_btn",
                    color = SurfPink
                ) {
                    viewModel.currentScreen = ScreenState.MISSIONS
                }

                // Shop Screen
                IconButtonWithLabel(
                    icon = Icons.Default.ShoppingCart,
                    label = "UPGRADES",
                    tag = "shop_btn",
                    color = SurfYellow
                ) {
                    viewModel.currentScreen = ScreenState.SHOP
                }
            }
        }
    }
}

@Composable
fun IconButtonWithLabel(
    icon: ImageVector,
    label: String,
    tag: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(8.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(RailSlate, RoundedCornerShape(14.dp))
                .border(2.dp, color.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun GamePlayingScreen(viewModel: GameViewModel) {
    val stats by viewModel.userStats.collectAsState()
    val characterColor = when (viewModel.activeCharacterId) {
        "jake" -> SurfBlue
        "tricky" -> SurfGreen
        "fresh" -> SunsetOrange
        "spike" -> SurfPink
        "king" -> SurfYellow
        else -> SurfBlue
    }

    // Touch & Swipe Gesture detector
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var totalDragX = 0f
                var totalDragY = 0f
                detectDragGestures(
                    onDragStart = {
                        totalDragX = 0f
                        totalDragY = 0f
                    },
                    onDragEnd = {
                        val minSwipeThreshold = 75f
                        if (abs(totalDragX) > abs(totalDragY)) {
                            // Horizontal Swipe
                            if (abs(totalDragX) > minSwipeThreshold) {
                                if (totalDragX > 0) {
                                    viewModel.moveRight()
                                } else {
                                    viewModel.moveLeft()
                                }
                            }
                        } else {
                            // Vertical Swipe
                            if (abs(totalDragY) > minSwipeThreshold) {
                                if (totalDragY < 0) {
                                    viewModel.jump()
                                } else {
                                    viewModel.roll()
                                }
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        totalDragX += dragAmount.x
                        totalDragY += dragAmount.y
                    }
                )
            }
    ) {
        // 3D Perspective Game Canvas!
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_canvas")
        ) {
            drawPseudo3DScene(viewModel, characterColor)
        }

        // FLASH DAMAGE EFFECT
        if (viewModel.collisionFlashEffect) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Red.copy(alpha = 0.35f))
            )
        }

        // TOP HUD BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Scores and Coins
            Column {
                // Score
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "SCORE: ",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${viewModel.currentScore}",
                        color = SurfYellow,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                    if (viewModel.isMultiplierActive) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(SurfPink, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "2X",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Coins
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Coins Collected",
                        tint = SurfYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${viewModel.coinsCollectedThisRun}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Distance meter
                Text(
                    text = "${viewModel.distanceThisRun.toInt()} m",
                    color = SurfBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Actions & Pause Button
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (viewModel.isShieldActive) {
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(36.dp)
                            .background(Color(0xFF00E676), CircleShape)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Shield Active",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.pauseGame() },
                    modifier = Modifier
                        .background(RailSlate, CircleShape)
                        .testTag("pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Pause,
                        contentDescription = "Pause",
                        tint = Color.White
                    )
                }
            }
        }

        // BOTTOM POWERUP ACTIVE BARS
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
        ) {
            if (viewModel.isMagnetActive) {
                PowerUpProgressBar(
                    label = "COIN MAGNET",
                    timeRemaining = viewModel.magnetTimeRemaining,
                    totalDuration = stats?.magnetLevel?.let { 5f + it * 2f } ?: 7f,
                    color = SurfBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (viewModel.isMultiplierActive) {
                PowerUpProgressBar(
                    label = "2X MULTIPLIER",
                    timeRemaining = viewModel.multiplierTimeRemaining,
                    totalDuration = stats?.multiplierLevel?.let { 5f + it * 2f } ?: 7f,
                    color = SurfPink
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (viewModel.isJetpackActive) {
                PowerUpProgressBar(
                    label = "JETPACK FLIGHT",
                    timeRemaining = viewModel.jetpackTimeRemaining,
                    totalDuration = stats?.jetpackLevel?.let { 4f + it * 2f } ?: 6f,
                    color = SurfGreen
                )
            }
        }
    }
}

@Composable
fun PowerUpProgressBar(
    label: String,
    timeRemaining: Float,
    totalDuration: Float,
    color: Color
) {
    val progress = (timeRemaining / totalDuration).coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Text(
                text = "${String.format("%.1f", timeRemaining)}s",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = progress,
            color = color,
            trackColor = RailSlate,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
        )
    }
}

@Composable
fun PauseScreen(viewModel: GameViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RailDark.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(24.dp)
                .border(2.dp, SurfYellow, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = RailSlate),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.PauseCircle,
                    contentDescription = "Paused",
                    tint = SurfYellow,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "RUN PAUSED",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.resumeGame() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("resume_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = SurfGreen, contentColor = RailDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("RESUME RUN", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { viewModel.exitToMenu() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quit_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    border = BorderStroke(2.dp, SurfPink),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("QUIT TO MENU", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun GameOverScreen(viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(24.dp))
            Icon(
                imageVector = Icons.Default.Cancel,
                contentDescription = "Crashed",
                tint = SurfPink,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "CRASHED!",
                color = SurfPink,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
        }

        // METRICS CARD
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .border(2.dp, SurfBlue, RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = RailSlate),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "RUN RESULTS",
                    color = SurfYellow,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                ResultRow(label = "Score This Run", value = "${viewModel.finalScore}", color = Color.White)
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))
                ResultRow(label = "Coins Collected", value = "+${viewModel.finalCoins}", color = SurfYellow)
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 12.dp))
                ResultRow(label = "Distance Covered", value = "${viewModel.distanceThisRun.toInt()}m", color = SurfBlue)
            }
        }

        // BUTTONS
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { viewModel.startGame() },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(58.dp)
                    .testTag("restart_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = SurfGreen, contentColor = RailDark),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Replay, contentDescription = "Run Again")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SURF AGAIN", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { viewModel.currentScreen = ScreenState.MENU },
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(58.dp)
                    .testTag("menu_btn"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(2.dp, SurfPink),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("MAIN MENU", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun ResultRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = color,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun ShopScreen(viewModel: GameViewModel, stats: UserStats) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Shop Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { viewModel.currentScreen = ScreenState.MENU }
                    .background(RailSlate)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = SurfBlue
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("MENU", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "UPGRADES",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(RailSlate, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Coins",
                    tint = SurfYellow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${stats.coins}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Powerup list
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            ShopItemCard(
                name = "Coin Magnet",
                desc = "Pulls far coins automatically",
                currentLevel = stats.magnetLevel,
                icon = Icons.Default.OfflineBolt,
                color = SurfBlue,
                coins = stats.coins
            ) { cost ->
                viewModel.upgradePowerUp("magnet", stats.magnetLevel)
            }

            Spacer(modifier = Modifier.height(16.dp))

            ShopItemCard(
                name = "2X Multiplier",
                desc = "Doubles running score multiplier",
                currentLevel = stats.multiplierLevel,
                icon = Icons.Default.Star,
                color = SurfPink,
                coins = stats.coins
            ) { cost ->
                viewModel.upgradePowerUp("multiplier", stats.multiplierLevel)
            }

            Spacer(modifier = Modifier.height(16.dp))

            ShopItemCard(
                name = "Jetpack Flight",
                desc = "Fly up into the coin fields safely",
                currentLevel = stats.jetpackLevel,
                icon = Icons.Default.RocketLaunch,
                color = SurfGreen,
                coins = stats.coins
            ) { cost ->
                viewModel.upgradePowerUp("jetpack", stats.jetpackLevel)
            }

            Spacer(modifier = Modifier.height(16.dp))

            ShopItemCard(
                name = "Hover Shield",
                desc = "Protect yourself from crash impact",
                currentLevel = stats.shieldLevel,
                icon = Icons.Default.Shield,
                color = SurfYellow,
                coins = stats.coins
            ) { cost ->
                viewModel.upgradePowerUp("shield", stats.shieldLevel)
            }
        }
    }
}

@Composable
fun ShopItemCard(
    name: String,
    desc: String,
    currentLevel: Int,
    icon: ImageVector,
    color: Color,
    coins: Int,
    onUpgrade: (Int) -> Unit
) {
    val upgradeCost = currentLevel * 100
    val isMaxLevel = currentLevel >= 5
    val canAfford = coins >= upgradeCost && !isMaxLevel

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = RailSlate),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(color.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = name,
                        tint = color,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = desc,
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    // Levels indicator (5 pips)
                    Row {
                        for (i in 1..5) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .width(16.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(if (i <= currentLevel) color else Color.White.copy(alpha = 0.15f))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Button
            Button(
                onClick = { if (canAfford) onUpgrade(upgradeCost) },
                enabled = canAfford,
                modifier = Modifier.height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = color,
                    contentColor = RailDark,
                    disabledContainerColor = RailDark.copy(alpha = 0.5f),
                    disabledContentColor = Color.White.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isMaxLevel) {
                    Text("MAX", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Cost",
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("$upgradeCost", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterSelectScreen(
    viewModel: GameViewModel,
    characters: List<CharacterItem>,
    stats: UserStats
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { viewModel.currentScreen = ScreenState.MENU }
                    .background(RailSlate)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = SurfBlue
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("MENU", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "SKINS",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(RailSlate, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Coins",
                    tint = SurfYellow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${stats.coins}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(characters) { character ->
                val isSelected = character.id == stats.activeCharacterId
                val charColor = Color(android.graphics.Color.parseColor(character.colorHex))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .border(
                            if (isSelected) 2.dp else 1.dp,
                            if (isSelected) charColor else charColor.copy(alpha = 0.2f),
                            RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = RailSlate),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(charColor.copy(alpha = 0.15f), CircleShape)
                                    .border(1.5.dp, charColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsRun,
                                    contentDescription = character.name,
                                    tint = charColor,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = character.name.uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = character.description,
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Button State (Select, Buy, or Equipped)
                        if (character.isUnlocked) {
                            if (isSelected) {
                                Button(
                                    onClick = {},
                                    enabled = false,
                                    colors = ButtonDefaults.buttonColors(
                                        disabledContainerColor = charColor.copy(alpha = 0.15f),
                                        disabledContentColor = charColor
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("EQUIPPED", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.selectCharacter(character.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = charColor,
                                        contentColor = RailDark
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("EQUIP", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        } else {
                            // Locked - Buy
                            val canAfford = stats.coins >= character.cost
                            Button(
                                onClick = { if (canAfford) viewModel.buyCharacter(character) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SurfYellow,
                                    contentColor = RailDark,
                                    disabledContainerColor = RailDark.copy(alpha = 0.5f),
                                    disabledContentColor = Color.White.copy(alpha = 0.3f)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.MonetizationOn,
                                        contentDescription = "Buy",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("${character.cost}", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MissionsScreen(
    viewModel: GameViewModel,
    missions: List<MissionItem>,
    stats: UserStats
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { viewModel.currentScreen = ScreenState.MENU }
                    .background(RailSlate)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = SurfBlue
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("MENU", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "MISSIONS",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(RailSlate, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Coins",
                    tint = SurfYellow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${stats.coins}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(missions) { mission ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .border(
                            1.dp,
                            if (mission.isCompleted && !mission.isRewarded) SurfGreen.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = RailSlate),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = mission.description,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // REWARD
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = "Reward",
                                    tint = SurfYellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "+${mission.rewardCoins}",
                                    color = SurfYellow,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress Bar & Claim Button
                        val progressPercent = if (mission.targetValue > 0) {
                            (mission.progress.toFloat() / mission.targetValue.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                LinearProgressIndicator(
                                    progress = progressPercent,
                                    color = if (mission.isCompleted) SurfGreen else SurfBlue,
                                    trackColor = RailDark,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${mission.progress} / ${mission.targetValue}",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // State Buttons
                            if (mission.isRewarded) {
                                Box(
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "CLAIMED",
                                        color = Color.White.copy(alpha = 0.4f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (mission.isCompleted) {
                                Button(
                                    onClick = { viewModel.claimMission(mission.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SurfGreen,
                                        contentColor = RailDark
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text("CLAIM", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .background(SurfBlue.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        color = SurfBlue,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Renderable class representing objects in the 3D space
sealed class Renderable(val z: Float) {
    class Obstacle(val obs: GameObstacle) : Renderable(obs.z + obs.length / 2)
    class Coin(val coin: GameCoin) : Renderable(coin.z)
    class PowerUp(val item: PowerUpItem) : Renderable(item.z)
    class PlayerSelf(z: Float) : Renderable(z)
}

// 3D DRAWING MATHS & SCENE
fun DrawScope.drawPseudo3DScene(viewModel: GameViewModel, playerColor: Color) {
    val w = size.width
    val h = size.height

    // 1. SKY / HORIZON BACKGROUND
    val skyGrad = Brush.verticalGradient(
        colors = listOf(Color(0xFF0D0D19), Color(0xFF1E132D), Color(0xFF2C1338)),
        startY = 0f,
        endY = h * 0.42f
    )
    drawRect(brush = skyGrad, size = Size(w, h * 0.42f))

    // Drawing stars/city outlines
    drawRect(
        color = Color(0xFF121221),
        topLeft = Offset(0f, h * 0.32f),
        size = Size(w, h * 0.1f)
    )
    // Draw horizon glowing line
    drawLine(
        color = SurfPink.copy(alpha = 0.6f),
        start = Offset(0f, h * 0.42f),
        end = Offset(w, h * 0.42f),
        strokeWidth = 3f
    )

    // 2. SUBWAY / RAILWAY GROUND BACKGROUND
    val groundGrad = Brush.verticalGradient(
        colors = listOf(Color(0xFF14131E), Color(0xFF0F0E17)),
        startY = h * 0.42f,
        endY = h
    )
    drawRect(brush = groundGrad, topLeft = Offset(0f, h * 0.42f), size = Size(w, h * 0.58f))

    // Horizon coordinates mapping
    val cameraY = 4.2f
    val focalLength = 450f
    val centerY = h * 0.42f
    val centerX = w / 2f

    fun projectPoint(x: Float, y: Float, z: Float): Offset? {
        if (z <= 0.2f) return null
        val px = centerX + (x) * focalLength / z
        val py = centerY - (y - cameraY) * focalLength / z
        return Offset(px, py)
    }

    // DRAW THE THREE TRACKS (Left, Center, Right)
    val lanesX = listOf(-3.0f, -1.0f, 1.0f, 3.0f)
    for (laneX in lanesX) {
        val farPt = projectPoint(laneX, 0f, 120f)
        val nearPt = projectPoint(laneX, 0f, 3.5f)
        if (farPt != null && nearPt != null) {
            drawLine(
                color = SurfBlue.copy(alpha = 0.35f),
                start = farPt,
                end = nearPt,
                strokeWidth = 4f
            )
        }
    }

    // DRAW RAILWAY TIES / SLEEPERS (Animated by Distance)
    val tieSpacing = 12f
    val offsetDistance = viewModel.distanceThisRun % tieSpacing
    var tieZ = 3.5f + tieSpacing - offsetDistance
    while (tieZ < 120f) {
        val l1 = projectPoint(-3.0f, 0f, tieZ)
        val r1 = projectPoint(3.0f, 0f, tieZ)
        if (l1 != null && r1 != null) {
            // Dark rustic wooden tie look
            drawLine(
                color = Color(0x77FFFFFF).copy(alpha = (1.0f - (tieZ / 120f)).coerceIn(0f, 1f)),
                start = l1,
                end = r1,
                strokeWidth = (12f / (tieZ * 0.3f)).coerceAtLeast(1f)
            )
        }
        tieZ += tieSpacing
    }

    // 3. DRAW TRACK SIDE PILLARS (Neon arches / Columns that fly past)
    val pillarSpacing = 30f
    val pOffset = viewModel.distanceThisRun % pillarSpacing
    var pillarZ = 3.5f + pillarSpacing - pOffset
    while (pillarZ < 120f) {
        val fogAlpha = (1.0f - (pillarZ / 120f)).coerceIn(0f, 1f)
        val lpSide = projectPoint(-4.5f, 0f, pillarZ)
        val lpTop = projectPoint(-4.5f, 7f, pillarZ)
        val rpSide = projectPoint(4.5f, 0f, pillarZ)
        val rpTop = projectPoint(4.5f, 7f, pillarZ)

        if (lpSide != null && lpTop != null && rpSide != null && rpTop != null) {
            // Draw left side pillar
            drawLine(
                color = SurfPink.copy(alpha = 0.3f * fogAlpha),
                start = lpSide,
                end = lpTop,
                strokeWidth = (16f / (pillarZ * 0.15f)).coerceAtLeast(1.5f)
            )
            // Draw right side pillar
            drawLine(
                color = SurfPink.copy(alpha = 0.3f * fogAlpha),
                start = rpSide,
                end = rpTop,
                strokeWidth = (16f / (pillarZ * 0.15f)).coerceAtLeast(1.5f)
            )
            // Draw connecting archway beam
            drawLine(
                color = SurfPink.copy(alpha = 0.4f * fogAlpha),
                start = lpTop,
                end = rpTop,
                strokeWidth = (12f / (pillarZ * 0.15f)).coerceAtLeast(1f)
            )
        }
        pillarZ += pillarSpacing
    }

    // 4. DRAW ALL ACTIVE WORLD ENTITIES IN DEPTH ORDER (Painter's algorithm: descending Z)
    // Create a list of drawable items with sorting key
    val drawables = mutableListOf<Renderable>()
    drawables.addAll(viewModel.activeObstacles.map { Renderable.Obstacle(it) })
    drawables.addAll(viewModel.activeCoins.filter { !it.collected }.map { Renderable.Coin(it) })
    drawables.addAll(viewModel.activePowerUps.filter { !it.collected }.map { Renderable.PowerUp(it) })

    // Insert player at player's Z position (fixed at 5.0f)
    drawables.add(Renderable.PlayerSelf(5.0f))

    // Sort descending by Z (draw far objects first, close objects last)
    drawables.sortByDescending { it.z }

    for (item in drawables) {
        val fogFactor = (1.0f - (item.z / 120f)).coerceIn(0f, 1f)

        when (item) {
            is Renderable.Obstacle -> {
                val obs = item.obs
                val laneOffset = obs.lane * 2.0f

                when (obs.type) {
                    ObstacleType.LOW_BARRIER -> {
                        // Horizontal low bar crossing the lane
                        val leftLegBottom = projectPoint(laneOffset - 0.9f, 0f, obs.z)
                        val leftLegTop = projectPoint(laneOffset - 0.9f, obs.height, obs.z)
                        val rightLegBottom = projectPoint(laneOffset + 0.9f, 0f, obs.z)
                        val rightLegTop = projectPoint(laneOffset + 0.9f, obs.height, obs.z)

                        if (leftLegBottom != null && leftLegTop != null && rightLegBottom != null && rightLegTop != null) {
                            // Legs
                            drawLine(color = Color.LightGray, start = leftLegBottom, end = leftLegTop, strokeWidth = 5f)
                            drawLine(color = Color.LightGray, start = rightLegBottom, end = rightLegTop, strokeWidth = 5f)
                            // Barrier beam (yellow and black hazard strips)
                            drawLine(
                                brush = Brush.linearGradient(listOf(SurfYellow, Color.Black, SurfYellow, Color.Black)),
                                start = leftLegTop,
                                end = rightLegTop,
                                strokeWidth = (24f / (obs.z * 0.12f)).coerceAtLeast(4f)
                            )
                        }
                    }
                    ObstacleType.HIGH_BARRIER -> {
                        // High tall archway crossing the lane
                        val lBottom = projectPoint(laneOffset - 1.0f, 0f, obs.z)
                        val lTop = projectPoint(laneOffset - 1.0f, obs.height, obs.z)
                        val rBottom = projectPoint(laneOffset + 1.0f, 0f, obs.z)
                        val rTop = projectPoint(laneOffset + 1.0f, obs.height, obs.z)

                        if (lBottom != null && lTop != null && rBottom != null && rTop != null) {
                            // Tall pillars
                            drawLine(color = SurfPink.copy(alpha = fogFactor), start = lBottom, end = lTop, strokeWidth = 6f)
                            drawLine(color = SurfPink.copy(alpha = fogFactor), start = rBottom, end = rTop, strokeWidth = 6f)
                            // Top hazard striped plate
                            val path = Path().apply {
                                moveTo(lTop.x, lTop.y)
                                lineTo(rTop.x, rTop.y)
                                lineTo(rTop.x, rTop.y + (30f / (obs.z * 0.1f)))
                                lineTo(lTop.x, lTop.y + (30f / (obs.z * 0.1f)))
                                close()
                            }
                            drawPath(
                                brush = Brush.linearGradient(listOf(SurfPink, Color.Yellow, SurfPink)),
                                path = path
                            )
                        }
                    }
                    ObstacleType.TRAIN, ObstacleType.TRAIN_RAMP -> {
                        // A 3D train is represented by drawing the projected front face, top roof, and side panels
                        val trainWidth = 1.7f
                        val trainHeight = obs.height

                        // Front Face Corners
                        val fBL = projectPoint(laneOffset - trainWidth/2, 0f, obs.z)
                        val fBR = projectPoint(laneOffset + trainWidth/2, 0f, obs.z)
                        val fTL = projectPoint(laneOffset - trainWidth/2, trainHeight, obs.z)
                        val fTR = projectPoint(laneOffset + trainWidth/2, trainHeight, obs.z)

                        // Back Face Corners (for 3D volume)
                        val bTL = projectPoint(laneOffset - trainWidth/2, trainHeight, obs.z + obs.length)
                        val bTR = projectPoint(laneOffset + trainWidth/2, trainHeight, obs.z + obs.length)
                        val bBL = projectPoint(laneOffset - trainWidth/2, 0f, obs.z + obs.length)

                        // Render Train Side/Roof polygons
                        if (fTL != null && fTR != null && bTL != null && bTR != null) {
                            val roofPath = Path().apply {
                                moveTo(fTL.x, fTL.y)
                                lineTo(fTR.x, fTR.y)
                                lineTo(bTR.x, bTR.y)
                                lineTo(bTL.x, bTL.y)
                                close()
                            }
                            // Paint roof of train
                            val isRamp = obs.type == ObstacleType.TRAIN_RAMP
                            val roofColor = if (isRamp) SunsetOrange else Color(0xFF1E88E5)
                            drawPath(
                                brush = Brush.verticalGradient(listOf(roofColor.copy(alpha = fogFactor), roofColor.copy(alpha = fogFactor * 0.7f))),
                                path = roofPath
                            )
                        }

                        // Front Panel
                        if (fBL != null && fBR != null && fTL != null && fTR != null) {
                            val frontPath = Path().apply {
                                moveTo(fTL.x, fTL.y)
                                lineTo(fTR.x, fTR.y)
                                lineTo(fBR.x, fBR.y)
                                lineTo(fBL.x, fBL.y)
                                close()
                            }

                            // Subway train front colors
                            val bodyColor = if (obs.type == ObstacleType.TRAIN_RAMP) SunsetOrange else Color(0xFF1E88E5)
                            drawPath(
                                color = bodyColor.copy(alpha = fogFactor),
                                path = frontPath
                            )

                            // Windshield
                            val wTL = projectPoint(laneOffset - trainWidth/2.5f, trainHeight - 0.4f, obs.z)
                            val wTR = projectPoint(laneOffset + trainWidth/2.5f, trainHeight - 0.4f, obs.z)
                            val wBL = projectPoint(laneOffset - trainWidth/2.5f, trainHeight - 1.8f, obs.z)
                            val wBR = projectPoint(laneOffset + trainWidth/2.5f, trainHeight - 1.8f, obs.z)

                            if (wTL != null && wTR != null && wBL != null && wBR != null) {
                                val glassPath = Path().apply {
                                    moveTo(wTL.x, wTL.y)
                                    lineTo(wTR.x, wTR.y)
                                    lineTo(wBR.x, wBR.y)
                                    lineTo(wBL.x, wBL.y)
                                    close()
                                }
                                drawPath(color = Color(0xAA00FFFF).copy(alpha = fogFactor), path = glassPath)
                            }

                            // Draw train headlights
                            val headL = projectPoint(laneOffset - trainWidth/3, 0.8f, obs.z)
                            val headR = projectPoint(laneOffset + trainWidth/3, 0.8f, obs.z)
                            val hlRadius = (16f / (obs.z * 0.15f)).coerceAtLeast(2f)
                            if (headL != null) {
                                drawCircle(color = SurfYellow.copy(alpha = fogFactor), radius = hlRadius, center = headL)
                            }
                            if (headR != null) {
                                drawCircle(color = SurfYellow.copy(alpha = fogFactor), radius = hlRadius, center = headR)
                            }
                        }

                        // If it's a Train with Ramp, draw a yellow ramp line on the front!
                        if (obs.type == ObstacleType.TRAIN_RAMP && fBL != null && fTL != null && fBR != null && fTR != null) {
                            val rampPath = Path().apply {
                                moveTo(fBL.x, fBL.y)
                                lineTo(fTL.x, fTL.y)
                                lineTo(fTR.x, fTR.y)
                                lineTo(fBR.x, fBR.y)
                                close()
                            }
                            drawPath(
                                brush = Brush.verticalGradient(listOf(SurfYellow.copy(alpha = fogFactor), SunsetOrange.copy(alpha = fogFactor))),
                                path = rampPath
                            )
                        }
                    }
                }
            }

            is Renderable.Coin -> {
                val coin = item.coin
                val coinX = coin.lane * 2.0f
                val p = projectPoint(coinX, coin.y, coin.z)
                if (p != null) {
                    // Floating golden coin
                    val radius = (18f / (coin.z * 0.12f)).coerceIn(2f, 40f)
                    // Draw outer border
                    drawCircle(
                        color = Color(0xFFE65100).copy(alpha = fogFactor),
                        radius = radius,
                        center = p
                    )
                    // Golden filled core
                    drawCircle(
                        brush = Brush.radialGradient(listOf(SurfYellow, Color(0xFFF57F17))),
                        radius = radius * 0.8f,
                        center = p
                    )
                    // Inner symbol
                    drawLine(
                        color = Color.White.copy(alpha = fogFactor),
                        start = Offset(p.x, p.y - radius * 0.4f),
                        end = Offset(p.x, p.y + radius * 0.4f),
                        strokeWidth = (radius * 0.15f).coerceAtLeast(1f)
                    )
                }
            }

            is Renderable.PowerUp -> {
                val pUp = item.item
                val upX = pUp.lane * 2.0f
                val p = projectPoint(upX, pUp.y, pUp.z)
                if (p != null) {
                    val radius = (28f / (pUp.z * 0.12f)).coerceIn(4f, 60f)
                    val glowColor = when (pUp.type) {
                        PowerUpType.SHIELD -> Color(0xFF00E676)
                        PowerUpType.MAGNET -> SurfBlue
                        PowerUpType.MULTIPLIER -> SurfPink
                        PowerUpType.JETPACK -> SunsetOrange
                    }

                    // Outer glowing ring
                    drawCircle(
                        color = glowColor.copy(alpha = 0.4f * fogFactor),
                        radius = radius * 1.4f,
                        center = p
                    )
                    drawCircle(
                        color = glowColor.copy(alpha = fogFactor),
                        radius = radius,
                        center = p
                    )

                    // Draw inner letter
                    val symbol = when (pUp.type) {
                        PowerUpType.SHIELD -> "S"
                        PowerUpType.MAGNET -> "M"
                        PowerUpType.MULTIPLIER -> "2X"
                        PowerUpType.JETPACK -> "J"
                    }

                    // Simple icon graphic lines for speed
                    drawLine(
                        color = Color.White.copy(alpha = fogFactor),
                        start = Offset(p.x - radius * 0.4f, p.y),
                        end = Offset(p.x + radius * 0.4f, p.y),
                        strokeWidth = (radius * 0.2f).coerceAtLeast(2f)
                    )
                    drawLine(
                        color = Color.White.copy(alpha = fogFactor),
                        start = Offset(p.x, p.y - radius * 0.4f),
                        end = Offset(p.x, p.y + radius * 0.4f),
                        strokeWidth = (radius * 0.2f).coerceAtLeast(2f)
                    )
                }
            }

            is Renderable.PlayerSelf -> {
                // DRAW THE RUNNING CHARACTER
                val x = viewModel.playerVisualX
                val y = viewModel.playerY

                // Projected player center on screen
                val p = projectPoint(x, y, 5.0f)
                if (p != null) {
                    val scaleFactor = 1.0f // Player is fixed at Z = 5.0

                    // Shadows
                    val shadowRadius = 24f
                    val sPos = projectPoint(x, 0f, 5.0f)
                    if (sPos != null) {
                        drawOval(
                            color = Color.Black.copy(alpha = 0.45f),
                            topLeft = Offset(sPos.x - shadowRadius, sPos.y - shadowRadius * 0.3f),
                            size = Size(shadowRadius * 2, shadowRadius * 0.6f)
                        )
                    }

                    if (viewModel.isRolling) {
                        // Draw rolling sphere/wheel
                        drawCircle(
                            brush = Brush.radialGradient(listOf(playerColor, Color.Black)),
                            radius = 28f,
                            center = p
                        )
                        // Spinning line decoration
                        drawLine(
                            color = Color.White,
                            start = Offset(p.x - 20f, p.y - 10f),
                            end = Offset(p.x + 20f, p.y + 10f),
                            strokeWidth = 4f
                        )
                    } else {
                        // JETPACK FX BLAST PARTICLES
                        if (viewModel.isJetpackActive) {
                            drawCircle(
                                brush = Brush.radialGradient(listOf(SunsetOrange, SurfYellow, Color.Transparent)),
                                radius = 24f,
                                center = Offset(p.x - 14f, p.y + 36f)
                            )
                            drawCircle(
                                brush = Brush.radialGradient(listOf(SunsetOrange, SurfYellow, Color.Transparent)),
                                radius = 24f,
                                center = Offset(p.x + 14f, p.y + 36f)
                            )
                        }

                        // Character body (capsule)
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(playerColor, playerColor.copy(alpha = 0.7f))),
                            topLeft = Offset(p.x - 20f, p.y - 48f),
                            size = Size(40f, 68f),
                            cornerRadius = CornerRadius(20f, 20f)
                        )

                        // Stylized cap or head accent
                        drawCircle(
                            color = SurfYellow,
                            radius = 12f,
                            center = Offset(p.x, p.y - 40f)
                        )

                        // Headwear / hair based on skin
                        if (viewModel.activeCharacterId == "king") {
                            // Draw Crown
                            val crownPath = Path().apply {
                                moveTo(p.x - 14f, p.y - 50f)
                                lineTo(p.x - 14f, p.y - 62f)
                                lineTo(p.x - 7f, p.y - 54f)
                                lineTo(p.x, p.y - 66f)
                                lineTo(p.x + 7f, p.y - 54f)
                                lineTo(p.x + 14f, p.y - 62f)
                                lineTo(p.x + 14f, p.y - 50f)
                                close()
                            }
                            drawPath(color = SurfYellow, path = crownPath)
                        } else if (viewModel.activeCharacterId == "spike") {
                            // Punk Mohican
                            val spikePath = Path().apply {
                                moveTo(p.x - 4f, p.y - 48f)
                                lineTo(p.x, p.y - 66f)
                                lineTo(p.x + 4f, p.y - 48f)
                                close()
                            }
                            drawPath(color = SurfPink, path = spikePath)
                        } else {
                            // Street baseball cap vizor
                            drawRect(
                                color = SurfYellow,
                                topLeft = Offset(p.x, p.y - 46f),
                                size = Size(18f, 6f)
                            )
                        }

                        // Eyes/Glasses
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(p.x - 12f, p.y - 36f),
                            size = Size(24f, 5f)
                        )

                        // Hover Shield bubble if protected
                        if (viewModel.isShieldActive) {
                            drawCircle(
                                color = Color(0x3300E676),
                                radius = 48f,
                                center = p
                            )
                            drawCircle(
                                color = Color(0xFF00E676),
                                radius = 48f,
                                center = p,
                                style = Stroke(width = 2.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
