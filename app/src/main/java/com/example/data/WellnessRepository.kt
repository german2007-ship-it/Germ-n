package com.example.data

import com.example.data.local.ChatMessageEntity
import com.example.data.local.CustomGameEntity
import com.example.data.local.GameRewardStat
import com.example.data.local.PetStateEntity
import com.example.data.local.VitalPetDao
import com.example.data.local.WellnessCategory
import com.example.data.local.WellnessLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.max
import kotlin.math.min

class WellnessRepository(private val dao: VitalPetDao) {

    val petState: Flow<PetStateEntity> = dao.observePetState().map { existing ->
        existing ?: PetStateEntity()
    }

    val recentLogs: Flow<List<WellnessLogEntity>> = dao.observeRecentLogs()

    val chatMessages: Flow<List<ChatMessageEntity>> = dao.observeMessages()

    val customGames: Flow<List<CustomGameEntity>> = dao.observeCustomGames()

    suspend fun ensureInitialized() {
        val current = dao.getPetStateOnce()
        if (current == null) {
            val initial = PetStateEntity()
            dao.upsertPetState(initial)
            dao.insertLog(
                WellnessLogEntity(
                    category = WellnessCategory.PET_CARE.name,
                    title = "Llegó Mochi al santuario",
                    valueText = "Nivel ${initial.level}",
                    source = "Sistema"
                )
            )
            dao.insertMessage(
                ChatMessageEntity(
                    isFromUser = false,
                    text = "¡Hola! Soy Mochi, tu compañero de bienestar. Cuida tu hidratación, pasos y pausas de respiración para ayudarme a evolucionar.",
                    suggestedAction = "Beber 250 ml",
                    isSampleNotice = true
                )
            )
        } else {
            applyGentleTimeDecay(current)
        }
    }

    private suspend fun applyGentleTimeDecay(current: PetStateEntity) {
        val now = System.currentTimeMillis()
        val elapsedHours = ((now - current.lastUpdatedMillis) / (1000f * 60f * 60f)).coerceAtLeast(0f)
        if (elapsedHours >= 1f) {
            val hydrationDrop = (elapsedHours * 3f).toInt()
            val vitalityDrop = (elapsedHours * 2f).toInt()
            val calmDrop = (elapsedHours * 1.5f).toInt()
            val updated = current.copy(
                hydration = (current.hydration - hydrationDrop).coerceIn(20, 100),
                vitality = (current.vitality - vitalityDrop).coerceIn(20, 100),
                calm = (current.calm - calmDrop).coerceIn(25, 100),
                lastUpdatedMillis = now
            )
            dao.upsertPetState(updated)
        }
    }

    suspend fun getPetStateSnapshot(): PetStateEntity {
        ensureInitialized()
        return dao.getPetStateOnce() ?: PetStateEntity()
    }

    suspend fun getRecentLogsSnapshot(): List<WellnessLogEntity> = dao.getRecentLogsOnce()

