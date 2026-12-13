package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.CustomGameEntity
import com.example.data.local.CustomGameType
import com.example.data.local.GameAccentTheme
import com.example.data.local.GameSpeed
import com.example.data.local.TriviaQuestion
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.CoralWarmth
import com.example.ui.theme.DeepCosmos
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderCalm
import com.example.ui.theme.MintVital
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

fun GameAccentTheme.toComposeColor(): Color = when (this) {
    GameAccentTheme.AQUA -> AquaPulse
    GameAccentTheme.MINT -> MintVital
    GameAccentTheme.AMBER -> AmberGlow
    GameAccentTheme.CORAL -> CoralWarmth
    GameAccentTheme.LAVENDER -> LavenderCalm
}

private data class TapTargetOrb(
    val id: Int,
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val isGolden: Boolean,
    var lifeMs: Int,
    val maxLifeMs: Int
)

@Composable
fun TapBlitzGameDialog(
    petName: String,
    title: String = "Estrella Veloz",
    targetLabel: String = "Estrellas",
    accentColor: Color = AmberGlow,
    speedMultiplier: Float = 1.0f,
    durationSeconds: Int = 15,
    onFinish: (score: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val totalMs = durationSeconds.coerceIn(8, 30) * 1000
    var score by remember { mutableIntStateOf(0) }
    var timeLeftMs by remember { mutableIntStateOf(totalMs) }
    var finished by remember { mutableStateOf(false) }
    val targets = remember { mutableStateListOf<TapTargetOrb>() }
    var nextId by remember { mutableIntStateOf(1) }
    var frameTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(finished) {
        if (finished) return@LaunchedEffect
        var spawnAccum = 400
        val spawnEveryMs = (620 / speedMultiplier.coerceIn(0.6f, 1.5f)).toInt()
        val orbLifeMs = (1650 / speedMultiplier.coerceIn(0.6f, 1.5f)).toInt()

        while (timeLeftMs > 0) {
            delay(32L)
            timeLeftMs = (timeLeftMs - 32).coerceAtLeast(0)
            spawnAccum += 32

            if (spawnAccum >= spawnEveryMs && targets.size < 4) {
                spawnAccum = 0
                targets.add(
                    TapTargetOrb(
                        id = nextId++,
                        xFraction = Random.nextFloat() * 0.72f + 0.14f,
                        yFraction = Random.nextFloat() * 0.70f + 0.15f,
                        radiusDp = if (Random.nextFloat() < 0.25f) 20f else 25f,
                        isGolden = Random.nextFloat() < 0.28f,
                        lifeMs = orbLifeMs,
                        maxLifeMs = orbLifeMs
                    )
                )
            }

            val it = targets.listIterator()
            while (it.hasNext()) {
                val orb = it.next()
                orb.lifeMs -= 32
                if (orb.lifeMs <= 0) {
                    it.remove()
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
                        text = "Toca rápido los orbes ($targetLabel) para $petName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(DeepCosmos)
                            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                            .pointerInput(Unit) {
                                detectTapGestures { tap ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val hitIdx = targets.indexOfLast { orb ->
                                        val cx = orb.xFraction * w
                                        val cy = orb.yFraction * h
                                        val hitRadius = (orb.radiusDp + 16f) * density
                                        hypot(tap.x - cx, tap.y - cy) <= hitRadius
                                    }
                                    if (hitIdx >= 0) {
                                        val hit = targets.removeAt(hitIdx)
                                        score += if (hit.isGolden) 20 else 10
                                        haptic.performHapticFeedback(
                                            if (hit.isGolden) HapticFeedbackType.LongPress
                                            else HapticFeedbackType.TextHandleMove
                                        )
                                    }
                                }
                            }
                            .testTag("tap_blitz_arena")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val signal = frameTick
                            if (signal >= 0) {
                                targets.forEach { orb ->
                                    val cx = orb.xFraction * size.width
                                    val cy = orb.yFraction * size.height
                                    val lifeFrac = (orb.lifeMs / orb.maxLifeMs.toFloat()).coerceIn(0f, 1f)
                                    val r = orb.radiusDp.dp.toPx() * (0.75f + 0.25f * lifeFrac)
                                    val color = if (orb.isGolden) AmberGlow else accentColor

                                    drawCircle(
                                        color = color.copy(alpha = 0.22f * lifeFrac),
                                        radius = r * 1.45f,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = color,
                                        radius = r,
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.7f),
                                        radius = r * 0.35f,
                                        center = Offset(cx - r * 0.22f, cy - r * 0.22f)
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.45f * lifeFrac),
                                        radius = r * 1.18f,
                                        center = Offset(cx, cy),
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "¡Genial! Lograste $score pts en $title para animar a $petName.",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onFinish(score) },
                modifier = Modifier.testTag("tap_blitz_finish_btn")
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
fun CustomTriviaGameDialog(
    petName: String,
    title: String,
    questions: List<TriviaQuestion>,
    accentColor: Color,
    onFinish: (score: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val safeQuestions = remember(questions) {
        questions.ifEmpty {
            listOf(
                TriviaQuestion(
                    prompt = "¿Qué ayuda más a mantener hidratado a $petName?",
                    options = listOf("Beber agua constante", "Olvidar el descanso"),
                    correctIndex = 0
                )
            )
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }
    val currentQuestion = safeQuestions[currentIndex.coerceIn(0, safeQuestions.lastIndex)]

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
                    text = "${currentIndex + 1}/${safeQuestions.size}",
                    fontFamily = JetBrainsMonoFamily,
                    color = accentColor,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!finished) {
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1) / safeQuestions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = accentColor
                    )

                    Text(
                        text = currentQuestion.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    currentQuestion.options.forEachIndexed { idx, option ->
                        val isPicked = selectedOption == idx
                        val isCorrect = idx == currentQuestion.correctIndex
                        val borderColor = when {
                            selectedOption < 0 -> accentColor.copy(alpha = 0.35f)
                            isCorrect -> MintVital
                            isPicked -> CoralWarmth
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        }
                        val fillColor = when {
                            selectedOption < 0 -> MaterialTheme.colorScheme.surfaceVariant
                            isCorrect -> MintVital.copy(alpha = 0.2f)
                            isPicked -> CoralWarmth.copy(alpha = 0.2f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val scale by animateFloatAsState(
                            targetValue = if (isPicked) 0.98f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "trivia_opt_$idx"
                        )

                        Surface(
                            color = fillColor,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(scale)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                                .clickable(enabled = selectedOption < 0) {
                                    selectedOption = idx
                                    if (idx == currentQuestion.correctIndex) {
                                        correctCount += 1
                                    }
                                }
                                .testTag("trivia_option_$idx")
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }

                    if (selectedOption >= 0) {
                        val right = selectedOption == currentQuestion.correctIndex
                        Text(
                            text = if (right) "¡Correcto! $petName aplaude." else "Casi, la respuesta correcta era: ${currentQuestion.options[currentQuestion.correctIndex]}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (right) MintVital else AmberGlow
                        )
                    }
                } else {
                    val finalScore = correctCount * 25 + 15
                    Text(
                        text = "¡Completaste $title! Acertaste $correctCount de ${safeQuestions.size} preguntas ($finalScore pts para $petName).",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            if (!finished) {
                Button(
                    onClick = {
                        if (currentIndex + 1 >= safeQuestions.size) {
                            finished = true
                        } else {
                            currentIndex += 1
                            selectedOption = -1
                        }
                    },
                    enabled = selectedOption >= 0,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.testTag("trivia_next_btn")
                ) {
                    Text(
                        text = if (currentIndex + 1 >= safeQuestions.size) "Ver resultado" else "Siguiente",
                        color = DeepCosmos
                    )
                }
            } else {
                val finalScore = correctCount * 25 + 15
                Button(
                    onClick = { onFinish(finalScore) },
                    modifier = Modifier.testTag("trivia_claim_btn")
                ) {
                    Text("Cobrar XP")
                }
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
fun LaunchCustomGameDialog(
    petName: String,
    game: CustomGameEntity,
    onFinish: (score: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = game.parsedTheme.toComposeColor()
    val speed = game.parsedSpeed

    when (game.parsedType) {
        CustomGameType.CATCH -> CatchDropsGameDialog(
            petName = petName,
            title = game.title,
            tokenLabel = game.targetTokenLabel.ifBlank { "Estrellas" },
            accentColor = accent,
            speedMultiplier = speed.multiplier,
            durationSeconds = game.durationSeconds,
            onFinish = onFinish,
            onDismiss = onDismiss
        )

        CustomGameType.TAP_BLITZ -> TapBlitzGameDialog(
            petName = petName,
            title = game.title,
            targetLabel = game.targetTokenLabel.ifBlank { "Orbes" },
            accentColor = accent,
            speedMultiplier = speed.multiplier,
            durationSeconds = game.durationSeconds,
            onFinish = onFinish,
            onDismiss = onDismiss
        )

        CustomGameType.MEMORY -> {
            val delayMs = when (speed) {
                GameSpeed.EASY -> 600L
                GameSpeed.NORMAL -> 460L
                GameSpeed.FAST -> 320L
            }
            MemoryLightGameDialog(
                petName = petName,
                title = game.title,
                totalRounds = game.roundsCount,
                stepDelayMs = delayMs,
                accentColor = accent,
                onFinish = { rounds -> onFinish(rounds * 25) },
                onDismiss = onDismiss
            )
        }

        CustomGameType.TRIVIA -> CustomTriviaGameDialog(
            petName = petName,
            title = game.title,
            questions = game.parsedTrivia,
            accentColor = accent,
            onFinish = onFinish,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun BreathingHaloCanvas(
    phaseProgress: Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = (minDim * 0.3f) + (phaseProgress * minDim * 0.15f)
            drawCircle(
                color = LavenderCalm.copy(alpha = 0.25f),
                radius = radius * 1.2f,
                center = center
            )
            drawCircle(
                color = AquaPulse.copy(alpha = 0.5f),
                radius = radius,
                center = center
            )
        }
    }
}

