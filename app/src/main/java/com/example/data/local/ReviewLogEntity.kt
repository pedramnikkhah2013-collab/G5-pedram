package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "review_logs",
    indices = [
        Index(value = ["epochDay"]),
        Index(value = ["cardId"]),
        Index(value = ["reviewedAtMillis"])
    ]
)
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val cardId: Long,
    val cardQuestion: String,
    val rating: String,
    val reviewedAtMillis: Long,
    val epochDay: Long
)
