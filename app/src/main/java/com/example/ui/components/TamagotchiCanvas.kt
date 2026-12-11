package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.local.PetMood
import com.example.data.local.PetStage
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.CoralWarmth
import com.example.ui.theme.LavenderCalm
import com.example.ui.theme.MintVital
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class PetReactionBurst {
    NONE,
    HEART,
    WATER,
    SPARKLE,
    ZEN
}

@Composable
fun TamagotchiCanvas(
    stage: PetStage,
    mood: PetMood,
    reactionBurst: PetReactionBurst,
    reactionNonce: Int,
    hapticsEnabled: Boolean,
    onPetTapped: () -> Unit,
    modifier: Modifier = Modifier,
    level: Int = stage.minLevel,
    compactWatchMode: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val infiniteTransition = rememberInfiniteTransition(label = "tamagotchi_idle")

    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_phase"
    )

    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    val antennaSway by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "antenna_sway"
    )

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(3200)
            isBlinking = true
            delay(130)
            isBlinking = false
        }
    }

    val bounceScale = remember { Animatable(1f) }
    val tiltDeg = remember { Animatable(0f) }
    val particleProgress = remember { Animatable(0f) }
    var lookOffsetX by remember { mutableFloatStateOf(0f) }
    var lookOffsetY by remember { mutableFloatStateOf(0f) }
    var activeBurst by remember { mutableStateOf(PetReactionBurst.NONE) }

    LaunchedEffect(reactionNonce) {
        if (reactionNonce > 0 && reactionBurst != PetReactionBurst.NONE) {
            activeBurst = reactionBurst
            launch {
                bounceScale.snapTo(1.16f)
                bounceScale.animateTo(
                    1f,
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                particleProgress.snapTo(0f)
                particleProgress.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
                activeBurst = PetReactionBurst.NONE
            }
        }
    }

    val targetAuraColor = when (mood) {
        PetMood.RADIANT -> AquaPulse
        PetMood.HAPPY -> MintVital
        PetMood.CALM -> LavenderCalm
        PetMood.THIRSTY -> CoralWarmth
        PetMood.TIRED -> AmberGlow
        PetMood.NEEDS_CARE -> CoralWarmth
    }

    val targetBodyTop = when (mood) {
        PetMood.RADIANT -> Color(0xFF3BF5D6)
        PetMood.HAPPY -> Color(0xFF4BE8B5)
        PetMood.CALM -> Color(0xFFB4A3FF)
        PetMood.THIRSTY -> Color(0xFFFF967A)
        PetMood.TIRED -> Color(0xFFFFD16B)
        PetMood.NEEDS_CARE -> Color(0xFFFF8A7A)
    }

    val targetBodyBottom = when (mood) {
        PetMood.RADIANT -> Color(0xFF0B8A8E)
        PetMood.HAPPY -> Color(0xFF147D72)
        PetMood.CALM -> Color(0xFF5340B5)
        PetMood.THIRSTY -> Color(0xFFB8422C)
        PetMood.TIRED -> Color(0xFFB8741E)
        PetMood.NEEDS_CARE -> Color(0xFF9C3449)
    }

    val auraColor by androidx.compose.animation.animateColorAsState(
        targetValue = targetAuraColor,
        animationSpec = tween(700),
        label = "aura_color"
    )
    val bodyGradientTop by androidx.compose.animation.animateColorAsState(
        targetValue = targetBodyTop,
        animationSpec = tween(700),
        label = "body_top"
    )
    val bodyGradientBottom by androidx.compose.animation.animateColorAsState(
        targetValue = targetBodyBottom,
        animationSpec = tween(700),
        label = "body_bottom"
    )

    Box(
        modifier = modifier
            .testTag("tamagotchi_pet_canvas")
            .semantics {
                contentDescription = "Mascota interactiva VitalPet en estado ${mood.name}"
            }
            .pointerInput(hapticsEnabled) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        lookOffsetX = ((tapOffset.x - cx) / (size.width / 2f)).coerceIn(-1f, 1f)
                        lookOffsetY = ((tapOffset.y - cy) / (size.height / 2f)).coerceIn(-1f, 1f)
                        if (hapticsEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onPetTapped()
                        scope.launch {
                            bounceScale.snapTo(0.88f)
                            bounceScale.animateTo(
                                1f,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        scope.launch {
                            tiltDeg.snapTo(if (tapOffset.x < cx) -8f else 8f)
                            tiltDeg.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        lookOffsetX = 0f
                        lookOffsetY = 0f
                        scope.launch {
                            tiltDeg.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        }
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    lookOffsetX = ((change.position.x - cx) / (size.width / 2f)).coerceIn(-1f, 1f)
                    lookOffsetY = ((change.position.y - cy) / (size.height / 2f)).coerceIn(-1f, 1f)
                    scope.launch {
                        tiltDeg.snapTo((dragAmount.x * 0.45f).coerceIn(-12f, 12f))
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val bobY = (breathPhase - 0.5f) * minDim * 0.045f
            val petCenter = Offset(center.x, center.y + bobY)

            // 1. Bioluminescent Sanctuary Floor Shadow & Aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        auraColor.copy(alpha = 0.28f + breathPhase * 0.12f),
                        auraColor.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = petCenter,
                    radius = minDim * 0.48f
                ),
                radius = minDim * 0.48f,
                center = petCenter
            )

            if (!compactWatchMode) {
                drawOval(
                    color = Color.Black.copy(alpha = 0.35f),
                    topLeft = Offset(
                        center.x - minDim * (0.23f - breathPhase * 0.02f),
                        center.y + minDim * 0.31f
                    ),
                    size = Size(
                        minDim * (0.46f - breathPhase * 0.04f),
                        minDim * 0.075f
                    )
                )
            }

            // 2. Orbiting Firefly Particles
            val orbCount = when (stage) {
                PetStage.EGG -> 2
                PetStage.SPROUT -> 3
                PetStage.GUARDIAN -> 4
                PetStage.ASTRO -> 6
            }
            for (i in 0 until orbCount) {
                val angleRad = ((orbitAngle + i * (360f / orbCount)) * PI / 180.0).toFloat()
                val rx = minDim * (0.37f + (i % 2) * 0.05f)
                val ry = minDim * 0.22f
                val ox = petCenter.x + cos(angleRad) * rx
                val oy = petCenter.y + sin(angleRad) * ry
                drawCircle(
                    color = if (i % 2 == 0) auraColor.copy(alpha = 0.75f) else AmberGlow.copy(alpha = 0.75f),
                    radius = minDim * (0.015f + (i % 2) * 0.006f),
                    center = Offset(ox, oy)
                )
            }

            // 2b. Level 8+ Orbital Cosmic Ring behind/around pet
            if (level >= 8) {
                rotate(degrees = -18f, pivot = petCenter) {
                    drawArc(
                        color = AmberGlow.copy(alpha = 0.55f),
                        startAngle = 170f,
                        sweepAngle = 200f,
                        useCenter = false,
                        topLeft = Offset(petCenter.x - minDim * 0.40f, petCenter.y - minDim * 0.12f),
                        size = Size(minDim * 0.80f, minDim * 0.24f),
                        style = Stroke(width = minDim * 0.016f, cap = StrokeCap.Round)
                    )
                }
            }

            // 3. Pet Body with Squash & Stretch + Tilt
            val sx = bounceScale.value * (1f + (1f - breathPhase) * 0.03f)
            val sy = bounceScale.value * (0.97f + breathPhase * 0.045f)

            rotate(degrees = tiltDeg.value, pivot = petCenter) {
                scale(scaleX = sx, scaleY = sy, pivot = petCenter) {
                    drawTamagotchiBody(
                        stage = stage,
                        level = level,
                        mood = mood,
                        center = petCenter,
                        radius = minDim * 0.27f,
                        bodyTop = bodyGradientTop,
                        bodyBottom = bodyGradientBottom,
                        auraColor = auraColor,
                        antennaSway = antennaSway,
                        isBlinking = isBlinking,
                        lookX = lookOffsetX,
                        lookY = lookOffsetY
                    )
                }
            }

            // Front half of Level 8+ Orbital Cosmic Ring
            if (level >= 8) {
                rotate(degrees = -18f, pivot = petCenter) {
                    drawArc(
                        color = AquaPulse.copy(alpha = 0.72f),
                        startAngle = 10f,
                        sweepAngle = 160f,
                        useCenter = false,
                        topLeft = Offset(petCenter.x - minDim * 0.40f, petCenter.y - minDim * 0.12f),
                        size = Size(minDim * 0.80f, minDim * 0.24f),
                        style = Stroke(width = minDim * 0.016f, cap = StrokeCap.Round)
                    )
                }
            }

            // 4. Reaction Particle Burst
            if (activeBurst != PetReactionBurst.NONE && particleProgress.value < 0.99f) {
                drawReactionParticles(
                    burst = activeBurst,
                    progress = particleProgress.value,
                    center = petCenter,
                    radius = minDim * 0.34f
                )
            }
        }
    }
}

private fun DrawScope.drawTamagotchiBody(
    stage: PetStage,
    level: Int,
    mood: PetMood,
    center: Offset,
    radius: Float,
    bodyTop: Color,
    bodyBottom: Color,
    auraColor: Color,
    antennaSway: Float,
    isBlinking: Boolean,
    lookX: Float,
    lookY: Float
) {
    // Level 9+: Cosmic swaying tail behind body
    if (level >= 9 && stage != PetStage.EGG) {
        val tailPath = Path().apply {
            moveTo(center.x + radius * 0.78f, center.y + radius * 0.45f)
            quadraticTo(
                center.x + radius * 1.48f,
                center.y + radius * (0.15f + antennaSway * 0.018f),
                center.x + radius * 1.32f,
                center.y - radius * 0.28f
            )
        }
        drawPath(
            path = tailPath,
            color = LavenderCalm,
            style = Stroke(width = radius * 0.16f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = AmberGlow,
            radius = radius * 0.12f,
            center = Offset(center.x + radius * 1.32f, center.y - radius * 0.28f)
        )
    }

    // Astro Wings (Stage 4 / Level 10+)
    if (stage == PetStage.ASTRO) {
        val wingPathLeft = Path().apply {
            moveTo(center.x - radius * 0.85f, center.y)
            quadraticTo(
                center.x - radius * 1.55f,
                center.y - radius * 0.65f,
                center.x - radius * 1.15f,
                center.y + radius * 0.25f
            )
            close()
        }
        val wingPathRight = Path().apply {
            moveTo(center.x + radius * 0.85f, center.y)
            quadraticTo(
                center.x + radius * 1.55f,
                center.y - radius * 0.65f,
                center.x + radius * 1.15f,
                center.y + radius * 0.25f
            )
            close()
        }
        drawPath(wingPathLeft, color = auraColor.copy(alpha = 0.42f))
        drawPath(wingPathRight, color = auraColor.copy(alpha = 0.42f))
    }

    // Guardian Ears (Stage 3 & 4)
    if (stage == PetStage.GUARDIAN || stage == PetStage.ASTRO) {
        val earOffset = radius * 0.56f
        val leftEar = Path().apply {
            moveTo(center.x - earOffset * 1.15f, center.y - radius * 0.45f)
            lineTo(center.x - earOffset * 1.25f, center.y - radius * 1.18f)
            lineTo(center.x - earOffset * 0.32f, center.y - radius * 0.78f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(center.x + earOffset * 1.15f, center.y - radius * 0.45f)
            lineTo(center.x + earOffset * 1.25f, center.y - radius * 1.18f)
            lineTo(center.x + earOffset * 0.32f, center.y - radius * 0.78f)
            close()
        }
        drawPath(leftEar, brush = Brush.verticalGradient(listOf(bodyTop, bodyBottom)))
        drawPath(rightEar, brush = Brush.verticalGradient(listOf(bodyTop, bodyBottom)))
    }

    // Sprout / Antenna (Stage 2+)
    if (stage != PetStage.EGG) {
        rotate(degrees = antennaSway, pivot = Offset(center.x, center.y - radius * 0.92f)) {
            drawLine(
                color = bodyTop,
                start = Offset(center.x, center.y - radius * 0.88f),
                end = Offset(center.x, center.y - radius * 1.32f),
                strokeWidth = radius * 0.09f,
                cap = StrokeCap.Round
            )
            drawOval(
                color = if (stage == PetStage.ASTRO) AmberGlow else MintVital,
                topLeft = Offset(center.x - radius * 0.04f, center.y - radius * 1.52f),
                size = Size(radius * 0.36f, radius * 0.22f)
            )
            // Level 4+: Dual Leaf on Sprout
            if (level >= 4) {
                drawOval(
                    color = if (stage == PetStage.ASTRO) AquaPulse else MintVital.copy(alpha = 0.9f),
                    topLeft = Offset(center.x - radius * 0.34f, center.y - radius * 1.46f),
                    size = Size(radius * 0.32f, radius * 0.20f)
                )
            }
        }
    }

    // Level 7+: Floating Golden Star Crown
    if (level >= 7 && stage != PetStage.EGG) {
        val crownCenter = Offset(center.x, center.y - radius * 1.18f)
        val starPath = Path().apply {
            moveTo(crownCenter.x, crownCenter.y - radius * 0.16f)
            lineTo(crownCenter.x + radius * 0.11f, crownCenter.y + radius * 0.06f)
            lineTo(crownCenter.x - radius * 0.14f, crownCenter.y - radius * 0.04f)
            lineTo(crownCenter.x + radius * 0.14f, crownCenter.y - radius * 0.04f)
            lineTo(crownCenter.x - radius * 0.11f, crownCenter.y + radius * 0.06f)
            close()
        }
        drawPath(starPath, color = AmberGlow)
    }

    // Main Silhouette
    val bodyBrush = Brush.verticalGradient(
        colors = listOf(bodyTop, bodyBottom),
        startY = center.y - radius,
        endY = center.y + radius
    )

    if (stage == PetStage.EGG) {
        drawOval(
            brush = bodyBrush,
            topLeft = Offset(center.x - radius * 0.84f, center.y - radius * 1.04f),
            size = Size(radius * 1.68f, radius * 2.04f)
        )
        // Bioluminescent egg band
        drawArc(
            color = Color.White.copy(alpha = 0.45f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.15f),
            size = Size(radius * 1.56f, radius * 0.55f),
            style = Stroke(width = radius * 0.08f, cap = StrokeCap.Round)
        )
        // Level 2: Luminous hatching energy cracks
        if (level >= 2) {
            val crackPath = Path().apply {
                moveTo(center.x - radius * 0.52f, center.y - radius * 0.48f)
                lineTo(center.x - radius * 0.25f, center.y - radius * 0.64f)
                lineTo(center.x, center.y - radius * 0.46f)
                lineTo(center.x + radius * 0.28f, center.y - radius * 0.66f)
                lineTo(center.x + radius * 0.52f, center.y - radius * 0.46f)
            }
            drawPath(
                path = crackPath,
                color = AmberGlow.copy(alpha = 0.9f),
                style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round)
            )
        }
    } else {
        // Little arms & feet
        drawOval(
            color = bodyBottom,
            topLeft = Offset(center.x - radius * 1.15f, center.y - radius * 0.05f),
            size = Size(radius * 0.38f, radius * 0.52f)
        )
        drawOval(
            color = bodyBottom,
            topLeft = Offset(center.x + radius * 0.77f, center.y - radius * 0.05f),
            size = Size(radius * 0.38f, radius * 0.52f)
        )
        drawOval(
            color = bodyBottom,
            topLeft = Offset(center.x - radius * 0.56f, center.y + radius * 0.72f),
            size = Size(radius * 0.38f, radius * 0.34f)
        )
        drawOval(
            color = bodyBottom,
            topLeft = Offset(center.x + radius * 0.18f, center.y + radius * 0.72f),
            size = Size(radius * 0.38f, radius * 0.34f)
        )

        // Plump Chibi Core
        drawRoundRect(
            brush = bodyBrush,
            topLeft = Offset(center.x - radius, center.y - radius * 0.92f),
            size = Size(radius * 2f, radius * 1.84f),
            cornerRadius = CornerRadius(radius * 0.92f, radius * 0.86f)
        )

        // Level 5+: Luminous Stellar Scarf & Medallion
        if (level >= 5) {
            drawArc(
                color = CoralWarmth,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.85f, center.y + radius * 0.25f),
                size = Size(radius * 1.70f, radius * 0.45f),
                style = Stroke(width = radius * 0.14f, cap = StrokeCap.Round)
            )
            drawCircle(
                color = AmberGlow,
                radius = radius * 0.12f,
                center = Offset(center.x, center.y + radius * 0.72f)
            )
        }
    }

    // Specular Highlight
    drawOval(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(center.x - radius * 0.55f, center.y - radius * 0.76f),
        size = Size(radius * 0.65f, radius * 0.26f)
    )

    // Face Visor (Dark OLED screen face like classic Tamagotchi / futuristic spirit)
    val visorWidth = radius * 1.32f
    val visorHeight = radius * 0.84f
    val visorTopLeft = Offset(center.x - visorWidth / 2f, center.y - visorHeight * 0.45f)
    drawRoundRect(
        color = Color(0xFF0B1626),
        topLeft = visorTopLeft,
        size = Size(visorWidth, visorHeight),
        cornerRadius = CornerRadius(radius * 0.42f, radius * 0.42f)
    )
    drawRoundRect(
        color = auraColor.copy(alpha = 0.55f),
        topLeft = visorTopLeft,
        size = Size(visorWidth, visorHeight),
        cornerRadius = CornerRadius(radius * 0.42f, radius * 0.42f),
        style = Stroke(width = radius * 0.045f)
    )

    // Expressive Eyes & Mouth
    val eyeY = visorTopLeft.y + visorHeight * 0.44f
    val leftEyeX = center.x - visorWidth * 0.23f
    val rightEyeX = center.x + visorWidth * 0.23f
    val pupilShiftX = lookX * radius * 0.055f
    val pupilShiftY = lookY * radius * 0.045f

    if (isBlinking) {
        drawLine(
            color = auraColor,
            start = Offset(leftEyeX - radius * 0.1f, eyeY),
            end = Offset(leftEyeX + radius * 0.1f, eyeY),
            strokeWidth = radius * 0.06f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = auraColor,
            start = Offset(rightEyeX - radius * 0.1f, eyeY),
            end = Offset(rightEyeX + radius * 0.1f, eyeY),
            strokeWidth = radius * 0.06f,
            cap = StrokeCap.Round
        )
    } else if (mood == PetMood.RADIANT) {
        // Happy ^ ^ eyes
        drawArc(
            color = auraColor,
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(leftEyeX - radius * 0.11f, eyeY - radius * 0.08f),
            size = Size(radius * 0.22f, radius * 0.18f),
            style = Stroke(width = radius * 0.065f, cap = StrokeCap.Round)
        )
        drawArc(
            color = auraColor,
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(rightEyeX - radius * 0.11f, eyeY - radius * 0.08f),
            size = Size(radius * 0.22f, radius * 0.18f),
            style = Stroke(width = radius * 0.065f, cap = StrokeCap.Round)
        )
    } else if (mood == PetMood.TIRED) {
        // Sleepy half-lidded eyes
        drawArc(
            color = AmberGlow,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(leftEyeX - radius * 0.1f, eyeY - radius * 0.06f),
            size = Size(radius * 0.2f, radius * 0.14f),
            style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round)
        )
        drawArc(
            color = AmberGlow,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(rightEyeX - radius * 0.1f, eyeY - radius * 0.06f),
            size = Size(radius * 0.2f, radius * 0.14f),
            style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round)
        )
    } else {
        // Luminous round eyes with tracking highlight
        val eyeRadius = radius * 0.115f
        drawCircle(
            color = auraColor,
            radius = eyeRadius,
            center = Offset(leftEyeX + pupilShiftX, eyeY + pupilShiftY)
        )
        drawCircle(
            color = auraColor,
            radius = eyeRadius,
            center = Offset(rightEyeX + pupilShiftX, eyeY + pupilShiftY)
        )
        drawCircle(
            color = Color.White,
            radius = eyeRadius * 0.36f,
            center = Offset(
                leftEyeX + pupilShiftX - eyeRadius * 0.28f,
                eyeY + pupilShiftY - eyeRadius * 0.28f
            )
        )
        drawCircle(
            color = Color.White,
            radius = eyeRadius * 0.36f,
            center = Offset(
                rightEyeX + pupilShiftX - eyeRadius * 0.28f,
                eyeY + pupilShiftY - eyeRadius * 0.28f
            )
        )
    }

    // Rosy Cheeks
    drawOval(
        color = CoralWarmth.copy(alpha = 0.45f),
        topLeft = Offset(leftEyeX - radius * 0.17f, eyeY + radius * 0.12f),
        size = Size(radius * 0.18f, radius * 0.09f)
    )
    drawOval(
        color = CoralWarmth.copy(alpha = 0.45f),
        topLeft = Offset(rightEyeX - radius * 0.01f, eyeY + radius * 0.12f),
        size = Size(radius * 0.18f, radius * 0.09f)
    )

    // Mouth
    val mouthY = eyeY + radius * 0.15f
    when (mood) {
        PetMood.THIRSTY, PetMood.NEEDS_CARE -> {
            drawArc(
                color = auraColor,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.09f, mouthY),
                size = Size(radius * 0.18f, radius * 0.12f),
                style = Stroke(width = radius * 0.048f, cap = StrokeCap.Round)
            )
        }

        PetMood.TIRED -> {
            drawCircle(
                color = AmberGlow,
                radius = radius * 0.045f,
                center = Offset(center.x, mouthY + radius * 0.04f)
            )
        }

        else -> {
            drawArc(
                color = auraColor,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.11f, mouthY - radius * 0.03f),
                size = Size(radius * 0.22f, radius * 0.15f),
                style = Stroke(width = radius * 0.052f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawReactionParticles(
    burst: PetReactionBurst,
    progress: Float,
    center: Offset,
    radius: Float
) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val particleColor = when (burst) {
        PetReactionBurst.HEART -> CoralWarmth
        PetReactionBurst.WATER -> AquaPulse
        PetReactionBurst.SPARKLE -> AmberGlow
        PetReactionBurst.ZEN -> LavenderCalm
        PetReactionBurst.NONE -> Color.Transparent
    }

    if (burst == PetReactionBurst.ZEN) {
        drawCircle(
            color = LavenderCalm.copy(alpha = alpha * 0.7f),
            radius = radius * (0.65f + progress * 0.75f),
            center = center,
            style = Stroke(width = 6f * (1f - progress * 0.6f))
        )
        return
    }

    for (i in 0 until 7) {
        val angle = (-150f + i * 24f) * (PI / 180.0).toFloat()
        val dist = radius * (0.5f + progress * 0.95f)
        val px = center.x + cos(angle) * dist * 0.75f
        val py = center.y + sin(angle) * dist - progress * radius * 0.45f
        drawCircle(
            color = particleColor.copy(alpha = alpha),
            radius = (8f + (i % 3) * 3f) * (1f - progress * 0.3f),
            center = Offset(px, py)
        )
    }
}

@Composable
fun BreathingHaloCanvas(
    phaseProgress: Float, // 0f..1f expanding/contracting
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val minDim = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)

        val outerRadius = minDim * (0.24f + phaseProgress * 0.22f)
        val midRadius = minDim * (0.18f + phaseProgress * 0.16f)
        val innerRadius = minDim * (0.12f + phaseProgress * 0.10f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LavenderCalm.copy(alpha = 0.35f),
                    AquaPulse.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = center,
                radius = outerRadius * 1.2f
            ),
            radius = outerRadius * 1.2f,
            center = center
        )

        drawCircle(
            color = AquaPulse.copy(alpha = 0.4f),
            radius = outerRadius,
            center = center,
            style = Stroke(width = 4f)
        )
        drawCircle(
            color = LavenderCalm.copy(alpha = 0.65f),
            radius = midRadius,
            center = center,
            style = Stroke(width = 6f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AquaPulse.copy(alpha = 0.85f), LavenderCalm.copy(alpha = 0.5f)),
                center = center,
                radius = innerRadius
            ),
            radius = innerRadius,
            center = center
        )
    }
}