    suspend fun addWater(amountMl: Int = 250, source: String = "Manual"): PetStateEntity {
        val current = getPetStateSnapshot()
        val gainedXp = 18
        val updated = applyXp(
            current.copy(
                waterTodayMl = current.waterTodayMl + amountMl,
                hydration = min(100, current.hydration + 16),
                vitality = min(100, current.vitality + 4),
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            gainedXp
        )
        dao.upsertPetState(updated)
        dao.insertLog(
            WellnessLogEntity(
                category = WellnessCategory.WATER.name,
                title = "Hidratación registrada",
                valueText = "+$amountMl ml",
                source = source
            )
        )
        return updated
    }

    suspend fun addSteps(deltaSteps: Int = 500, source: String = "Manual"): PetStateEntity {
        if (deltaSteps <= 0) return getPetStateSnapshot()
        val current = getPetStateSnapshot()
        val newSteps = current.stepsToday + deltaSteps
        val vitalityBoost = max(4, (deltaSteps / 120))
        val gainedXp = max(10, deltaSteps / 35)
        val updated = applyXp(
            current.copy(
                stepsToday = newSteps,
                vitality = min(100, current.vitality + vitalityBoost),
                hydration = max(15, current.hydration - 2),
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            gainedXp
        )
        dao.upsertPetState(updated)
        dao.insertLog(
            WellnessLogEntity(
                category = WellnessCategory.STEPS.name,
                title = "Movimiento activo",
                valueText = "+$deltaSteps pasos",
                source = source
            )
        )
        return updated
    }

    suspend fun updateSensorSteps(totalStepsToday: Int): PetStateEntity {
        val current = getPetStateSnapshot()
        if (totalStepsToday <= current.stepsToday) return current
        val delta = totalStepsToday - current.stepsToday
        val gainedXp = (delta / 40).coerceIn(2, 40)
        val updated = applyXp(
            current.copy(
                stepsToday = totalStepsToday,
                vitality = min(100, current.vitality + (delta / 150).coerceAtLeast(1)),
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            gainedXp
        )
        dao.upsertPetState(updated)
        return updated
    }

    suspend fun logBreathingSession(minutes: Int = 1, source: String = "Santuario"): PetStateEntity {
        val current = getPetStateSnapshot()
        val updated = applyXp(
            current.copy(
                calm = min(100, current.calm + 18),
                affection = min(100, current.affection + 8),
                mindfulMinutesToday = current.mindfulMinutesToday + minutes,
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            25
        )
        dao.upsertPetState(updated)
        dao.insertLog(
            WellnessLogEntity(
                category = WellnessCategory.BREATHE.name,
                title = "Pausa de respiración",
                valueText = "$minutes min",
                source = source
            )
        )
        return updated
    }

    suspend fun petMochi(source: String = "Tacto"): PetStateEntity {
        val current = getPetStateSnapshot()
        val updated = applyXp(
            current.copy(
                affection = min(100, current.affection + 8),
                calm = min(100, current.calm + 4),
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            8
        )
        dao.upsertPetState(updated)
        return updated
    }

    suspend fun logRestAndSleep(hours: Float, source: String = "Manual"): PetStateEntity {
        val current = getPetStateSnapshot()
        val updated = applyXp(
            current.copy(
                sleepHours = hours.coerceIn(1f, 14f),
                vitality = min(100, current.vitality + 20),
                calm = min(100, current.calm + 12),
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            24
        )
        dao.upsertPetState(updated)
        dao.insertLog(
            WellnessLogEntity(
                category = WellnessCategory.SLEEP.name,
                title = "Descanso registrado",
                valueText = String.format("%.1f h", hours),
                source = source
            )
        )
        return updated
    }

    suspend fun logHeartRate(bpm: Int, source: String = "Galaxy Watch"): PetStateEntity {
        val clamped = bpm.coerceIn(40, 200)
        val current = getPetStateSnapshot()
        val calmDelta = if (clamped in 55..82) 6 else -2
        val updated = applyXp(
            current.copy(
                lastHeartRateBpm = clamped,
                calm = (current.calm + calmDelta).coerceIn(20, 100),
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            12
        )
        dao.upsertPetState(updated)
        dao.insertLog(
            WellnessLogEntity(
                category = WellnessCategory.HEART_RATE.name,
                title = "Frecuencia cardíaca",
                valueText = "$clamped BPM",
                source = source
            )
        )
        return updated
    }

    suspend fun logMoodCheckIn(moodLabel: String, calmDelta: Int, source: String = "Check-in"): PetStateEntity {
        val current = getPetStateSnapshot()
        val updated = applyXp(
            current.copy(
                calm = (current.calm + calmDelta).coerceIn(15, 100),
                affection = min(100, current.affection + 6),
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            14
        )
        dao.upsertPetState(updated)
        dao.insertLog(
            WellnessLogEntity(
                category = WellnessCategory.MOOD.name,
                title = "Estado emocional",
                valueText = moodLabel,
                source = source
            )
        )
        return updated
    }

    suspend fun recordMiniGameReward(
        gameTitle: String,
        scoreText: String,
        xpEarned: Int,
        affectionBoost: Int,
        hydrationBoost: Int = 0,
        calmBoost: Int = 0,
        vitalityBoost: Int = 0,
        source: String = "Mini-juego"
    ): PetStateEntity {
        val current = getPetStateSnapshot()
        val updated = applyXp(
            current.copy(
                affection = min(100, current.affection + affectionBoost),
                hydration = min(100, current.hydration + hydrationBoost),
                calm = min(100, current.calm + calmBoost),
                vitality = min(100, current.vitality + vitalityBoost),
                lastUpdatedMillis = System.currentTimeMillis()
            ),
            xpEarned
        )
        dao.upsertPetState(updated)
        dao.insertLog(
            WellnessLogEntity(
                category = WellnessCategory.PET_CARE.name,
                title = gameTitle,
                valueText = "$scoreText (+$xpEarned XP)",
                source = source
            )
        )
        return updated
    }

    suspend fun saveCustomGame(game: CustomGameEntity): Long {
        return dao.insertCustomGame(game)
    }

    suspend fun deleteCustomGame(gameId: Long) {
        dao.deleteCustomGame(gameId)
    }

    suspend fun completeCustomGame(game: CustomGameEntity, score: Int): PetStateEntity {
        dao.recordCustomGamePlay(game.id, score)
        val xp = (20 + score / 4).coerceIn(20, 65)
        val reward = game.parsedReward
        return recordMiniGameReward(
            gameTitle = "Juego: ${game.title}",
            scoreText = "$score pts",
            xpEarned = xp,
            affectionBoost = if (reward == GameRewardStat.AFFECTION) 14 else 8,
            hydrationBoost = if (reward == GameRewardStat.HYDRATION) 14 else 0,
            vitalityBoost = if (reward == GameRewardStat.VITALITY) 14 else 2,
            calmBoost = if (reward == GameRewardStat.CALM) 14 else 0,
            source = "Juego propio"
        )
    }

    suspend fun renamePet(newName: String) {
        val trimmed = newName.trim().take(18)
        if (trimmed.isEmpty()) return
        val current = getPetStateSnapshot()
        dao.upsertPetState(current.copy(name = trimmed))
    }

    suspend fun saveChatMessage(
        isFromUser: Boolean,
        text: String,
        suggestedAction: String? = null,
        isSampleNotice: Boolean = false
    ) {
        dao.insertMessage(
            ChatMessageEntity(
                isFromUser = isFromUser,
                text = text,
                suggestedAction = suggestedAction,
                isSampleNotice = isSampleNotice
            )
        )
    }

    private fun applyXp(state: PetStateEntity, gainedXp: Int): PetStateEntity {
        var xp = state.xp + gainedXp
        var level = state.level
        while (xp >= level * 70) {
            xp -= level * 70
            level += 1
        }
        return state.copy(xp = xp, level = level)
    }
}
