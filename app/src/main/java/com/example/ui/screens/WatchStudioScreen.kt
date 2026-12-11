package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.WatchFaceStyle
import com.example.ui.MainUiState
import com.example.ui.components.GalaxyWatchSurface
import com.example.ui.theme.AquaPulse
import com.example.ui.theme.DeepCosmos
import com.example.ui.theme.LavenderCalm

@Composable
fun WatchStudioScreen(
    state: MainUiState,
    onPetTappedFromWatch: () -> Unit,
    onWatchQuickWater: () -> Unit,
    onWatchQuickBreathe: () -> Unit,
    onWatchQuickHeartPing: () -> Unit,
    onWatchFaceSelected: (WatchFaceStyle) -> Unit,
    onSendTestPush: () -> Unit,
    onPermissionRefresh: () -> Unit,
    onNotificationsToggle: (Boolean) -> Unit,
    onIntervalSelected: (Int) -> Unit,
    onBridgedActionsToggle: (Boolean) -> Unit,
    onHapticsToggle: (Boolean) -> Unit,
    onApplySmartAction: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionRefresh()
        if (granted) {
            onNotificationsToggle(true)
            onSendTestPush()
        }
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
            Text(
                text = stringResource(R.string.watch_title),
                style = MaterialTheme.typography.headlineMedium
            )

            // 1. Companion Hero Banner
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_watch_companion_hero_1796940591400),
                        contentDescription = "Ilustración Galaxy Watch",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        DeepCosmos.copy(alpha = 0.88f),
                                        DeepCosmos.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Watch,
                                contentDescription = null,
                                tint = AquaPulse
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Modo Adaptado Wear OS",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Toca el selector superior de la esfera para alternar entre Mascota, Vitales y Respiración en tu Galaxy Watch.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            // 2. Live Interactive Galaxy Watch Dial Preview
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.watch_preview_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.watch_preview_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    GalaxyWatchSurface(
                        pet = state.pet,
                        faceStyle = state.watchPrefs.watchFaceStyle,
                        hapticsEnabled = state.watchPrefs.hapticsEnabled,
                        reactionBurst = state.reactionBurst,
                        reactionNonce = state.reactionNonce,
                        diagnosis = state.diagnosis,
                        onSmartAction = onApplySmartAction,
                        onPetTapped = onPetTappedFromWatch,
                        onQuickWater = onWatchQuickWater,
                        onQuickBreathe = onWatchQuickBreathe,
                        onQuickHeartPing = onWatchQuickHeartPing,
                        modifier = Modifier.size(260.dp)
                    )

                    Text(
                        text = stringResource(R.string.watch_face_label),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WatchFaceStyle.entries.forEach { style ->
                            FilterChip(
                                selected = state.watchPrefs.watchFaceStyle == style,
                                onClick = { onWatchFaceSelected(style) },
                                label = { Text(style.label) },
                                modifier = Modifier.testTag("watch_style_${style.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 3. Push Notifications & Wear OS Bridge Controls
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
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = LavenderCalm
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.watch_push_section),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    if (!state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Button(
                            onClick = {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("request_notification_permission_button")
                        ) {
                            Text(stringResource(R.string.watch_enable_notifications))
                        }
                    } else {
                        Button(
                            onClick = onSendTestPush,
                            colors = ButtonDefaults.buttonColors(containerColor = AquaPulse),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .testTag("send_test_watch_push_button")
                        ) {
                            Text(
                                text = stringResource(R.string.watch_send_test_push),
                                color = DeepCosmos
                            )
                        }
                    }

                    WatchSettingSwitchRow(
                        title = stringResource(R.string.watch_reminders_toggle),
                        subtitle = "WorkManager cada ${state.watchPrefs.reminderIntervalHours}h",
                        checked = state.watchPrefs.notificationsEnabled,
                        onCheckedChange = onNotificationsToggle,
                        testTag = "toggle_reminders_switch"
                    )

                    if (state.watchPrefs.notificationsEnabled) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 4).forEach { hrs ->
                                OutlinedButton(
                                    onClick = { onIntervalSelected(hrs) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cada ${hrs}h")
                                }
                            }
                        }
                    }

                    WatchSettingSwitchRow(
                        title = stringResource(R.string.watch_bridged_actions_toggle),
                        subtitle = "Botones +Agua y Respirar en la notificación del reloj",
                        checked = state.watchPrefs.bridgedWatchActionsEnabled,
                        onCheckedChange = onBridgedActionsToggle,
                        testTag = "toggle_watch_actions_switch"
                    )

                    WatchSettingSwitchRow(
                        title = stringResource(R.string.watch_haptics_toggle),
                        subtitle = "Respuesta táctil al acariciar o cuidar a ${state.pet.name}",
                        checked = state.watchPrefs.hapticsEnabled,
                        onCheckedChange = onHapticsToggle,
                        testTag = "toggle_haptics_switch"
                    )
                }
            }
        }
    }
}

@Composable
private fun WatchSettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
