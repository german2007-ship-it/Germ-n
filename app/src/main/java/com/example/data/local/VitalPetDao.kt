package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalPetDao {
    @Query("SELECT * FROM pet_state WHERE id = 1")
    fun observePetState(): Flow<PetStateEntity?>

    @Query("SELECT * FROM pet_state WHERE id = 1")
    suspend fun getPetStateOnce(): PetStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPetState(state: PetStateEntity)

    @Query("SELECT * FROM wellness_logs ORDER BY timestampMillis DESC LIMIT 30")
    fun observeRecentLogs(): Flow<List<WellnessLogEntity>>

    @Query("SELECT * FROM wellness_logs ORDER BY timestampMillis DESC LIMIT 15")
    suspend fun getRecentLogsOnce(): List<WellnessLogEntity>

    @Insert
    suspend fun insertLog(log: WellnessLogEntity)

    @Query("SELECT * FROM chat_messages ORDER BY timestampMillis ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearMessages()

    @Query("SELECT * FROM custom_games ORDER BY createdAtMillis DESC")
    fun observeCustomGames(): Flow<List<CustomGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomGame(game: CustomGameEntity): Long

    @Query("DELETE FROM custom_games WHERE id = :gameId")
    suspend fun deleteCustomGame(gameId: Long)

    @Query("UPDATE custom_games SET timesPlayed = timesPlayed + 1, bestScore = CASE WHEN :score > bestScore THEN :score ELSE bestScore END WHERE id = :gameId")
    suspend fun recordCustomGamePlay(gameId: Long, score: Int)
}
