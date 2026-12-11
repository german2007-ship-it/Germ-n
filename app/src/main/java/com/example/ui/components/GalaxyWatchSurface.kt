package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SmartDiagnosis
import com.example.data.SmartWellnessEngine
import com.example.data.local.PetStateEntity
import com.example.data.local.WatchFaceStyle
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.CoralWarmth
import com.example.ui.theme.DeepCosmos
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderCalm
import com.example.ui.theme.MintVital
import com.example.ui.theme.WatchOledBlack
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class WatchTileMode(val label: String) {
    PET("Mascota"),
    VITALS("Vitales"),
    BREATHE("Respira")
}

/**
 * Circular Wear OS / Galaxy Watch AMOLED experience with 3 interactive tiles:
 * Mascota, Vitales (Readiness & smart action), and Respira (guided wrist breathing).
 */
@Composable
fun GalaxyWatchSurface(
    pet: PetStateEntity,
    faceStyle: WatchFaceStyle,
    hapticsEnabled: Boolean,
    reactionBurst: PetReactionBurst,
    reactionNonce: Int,
    onPetTapped: () -> Unit,
    onQuickWater: () -> Unit,
    onQuickBreathe: () -> Unit,
    onQuickHeartPing: () -> Unit,
    modifier: Modifier = Modifier,
    diagnosis: SmartDiagnosis = SmartWellnessEngine.evaluate(pet, emptyList()),
    onSmartAction: (String) -> Unit = {},
    isStandaloneWatchDevice: Boolean = false
) {
    var timeString by remember { mutableStateOf(formatWatchClock()) }
    var tileMode by remember { mutableStateOf(WatchTileMode.PET) }

    LaunchedEffect(Unit) {
        while (true) {
            timeString = formatWatchClock()
            delay(15_000L)
        }
    }

    val hydrationAnim by animateFloatAsState(
        targetValue = (pet.hydration / 100f).coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "watch_hydration"
    )
    val stepsAnim by animateFloatAsState(
        targetValue = (pet.stepsToday.toFloat() / pet.stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "watch_steps"
    )
    val calmAnim by animateFloatAsState(
        targetValue = (pet.calm / 100f).coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "watch_calm"
    )
    val vitalityAnim by animateFloatAsState(
        targetValue = (pet.vitality / 100f).coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "watch_vitality"
    )

    val outerBezelModifier = if (isStandaloneWatchDevice) {
        modifier
            .fillMaxSize()
            .background(WatchOledBlack)
    } else {
        modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF283446), Color(0xFF101620))
                )
            )
            .padding(10.dp)
            .clip(CircleShape)
            .border(2.dp, Color(0xFF3E4E66), CircleShape)
            .background(WatchOledBlack)
    }

    Box(
        modifier = outerBezelModifier.testTag("galaxy_watch_dial"),
        contentAlignment = Alignment.Center
    ) {
        if (faceStyle == WatchFaceStyle.NEBULA) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AquaPulse.copy(alpha = 0.14f),
                            LavenderCalm.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
            }
        }

        // Four Curved Bezel Wellness Progress Arcs
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            val strokeWidth = if (faceStyle == WatchFaceStyle.MINIMAL) 5.dp.toPx() else 8.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)
            val trackAlpha = 0.18f

            drawArc(
                color = AquaPulse.copy(alpha = trackAlpha),
                startAngle = 195f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = AquaPulse,
                startAngle = 195f,
                sweepAngle = 60f * hydrationAnim,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = MintVital.copy(alpha = trackAlpha),
                startAngle = 285f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = MintVital,
                startAngle = 285f,
                sweepAngle = 60f * stepsAnim,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = LavenderCalm.copy(alpha = trackAlpha),
                startAngle = 105f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = LavenderCalm,
                startAngle = 105f,
                sweepAngle = 60f * calmAnim,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = CoralWarmth.copy(alpha = trackAlpha),
                startAngle = 15f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = CoralWarmth,
                startAngle = 15f,
                sweepAngle = 60f * vitalityAnim,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Clock + Tile Switcher Pill
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeString,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color.White
                )
                Surface(
                    color = Color(0xFF15253A),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            val entries = WatchTileMode.entries
                            tileMode = entries[(tileMode.ordinal + 1) % entries.size]
                        }
                        .testTag("watch_tile_cycle_pill")
                ) {
                    Text(
                        text = "${tileMode.label} • Prep ${diagnosis.readinessScore}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AquaPulse,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            // Tile Body
            AnimatedContent(
                targetState = tileMode,
                label = "watch_tile_transition",
                modifier = Modifier.weight(1f)
            ) { mode ->
                when (mode) {
                    WatchTileMode.PET -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            TamagotchiCanvas(
                                stage = pet.stage,
                                level = pet.level,
                                mood = pet.mood,
                                reactionBurst = reactionBurst,
                                reactionNonce = reactionNonce,
                                hapticsEnabled = hapticsEnabled,
                                onPetTapped = onPetTapped,
                                compactWatchMode = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )

                            if (faceStyle == WatchFaceStyle.VITAL) {
                                Surface(
                                    color = Color(0xFF132236),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = "Pulso",
                                            tint = CoralWarmth,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${pet.lastHeartRateBpm} BPM • ${pet.stepsToday}p",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 10.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                WatchQuickActionCircle(
                                    icon = Icons.Rounded.WaterDrop,
                                    tint = AquaPulse,
                                    contentDescription = "Dar agua desde reloj",
                                    testTag = "watch_quick_water_btn",
                                    onClick = onQuickWater
                                )
                                WatchQuickActionCircle(
                                    icon = Icons.Rounded.Air,
                                    tint = LavenderCalm,
                                    contentDescription = "Respirar desde reloj",
                                    testTag = "watch_quick_breathe_btn",
                                    onClick = { tileMode = WatchTileMode.BREATHE }
                                )
                                WatchQuickActionCircle(
                                    icon = Icons.Rounded.Favorite,
                                    tint = CoralWarmth,
                                    contentDescription = "Registrar pulso desde reloj",
                                    testTag = "watch_quick_heart_btn",
                                    onClick = onQuickHeartPing
                                )
                            }
                        }
                    }

                    WatchTileMode.VITALS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                WatchMetricBadge("Agua", "${pet.hydration}%", AquaPulse)
                                WatchMetricBadge("Pasos", "${pet.stepsToday}", MintVital)
                                WatchMetricBadge("Pulso", "${pet.lastHeartRateBpm}", CoralWarmth)
                            }
                            Text(
                                text = diagnosis.petThought,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                            Button(
                                onClick = { onSmartAction(diagnosis.suggestedActionLabel) },
                                colors = ButtonDefaults.buttonColors(containerColor = AquaPulse),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("watch_smart_action_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = DeepCosmos,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = diagnosis.suggestedActionLabel,
                                    color = DeepCosmos,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    WatchTileMode.BREATHE -> {
                        WatchBreathingTile(
                            onComplete = {
                                onQuickBreathe()
                                tileMode = WatchTileMode.PET
                            }
                        )
                    }
                }
            }

            // Tile Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WatchTileMode.entries.forEach { mode ->
                    Box(
                        modifier = Modifier
                            .size(if (mode == tileMode) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (mode == tileMode) AquaPulse else Color(0xFF394B63))
                    )
                }
            }
        }
    }
}

@Composable
private fun WatchMetricBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = color
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.72f)
        )
    }
}

@Composable
private fun WatchBreathingTile(onComplete: () -> Unit) {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(100)
            tick = (tick + 1) % 100
        }
    }
    val phaseText = when {
        tick < 40 -> "Inhala"
        tick < 60 -> "Sostén"
        else -> "Exhala"
    }
    val progress = when {
        tick < 40 -> tick / 40f
        tick < 60 -> 1f
        else -> 1f - ((tick - 60) / 40f)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Box(contentAlignment = Alignment.Center) {
            BreathingHaloCanvas(
                phaseProgress = progress,
                modifier = Modifier.size(106.dp)
            )
            Text(
                text = phaseText,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
        Surface(
            color = LavenderCalm,
            shape = CircleShape,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onComplete)
                .testTag("watch_breathe_done_btn")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completar respiración en reloj",
                    tint = DeepCosmos
                )
            }
        }
    }
}

@Composable
private fun WatchQuickActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = tint.copy(alpha = 0.18f),
        shape = CircleShape
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun formatWatchClock(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
