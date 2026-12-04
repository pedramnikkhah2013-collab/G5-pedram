package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.LeitnerConfig

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val question: String,
    val answer: String,
    val compartment: Int = LeitnerConfig.STAGE_NEW,
    val dueAtMillis: Long,
    val reviewCount: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val lastReviewedAtMillis: Long? = null
)
