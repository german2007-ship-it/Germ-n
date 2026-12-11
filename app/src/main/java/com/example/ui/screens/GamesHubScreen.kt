package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomGameEntity
import com.example.data.local.CustomGameType
import com.example.ui.MainUiState
import com.example.ui.components.CatchDropsGameDialog
import com.example.ui.components.CustomGameCreatorDialog
import com.example.ui.components.LaunchCustomGameDialog
import com.example.ui.components.MemoryLightGameDialog
import com.example.ui.components.PetDuelGameDialog
import com.example.ui.components.TamagotchiCanvas
import com.example.ui.components.TapBlitzGameDialog
import com.example.ui.components.toComposeColor
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.DeepCosmos
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderCalm
import com.example.ui.theme.MintVital

@Composable
fun GamesHubScreen(
    state: MainUiState,
    onPetTapped: () -> Unit,
    onPlayCatchDrops: (Int) -> Unit,
    onPlayTapBlitz: (Int) -> Unit,
    onPlayMemory: (Int) -> Unit,
    onPlayDuel: (Boolean, Boolean) -> Unit,
    onCreateCustomGame: (CustomGameEntity) -> Unit,
    onCompleteCustomGame: (CustomGameEntity, Int) -> Unit,
    onDeleteCustomGame: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val pet = state.pet
    var showCatchGame by remember { mutableStateOf(false) }
    var showTapBlitzGame by remember { mutableStateOf(false) }
    var showMemoryGame by remember { mutableStateOf(false) }
    var showDuelGame by remember { mutableStateOf(false) }
    var showCreator by remember { mutableStateOf(false) }
    var activeCustomGame by remember { mutableStateOf<CustomGameEntity?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Arcade Hero Header with Mochi & Create CTA
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    DeepCosmos,
                                    AquaPulse.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TamagotchiCanvas(
                            stage = pet.stage,
                            level = pet.level,
                            mood = pet.mood,
                            reactionBurst = state.reactionBurst,
                            reactionNonce = state.reactionNonce,
                            hapticsEnabled = state.watchPrefs.hapticsEnabled,
                            onPetTapped = onPetTapped,
                            modifier = Modifier.size(96.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Salón de Juegos",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Nivel ${pet.level} • ${pet.xp}/${pet.xpForNextLevel} XP",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelLarge,
                                color = AmberGlow
                            )
                            Text(
                                text = "Siguiente cambio: ${pet.nextLevelTraitLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AquaPulse
                            )
                        }
                    }

                    val xpProgress by animateFloatAsState(
                        targetValue = (pet.xp.toFloat() / pet.xpForNextLevel.coerceAtLeast(1)).coerceIn(0f, 1f),
                        animationSpec = tween(450),
                        label = "games_xp_bar"
                    )
                    LinearProgressIndicator(
                        progress = { xpProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = AmberGlow,
                        trackColor = Color.White.copy(alpha = 0.16f)
                    )

                    Button(
                        onClick = { showCreator = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AquaPulse),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("open_game_creator_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = DeepCosmos
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Crear un juego nuevo y agregarlo",
                            color = DeepCosmos,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 2. Built-In Easy Games Section
            Text(
                text = "Juegos Fáciles",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BuiltInGameCard(
                    title = "Atrapa Gotas",
                    subtitle = "Desliza y recoge • +Agua",
                    icon = Icons.Rounded.WaterDrop,
                    accent = AquaPulse,
                    testTag = "hub_catch_drops_btn",
                    onClick = { showCatchGame = true },
                    modifier = Modifier.weight(1f)
                )
                BuiltInGameCard(
                    title = "Estrella Veloz",
                    subtitle = "Toca rápido • +Vitalidad",
                    icon = Icons.Rounded.Bolt,
                    accent = MintVital,
                    testTag = "hub_tap_blitz_btn",
                    onClick = { showTapBlitzGame = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BuiltInGameCard(
                    title = "Memoria de Luz",
                    subtitle = "Sigue los tonos • +Calma",
                    icon = Icons.Rounded.Psychology,
                    accent = LavenderCalm,
                    testTag = "hub_memory_btn",
                    onClick = { showMemoryGame = true },
                    modifier = Modifier.weight(1f)
                )
                BuiltInGameCard(
                    title = "Duelo Elemental",
                    subtitle = "1 toque vs ${pet.name} • +Afecto",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = AmberGlow,
                    testTag = "hub_duel_btn",
                    onClick = { showDuelGame = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. User-Created Custom Games Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tus Juegos Creados (${state.customGames.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedButton(
                    onClick = { showCreator = true },
                    modifier = Modifier.testTag("add_more_games_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo")
                }
            }

            if (state.customGames.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Sin juegos creados",
                            tint = AquaPulse,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Aún no has creado tus propios juegos",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Puedes crear juegos de atrapar, reflejos, memoria o preguntas personalizadas y ponerlos aquí para jugar con ${pet.name}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { showCreator = true },
                            modifier = Modifier.testTag("empty_create_game_btn")
                        ) {
                            Text("Crear mi primer juego")
                        }
                    }
                }
            } else {
                state.customGames.forEach { game ->
                    CustomGameCard(
                        game = game,
                        onPlay = { activeCustomGame = game },
                        onDelete = { onDeleteCustomGame(game.id) }
                    )
                }
            }
        }
    }

    // Built-in game dialogs
    if (showCatchGame) {
        CatchDropsGameDialog(
            petName = pet.name,
            onFinish = { score ->
                showCatchGame = false
                onPlayCatchDrops(score)
            },
            onDismiss = { showCatchGame = false }
        )
    }

    if (showTapBlitzGame) {
        TapBlitzGameDialog(
            petName = pet.name,
            onFinish = { score ->
                showTapBlitzGame = false
                onPlayTapBlitz(score)
            },
            onDismiss = { showTapBlitzGame = false }
        )
    }

    if (showMemoryGame) {
        MemoryLightGameDialog(
            petName = pet.name,
            onFinish = { rounds ->
                showMemoryGame = false
                onPlayMemory(rounds)
            },
            onDismiss = { showMemoryGame = false }
        )
    }

    if (showDuelGame) {
        PetDuelGameDialog(
            petName = pet.name,
            onResult = onPlayDuel,
            onDismiss = { showDuelGame = false }
        )
    }

    // Custom game builder dialog
    if (showCreator) {
        CustomGameCreatorDialog(
            petName = pet.name,
            onCreateGame = { newGame ->
                showCreator = false
                onCreateCustomGame(newGame)
            },
            onDismiss = { showCreator = false }
        )
    }

    // Active custom playable game dialog
    activeCustomGame?.let { game ->
        LaunchCustomGameDialog(
            petName = pet.name,
            game = game,
            onFinish = { score ->
                activeCustomGame = null
                onCompleteCustomGame(game, score)
            },
            onDismiss = { activeCustomGame = null }
        )
    }
}

@Composable
private fun BuiltInGameCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
private fun CustomGameCard(
    game: CustomGameEntity,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = game.parsedTheme.toComposeColor()
    val icon = when (game.parsedType) {
        CustomGameType.CATCH -> Icons.Rounded.WaterDrop
        CustomGameType.TAP_BLITZ -> Icons.Rounded.Bolt
        CustomGameType.MEMORY -> Icons.Rounded.Psychology
        CustomGameType.TRIVIA -> Icons.Rounded.Quiz
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = game.title,
                    tint = accent
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = game.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${game.parsedType.displayName} • ${game.parsedReward.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (game.timesPlayed > 0) {
                        Text(
                            text = "Récord: ${game.bestScore} pts",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGlow
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_custom_game_${game.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Eliminar ${game.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("play_custom_game_${game.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Jugar ${game.title}",
                    tint = DeepCosmos,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Jugar", color = DeepCosmos, fontWeight = FontWeight.Bold)
            }
        }
    }
}
