package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Watch
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.PetMood
import com.example.ui.MainViewModel
import com.example.ui.components.GalaxyWatchSurface
import com.example.ui.components.PetReactionBurst
import com.example.ui.components.TamagotchiCanvas
import com.example.ui.screens.AiCompanionScreen
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.SanctuaryScreen
import com.example.ui.screens.WatchStudioScreen
import com.example.ui.screens.WellnessTrackerScreen
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.VitalPetTheme

const val ROUTE_SANCTUARY = "sanctuary"
const val ROUTE_GAMES = "games"
const val ROUTE_WELLNESS = "wellness"
const val ROUTE_AI_COACH = "ai_coach"
const val ROUTE_WATCH = "watch"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val destinations = listOf(
    NavDestinationItem(
        route = ROUTE_SANCTUARY,
        labelRes = R.string.nav_sanctuary,
        selectedIcon = Icons.Rounded.Pets,
        unselectedIcon = Icons.Outlined.Pets,
        testTag = "nav_sanctuary"
    ),
    NavDestinationItem(
        route = ROUTE_GAMES,
        labelRes = R.string.nav_games,
        selectedIcon = Icons.Rounded.SportsEsports,
        unselectedIcon = Icons.Outlined.SportsEsports,
        testTag = "nav_games"
    ),
    NavDestinationItem(
        route = ROUTE_WELLNESS,
        labelRes = R.string.nav_wellness,
        selectedIcon = Icons.Rounded.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_wellness"
    ),
    NavDestinationItem(
        route = ROUTE_AI_COACH,
        labelRes = R.string.nav_ai_coach,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_ai_coach"
    ),
    NavDestinationItem(
        route = ROUTE_WATCH,
        labelRes = R.string.nav_watch,
        selectedIcon = Icons.Rounded.Watch,
        unselectedIcon = Icons.Outlined.Watch,
        testTag = "nav_watch"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VitalPetTheme {
                VitalPetRoot()
            }
        }
    }
}

