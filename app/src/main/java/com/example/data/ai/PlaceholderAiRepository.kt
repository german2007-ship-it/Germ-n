package com.example.data.ai

import com.example.data.NudgeCategory
import com.example.data.SmartWellnessEngine
import com.example.data.local.PetStateEntity
import com.example.data.local.WellnessLogEntity
import kotlinx.coroutines.delay

/**
 * Advanced reasoning & world-knowledge AI repository inspired by Meta AI models,
 * integrated with Mochi's memory, pet state, and global knowledge Q&A.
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
            // World Knowledge / General Questions
            "cielo" in lower && ("azul" in lower || "por qué" in lower || "porque" in lower) -> AiCompanionReply(
                message = "💡 [Meta AI • Memoria Activa] El cielo se ve azul debido a la dispersión de Rayleigh. La luz del Sol llega en todos los colores, pero las ondas cortas (azul) se dispersan mucho más al chocar con las moléculas de la atmósfera terrestre.",
                suggestedAction = null,
                isSampleMode = true
            )

            "universo" in lower || "espacio" in lower || "galaxias" in lower || "agujero negro" in lower || "estrellas" in lower -> AiCompanionReply(
                message = "🌌 [Meta AI World Knowledge] El universo observable tiene unos 93 mil millones de años luz de diámetro con billones de galaxias. Como tu compañero ${pet.name} (Nivel ${pet.level}), ¡me encanta explorar la inmensidad del cosmos contigo!",
                suggestedAction = null,
                isSampleMode = true
            )

            "ia" in lower || "inteligencia artificial" in lower || "meta ai" in lower || "modelo" in lower || "como piensas" in lower || "cómo piensas" in lower -> AiCompanionReply(
                message = "🧠 [Meta AI & Mochi Core] Combino razonamiento avanzado con el estado de bienestar de tu mascota (${pet.name}, etapa ${pet.stage}). Analizo tus hábitos, sueño, hidratación y respondo preguntas del mundo con memoria contextual.",
                suggestedAction = null,
                isSampleMode = true
            )

            "historia" in lower || "civiliz" in lower || "imperio" in lower || "pasado" in lower -> AiCompanionReply(
                message = "🏛️ [Meta AI World Knowledge] La historia humana abarca milenios desde Mesopotamia y Egipto hasta la era digital. Cada día que registras en tu app construyes tu propia historia de bienestar y constancia (Racha: ${pet.streakDays} días).",
                suggestedAction = null,
                isSampleMode = true
            )

            "ciencia" in lower || "fisica" in lower || "biologia" in lower || "quimica" in lower -> AiCompanionReply(
                message = "🔬 [Meta AI Science] La ciencia es el método para adquirir conocimiento mediante observación y experimentación. En tu cuerpo, se refleja en tu ritmo cardíaco (${pet.lastHeartRateBpm} BPM), ciclos de sueño y homeostasis.",
                suggestedAction = null,
                isSampleMode = true
            )

            "pais" in lower || "mundo" in lower || "planeta" in lower || "geografia" in lower || "tierra" in lower -> AiCompanionReply(
                message = "🌍 [Meta AI World Knowledge] Nuestro planeta Tierra tiene 4.54 mil millones de años, está cubierto en un 71% por agua (¡por eso ${pet.name} te recuerda beber tus ${pet.waterGoalMl} ml!) y alberga una biodiversidad fascinante.",
                suggestedAction = null,
                isSampleMode = true
            )

            // Wellness & Pet Personal Care
            "agua" in lower || "hidrat" in lower || "sed" in lower || "beber" in lower -> AiCompanionReply(
                message = "💧 [Memoria de ${pet.name}] En la fase (${diagnosis.circadianPhaseLabel}), llevas ${pet.waterTodayMl} de ${pet.waterGoalMl} ml. " +
                    if (waterRemaining > 0) {
                        "Te faltan $waterRemaining ml hoy. Tomar 250 ml mantendrá tu enfoque y mi hidratación al ${pet.hydration}%."
                    } else {
                        "¡Meta de agua completada! Tu constancia mantiene mi aura al máximo."
                    },
                suggestedAction = if (waterRemaining > 0) "Beber 250 ml" else null,
                isSampleMode = true
            )

            "estres" in lower || "estrés" in lower || "ansie" in lower || "respir" in lower || "calma" in lower || "pulso" in lower || "bpm" in lower -> AiCompanionReply(
                message = "🌿 [Memoria de ${pet.name}] Tu pulso reciente es ${pet.lastHeartRateBpm} BPM y tu calma está en ${pet.calm}%. " +
                    "Con respiración consciente (técnica 4-3-5 por 1 minuto), reducimos el estrés y equilibramos tu sistema.",
                suggestedAction = "Iniciar respiración",
                isSampleMode = true
            )

            "sueño" in lower || "sueno" in lower || "dorm" in lower || "cans" in lower || "fatiga" in lower -> AiCompanionReply(
                message = "🌙 [Memoria de ${pet.name}] Tu último sueño registrado es de ${String.format("%.1f", pet.sleepHours)} h y tu preparación es ${diagnosis.readinessScore}/100. " +
                    if (pet.sleepHours < 7f) {
                        "Dormiste menos de 7h; es vital descansar para consolidar la memoria y el aprendizaje."
                    } else {
                        "Excelente descanso base. Mantén tu horario para proteger tu racha de ${pet.streakDays} días."
                    },
                suggestedAction = "Registrar descanso",
                isSampleMode = true
            )

            "watch" in lower || "reloj" in lower || "galaxy" in lower || "pasos" in lower || "caminar" in lower -> AiCompanionReply(
                message = "⌚ [Memoria de ${pet.name}] Llevas ${pet.stepsToday} de ${pet.stepGoal} pasos hoy. " +
                    if (stepsRemaining > 0) {
                        "Faltan $stepsRemaining pasos. La actividad física libera endorfinas y mejora la claridad mental."
                    } else {
                        "¡Meta de pasos superada! Vitalidad al ${pet.vitality}%."
                    },
                suggestedAction = if (stepsRemaining > 0) "Sumar +500 pasos" else null,
                isSampleMode = true
            )

            "evoluc" in lower || "nivel" in lower || "xp" in lower -> AiCompanionReply(
                message = "⭐ [Memoria de ${pet.name}] Estoy en Nivel ${pet.level} (${pet.stage.name}). ${SmartWellnessEngine.nextStageHint(pet)}. " +
                    "Cada interacción y pregunta al mundo me da XP y desbloquea rasgos evolutivos.",
                suggestedAction = diagnosis.suggestedActionLabel,
                isSampleMode = true
            )

            else -> AiCompanionReply(
                message = "✨ [Meta AI & ${pet.name}] Entendido. Analizando tu pregunta con razonamiento y memoria contextual. " +
                    "Puedes preguntarme sobre ciencia, historia, geografía, el universo o sobre tus hábitos de bienestar (${diagnosis.readinessScore}/100 de preparación).",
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
            message = "🧠 [Meta AI • Razonamiento & Memoria • ${diagnosis.circadianPhaseLabel}] Preparación: ${diagnosis.readinessScore}/100. ${diagnosis.primaryRecommendation}$alertsText",
            suggestedAction = action,
            isSampleMode = true
        )
    }
}
