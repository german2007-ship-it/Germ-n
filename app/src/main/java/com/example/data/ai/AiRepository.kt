package com.example.data.ai

import com.example.data.local.PetStateEntity
import com.example.data.local.WellnessLogEntity

data class AiCompanionReply(
    val message: String,
    val suggestedAction: String? = null,
    val isSampleMode: Boolean = true
)

interface AiRepository {
    suspend fun askWellnessCompanion(
        userMessage: String,
        pet: PetStateEntity,
        recentLogs: List<WellnessLogEntity>
    ): AiCompanionReply

    suspend fun generateDailyWellnessInsight(
        pet: PetStateEntity,
        recentLogs: List<WellnessLogEntity>
    ): AiCompanionReply
}
