package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PetStage(val minLevel: Int) {
    EGG(1),
    SPROUT(3),
    GUARDIAN(6),
    ASTRO(10);

    companion object {
        fun fromLevel(level: Int): PetStage = when {
            level >= ASTRO.minLevel -> ASTRO
            level >= GUARDIAN.minLevel -> GUARDIAN
            level >= SPROUT.minLevel -> SPROUT
            else -> EGG
        }
    }
}

enum class PetMood {
    RADIANT,
    HAPPY,
    CALM,
    THIRSTY,
    TIRED,
    NEEDS_CARE
}

enum class WellnessCategory {
    WATER,
    STEPS,
    BREATHE,
    SLEEP,
    HEART_RATE,
    MOOD,
    PET_CARE
}

@Entity(tableName = "pet_state")
data class PetStateEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Mochi",
    val xp: Int = 40,
    val level: Int = 2,
    val hydration: Int = 72,
    val vitality: Int = 68,
    val calm: Int = 74,
    val affection: Int = 80,
    val stepsToday: Int = 2450,
    val stepGoal: Int = 6000,
    val waterTodayMl: Int = 1000,
    val waterGoalMl: Int = 2000,
    val sleepHours: Float = 7.5f,
    val lastHeartRateBpm: Int = 68,
    val mindfulMinutesToday: Int = 4,
    val streakDays: Int = 3,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
) {
    val stage: PetStage
        get() = PetStage.fromLevel(level)

    val xpForNextLevel: Int
        get() = level * 70

    val unlockedTraitLabel: String
        get() = traitNameForLevel(level)

    val nextLevelTraitLabel: String
        get() = traitNameForLevel(level + 1)

    val mood: PetMood
        get() = when {
            hydration < 35 -> PetMood.THIRSTY
            vitality < 35 -> PetMood.TIRED
            calm < 35 || affection < 35 -> PetMood.NEEDS_CARE
            hydration >= 80 && vitality >= 75 && calm >= 75 && affection >= 80 -> PetMood.RADIANT
            calm >= 75 -> PetMood.CALM
            else -> PetMood.HAPPY
        }

    val overallScore: Int
        get() = ((hydration + vitality + calm + affection) / 4f).toInt().coerceIn(0, 100)

    companion object {
        fun traitNameForLevel(lvl: Int): String = when {
            lvl <= 1 -> "Sello Estelar Inicial"
            lvl == 2 -> "Grietas de Energía Luminosa"
            lvl == 3 -> "Eclosión: Brote Luminoso"
            lvl == 4 -> "Antena de Doble Hoja"
            lvl == 5 -> "Bufanda Estelar Brillante"
            lvl == 6 -> "Evolución: Orejas de Guardián"
            lvl == 7 -> "Diadema de Estrella Dorada"
            lvl == 8 -> "Anillo Orbital Cósmico"
            lvl == 9 -> "Cola Bioluminiscente"
            else -> "Alas Astro y Constelación"
        }
    }
}

@Entity(tableName = "wellness_logs")
data class WellnessLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val title: String,
    val valueText: String,
    val source: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val isFromUser: Boolean,
    val text: String,
    val suggestedAction: String? = null,
    val isSampleNotice: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

enum class CustomGameType(val displayName: String) {
    CATCH("Atrapar"),
    TAP_BLITZ("Reflejos"),
    MEMORY("Memoria"),
    TRIVIA("Preguntas")
}

enum class GameSpeed(val displayName: String, val multiplier: Float) {
    EASY("Suave", 0.8f),
    NORMAL("Normal", 1.0f),
    FAST("Rápido", 1.35f)
}

enum class GameAccentTheme(val displayName: String) {
    AQUA("Aqua"),
    MINT("Menta"),
    AMBER("Ámbar"),
    CORAL("Coral"),
    LAVENDER("Lavanda")
}

enum class GameRewardStat(val displayName: String) {
    AFFECTION("+Afecto"),
    HYDRATION("+Hidratación"),
    VITALITY("+Vitalidad"),
    CALM("+Calma")
}

data class TriviaQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int
)

@Entity(tableName = "custom_games")
data class CustomGameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subtitle: String,
    val gameType: String,
    val speed: String,
    val themeColor: String,
    val rewardStat: String,
    val durationSeconds: Int = 15,
    val targetTokenLabel: String = "Estrellas",
    val roundsCount: Int = 3,
    val triviaPayload: String = "",
    val timesPlayed: Int = 0,
    val bestScore: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val parsedType: CustomGameType
        get() = runCatching { CustomGameType.valueOf(gameType) }.getOrDefault(CustomGameType.CATCH)

    val parsedSpeed: GameSpeed
        get() = runCatching { GameSpeed.valueOf(speed) }.getOrDefault(GameSpeed.NORMAL)

    val parsedTheme: GameAccentTheme
        get() = runCatching { GameAccentTheme.valueOf(themeColor) }.getOrDefault(GameAccentTheme.AQUA)

    val parsedReward: GameRewardStat
        get() = runCatching { GameRewardStat.valueOf(rewardStat) }.getOrDefault(GameRewardStat.AFFECTION)

    val parsedTrivia: List<TriviaQuestion>
        get() = decodeTriviaQuestions(triviaPayload)
}

fun encodeTriviaQuestions(questions: List<TriviaQuestion>): String {
    val array = org.json.JSONArray()
    questions.forEach { q ->
        val obj = org.json.JSONObject()
        obj.put("prompt", q.prompt)
        obj.put("correctIndex", q.correctIndex)
        val opts = org.json.JSONArray()
        q.options.forEach { opts.put(it) }
        obj.put("options", opts)
        array.put(obj)
    }
    return array.toString()
}

fun decodeTriviaQuestions(payload: String): List<TriviaQuestion> {
    if (payload.isBlank()) return emptyList()
    return runCatching {
        val array = org.json.JSONArray(payload)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val prompt = obj.optString("prompt", "").trim()
                val optsJson = obj.optJSONArray("options") ?: continue
                val opts = buildList {
                    for (j in 0 until optsJson.length()) {
                        val opt = optsJson.optString(j, "").trim()
                        if (opt.isNotEmpty()) add(opt)
                    }
                }
                if (prompt.isNotEmpty() && opts.size >= 2) {
                    val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex)
                    add(TriviaQuestion(prompt = prompt, options = opts, correctIndex = correctIdx))
                }
            }
        }
    }.getOrDefault(emptyList())
}