@Composable
fun VitalPetRoot(
    viewModel: MainViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val configuration = LocalConfiguration.current

    LaunchedEffect(state.snackbarEvent) {
        val msg = state.snackbarEvent
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWatchViewport = configuration.isScreenRound || (maxWidth < 280.dp && maxHeight < 280.dp)
        val isWideViewport = maxWidth >= 600.dp

        if (isWatchViewport) {
            // Standalone Galaxy Watch / Wear OS Adaptive Fullscreen Mode
            GalaxyWatchSurface(
                pet = state.pet,
                faceStyle = state.watchPrefs.watchFaceStyle,
                hapticsEnabled = state.watchPrefs.hapticsEnabled,
                reactionBurst = state.reactionBurst,
                reactionNonce = state.reactionNonce,
                diagnosis = state.diagnosis,
                onSmartAction = { action -> viewModel.applySuggestedAction(action) },
                onPetTapped = { viewModel.onPetTapped(source = "Galaxy Watch") },
                onQuickWater = { viewModel.addWater(250, source = "Galaxy Watch") },
                onQuickBreathe = { viewModel.completeBreathingSession(1, source = "Galaxy Watch") },
                onQuickHeartPing = { viewModel.logHeartRate(state.pet.lastHeartRateBpm, source = "Galaxy Watch") },
                isStandaloneWatchDevice = true,
                modifier = Modifier.fillMaxSize()
            )
            return@BoxWithConstraints
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: ROUTE_SANCTUARY

        val onNavigate: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideViewport) {
                    NavigationBar {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onNavigate(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideViewport) {
                    NavigationRail {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onNavigate(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_SANCTUARY,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_SANCTUARY) {
                        SanctuaryScreen(
                            state = state,
                            onPetTapped = { viewModel.onPetTapped("Santuario") },
                            onAddWater = { viewModel.addWater(250, "Santuario") },
                            onAddSteps = { viewModel.addSteps(500, "Santuario") },
                            onCompleteBreathe = { viewModel.completeBreathingSession(1, "Santuario") },
                            onLogSleep = { hours -> viewModel.logSleep(hours, "Santuario") },
                            onRenamePet = { newName -> viewModel.renamePet(newName) },
                            onApplySmartAction = { action -> viewModel.applySuggestedAction(action) },
                            onPlayCatchDrops = { score -> viewModel.playCatchDropsFinished(score) },
                            onPlayMemory = { rounds -> viewModel.playMemoryFinished(rounds) },
                            onPlayDuel = { won, tie -> viewModel.playDuelResult(won, tie) },
                            onOpenGamesHub = { onNavigate(ROUTE_GAMES) },
                            onToggleMusic = { viewModel.toggleLofiMusic() },
                            onNextTrack = { viewModel.nextLofiTrack() },
                            onToggleVoice = { viewModel.toggleVoiceListening() }
                        )
                    }

                    composable(ROUTE_GAMES) {
                        GamesHubScreen(
                            state = state,
                            onPetTapped = { viewModel.onPetTapped("Salón de Juegos") },
                            onPlayCatchDrops = { score -> viewModel.playCatchDropsFinished(score) },
                            onPlayTapBlitz = { score -> viewModel.playTapBlitzFinished(score) },
                            onPlayMemory = { rounds -> viewModel.playMemoryFinished(rounds) },
                            onPlayDuel = { won, tie -> viewModel.playDuelResult(won, tie) },
                            onCreateCustomGame = { game -> viewModel.createCustomGame(game) },
                            onCompleteCustomGame = { game, score -> viewModel.completeCustomGame(game, score) },
                            onDeleteCustomGame = { id -> viewModel.deleteCustomGame(id) }
                        )
                    }

                    composable(ROUTE_WELLNESS) {
                        WellnessTrackerScreen(
                            state = state,
                            onToggleStepSensor = { enabled -> viewModel.setStepSensorEnabled(enabled) },
                            onPermissionResult = { viewModel.refreshPermissions() },
                            onLogHeartRate = { bpm -> viewModel.logHeartRate(bpm, "Galaxy Watch / Manual") },
                            onLogSleep = { hrs -> viewModel.logSleep(hrs, "Manual") },
                            onAddWater = { viewModel.addWater(250, "Bienestar") },
                            onAddSteps = { viewModel.addSteps(500, "Bienestar") },
                            onLogMoodCheckIn = { label, delta -> viewModel.logMoodCheckIn(label, delta) },
                            onApplySmartAction = { action -> viewModel.applySuggestedAction(action) }
                        )
                    }

                    composable(ROUTE_AI_COACH) {
                        AiCompanionScreen(
                            state = state,
                            onRequestInsight = { viewModel.requestDailyAiInsight() },
                            onSendMessage = { msg -> viewModel.sendChatMessage(msg) },
                            onApplySuggestedAction = { action -> viewModel.applySuggestedAction(action) }
                        )
                    }

                    composable(ROUTE_WATCH) {
                        WatchStudioScreen(
                            state = state,
                            onPetTappedFromWatch = { viewModel.onPetTapped("Galaxy Watch") },
                            onWatchQuickWater = { viewModel.addWater(250, "Galaxy Watch") },
                            onWatchQuickBreathe = { viewModel.completeBreathingSession(1, "Galaxy Watch") },
                            onWatchQuickHeartPing = {
                                viewModel.logHeartRate(state.pet.lastHeartRateBpm, "Galaxy Watch")
                            },
                            onWatchFaceSelected = { style -> viewModel.setWatchFaceStyle(style) },
                            onSendTestPush = { viewModel.sendTestWatchPushNotification() },
                            onPermissionRefresh = { viewModel.refreshPermissions() },
                            onNotificationsToggle = { enabled -> viewModel.setNotificationsEnabled(enabled) },
                            onIntervalSelected = { hrs -> viewModel.setReminderIntervalHours(hrs) },
                            onBridgedActionsToggle = { enabled -> viewModel.setBridgedWatchActions(enabled) },
                            onHapticsToggle = { enabled -> viewModel.setHapticsEnabled(enabled) },
                            onApplySmartAction = { action -> viewModel.applySuggestedAction(action) }
                        )
                    }
                }
            }
        }

        state.levelUpEvent?.let { event ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissLevelUpEvent() },
                title = { Text("¡${state.pet.name} subió al Nivel ${event.newLevel}!") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TamagotchiCanvas(
                            stage = event.newStage,
                            level = event.newLevel,
                            mood = PetMood.RADIANT,
                            reactionBurst = PetReactionBurst.SPARKLE,
                            reactionNonce = 1,
                            hapticsEnabled = state.watchPrefs.hapticsEnabled,
                            onPetTapped = {},
                            modifier = Modifier.size(160.dp)
                        )
                        Text(
                            text = "Nuevo rasgo visual desbloqueado:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = event.unlockedTrait,
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberGlow
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissLevelUpEvent() },
                        modifier = Modifier.testTag("dismiss_level_up_btn")
                    ) {
                        Text("¡Genial!")
                    }
                }
            )
        }
    }
}
