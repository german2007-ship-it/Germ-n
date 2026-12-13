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
    ZEN,
    MUSIC,
    EAT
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
    isMusicPlaying: Boolean = false,
    compactWatchMode: Boolean = false
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val infiniteTransition = rememberInfiniteTransition(label = "tamagotchi_idle")

    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isMusicPlaying) 1500 else 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_phase"
    )

    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isMusicPlaying) 4500 else 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    val antennaSway by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isMusicPlaying) 1100 else 2100, easing = FastOutSlowInEasing),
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
                bounceScale.snapTo(1.22f)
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
                particleProgress.animateTo(1f, tween(1100, easing = FastOutSlowInEasing))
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
                            bounceScale.snapTo(0.85f)
                            bounceScale.animateTo(
                                1.12f,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                            bounceScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
                        }
                        scope.launch {
                            tiltDeg.snapTo(if (tapOffset.x < cx) -10f else 10f)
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
                        tiltDeg.snapTo((dragAmount.x * 0.45f).coerceIn(-14f, 14f))
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val bobY = (breathPhase - 0.5f) * minDim * (if (isMusicPlaying) 0.07f else 0.045f)
            val petCenter = Offset(center.x, center.y + bobY)

            // 1. Bioluminescent Sanctuary Floor Shadow & Aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        auraColor.copy(alpha = 0.32f + breathPhase * 0.15f),
                        auraColor.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = petCenter,
                    radius = minDim * 0.52f
                ),
                radius = minDim * 0.52f,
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

            // 2. Orbiting Firefly Particles or Music Notes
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
                    color = if (isMusicPlaying) AmberGlow.copy(alpha = 0.9f) else if (i % 2 == 0) auraColor.copy(alpha = 0.75f) else AmberGlow.copy(alpha = 0.75f),
                    radius = minDim * (0.016f + (i % 2) * 0.007f),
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
            val sx = bounceScale.value * (1f + (1f - breathPhase) * (if (isMusicPlaying) 0.05f else 0.03f))
            val sy = bounceScale.value * (0.97f + breathPhase * (if (isMusicPlaying) 0.07f else 0.045f))

            rotate(degrees = tiltDeg.value, pivot = petCenter) {
                scale(scaleX = sx, scaleY = sy, pivot = petCenter) {
                    val levelGrowthFactor = 0.82f + (level.coerceIn(1, 12) * 0.025f)
                    drawTamagotchiBody(
                        stage = stage,
                        level = level,
                        mood = mood,
                        center = petCenter,
                        radius = minDim * 0.25f * levelGrowthFactor,
                        bodyTop = bodyGradientTop,
                        bodyBottom = bodyGradientBottom,
                        auraColor = auraColor,
                        antennaSway = antennaSway,
                        isBlinking = isBlinking,
                        lookX = lookOffsetX,
                        lookY = lookOffsetY,
                        isMusicPlaying = isMusicPlaying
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
    lookY: Float,
    isMusicPlaying: Boolean
) {
    if (stage == PetStage.EGG) {
        val bodyBrush = Brush.verticalGradient(
            colors = listOf(bodyTop, bodyBottom),
            startY = center.y - radius,
            endY = center.y + radius
        )
        drawOval(
            brush = bodyBrush,
            topLeft = Offset(center.x - radius * 0.84f, center.y - radius * 1.04f),
            size = Size(radius * 1.68f, radius * 2.04f)
        )
        drawArc(
            color = Color.White.copy(alpha = 0.45f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.15f),
            size = Size(radius * 1.56f, radius * 0.55f),
            style = Stroke(width = radius * 0.08f, cap = StrokeCap.Round)
        )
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
        return
    }

    // --- POCHITA (Chainsaw Man Puppy Demon Style) ---
    val pochitaOrange = Color(0xFFFF7A3D)
    val pochitaOrangeDark = Color(0xFFD94E14)
    val bodyBrush = Brush.verticalGradient(
        colors = listOf(pochitaOrange, pochitaOrangeDark),
        startY = center.y - radius,
        endY = center.y + radius
    )

    // 1. Pull-cord Tail at the back
    val tailRotation = if (isMusicPlaying) antennaSway * 2f else antennaSway * 0.6f
    rotate(degrees = tailRotation, pivot = Offset(center.x + radius * 0.75f, center.y + radius * 0.2f)) {
        val tailPath = Path().apply {
            moveTo(center.x + radius * 0.75f, center.y + radius * 0.2f)
            quadraticTo(
                center.x + radius * 1.4f,
                center.y - radius * 0.2f,
                center.x + radius * 1.25f,
                center.y - radius * 0.6f
            )
        }
        drawPath(
            path = tailPath,
            color = Color(0xFF152238),
            style = Stroke(width = radius * 0.12f, cap = StrokeCap.Round)
        )
        drawCircle(
            color = Color(0xFF152238),
            radius = radius * 0.14f,
            center = Offset(center.x + radius * 1.25f, center.y - radius * 0.6f),
            style = Stroke(width = radius * 0.05f)
        )
    }

    // 2. Little Paws (Patitas)
    drawOval(
        color = pochitaOrangeDark,
        topLeft = Offset(center.x - radius * 0.75f, center.y + radius * 0.62f),
        size = Size(radius * 0.42f, radius * 0.35f)
    )
    drawOval(
        color = pochitaOrangeDark,
        topLeft = Offset(center.x + radius * 0.33f, center.y + radius * 0.62f),
        size = Size(radius * 0.42f, radius * 0.35f)
    )

    // 3. Round Pochita Body & Head
    drawCircle(
        brush = bodyBrush,
        radius = radius * 0.92f,
        center = Offset(center.x, center.y + radius * 0.05f)
    )
    drawCircle(
        brush = bodyBrush,
        radius = radius * 0.82f,
        center = Offset(center.x, center.y - radius * 0.18f)
    )

    // 4. Iconic Chainsaw Blade (Motosierra en la cabeza)
    val bladeStart = Offset(center.x - radius * 0.45f, center.y - radius * 0.25f)
    val bladeEnd = Offset(center.x - radius * 1.25f, center.y - radius * 0.95f)

    // Black Handle over head
    val handlePath = Path().apply {
        moveTo(center.x - radius * 0.35f, center.y - radius * 0.55f)
        cubicTo(
            center.x - radius * 0.45f, center.y - radius * 1.05f,
            center.x + radius * 0.55f, center.y - radius * 1.05f,
            center.x + radius * 0.45f, center.y - radius * 0.55f
        )
    }
    drawPath(
        path = handlePath,
        color = Color(0xFF152238),
        style = Stroke(width = radius * 0.18f, cap = StrokeCap.Round)
    )

    // Silver Blade
    val bladePath = Path().apply {
        moveTo(bladeStart.x, bladeStart.y)
        lineTo(bladeEnd.x - radius * 0.1f, bladeEnd.y - radius * 0.1f)
        lineTo(bladeEnd.x + radius * 0.1f, bladeEnd.y + radius * 0.1f)
        lineTo(bladeStart.x + radius * 0.2f, bladeStart.y + radius * 0.2f)
        close()
    }
    drawPath(
        path = bladePath,
        color = Color(0xFFE2E8F0)
    )
    drawPath(
        path = bladePath,
        color = Color(0xFF64748B),
        style = Stroke(width = radius * 0.04f)
    )
    for (t in 1..4) {
        val tx = bladeStart.x + (bladeEnd.x - bladeStart.x) * (t / 5f)
        val ty = bladeStart.y + (bladeEnd.y - bladeStart.y) * (t / 5f)
        drawCircle(
            color = Color(0xFF94A3B8),
            radius = radius * 0.06f,
            center = Offset(tx - radius * 0.08f, ty - radius * 0.08f)
        )
    }

    // 5. Big Expressive Eye
    val eyeCenter = Offset(center.x + radius * 0.25f, center.y - radius * 0.22f)
    val eyeRadius = radius * 0.22f
    drawCircle(
        color = Color(0xFF111827),
        radius = eyeRadius,
        center = eyeCenter
    )
    drawCircle(
        color = Color.White,
        radius = eyeRadius * 0.45f,
        center = Offset(eyeCenter.x - eyeRadius * 0.3f, eyeCenter.y - eyeRadius * 0.3f)
    )

    // 6. Cute Tongue sticking out when happy / music playing
    if (isMusicPlaying || mood == PetMood.RADIANT || mood == PetMood.HAPPY) {
        val tonguePath = Path().apply {
            moveTo(center.x - radius * 0.35f, center.y + radius * 0.05f)
            quadraticTo(
                center.x - radius * 0.6f,
                center.y + radius * 0.25f,
                center.x - radius * 0.45f,
                center.y + radius * 0.38f
            )
            quadraticTo(
                center.x - radius * 0.3f,
                center.y + radius * 0.35f,
                center.x - radius * 0.25f,
                center.y + radius * 0.12f
            )
        }
        drawPath(
            path = tonguePath,
            color = CoralWarmth
        )
    }

    // 7. Level 7+: Golden Aura around chainsaw blade
    if (level >= 7) {
        drawCircle(
            color = AmberGlow.copy(alpha = 0.35f),
            radius = radius * 0.35f,
            center = bladeEnd
        )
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
        PetReactionBurst.MUSIC -> AmberGlow
        PetReactionBurst.EAT -> MintVital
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

    for (i in 0 until 8) {
        val angle = (-150f + i * 21f) * (PI / 180.0).toFloat()
        val dist = radius * (0.5f + progress * 1.05f)
        val px = center.x + cos(angle) * dist * 0.75f
        val py = center.y + sin(angle) * dist - progress * radius * 0.5f
        drawCircle(
            color = particleColor.copy(alpha = alpha),
            radius = (9f + (i % 3) * 3f) * (1f - progress * 0.3f),
            center = Offset(px, py)
        )
    }
}
