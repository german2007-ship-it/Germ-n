package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SmartDiagnosis
import com.example.data.SmartWellnessEngine
import com.example.data.WellnessRepository
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CustomGameEntity
import com.example.data.local.PetStateEntity
import com.example.data.local.VitalPetDatabase
import com.example.data.local.WatchFaceStyle
import com.example.data.local.WatchPreferences
import com.example.data.local.WatchPreferencesRepository
import com.example.data.local.WellnessLogEntity
import com.example.notifications.NotificationHelper
import com.example.notifications.WellnessReminderWorker
import com.example.audio.LofiMusicPlayer
import com.example.audio.LofiTrack
import com.example.audio.MochiVoiceAssistant
import com.example.sensors.SensorCapabilities
import com.example.sensors.WellnessSensorManager
import com.example.ui.components.PetReactionBurst
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface AiInsightState {
    data object Idle : AiInsightState
    data object Loading : AiInsightState
    data class Success(val message: String, val suggestedAction: String?) : AiInsightState
    data class Error(val message: String) : AiInsightState
}

data class LevelUpEvent(
    val newLevel: Int,
    val newStage: com.example.data.local.PetStage,
    val unlockedTrait: String
)

data class MainUiState(
    val pet: PetStateEntity = PetStateEntity(),
    val recentLogs: List<WellnessLogEntity> = emptyList(),
    val chatMessages: List<ChatMessageEntity> = emptyList(),
    val watchPrefs: WatchPreferences = WatchPreferences(),
    val diagnosis: SmartDiagnosis = SmartWellnessEngine.evaluate(PetStateEntity(), emptyList()),
    val sensorCapabilities: SensorCapabilities = SensorCapabilities(
        hasStepCounter = false,
        hasHeartRateSensor = false,
        hasActivityRecognitionPermission = false,
        hasBodySensorsPermission = false
    ),
    val hasNotificationPermission: Boolean = false,
    val aiInsight: AiInsightState = AiInsightState.Idle,
    val isSendingChat: Boolean = false,
    val reactionBurst: PetReactionBurst = PetReactionBurst.NONE,
    val reactionNonce: Int = 0,
    val customGames: List<CustomGameEntity> = emptyList(),
    val levelUpEvent: LevelUpEvent? = null,
    val snackbarEvent: String? = null,
    val isMusicPlaying: Boolean = false,
    val currentTrackTitle: String = "Starlight Lofi Chill",
    val isListeningVoice: Boolean = false
)

class MainViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val dao = VitalPetDatabase.getInstance(appContext).vitalPetDao()
    private val wellnessRepository = WellnessRepository(dao)
    private val watchPrefsRepository = WatchPreferencesRepository(appContext)
    private val sensorManager = WellnessSensorManager(appContext)
    private val aiRepository: AiRepository = PlaceholderAiRepository()
    private val lofiPlayer = LofiMusicPlayer(appContext)
    private val voiceAssistant = MochiVoiceAssistant(appContext) { spoken: String ->
        _snackbarEvent.value = "¡Mochi escuchó: \"$spoken\"!"
        onPetTapped("Voz: Mochi")
    }

    private val _aiInsight = MutableStateFlow<AiInsightState>(AiInsightState.Idle)
    private val _isSendingChat = MutableStateFlow(false)
    private val _reactionBurst = MutableStateFlow(PetReactionBurst.NONE)
    private val _reactionNonce = MutableStateFlow(0)
    private val _levelUpEvent = MutableStateFlow<LevelUpEvent?>(null)
    private val _snackbarEvent = MutableStateFlow<String?>(null)
    private val _sensorCapabilities = MutableStateFlow(sensorManager.getCapabilities())
    private val _hasNotificationPermission = MutableStateFlow(
        NotificationHelper.hasNotificationPermission(appContext)
    )
    private val _isMusicPlaying = MutableStateFlow(false)
    private val _currentTrackTitle = MutableStateFlow(lofiPlayer.currentTrack.title)
    private val _isListeningVoice = MutableStateFlow(false)

    private var stepSensorJob: Job? = null
    private var heartRateSensorJob: Job? = null

    val uiState: StateFlow<MainUiState> = combine(
        wellnessRepository.petState,
        wellnessRepository.recentLogs,
        wellnessRepository.chatMessages,
        watchPrefsRepository.preferences,
        _aiInsight,
        _isSendingChat,
        _reactionBurst,
        _reactionNonce,
        _levelUpEvent,
        _snackbarEvent,
        _sensorCapabilities,
        _hasNotificationPermission,
        wellnessRepository.customGames,
        _isMusicPlaying,
        _currentTrackTitle,
        _isListeningVoice
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val pet = values[0] as PetStateEntity
        @Suppress("UNCHECKED_CAST")
        val logs = values[1] as List<WellnessLogEntity>
        @Suppress("UNCHECKED_CAST")
        val customGames = values[12] as List<CustomGameEntity>
        MainUiState(
            pet = pet,
            recentLogs = logs,
            chatMessages = values[2] as List<ChatMessageEntity>,
            watchPrefs = values[3] as WatchPreferences,
            diagnosis = SmartWellnessEngine.evaluate(pet, logs),
            aiInsight = values[4] as AiInsightState,
            isSendingChat = values[5] as Boolean,
            reactionBurst = values[6] as PetReactionBurst,
            reactionNonce = values[7] as Int,
            customGames = customGames,
            levelUpEvent = values[8] as LevelUpEvent?,
            snackbarEvent = values[9] as String?,
            sensorCapabilities = values[10] as SensorCapabilities,
            hasNotificationPermission = values[11] as Boolean,
            isMusicPlaying = values[13] as Boolean,
            currentTrackTitle = values[14] as String,
            isListeningVoice = values[15] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            wellnessRepository.ensureInitialized()
            NotificationHelper.ensureChannels(appContext)
            val prefs = watchPrefsRepository.preferences.first()
            WellnessReminderWorker.schedule(
                context = appContext,
                intervalHours = prefs.reminderIntervalHours,
                enabled = prefs.notificationsEnabled
            )
            val caps = sensorManager.getCapabilities()
            if (prefs.stepSensorEnabled && caps.hasActivityRecognitionPermission) {
                startStepSensorCollection()
            }
            if (caps.hasHeartRateSensor && caps.hasBodySensorsPermission) {
                startHeartRateSensorCollection()
            }
        }
    }

    fun refreshPermissions() {
        val caps = sensorManager.getCapabilities()
        _sensorCapabilities.value = caps
        _hasNotificationPermission.value = NotificationHelper.hasNotificationPermission(appContext)
        if (caps.hasHeartRateSensor && caps.hasBodySensorsPermission && heartRateSensorJob == null) {
            startHeartRateSensorCollection()
        }
    }

    fun clearSnackbar() {
        _snackbarEvent.value = null
    }

    fun dismissLevelUpEvent() {
        _levelUpEvent.value = null
    }

    private fun triggerReaction(burst: PetReactionBurst) {
        _reactionBurst.value = burst
        _reactionNonce.value += 1
    }

    private fun checkLevelUp(previousLevel: Int, updated: PetStateEntity) {
        if (updated.level > previousLevel) {
            _levelUpEvent.value = LevelUpEvent(
                newLevel = updated.level,
                newStage = updated.stage,
                unlockedTrait = updated.unlockedTraitLabel
            )
            triggerReaction(PetReactionBurst.SPARKLE)
        }
    }

    fun onPetTapped(source: String = "Tacto") {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val updated = wellnessRepository.petMochi(source)
            triggerReaction(PetReactionBurst.HEART)
            checkLevelUp(prev, updated)
        }
    }

    fun addWater(amountMl: Int = 250, source: String = "Santuario") {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val updated = wellnessRepository.addWater(amountMl, source)
            triggerReaction(PetReactionBurst.WATER)
            _snackbarEvent.value = "+$amountMl ml registrados • Hidratación al ${updated.hydration}%"
            checkLevelUp(prev, updated)
        }
    }

    fun addSteps(deltaSteps: Int = 500, source: String = "Manual") {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val updated = wellnessRepository.addSteps(deltaSteps, source)
            triggerReaction(PetReactionBurst.SPARKLE)
            _snackbarEvent.value = "+$deltaSteps pasos • Vitalidad al ${updated.vitality}%"
            checkLevelUp(prev, updated)
        }
    }

    fun completeBreathingSession(minutes: Int = 1, source: String = "Santuario") {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val updated = wellnessRepository.logBreathingSession(minutes, source)
            triggerReaction(PetReactionBurst.ZEN)
            _snackbarEvent.value = "Respiración completada • Calma al ${updated.calm}%"
            checkLevelUp(prev, updated)
        }
    }

    fun logSleep(hours: Float, source: String = "Manual") {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val updated = wellnessRepository.logRestAndSleep(hours, source)
            triggerReaction(PetReactionBurst.ZEN)
            _snackbarEvent.value = "Descanso (${String.format("%.1f", hours)}h) guardado • Vitalidad ${updated.vitality}%"
            checkLevelUp(prev, updated)
        }
    }

    fun logHeartRate(bpm: Int, source: String = "Galaxy Watch") {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val updated = wellnessRepository.logHeartRate(bpm, source)
            triggerReaction(PetReactionBurst.HEART)
            _snackbarEvent.value = "Pulso $bpm BPM registrado"
            checkLevelUp(prev, updated)
        }
    }

    fun logMoodCheckIn(moodLabel: String, calmDelta: Int) {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val updated = wellnessRepository.logMoodCheckIn(moodLabel, calmDelta)
            triggerReaction(if (calmDelta >= 0) PetReactionBurst.ZEN else PetReactionBurst.HEART)
            _snackbarEvent.value = if (calmDelta < 0) {
                "Registrado ($moodLabel) • ${updated.name} sugiere 1 min de calma"
            } else {
                "Estado '$moodLabel' guardado • Calma al ${updated.calm}%"
            }
            checkLevelUp(prev, updated)
        }
    }

    fun playCatchDropsFinished(score: Int) {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val xp = (18 + score / 4).coerceIn(18, 60)
            val updated = wellnessRepository.recordMiniGameReward(
                gameTitle = "Juego: Atrapa Gotas",
                scoreText = "$score pts",
                xpEarned = xp,
                affectionBoost = 12,
                hydrationBoost = 10,
                vitalityBoost = 4
            )
            triggerReaction(PetReactionBurst.WATER)
            _snackbarEvent.value = "¡$score pts en Atrapa Gotas! +$xp XP y +12% afecto"
            checkLevelUp(prev, updated)
        }
    }

    fun playMemoryFinished(roundsCleared: Int) {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val xp = (20 + roundsCleared * 10).coerceIn(20, 55)
            val updated = wellnessRepository.recordMiniGameReward(
                gameTitle = "Juego: Memoria de Luz",
                scoreText = "$roundsCleared rondas",
                xpEarned = xp,
                affectionBoost = 10,
                calmBoost = 14
            )
            triggerReaction(PetReactionBurst.ZEN)
            _snackbarEvent.value = "¡Memoria completada! +$xp XP y +14% calma"
            checkLevelUp(prev, updated)
        }
    }

    fun playDuelResult(won: Boolean, tie: Boolean) {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val xp = when {
                won -> 28
                tie -> 18
                else -> 12
            }
            val label = when {
                won -> "Victoria"
                tie -> "Empate"
                else -> "Partida"
            }
            val updated = wellnessRepository.recordMiniGameReward(
                gameTitle = "Duelo Agua-Brote-Sol",
                scoreText = label,
                xpEarned = xp,
                affectionBoost = if (won) 10 else 6,
                vitalityBoost = 4
            )
            triggerReaction(if (won) PetReactionBurst.SPARKLE else PetReactionBurst.HEART)
            checkLevelUp(prev, updated)
        }
    }

    fun playTapBlitzFinished(score: Int) {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val xp = (18 + score / 5).coerceIn(18, 60)
            val updated = wellnessRepository.recordMiniGameReward(
                gameTitle = "Juego: Estrella Veloz",
                scoreText = "$score pts",
                xpEarned = xp,
                affectionBoost = 10,
                vitalityBoost = 12
            )
            triggerReaction(PetReactionBurst.SPARKLE)
            _snackbarEvent.value = "¡$score pts en Estrella Veloz! +$xp XP y +12% vitalidad"
            checkLevelUp(prev, updated)
        }
    }

    fun createCustomGame(game: CustomGameEntity) {
        viewModelScope.launch {
            wellnessRepository.saveCustomGame(game)
            _snackbarEvent.value = "Juego '${game.title}' agregado a tu salón"
        }
    }

    fun completeCustomGame(game: CustomGameEntity, score: Int) {
        viewModelScope.launch {
            val prev = wellnessRepository.getPetStateSnapshot().level
            val updated = wellnessRepository.completeCustomGame(game, score)
            triggerReaction(PetReactionBurst.SPARKLE)
            _snackbarEvent.value = "¡$score pts en ${game.title}! ${updated.name} ganó XP"
            checkLevelUp(prev, updated)
        }
    }

    fun deleteCustomGame(gameId: Long) {
        viewModelScope.launch {
            wellnessRepository.deleteCustomGame(gameId)
            _snackbarEvent.value = "Juego eliminado"
        }
    }

    fun renamePet(newName: String) {
        viewModelScope.launch {
            wellnessRepository.renamePet(newName)
            _snackbarEvent.value = "Nombre actualizado"
        }
    }

    fun requestDailyAiInsight() {
        viewModelScope.launch {
            _aiInsight.value = AiInsightState.Loading
            try {
                val pet = wellnessRepository.getPetStateSnapshot()
                val logs = wellnessRepository.getRecentLogsSnapshot()
                val reply = aiRepository.generateDailyWellnessInsight(pet, logs)
                _aiInsight.value = AiInsightState.Success(reply.message, reply.suggestedAction)
            } catch (e: Exception) {
                _aiInsight.value = AiInsightState.Error(
                    e.localizedMessage ?: "No se pudo generar el análisis."
                )
            }
        }
    }

    fun sendChatMessage(messageText: String) {
        val trimmed = messageText.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            _isSendingChat.value = true
            try {
                wellnessRepository.saveChatMessage(isFromUser = true, text = trimmed)
                val pet = wellnessRepository.getPetStateSnapshot()
                val logs = wellnessRepository.getRecentLogsSnapshot()
                val reply = aiRepository.askWellnessCompanion(trimmed, pet, logs)
                wellnessRepository.saveChatMessage(
                    isFromUser = false,
                    text = reply.message,
                    suggestedAction = reply.suggestedAction,
                    isSampleNotice = reply.isSampleMode
                )
            } finally {
                _isSendingChat.value = false
            }
        }
    }

    fun applySuggestedAction(action: String) {
        when {
            "250" in action || "Beber" in action -> addWater(250, source = "Sugerencia inteligente")
            "pasos" in action -> addSteps(500, source = "Sugerencia inteligente")
            "descanso" in action -> logSleep(8.0f, source = "Sugerencia inteligente")
            else -> completeBreathingSession(1, source = "Sugerencia inteligente")
        }
    }

    fun sendTestWatchPushNotification() {
        viewModelScope.launch {
            val pet = wellnessRepository.getPetStateSnapshot()
            val prefs = watchPrefsRepository.preferences.first()
            val posted = NotificationHelper.postWatchBridgedWellnessNotification(
                context = appContext,
                pet = pet,
                includeWatchActions = prefs.bridgedWatchActionsEnabled,
                customHeadline = null
            )
            _snackbarEvent.value = if (posted) {
                "Notificación inteligente enviada al teléfono y Galaxy Watch"
            } else {
                "Activa el permiso de notificaciones primero"
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            watchPrefsRepository.setNotificationsEnabled(enabled)
            val interval = watchPrefsRepository.preferences.first().reminderIntervalHours
            WellnessReminderWorker.schedule(appContext, interval, enabled)
        }
    }

    fun setReminderIntervalHours(hours: Int) {
        viewModelScope.launch {
            watchPrefsRepository.setReminderIntervalHours(hours)
            val enabled = watchPrefsRepository.preferences.first().notificationsEnabled
            WellnessReminderWorker.schedule(appContext, hours, enabled)
        }
    }

    fun setBridgedWatchActions(enabled: Boolean) {
        viewModelScope.launch { watchPrefsRepository.setBridgedWatchActions(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { watchPrefsRepository.setHapticsEnabled(enabled) }
    }

    fun setWatchFaceStyle(style: WatchFaceStyle) {
        viewModelScope.launch { watchPrefsRepository.setWatchFaceStyle(style) }
    }

    fun setStepSensorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            watchPrefsRepository.setStepSensorEnabled(enabled)
            refreshPermissions()
            if (enabled) {
                startStepSensorCollection()
            } else {
                stepSensorJob?.cancel()
                stepSensorJob = null
            }
        }
    }

    private fun startStepSensorCollection() {
        val caps = sensorManager.getCapabilities()
        _sensorCapabilities.value = caps
        if (!caps.hasStepCounter || !caps.hasActivityRecognitionPermission) return

        stepSensorJob?.cancel()
        stepSensorJob = viewModelScope.launch {
            sensorManager.observeRawStepCounter().collect { totalSinceBoot ->
                val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val prefs = watchPrefsRepository.preferences.first()
                var baseline = prefs.stepBaseline
                if (prefs.stepBaselineDate != todayKey || baseline < 0 || totalSinceBoot < baseline) {
                    baseline = totalSinceBoot
                    watchPrefsRepository.updateStepBaseline(baseline, todayKey)
                }
                val stepsToday = (totalSinceBoot - baseline).coerceAtLeast(0)
                if (stepsToday > 0) {
                    wellnessRepository.updateSensorSteps(stepsToday)
                }
            }
        }
    }

    private fun startHeartRateSensorCollection() {
        val caps = sensorManager.getCapabilities()
        if (!caps.hasHeartRateSensor || !caps.hasBodySensorsPermission) return

        heartRateSensorJob?.cancel()
        heartRateSensorJob = viewModelScope.launch {
            var lastLoggedMs = 0L
            sensorManager.observeHeartRateSensor().collect { bpm ->
                val now = System.currentTimeMillis()
                if (now - lastLoggedMs > 15_000L) {
                    lastLoggedMs = now
                    wellnessRepository.logHeartRate(bpm, source = "Sensor Galaxy Watch")
                }
            }
        }
    }

    fun toggleLofiMusic() {
        lofiPlayer.playPause { playing: Boolean ->
            _isMusicPlaying.value = playing
            _currentTrackTitle.value = lofiPlayer.currentTrack.title
            if (playing) {
                triggerReaction(PetReactionBurst.MUSIC)
                _snackbarEvent.value = "🎶 Reproduciendo: ${lofiPlayer.currentTrack.title}"
            } else {
                _snackbarEvent.value = "Música pausada"
            }
        }
    }

    fun nextLofiTrack() {
        lofiPlayer.nextTrack { playing: Boolean, track: LofiTrack ->
            _isMusicPlaying.value = playing
            _currentTrackTitle.value = track.title
            _snackbarEvent.value = "🎶 ${track.title} - ${track.artist}"
        }
    }

    fun toggleVoiceListening() {
        if (voiceAssistant.isListening) {
            voiceAssistant.stopListening()
            _isListeningVoice.value = false
            _snackbarEvent.value = "Asistente de voz detenido"
        } else {
            voiceAssistant.startListening { listening: Boolean ->
                _isListeningVoice.value = listening
                if (listening) {
                    _snackbarEvent.value = "🎤 Escuchando a Mochi... Di '¡Hola Mochi!'"
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        lofiPlayer.stop()
        voiceAssistant.stopListening()
    }
}

