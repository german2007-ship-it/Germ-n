package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.CoralWarmth
import com.example.ui.theme.DeepCosmos
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderCalm
import com.example.ui.theme.MintVital
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private data class FallingToken(
    val id: Int,
    val xFraction: Float,
    var yFraction: Float,
    val speed: Float,
    val kind: TokenKind
)

private enum class TokenKind {
    DROP,
    STAR,
    CLOUD
}

@Composable
fun CatchDropsGameDialog(
    petName: String,
    title: String = "Atrapa Gotas",
    tokenLabel: String = "Gotas",
    accentColor: Color = AquaPulse,
    speedMultiplier: Float = 1.0f,
    durationSeconds: Int = 16,
    onFinish: (score: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val totalMs = (durationSeconds.coerceIn(8, 30)) * 1000
    var playerX by remember { mutableFloatStateOf(0.5f) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeftMs by remember { mutableIntStateOf(totalMs) }
    var finished by remember { mutableStateOf(false) }
    val tokens = remember { mutableStateListOf<FallingToken>() }
    var nextId by remember { mutableIntStateOf(1) }
    var frameTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(finished) {
        if (finished) return@LaunchedEffect
        var spawnAccum = 0
        val spawnIntervalMs = (520 / speedMultiplier.coerceIn(0.6f, 1.6f)).toInt()
        while (timeLeftMs > 0) {
            delay(32L)
            timeLeftMs = (timeLeftMs - 32).coerceAtLeast(0)
            spawnAccum += 32

            if (spawnAccum >= spawnIntervalMs) {
                spawnAccum = 0
                val roll = Random.nextFloat()
                val kind = when {
                    roll < 0.65f -> TokenKind.DROP
                    roll < 0.85f -> TokenKind.STAR
                    else -> TokenKind.CLOUD
                }
                tokens.add(
                    FallingToken(
                        id = nextId++,
                        xFraction = Random.nextFloat() * 0.82f + 0.09f,
                        yFraction = -0.05f,
                        speed = (0.011f + Random.nextFloat() * 0.006f) * speedMultiplier,
                        kind = kind
                    )
                )
            }

            val iterator = tokens.listIterator()
            while (iterator.hasNext()) {
                val t = iterator.next()
                val newY = t.yFraction + t.speed
                t.yFraction = newY
                if (newY in 0.78f..0.92f && abs(t.xFraction - playerX) < 0.14f) {
                    when (t.kind) {
                        TokenKind.DROP -> {
                            score += 10
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        TokenKind.STAR -> {
                            score += 20
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        TokenKind.CLOUD -> {
                            score = (score - 5).coerceAtLeast(0)
                        }
                    }
                    iterator.remove()
                } else if (newY > 1.05f) {
                    iterator.remove()
                }
            }
            frameTick++
        }
        finished = true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title)
                Text(
                    text = "$score pts",
                    fontFamily = JetBrainsMonoFamily,
                    color = accentColor,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!finished) {
                    LinearProgressIndicator(
                        progress = { timeLeftMs / totalMs.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accentColor
                    )
                    Text(
                        text = "Atrapa $tokenLabel con $petName (desliza o usa flechas)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(DeepCosmos)
                            .border(1.dp, AquaPulse.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    playerX = (playerX + dragAmount / size.width).coerceIn(0.1f, 0.9f)
                                }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { tap ->
                                    playerX = (tap.x / size.width).coerceIn(0.1f, 0.9f)
                                }
                            }
                            .testTag("catch_game_arena")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Read frameTick so Canvas redraws smoothly every tick
                            val tickSignal = frameTick
                            if (tickSignal >= 0) {
                                tokens.forEach { token ->
                                    val cx = token.xFraction * size.width
                                    val cy = token.yFraction * size.height
                                    when (token.kind) {
                                        TokenKind.DROP -> {
                                            drawCircle(
                                                color = accentColor,
                                                radius = 14.dp.toPx() * 0.6f,
                                                center = Offset(cx, cy)
                                            )
                                            drawCircle(
                                                color = Color.White.copy(alpha = 0.6f),
                                                radius = 4.dp.toPx(),
                                                center = Offset(cx - 3.dp.toPx(), cy - 3.dp.toPx())
                                            )
                                        }
                                        TokenKind.STAR -> {
                                            drawCircle(
                                                color = AmberGlow,
                                                radius = 10.dp.toPx(),
                                                center = Offset(cx, cy)
                                            )
                                        }
                                        TokenKind.CLOUD -> {
                                            drawRoundRect(
                                                color = LavenderCalm.copy(alpha = 0.7f),
                                                topLeft = Offset(cx - 14.dp.toPx(), cy - 8.dp.toPx()),
                                                size = Size(28.dp.toPx(), 16.dp.toPx()),
                                                cornerRadius = CornerRadius(10.dp.toPx())
                                            )
                                        }
                                    }
                                }

                                // Player Mochi Paddle
                                val px = playerX * size.width
                                val py = size.height * 0.85f
                                drawRoundRect(
                                    color = MintVital,
                                    topLeft = Offset(px - 28.dp.toPx(), py - 14.dp.toPx()),
                                    size = Size(56.dp.toPx(), 28.dp.toPx()),
                                    cornerRadius = CornerRadius(16.dp.toPx())
                                )
                                drawCircle(
                                    color = DeepCosmos,
                                    radius = 3.5.dp.toPx(),
                                    center = Offset(px - 10.dp.toPx(), py - 2.dp.toPx())
                                )
                                drawCircle(
                                    color = DeepCosmos,
                                    radius = 3.5.dp.toPx(),
                                    center = Offset(px + 10.dp.toPx(), py - 2.dp.toPx())
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(
                            onClick = { playerX = (playerX - 0.14f).coerceIn(0.1f, 0.9f) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AquaPulse.copy(alpha = 0.16f))
                                .testTag("catch_move_left_btn")
                        ) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Mover izquierda", tint = AquaPulse)
                        }
                        IconButton(
                            onClick = { playerX = (playerX + 0.14f).coerceIn(0.1f, 0.9f) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AquaPulse.copy(alpha = 0.16f))
                                .testTag("catch_move_right_btn")
                        ) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Mover derecha", tint = AquaPulse)
                        }
                    }
                } else {
                    Text(
                        text = "¡Buen trabajo! $petName atrapó $score pts de hidratación luminosa.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onFinish(score) },
                modifier = Modifier.testTag("catch_finish_btn")
            ) {
                Text(if (finished) "Reclamar premio" else "Terminar y cobrar")
            }
        },
        dismissButton = {
            if (!finished) {
                TextButton(onClick = onDismiss) { Text("Salir") }
            }
        }
    )
}

@Composable
fun MemoryLightGameDialog(
    petName: String,
    title: String = "Memoria de Luz",
    totalRounds: Int = 3,
    stepDelayMs: Long = 460L,
    accentColor: Color = AquaPulse,
    onFinish: (roundsCleared: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val padColors = listOf(AquaPulse, CoralWarmth, AmberGlow, LavenderCalm)
    val padNames = listOf("Aqua", "Coral", "Sol", "Calma")
    val targetRounds = totalRounds.coerceIn(2, 5)

    var round by remember { mutableIntStateOf(1) }
    var sequence by remember { mutableStateOf(listOf(0, 2)) }
    var playerIndex by remember { mutableIntStateOf(0) }
    var isShowingSequence by remember { mutableStateOf(true) }
    var activePad by remember { mutableIntStateOf(-1) }
    var statusText by remember { mutableStateOf("Observa la secuencia de luz…") }
    var completedAll by remember { mutableStateOf(false) }

    LaunchedEffect(round, isShowingSequence) {
        if (!isShowingSequence || completedAll) return@LaunchedEffect
        statusText = "Ronda $round/$targetRounds • Observa a $petName…"
        delay(420)
        for (pad in sequence) {
            activePad = pad
            delay(stepDelayMs)
            activePad = -1
            delay(180)
        }
        isShowingSequence = false
        playerIndex = 0
        statusText = "¡Tu turno! Toca los colores en orden"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentColor,
                    textAlign = TextAlign.Center
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (row in 0..1) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (col in 0..1) {
                                val index = row * 2 + col
                                val isLit = activePad == index
                                val color by animateColorAsState(
                                    targetValue = if (isLit) padColors[index] else padColors[index].copy(alpha = 0.25f),
                                    animationSpec = tween(180),
                                    label = "pad_$index"
                                )
                                val scale by animateFloatAsState(
                                    targetValue = if (isLit) 1.08f else 1f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                    label = "pad_scale_$index"
                                )
                                Surface(
                                    color = color,
                                    shape = RoundedCornerShape(22.dp),
                                    modifier = Modifier
                                        .size(88.dp)
                                        .scale(scale)
                                        .clip(RoundedCornerShape(22.dp))
                                        .border(2.dp, padColors[index], RoundedCornerShape(22.dp))
                                        .clickable(enabled = !isShowingSequence && !completedAll) {
                                            if (sequence[playerIndex] == index) {
                                                playerIndex += 1
                                                if (playerIndex >= sequence.size) {
                                                    if (round >= targetRounds) {
                                                        completedAll = true
                                                        statusText = "¡Perfecto! Completaste las $targetRounds rondas."
                                                    } else {
                                                        round += 1
                                                        sequence = sequence + Random.nextInt(4)
                                                        isShowingSequence = true
                                                    }
                                                }
                                            } else {
                                                statusText = "Casi… ¡mira otra vez!"
                                                isShowingSequence = true
                                            }
                                        }
                                        .testTag("memory_pad_$index")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = padNames[index],
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isLit) DeepCosmos else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onFinish(if (completedAll) targetRounds else (round - 1).coerceAtLeast(1)) },
                enabled = completedAll || round > 1,
                modifier = Modifier.testTag("memory_finish_btn")
            ) {
                Text("Cobrar XP")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Salir") }
        }
    )
}

private enum class DuelElement(val label: String, val color: Color) {
    WATER("Agua", AquaPulse),
    SPROUT("Brote", MintVital),
    SUN("Sol", AmberGlow)
}

@Composable
fun PetDuelGameDialog(
    petName: String,
    onResult: (won: Boolean, tie: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var playerPick by remember { mutableStateOf<DuelElement?>(null) }
    var petPick by remember { mutableStateOf<DuelElement?>(null) }
    var outcomeText by remember { mutableStateOf("Elige un elemento para jugar con $petName") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Duelo Agua • Brote • Sol") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = outcomeText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DuelElement.entries.forEach { elem ->
                        val icon = when (elem) {
                            DuelElement.WATER -> Icons.Rounded.WaterDrop
                            DuelElement.SPROUT -> Icons.Rounded.Eco
                            DuelElement.SUN -> Icons.Rounded.WbSunny
                        }
                        val selected = playerPick == elem
                        Surface(
                            color = if (selected) elem.color.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = elem.color.copy(alpha = if (selected) 1f else 0.35f),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    val aiPick = DuelElement.entries.random()
                                    playerPick = elem
                                    petPick = aiPick
                                    val win = (elem == DuelElement.WATER && aiPick == DuelElement.SUN) ||
                                        (elem == DuelElement.SUN && aiPick == DuelElement.SPROUT) ||
                                        (elem == DuelElement.SPROUT && aiPick == DuelElement.WATER)
                                    val tie = elem == aiPick
                                    outcomeText = when {
                                        win -> "¡Ganaste! ${elem.label} vence a ${aiPick.label}. $petName celebra feliz."
                                        tie -> "¡Empate con ${aiPick.label}! Ambos brillan juntos."
                                        else -> "$petName eligió ${aiPick.label}. ¡Buena partida!"
                                    }
                                    onResult(win, tie)
                                }
                                .testTag("duel_pick_${elem.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = elem.label,
                                    tint = elem.color,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = elem.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                if (petPick != null) {
                    Text(
                        text = "$petName eligió: ${petPick!!.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = petPick!!.color
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = AquaPulse)
            ) {
                Text("Listo", color = DeepCosmos)
            }
        }
    )
}
