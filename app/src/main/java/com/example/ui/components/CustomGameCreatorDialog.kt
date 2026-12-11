package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.CustomGameEntity
import com.example.data.local.CustomGameType
import com.example.data.local.GameAccentTheme
import com.example.data.local.GameRewardStat
import com.example.data.local.GameSpeed
import com.example.data.local.TriviaQuestion
import com.example.data.local.encodeTriviaQuestions
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.DeepCosmos

@Composable
fun CustomGameCreatorDialog(
    petName: String,
    onCreateGame: (CustomGameEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(CustomGameType.CATCH) }
    var selectedSpeed by remember { mutableStateOf(GameSpeed.NORMAL) }
    var selectedTheme by remember { mutableStateOf(GameAccentTheme.AQUA) }
    var selectedReward by remember { mutableStateOf(GameRewardStat.AFFECTION) }
    var durationSeconds by remember { mutableIntStateOf(15) }
    var tokenLabel by remember { mutableStateOf("Estrellas") }
    var roundsCount by remember { mutableIntStateOf(3) }

    // Trivia builder state
    val triviaList = remember {
        mutableStateListOf(
            TriviaQuestion(
                prompt = "¿Cuántos vasos de agua recargan más a $petName?",
                options = listOf("Varios sorbos al día", "Ninguno"),
                correctIndex = 0
            )
        )
    }
    var draftPrompt by remember { mutableStateOf("") }
    var draftOptA by remember { mutableStateOf("") }
    var draftOptB by remember { mutableStateOf("") }
    var draftOptC by remember { mutableStateOf("") }
    var draftCorrectIndex by remember { mutableIntStateOf(0) }

    val accentColor = selectedTheme.toComposeColor()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .heightIn(max = 720.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Creador de juegos",
                            tint = accentColor
                        )
                    }
                    Column {
                        Text(
                            text = "Crea un juego para $petName",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Diseña reglas fáciles y agrégalo a tu lista",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Quick 1-tap Presets
                    Text(
                        text = "Ideas rápidas (1 toque)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                title = "Lluvia de Frutas"
                                selectedType = CustomGameType.CATCH
                                tokenLabel = "Frutas"
                                selectedSpeed = GameSpeed.EASY
                                selectedTheme = GameAccentTheme.MINT
                                selectedReward = GameRewardStat.VITALITY
                                durationSeconds = 15
                            }
                        ) { Text("Atrapa Frutas") }

                        OutlinedButton(
                            onClick = {
                                title = "Reflejos Turbo"
                                selectedType = CustomGameType.TAP_BLITZ
                                tokenLabel = "Chispas"
                                selectedSpeed = GameSpeed.FAST
                                selectedTheme = GameAccentTheme.AMBER
                                selectedReward = GameRewardStat.VITALITY
                                durationSeconds = 15
                            }
                        ) { Text("Reflejos Turbo") }

                        OutlinedButton(
                            onClick = {
                                title = "Memoria Arcoíris"
                                selectedType = CustomGameType.MEMORY
                                selectedSpeed = GameSpeed.NORMAL
                                roundsCount = 4
                                selectedTheme = GameAccentTheme.LAVENDER
                                selectedReward = GameRewardStat.CALM
                            }
                        ) { Text("Memoria 4 Rondas") }

                        OutlinedButton(
                            onClick = {
                                title = "Quiz de $petName"
                                selectedType = CustomGameType.TRIVIA
                                selectedTheme = GameAccentTheme.CORAL
                                selectedReward = GameRewardStat.AFFECTION
                            }
                        ) { Text("Quiz con $petName") }
                    }

                    // 1. Game Name
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 28) title = it },
                        label = { Text("Nombre del juego") },
                        placeholder = { Text("Ej: Atrapa Estrellas, Quiz Cósmico…") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_game_title_input")
                    )

                    // 2. Game Type Selector
                    Text(
                        text = "Tipo de juego",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GameTypeCard(
                                label = "Atrapar",
                                hint = "Mueve y recoge",
                                icon = Icons.Rounded.WaterDrop,
                                selected = selectedType == CustomGameType.CATCH,
                                accent = accentColor,
                                testTag = "creator_type_catch",
                                onClick = { selectedType = CustomGameType.CATCH },
                                modifier = Modifier.weight(1f)
                            )
                            GameTypeCard(
                                label = "Reflejos",
                                hint = "Toca rápido",
                                icon = Icons.Rounded.Bolt,
                                selected = selectedType == CustomGameType.TAP_BLITZ,
                                accent = accentColor,
                                testTag = "creator_type_tap",
                                onClick = { selectedType = CustomGameType.TAP_BLITZ },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GameTypeCard(
                                label = "Memoria",
                                hint = "Sigue luces",
                                icon = Icons.Rounded.Psychology,
                                selected = selectedType == CustomGameType.MEMORY,
                                accent = accentColor,
                                testTag = "creator_type_memory",
                                onClick = { selectedType = CustomGameType.MEMORY },
                                modifier = Modifier.weight(1f)
                            )
                            GameTypeCard(
                                label = "Preguntas",
                                hint = "Tu propio quiz",
                                icon = Icons.Rounded.Quiz,
                                selected = selectedType == CustomGameType.TRIVIA,
                                accent = accentColor,
                                testTag = "creator_type_trivia",
                                onClick = { selectedType = CustomGameType.TRIVIA },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 3. Type-specific customization
                    when (selectedType) {
                        CustomGameType.CATCH, CustomGameType.TAP_BLITZ -> {
                            Text(
                                text = "¿Qué se atrapa o toca?",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Estrellas", "Gotas", "Frutas", "Corazones", "Chispas").forEach { item ->
                                    FilterChip(
                                        selected = tokenLabel == item,
                                        onClick = { tokenLabel = item },
                                        label = { Text(item) }
                                    )
                                }
                            }

                            Text(
                                text = "Velocidad y duración",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GameSpeed.entries.forEach { spd ->
                                    FilterChip(
                                        selected = selectedSpeed == spd,
                                        onClick = { selectedSpeed = spd },
                                        label = { Text(spd.displayName) }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(12, 15, 22).forEach { secs ->
                                    FilterChip(
                                        selected = durationSeconds == secs,
                                        onClick = { durationSeconds = secs },
                                        label = { Text("${secs}s") }
                                    )
                                }
                            }
                        }

                        CustomGameType.MEMORY -> {
                            Text(
                                text = "Rondas de memoria y ritmo",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(2, 3, 4, 5).forEach { r ->
                                    FilterChip(
                                        selected = roundsCount == r,
                                        onClick = { roundsCount = r },
                                        label = { Text("$r rondas") }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GameSpeed.entries.forEach { spd ->
                                    FilterChip(
                                        selected = selectedSpeed == spd,
                                        onClick = { selectedSpeed = spd },
                                        label = { Text(spd.displayName) }
                                    )
                                }
                            }
                        }

                        CustomGameType.TRIVIA -> {
                            Text(
                                text = "Preguntas del juego (${triviaList.size})",
                                style = MaterialTheme.typography.labelLarge
                            )
                            triviaList.forEachIndexed { idx, q ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${idx + 1}. ${q.prompt}",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            Text(
                                                text = "Correcta: ${q.options.getOrElse(q.correctIndex) { "" }}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = accentColor
                                            )
                                        }
                                        if (triviaList.size > 1) {
                                            IconButton(
                                                onClick = { triviaList.removeAt(idx) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Quitar pregunta"
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider()
                            Text(
                                text = "Agregar nueva pregunta",
                                style = MaterialTheme.typography.labelLarge,
                                color = accentColor
                            )
                            OutlinedTextField(
                                value = draftPrompt,
                                onValueChange = { if (it.length <= 80) draftPrompt = it },
                                label = { Text("Pregunta") },
                                placeholder = { Text("Ej: ¿Cuál es mi color favorito?") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("trivia_draft_prompt")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = draftOptA,
                                    onValueChange = { if (it.length <= 36) draftOptA = it },
                                    label = { Text("Opción A") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = draftOptB,
                                    onValueChange = { if (it.length <= 36) draftOptB = it },
                                    label = { Text("Opción B") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = draftOptC,
                                onValueChange = { if (it.length <= 36) draftOptC = it },
                                label = { Text("Opción C (opcional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Correcta:", style = MaterialTheme.typography.labelLarge)
                                FilterChip(
                                    selected = draftCorrectIndex == 0,
                                    onClick = { draftCorrectIndex = 0 },
                                    label = { Text("A") }
                                )
                                FilterChip(
                                    selected = draftCorrectIndex == 1,
                                    onClick = { draftCorrectIndex = 1 },
                                    label = { Text("B") }
                                )
                                if (draftOptC.isNotBlank()) {
                                    FilterChip(
                                        selected = draftCorrectIndex == 2,
                                        onClick = { draftCorrectIndex = 2 },
                                        label = { Text("C") }
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    val opts = listOf(draftOptA.trim(), draftOptB.trim(), draftOptC.trim())
                                        .filter { it.isNotEmpty() }
                                    if (draftPrompt.isNotBlank() && opts.size >= 2) {
                                        triviaList.add(
                                            TriviaQuestion(
                                                prompt = draftPrompt.trim(),
                                                options = opts,
                                                correctIndex = draftCorrectIndex.coerceIn(0, opts.lastIndex)
                                            )
                                        )
                                        draftPrompt = ""
                                        draftOptA = ""
                                        draftOptB = ""
                                        draftOptC = ""
                                        draftCorrectIndex = 0
                                    }
                                },
                                enabled = draftPrompt.isNotBlank() && draftOptA.isNotBlank() && draftOptB.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_trivia_question_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Añadir pregunta al juego")
                            }
                        }
                    }

                    // 4. Color & Stat Reward
                    Text(
                        text = "Color del juego",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GameAccentTheme.entries.forEach { theme ->
                            val swatch = theme.toComposeColor()
                            val selected = selectedTheme == theme
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(swatch.copy(alpha = if (selected) 1f else 0.35f))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) Color.White else swatch,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedTheme = theme },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = theme.displayName,
                                        tint = DeepCosmos
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Qué mejora en $petName al ganar",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameRewardStat.entries.forEach { stat ->
                            FilterChip(
                                selected = selectedReward == stat,
                                onClick = { selectedReward = stat },
                                label = { Text(stat.displayName) }
                            )
                        }
                    }
                }

                // Footer Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalTitle = title.trim().ifEmpty {
                                when (selectedType) {
                                    CustomGameType.CATCH -> "Atrapa $tokenLabel"
                                    CustomGameType.TAP_BLITZ -> "Toca $tokenLabel"
                                    CustomGameType.MEMORY -> "Memoria ${roundsCount}R"
                                    CustomGameType.TRIVIA -> "Quiz con $petName"
                                }
                            }
                            val finalQuestions = if (selectedType == CustomGameType.TRIVIA) {
                                val pendingOpts = listOf(draftOptA.trim(), draftOptB.trim(), draftOptC.trim())
                                    .filter { it.isNotEmpty() }
                                if (draftPrompt.isNotBlank() && pendingOpts.size >= 2) {
                                    triviaList.toList() + TriviaQuestion(
                                        prompt = draftPrompt.trim(),
                                        options = pendingOpts,
                                        correctIndex = draftCorrectIndex.coerceIn(0, pendingOpts.lastIndex)
                                    )
                                } else {
                                    triviaList.toList()
                                }
                            } else {
                                emptyList()
                            }
                            val subtitle = when (selectedType) {
                                CustomGameType.CATCH -> "Atrapa $tokenLabel • ${selectedSpeed.displayName} • ${durationSeconds}s"
                                CustomGameType.TAP_BLITZ -> "Reflejos ($tokenLabel) • ${selectedSpeed.displayName} • ${durationSeconds}s"
                                CustomGameType.MEMORY -> "Secuencia de $roundsCount rondas • ${selectedSpeed.displayName}"
                                CustomGameType.TRIVIA -> "${finalQuestions.size} preguntas personalizadas"
                            }
                            onCreateGame(
                                CustomGameEntity(
                                    title = finalTitle,
                                    subtitle = subtitle,
                                    gameType = selectedType.name,
                                    speed = selectedSpeed.name,
                                    themeColor = selectedTheme.name,
                                    rewardStat = selectedReward.name,
                                    durationSeconds = durationSeconds,
                                    targetTokenLabel = tokenLabel,
                                    roundsCount = roundsCount,
                                    triviaPayload = encodeTriviaQuestions(finalQuestions)
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        modifier = Modifier.testTag("save_custom_game_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = DeepCosmos,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Agregar juego", color = DeepCosmos, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTypeCard(
    label: String,
    hint: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(text = label, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = hint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
