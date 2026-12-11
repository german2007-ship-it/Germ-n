package com.example.data

import com.example.data.local.PetMood
import com.example.data.local.PetStage
import com.example.data.local.PetStateEntity
import com.example.data.local.WellnessCategory
import com.example.data.local.WellnessLogEntity
import java.util.Calendar

enum class NudgeCategory {
    HYDRATION,
    MOVEMENT,
    CALM_BREATHING,
    SLEEP_RECOVERY,
    STREAK_PRAISE
}

data class SmartDiagnosis(
    val readinessScore: Int,
    val circadianPhaseLabel: String,
    val petThought: String,
    val primaryRecommendation: String,
    val suggestedActionLabel: String,
    val nudgeCategory: NudgeCategory,
    val alerts: List<String>
)

object SmartWellnessEngine {

    fun currentHourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    fun evaluate(
        pet: PetStateEntity,
        recentLogs: List<WellnessLogEntity>,
        hourOfDay: Int = currentHourOfDay()
    ): SmartDiagnosis {
        val phaseLabel = when (hourOfDay) {
            in 5..11 -> "Mañana • Activación"
            in 12..16 -> "Mediodía • Enfoque"
            in 17..20 -> "Tarde • Equilibrio"
            else -> "Noche • Recuperación"
        }

        // Expected progress curve based on hour of day (between 08:00 and 22:00)
        val dayFraction = ((hourOfDay - 7).coerceIn(1, 15)) / 15f
        val expectedWaterMl = (pet.waterGoalMl * dayFraction).toInt()
        val expectedSteps = (pet.stepGoal * dayFraction).toInt()

        val waterGap = expectedWaterMl - pet.waterTodayMl
        val stepGap = expectedSteps - pet.stepsToday
        val highHeartRate = pet.lastHeartRateBpm >= 95
        val lowSleep = pet.sleepHours < 6.5f

        val alerts = mutableListOf<String>()
        if (waterGap > 300) {
            alerts += "Hidratación ${waterGap} ml por debajo del ritmo ideal para esta hora."
        }
        if (stepGap > 800 && hourOfDay in 9..20) {
            alerts += "Llevas $stepGap pasos menos de tu curva diaria."
        }
        if (highHeartRate) {
            alerts += "Pulso elevado (${pet.lastHeartRateBpm} BPM): conviene una pausa de respiración."
        }
        if (lowSleep) {
            alerts += "Descanso corto (${String.format("%.1f", pet.sleepHours)} h): prioriza recuperación."
        }

        val (nudgeCategory, actionLabel, recommendation, thought) = when {
            highHeartRate || pet.calm < 45 -> Quad(
                NudgeCategory.CALM_BREATHING,
                "Iniciar respiración",
                "Tu pulso está en ${pet.lastHeartRateBpm} BPM y tu calma en ${pet.calm}%. Un minuto de respiración guiada reducirá la carga simpática.",
                "Noto tu pulso un poco acelerado (${pet.lastHeartRateBpm} BPM). ¿Respiramos 1 min?"
            )

            waterGap > 350 || pet.hydration < 50 -> Quad(
                NudgeCategory.HYDRATION,
                "Beber 250 ml",
                "Para esta hora ($hourOfDay:00) deberías rondar $expectedWaterMl ml y llevas ${pet.waterTodayMl} ml. Un vaso de 250 ml reactiva tu energía.",
                "¡Tengo un poco de sed! Llevas ${pet.waterTodayMl} ml hoy, ¿tomamos agua?"
            )

            hourOfDay >= 21 && lowSleep -> Quad(
                NudgeCategory.SLEEP_RECOVERY,
                "Registrar descanso",
                "Ya es horario nocturno y dormiste ${String.format("%.1f", pet.sleepHours)} h la última vez. Prepara tu descanso para recuperar vitalidad.",
                "La noche pide calma… cuidemos tu sueño para mañana."
            )

            stepGap > 900 && hourOfDay in 9..20 -> Quad(
                NudgeCategory.MOVEMENT,
                "Sumar +500 pasos",
                "Una caminata breve de 5 minutos te acerca a tu meta (${pet.stepsToday}/${pet.stepGoal}) y mejora tu oxigenación.",
                "¡Estiremos las piernas! +500 pasos nos darían mucha energía."
            )

            else -> {
                val waterCount = recentLogs.count { it.category == WellnessCategory.WATER.name }
                val nextStageXp = (pet.xpForNextLevel - pet.xp).coerceAtLeast(0)
                Quad(
                    NudgeCategory.STREAK_PRAISE,
                    if (pet.calm < 85) "Iniciar respiración" else "Beber 250 ml",
                    "Excelente ritmo en $phaseLabel: ${pet.overallScore}/100 de equilibrio, $waterCount tomas recientes y solo $nextStageXp XP para subir al nivel ${pet.level + 1}.",
                    when (pet.mood) {
                        PetMood.RADIANT -> "¡Me siento radiante! Faltan $nextStageXp XP para nivel ${pet.level + 1}."
                        PetMood.CALM -> "Tu ritmo está muy sereno (${pet.lastHeartRateBpm} BPM). ¡Seguimos!"
                        else -> "Todo en orden por aquí. ¡Tu racha de ${pet.streakDays} días brilla!"
                    }
                )
            }
        }

        val sleepBonus = if (pet.sleepHours >= 7f) 6 else -6
        val hrPenalty = if (highHeartRate) -8 else 4
        val readiness = (pet.overallScore + sleepBonus + hrPenalty).coerceIn(15, 100)

        return SmartDiagnosis(
            readinessScore = readiness,
            circadianPhaseLabel = phaseLabel,
            petThought = thought,
            primaryRecommendation = recommendation,
            suggestedActionLabel = actionLabel,
            nudgeCategory = nudgeCategory,
            alerts = alerts
        )
    }

    fun nextStageHint(pet: PetStateEntity): String {
        val nextLevel = when (pet.stage) {
            PetStage.EGG -> PetStage.SPROUT.minLevel
            PetStage.SPROUT -> PetStage.GUARDIAN.minLevel
            PetStage.GUARDIAN -> PetStage.ASTRO.minLevel
            PetStage.ASTRO -> null
        }
        return if (nextLevel == null) {
            "Etapa máxima alcanzada • Espíritu Astro"
        } else {
            val remainingXp = (pet.xpForNextLevel - pet.xp).coerceAtLeast(0)
            "Nivel $nextLevel para evolucionar ($remainingXp XP para subir)"
        }
    }

    private data class Quad<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )
}
