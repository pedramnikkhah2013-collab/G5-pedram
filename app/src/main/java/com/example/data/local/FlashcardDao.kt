package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashcardDao {
    @Query(
        """
        SELECT * FROM flashcards
        ORDER BY
            CASE WHEN reviewCount = 0 THEN 0 ELSE 1 END ASC,
            dueAtMillis ASC,
            createdAtMillis ASC
        """
    )
    fun observeAllCards(): Flow<List<FlashcardEntity>>

    @Query("SELECT COUNT(*) FROM flashcards WHERE dueAtMillis <= :nowMillis")
    suspend fun getDueCardsCount(nowMillis: Long): Int

    @Query("SELECT MIN(dueAtMillis) FROM flashcards WHERE dueAtMillis > :nowMillis")
    suspend fun getNextDueAtMillis(nowMillis: Long): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: FlashcardEntity): Long

    @Update
    suspend fun updateCard(card: FlashcardEntity)

    @Query("DELETE FROM flashcards WHERE id = :id")
    suspend fun deleteCardById(id: Long)
}
