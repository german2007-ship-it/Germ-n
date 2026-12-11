package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.WellnessCategory
import com.example.data.local.WellnessLogEntity
import com.example.ui.MainUiState
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.CoralWarmth
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LavenderCalm
import com.example.ui.theme.MintVital
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WellnessTrackerScreen(
    state: MainUiState,
    onToggleStepSensor: (Boolean) -> Unit,
    onPermissionResult: () -> Unit,
    onLogHeartRate: (Int) -> Unit,
    onLogSleep: (Float) -> Unit,
    onAddWater: () -> Unit,
    onAddSteps: () -> Unit,
    onLogMoodCheckIn: (String, Int) -> Unit = { _, _ -> },
    onApplySmartAction: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val pet = state.pet
    val caps = state.sensorCapabilities
    val diagnosis = state.diagnosis

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionResult()
        if (granted) {
            onToggleStepSensor(true)
        }
    }

    var bpmSlider by remember(pet.lastHeartRateBpm) {
        mutableFloatStateOf(pet.lastHeartRateBpm.toFloat())
    }
    var sleepSlider by remember(pet.sleepHours) {
        mutableFloatStateOf(pet.sleepHours)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.wellness_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // 0. Smart Circadian Diagnosis Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Diagnóstico Inteligente",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = diagnosis.circadianPhaseLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AquaPulse
                                )
                            }
                            Surface(
                                color = AquaPulse.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "Prep ${diagnosis.readinessScore}/100",
                                    fontFamily = JetBrainsMonoFamily,
                                    color = AquaPulse,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Text(
                            text = diagnosis.primaryRecommendation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        diagnosis.alerts.forEach { alert ->
                            Text(
                                text = "• $alert",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AmberGlow
                            )
                        }

                        Button(
                            onClick = { onApplySmartAction(diagnosis.suggestedActionLabel) },
                            modifier = Modifier.testTag("wellness_smart_action_button")
                        ) {
                            Text(diagnosis.suggestedActionLabel)
                        }
                    }
                }
            }

            // 0b. Emotional Check-in Chips
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "¿Cómo te sientes ahora?",
                            style = MaterialTheme.typography.titleMedium
                        )
                        @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
                        androidx.compose.foundation.layout.FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Relajado" to 10,
                                "Enfocado" to 6,
                                "Cansado" to -4,
                                "Estresado" to -8
                            ).forEach { (label, delta) ->
                                OutlinedButton(
                                    onClick = { onLogMoodCheckIn(label, delta) },
                                    modifier = Modifier.testTag("mood_chip_${label.lowercase()}")
                                ) {
                                    Text(label, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // 1. Daily Targets Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Balance de hoy",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Surface(
                                color = AquaPulse.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${pet.overallScore}/100 pts",
                                    fontFamily = JetBrainsMonoFamily,
                                    color = AquaPulse,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        GoalProgressRow(
                            label = "Pasos diarios",
                            currentText = "${pet.stepsToday} / ${pet.stepGoal}",
                            progress = (pet.stepsToday.toFloat() / pet.stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f),
                            color = MintVital
                        )

                        GoalProgressRow(
                            label = "Hidratación",
                            currentText = "${pet.waterTodayMl} / ${pet.waterGoalMl} ml",
                            progress = (pet.waterTodayMl.toFloat() / pet.waterGoalMl.coerceAtLeast(1)).coerceIn(0f, 1f),
                            color = AquaPulse
                        )
                    }
                }
            }

            // 2. Real Hardware Step Sensor Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sensors,
                                    contentDescription = "Sensor de pasos",
                                    tint = MintVital
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.wellness_sensor_title),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    val statusText = when {
                                        !caps.hasStepCounter -> stringResource(R.string.wellness_sensor_unavailable)
                                        !caps.hasActivityRecognitionPermission -> stringResource(R.string.wellness_sensor_permission_needed)
                                        state.watchPrefs.stepSensorEnabled -> stringResource(R.string.wellness_sensor_active)
                                        else -> "Listo para sincronizar pasos reales"
                                    }
                                    Text(
                                        text = statusText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (caps.hasStepCounter && caps.hasActivityRecognitionPermission) {
                                Switch(
                                    checked = state.watchPrefs.stepSensorEnabled,
                                    onCheckedChange = onToggleStepSensor,
                                    modifier = Modifier.testTag("step_sensor_switch")
                                )
                            }
                        }

                        if (caps.hasStepCounter && !caps.hasActivityRecognitionPermission) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        activityPermissionLauncher.launch(
                                            Manifest.permission.ACTIVITY_RECOGNITION
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("connect_step_sensor_button")
                            ) {
                                Text(stringResource(R.string.wellness_sensor_connect))
                            }
                        }
                    }
                }
            }

            // 3. Quick Vitals & Sleep Log Card (Galaxy Watch sync / manual)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Watch,
                                contentDescription = "Watch",
                                tint = AquaPulse,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.wellness_quick_log),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        // Heart Rate BPM
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.wellness_bpm_label),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "${bpmSlider.roundToInt()} BPM",
                                fontFamily = JetBrainsMonoFamily,
                                color = CoralWarmth,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = bpmSlider,
                            onValueChange = { bpmSlider = it },
                            valueRange = 48f..150f
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onLogHeartRate(bpmSlider.roundToInt()) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_bpm_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = CoralWarmth,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Guardar BPM")
                            }
                            OutlinedButton(
                                onClick = onAddWater,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wellness_add_water_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WaterDrop,
                                    contentDescription = null,
                                    tint = AquaPulse,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+250 ml")
                            }
                        }

                        // Sleep Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.wellness_sleep_label),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "${String.format("%.1f", sleepSlider)} h",
                                fontFamily = JetBrainsMonoFamily,
                                color = AmberGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = sleepSlider,
                            onValueChange = { sleepSlider = it },
                            valueRange = 3f..11f
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onLogSleep(sleepSlider) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_sleep_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bedtime,
                                    contentDescription = null,
                                    tint = AmberGlow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Guardar sueño")
                            }
                            OutlinedButton(
                                onClick = onAddSteps,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wellness_add_steps_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DirectionsWalk,
                                    contentDescription = null,
                                    tint = MintVital,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("+500 pasos")
                            }
                        }
                    }
                }
            }

            // 4. Activity Timeline Header
            item {
                Text(
                    text = stringResource(R.string.wellness_history_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (state.recentLogs.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Text(
                            text = stringResource(R.string.wellness_empty_history),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            } else {
                items(state.recentLogs, key = { it.id }) { log ->
                    WellnessLogRow(log)
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun GoalProgressRow(
    label: String,
    currentText: String,
    progress: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = currentText,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = color.copy(alpha = 0.16f)
        )
    }
}

@Composable
private fun WellnessLogRow(log: WellnessLogEntity) {
    val (icon, tint) = when (log.category) {
        WellnessCategory.WATER.name -> Icons.Rounded.WaterDrop to AquaPulse
        WellnessCategory.STEPS.name -> Icons.Rounded.DirectionsWalk to MintVital
        WellnessCategory.BREATHE.name -> Icons.Rounded.Air to LavenderCalm
        WellnessCategory.SLEEP.name -> Icons.Rounded.Bedtime to AmberGlow
        WellnessCategory.HEART_RATE.name -> Icons.Rounded.Favorite to CoralWarmth
        else -> Icons.Rounded.AutoAwesome to AquaPulse
    }

    val timeStr = remember(log.timestampMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(log.timestampMillis))
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = log.title,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(text = log.title, style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "${log.source} • $timeStr",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = log.valueText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
                color = tint
            )
        }
    }
}
