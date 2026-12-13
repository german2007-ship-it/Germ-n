package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PetMood
import com.example.data.local.PetStage
import com.example.ui.MainUiState
import com.example.ui.components.BreathingHaloCanvas
import com.example.ui.components.CatchDropsGameDialog
import com.example.ui.components.MemoryLightGameDialog
import com.example.ui.components.PetDuelGameDialog
import com.example.ui.components.PetReactionBurst
import com.example.ui.components.TamagotchiCanvas
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.CoralWarmth
import com.example.ui.theme.DeepCosmos
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderCalm
import com.example.ui.theme.MintVital
import kotlinx.coroutines.delay

@Composable
fun SanctuaryScreen(
    state: MainUiState,
    onPetTapped: () -> Unit,
    onAddWater: () -> Unit,
    onAddSteps: () -> Unit,
    onCompleteBreathe: () -> Unit,
    onLogSleep: (Float) -> Unit,
    onRenamePet: (String) -> Unit,
    onApplySmartAction: (String) -> Unit = {},
    onPlayCatchDrops: (Int) -> Unit = {},
    onPlayMemory: (Int) -> Unit = {},
    onPlayDuel: (Boolean, Boolean) -> Unit = { _, _ -> },
    onOpenGamesHub: () -> Unit = {},
    onToggleMusic: () -> Unit = {},
    onNextTrack: () -> Unit = {},
    onToggleVoice: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val pet = state.pet
    val diagnosis = state.diagnosis
    var showBreatheDialog by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showCatchGame by remember { mutableStateOf(false) }
    var showMemoryGame by remember { mutableStateOf(false) }
    var showDuelGame by remember { mutableStateOf(false) }
    var interactiveMessage by remember { mutableStateOf<String?>(null) }
    var interactiveMessageColor by remember { mutableStateOf(AquaPulse) }

    val stageLabel = when (pet.stage) {
        PetStage.EGG -> stringResource(R.string.stage_egg)
        PetStage.SPROUT -> stringResource(R.string.stage_sprout)
        PetStage.GUARDIAN -> stringResource(R.string.stage_guardian)
        PetStage.ASTRO -> stringResource(R.string.stage_astro)
    }

    val moodLabel = when (pet.mood) {
        PetMood.RADIANT -> stringResource(R.string.mood_radiant)
        PetMood.HAPPY -> stringResource(R.string.mood_happy)
        PetMood.CALM -> stringResource(R.string.mood_calm)
        PetMood.THIRSTY -> stringResource(R.string.mood_thirsty)
        PetMood.TIRED -> stringResource(R.string.mood_tired)
        PetMood.NEEDS_CARE -> stringResource(R.string.mood_needs_care)
    }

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
            // 1. Tamagotchi Bioluminescent Sanctuary Habitat Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(385.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sanctuary_backdrop_1796940593976),
                        contentDescription = "Fondo del santuario de la mascota",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        DeepCosmos.copy(alpha = 0.72f),
                                        DeepCosmos.copy(alpha = 0.28f),
                                        DeepCosmos.copy(alpha = 0.90f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Status Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = pet.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                    IconButton(
                                        onClick = { showRenameDialog = true },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("rename_pet_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Renombrar mascota",
                                            tint = AquaPulse,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(
                                        R.string.sanctuary_level_fmt,
                                        pet.level,
                                        stageLabel
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AquaPulse
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "Racha",
                                            tint = AmberGlow,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.sanctuary_streak_fmt, pet.streakDays),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = AquaPulse.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "$moodLabel • Prep ${diagnosis.readinessScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AquaPulse,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Smart Contextual Thought Bubble or Interactive Feedback
                        Surface(
                            color = DeepCosmos.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    interactiveMessage?.let { AmberGlow.copy(alpha = 0.6f) } ?: AquaPulse.copy(alpha = 0.35f),
                                    RoundedCornerShape(18.dp)
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    if (interactiveMessage == null) {
                                        onApplySmartAction(diagnosis.suggestedActionLabel)
                                    } else {
                                        interactiveMessage = null
                                    }
                                }
                                .testTag("pet_smart_thought_bubble")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                androidx.compose.animation.AnimatedContent(
                                    targetState = interactiveMessage ?: diagnosis.petThought,
                                    label = "pet_thought_anim",
                                    modifier = Modifier.weight(1f)
                                ) { msg ->
                                    Text(
                                        text = if (interactiveMessage != null) "✨ $msg" else "“$msg”",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (interactiveMessage != null) interactiveMessageColor else Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = (interactiveMessage?.let { AmberGlow } ?: AquaPulse).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (interactiveMessage != null) "¡Gracias!" else diagnosis.suggestedActionLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = interactiveMessage?.let { AmberGlow } ?: AquaPulse,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Living Animated Pet
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            TamagotchiCanvas(
                                stage = pet.stage,
                                level = pet.level,
                                mood = pet.mood,
                                reactionBurst = state.reactionBurst,
                                reactionNonce = state.reactionNonce,
                                hapticsEnabled = state.watchPrefs.hapticsEnabled,
                                onPetTapped = onPetTapped,
                                isMusicPlaying = state.isMusicPlaying,
                                modifier = Modifier.size(195.dp)
                            )
                        }

                        // Bottom XP Bar & Tap Hint
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.sanctuary_tap_hint, pet.name),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = "${pet.xp}/${pet.xpForNextLevel} XP",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberGlow
                                )
                            }
                            val xpProgress by animateFloatAsState(
                                targetValue = (pet.xp.toFloat() / pet.xpForNextLevel.coerceAtLeast(1)).coerceIn(0f, 1f),
                                animationSpec = tween(500),
                                label = "xp_progress"
                            )
                            LinearProgressIndicator(
                                progress = { xpProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = AmberGlow,
                                trackColor = Color.White.copy(alpha = 0.16f)
                            )
                        }
                    }
                }
            }

            // 2. Quick Care Actions & Feeding/Toy Interactive Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CareActionTile(
                    label = stringResource(R.string.action_water),
                    subLabel = "${pet.waterTodayMl} ml",
                    icon = Icons.Rounded.WaterDrop,
                    accent = AquaPulse,
                    testTag = "care_water_button",
                    onClick = onAddWater,
                    modifier = Modifier.weight(1f)
                )
                CareActionTile(
                    label = stringResource(R.string.action_move),
                    subLabel = "${pet.stepsToday} p",
                    icon = Icons.Rounded.DirectionsWalk,
                    accent = MintVital,
                    testTag = "care_steps_button",
                    onClick = onAddSteps,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CareActionTile(
                    label = stringResource(R.string.action_breathe),
                    subLabel = "${pet.mindfulMinutesToday} min",
                    icon = Icons.Rounded.Air,
                    accent = LavenderCalm,
                    testTag = "care_breathe_button",
                    onClick = { showBreatheDialog = true },
                    modifier = Modifier.weight(1f)
                )
                CareActionTile(
                    label = stringResource(R.string.action_rest),
                    subLabel = "${String.format("%.1f", pet.sleepHours)} h",
                    icon = Icons.Rounded.Bedtime,
                    accent = AmberGlow,
                    testTag = "care_rest_button",
                    onClick = { showSleepDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            // Interactive Treat & Toy Bar
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InteractiveToyButton(
                        emoji = "🍓",
                        label = "Fruta",
                        accent = CoralWarmth,
                        testTag = "feed_fruit_btn",
                        onClick = {
                            onAddWater()
                            interactiveMessage = "¡A ${pet.name} le encantó la fruta jugosa! (+Afecto e Hidratación)"
                            interactiveMessageColor = CoralWarmth
                        }
                    )
                    InteractiveToyButton(
                        emoji = "⭐",
                        label = "Estrella",
                        accent = AmberGlow,
                        testTag = "feed_star_btn",
                        onClick = {
                            onAddSteps()
                            interactiveMessage = "¡${pet.name} atrapó la estrella estelar y brilla con energía!"
                            interactiveMessageColor = AmberGlow
                        }
                    )
                    InteractiveToyButton(
                        emoji = "🎾",
                        label = "Juguete",
                        accent = MintVital,
                        testTag = "play_toy_btn",
                        onClick = {
                            onCompleteBreathe()
                            interactiveMessage = "¡Jugaste a la pelota con ${pet.name}! Su calma y afecto aumentaron."
                            interactiveMessageColor = MintVital
                        }
                    )
                    InteractiveToyButton(
                        emoji = "🫧",
                        label = "Burbuja",
                        accent = AquaPulse,
                        testTag = "blow_bubbles_btn",
                        onClick = {
                            onAddWater()
                            interactiveMessage = "¡Burbujas mágicas! ${pet.name} da vueltas de felicidad."
                            interactiveMessageColor = AquaPulse
                        }
                    )
                }
            }

            // Lofi Music Player & Voice Assistant Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Música Lofi",
                                tint = AmberGlow,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = state.currentTrackTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (state.isMusicPlaying) "🎶 Lofi sonando • ${pet.name} canta y baila" else "Pausado • Música lofi relajante",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = onToggleMusic,
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(AmberGlow.copy(alpha = 0.2f), CircleShape)
                                    .testTag("toggle_music_btn")
                            ) {
                                Icon(
                                    imageVector = if (state.isMusicPlaying) Icons.Rounded.Air else Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Reproducir / Pausar",
                                    tint = AmberGlow,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = onNextTrack,
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(AquaPulse.copy(alpha = 0.2f), CircleShape)
                                    .testTag("next_track_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Siguiente pista",
                                    tint = AquaPulse,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onToggleVoice,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isListeningVoice) CoralWarmth else LavenderCalm
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("voice_assistant_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Psychology,
                                contentDescription = "Asistente Mochi",
                                tint = DeepCosmos
                            )
                            Text(
                                text = if (state.isListeningVoice) "Escuchando a Mochi... Di 'Mochi'" else "Hablar con Mochi (Reconocimiento por voz)",
                                color = DeepCosmos,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 3. Four Vital Wellness Rings Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatRingCard(
                    title = stringResource(R.string.stat_hydration),
                    percent = pet.hydration,
                    color = AquaPulse,
                    icon = Icons.Rounded.WaterDrop,
                    modifier = Modifier.weight(1f)
                )
                StatRingCard(
                    title = stringResource(R.string.stat_vitality),
                    percent = pet.vitality,
                    color = MintVital,
                    icon = Icons.Rounded.DirectionsWalk,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatRingCard(
                    title = stringResource(R.string.stat_calm),
                    percent = pet.calm,
                    color = LavenderCalm,
                    icon = Icons.Rounded.SelfImprovement,
                    modifier = Modifier.weight(1f)
                )
                StatRingCard(
                    title = stringResource(R.string.stat_affection),
                    percent = pet.affection,
                    color = CoralWarmth,
                    icon = Icons.Rounded.Favorite,
                    modifier = Modifier.weight(1f)
                )
            }

            // 4. Easy Interactive Mini-Games Section
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Juegos con tu mascota",
                            tint = AquaPulse,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Juega con ${pet.name} (+XP y cambios al subir)",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CareActionTile(
                            label = "Atrapa Gotas",
                            subLabel = "+XP • Agua",
                            icon = Icons.Rounded.WaterDrop,
                            accent = AquaPulse,
                            testTag = "game_catch_drops_btn",
                            onClick = { showCatchGame = true },
                            modifier = Modifier.weight(1f)
                        )
                        CareActionTile(
                            label = "Memoria Luz",
                            subLabel = "+XP • Calma",
                            icon = Icons.Rounded.Psychology,
                            accent = LavenderCalm,
                            testTag = "game_memory_btn",
                            onClick = { showMemoryGame = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    CareActionTile(
                        label = "Duelo Agua • Brote • Sol",
                        subLabel = "Partida rápida de 1 toque • +XP y Afecto",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = AmberGlow,
                        testTag = "game_duel_btn",
                        onClick = { showDuelGame = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = onOpenGamesHub,
                        colors = ButtonDefaults.buttonColors(containerColor = AquaPulse),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("open_games_hub_btn")
                    ) {
                        Text(
                            text = "Ver más juegos o crear los tuyos (${state.customGames.size})",
                            color = DeepCosmos,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 5. Evolution & Next Level Visual Unlock Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Evolución actual: ${pet.unlockedTraitLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AquaPulse
                    )
                    Text(
                        text = "Próximo cambio en Nivel ${pet.level + 1}: ${pet.nextLevelTraitLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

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

    if (showBreatheDialog) {
        BreathingExerciseDialog(
            onComplete = {
                showBreatheDialog = false
                onCompleteBreathe()
            },
            onDismiss = { showBreatheDialog = false }
        )
    }

    if (showSleepDialog) {
        QuickSleepDialog(
            currentHours = pet.sleepHours,
            onConfirm = { hrs ->
                showSleepDialog = false
                onLogSleep(hrs)
            },
            onDismiss = { showSleepDialog = false }
        )
    }

    if (showRenameDialog) {
        RenamePetDialog(
            currentName = pet.name,
            onConfirm = { newName ->
                showRenameDialog = false
                onRenamePet(newName)
            },
            onDismiss = { showRenameDialog = false }
        )
    }
}

@Composable
private fun CareActionTile(
    label: String,
    subLabel: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .testTag(testTag),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subLabel,
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun StatRingCard(
    title: String,
    percent: Int,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val animatedPercent by animateFloatAsState(
        targetValue = (percent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "stat_ring_$title"
    )
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(52.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 6.dp.toPx()
                    drawArc(
                        color = color.copy(alpha = 0.18f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedPercent,
                        useCenter = false,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$percent%",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun BreathingExerciseDialog(
    onComplete: () -> Unit,
    onDismiss: () -> Unit
) {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(100)
            tick = (tick + 1) % 120
        }
    }
    val phaseText = when {
        tick < 40 -> stringResource(R.string.breathe_inhale)
        tick < 70 -> stringResource(R.string.breathe_hold)
        else -> stringResource(R.string.breathe_exhale)
    }
    val phaseProgress = when {
        tick < 40 -> tick / 40f
        tick < 70 -> 1f
        else -> 1f - ((tick - 70) / 50f)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.breathe_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BreathingHaloCanvas(
                    phaseProgress = phaseProgress,
                    modifier = Modifier.size(180.dp)
                )
                Text(
                    text = phaseText,
                    style = MaterialTheme.typography.titleMedium,
                    color = AquaPulse
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onComplete,
                colors = ButtonDefaults.buttonColors(containerColor = LavenderCalm),
                modifier = Modifier.testTag("complete_breathing_button")
            ) {
                Text(stringResource(R.string.breathe_complete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.breathe_close))
            }
        }
    )
}

@Composable
private fun QuickSleepDialog(
    currentHours: Float,
    onConfirm: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var hours by remember { mutableFloatStateOf(currentHours) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar descanso") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Horas dormidas: ${String.format("%.1f", hours)} h",
                    fontFamily = JetBrainsMonoFamily,
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberGlow
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(6.0f, 7.5f, 8.5f).forEach { preset ->
                        OutlinedButton(
                            onClick = { hours = preset },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("${preset}h")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(hours) },
                modifier = Modifier.testTag("confirm_sleep_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun RenamePetDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nombre de tu mascota") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 18) name = it },
                singleLine = true,
                label = { Text("Nombre") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rename_pet_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                modifier = Modifier.testTag("confirm_rename_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
