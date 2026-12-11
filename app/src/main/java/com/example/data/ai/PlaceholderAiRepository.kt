package com.example.data.ai

import com.example.data.NudgeCategory
import com.example.data.SmartWellnessEngine
import com.example.data.local.PetStateEntity
import com.example.data.local.WellnessLogEntity
import kotlinx.coroutines.delay

/**
 * Local sample-mode implementation used when Firebase AI Logic is not enabled.
 * Uses SmartWellnessEngine circadian and telemetry analysis while clearly labeling
 * every response as sample mode.
 */
class PlaceholderAiRepository : AiRepository {

    override suspend fun askWellnessCompanion(
        userMessage: String,
        pet: PetStateEntity,
        recentLogs: List<WellnessLogEntity>
    ): AiCompanionReply {
        delay(350)
        val lower = userMessage.lowercase()
        val diagnosis = SmartWellnessEngine.evaluate(pet, recentLogs)
        val waterRemaining = (pet.waterGoalMl - pet.waterTodayMl).coerceAtLeast(0)
        val stepsRemaining = (pet.stepGoal - pet.stepsToday).coerceAtLeast(0)

        return when {
            "agua" in lower || "hidrat" in lower || "sed" in lower || "beber" in lower -> AiCompanionReply(
                message = "[Modo muestra] En esta fase (${diagnosis.circadianPhaseLabel}), llevas ${pet.waterTodayMl} de ${pet.waterGoalMl} ml. " +
                    if (waterRemaining > 0) {
                        "Te faltan $waterRemaining ml hoy. Tomar 250 ml ahora elevará mi hidratación (${pet.hydration}%) y tu enfoque."
                    } else {
                        "¡Meta de agua completada! Tu constancia mantiene mi aura al máximo."
                    },
                suggestedAction = if (waterRemaining > 0) "Beber 250 ml" else null,
                isSampleMode = true
            )

            "estres" in lower || "estrés" in lower || "ansie" in lower || "respir" in lower || "calma" in lower || "pulso" in lower || "bpm" in lower -> AiCompanionReply(
                message = "[Modo muestra] Tu pulso reciente es ${pet.lastHeartRateBpm} BPM y tu calma está en ${pet.calm}%. " +
                    "Te recomiendo 3 ciclos de respiración 4-3-5 (1 minuto): inhala lento, sostén y suelta los hombros. También puedes activarlo desde el Galaxy Watch.",
                suggestedAction = "Iniciar respiración",
                isSampleMode = true
            )

            "sueño" in lower || "sueno" in lower || "dorm" in lower || "cans" in lower || "fatiga" in lower -> AiCompanionReply(
                message = "[Modo muestra] Tu último sueño registrado es de ${String.format("%.1f", pet.sleepHours)} h y tu índice de preparación es ${diagnosis.readinessScore}/100. " +
                    if (pet.sleepHours < 7f) {
                        "Dormiste por debajo de 7h; baja el brillo de pantallas antes de acostarte y registra hoy un descanso reparador."
                    } else {
                        "Buen descanso base. Mantén tu horario fijo para proteger tu racha de ${pet.streakDays} días."
                    },
                suggestedAction = "Registrar descanso",
                isSampleMode = true
            )

            "watch" in lower || "reloj" in lower || "galaxy" in lower || "pasos" in lower || "caminar" in lower -> AiCompanionReply(
                message = "[Modo muestra] Llevas ${pet.stepsToday} de ${pet.stepGoal} pasos hoy. " +
                    if (stepsRemaining > 0) {
                        "Faltan $stepsRemaining pasos para la meta. En la pestaña Galaxy Watch puedes usar la esfera Vital Ring y recibir acciones rápidas directo en la muñeca."
                    } else {
                        "¡Meta de pasos superada! Tu actividad mantiene mi vitalidad en ${pet.vitality}%."
                    },
                suggestedAction = if (stepsRemaining > 0) "Sumar +500 pasos" else null,
                isSampleMode = true
            )

            "evoluc" in lower || "nivel" in lower || "xp" in lower -> AiCompanionReply(
                message = "[Modo muestra] Estoy en Nivel ${pet.level} (${pet.stage.name}). ${SmartWellnessEngine.nextStageHint(pet)}. " +
                    "Cada registro de agua, pasos, respiración o pulso en tu reloj me da XP real.",
                suggestedAction = diagnosis.suggestedActionLabel,
                isSampleMode = true
            )

            else -> AiCompanionReply(
                message = "[Modo muestra] Diagnóstico (${diagnosis.circadianPhaseLabel}) • Preparación ${diagnosis.readinessScore}/100: ${diagnosis.primaryRecommendation}",
                suggestedAction = diagnosis.suggestedActionLabel,
                isSampleMode = true
            )
        }
    }

    override suspend fun generateDailyWellnessInsight(
        pet: PetStateEntity,
        recentLogs: List<WellnessLogEntity>
    ): AiCompanionReply {
        delay(320)
        val diagnosis = SmartWellnessEngine.evaluate(pet, recentLogs)
        val alertsText = if (diagnosis.alerts.isNotEmpty()) {
            " Señales detectadas: " + diagnosis.alerts.joinToString(" ")
        } else {
            " Sin alertas de desequilibrio en tus métricas."
        }

        val action = when (diagnosis.nudgeCategory) {
            NudgeCategory.HYDRATION -> "Beber 250 ml"
            NudgeCategory.MOVEMENT -> "Sumar +500 pasos"
            NudgeCategory.CALM_BREATHING -> "Iniciar respiración"
            NudgeCategory.SLEEP_RECOVERY -> "Registrar descanso"
            NudgeCategory.STREAK_PRAISE -> diagnosis.suggestedActionLabel
        }

        return AiCompanionReply(
            message = "[Análisis de muestra • ${diagnosis.circadianPhaseLabel}] Preparación: ${diagnosis.readinessScore}/100. ${diagnosis.primaryRecommendation}$alertsText",
            suggestedAction = action,
            isSampleMode = true
        )
    }
}
