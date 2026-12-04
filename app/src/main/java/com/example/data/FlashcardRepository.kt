package com.example.data

import com.example.data.local.FlashcardDao
import com.example.data.local.FlashcardEntity
import com.example.domain.LeitnerConfig
import com.example.domain.LeitnerEngine
import com.example.domain.ReviewRating
import kotlinx.coroutines.flow.Flow

class FlashcardRepository(private val dao: FlashcardDao) {
    val allCards: Flow<List<FlashcardEntity>> = dao.observeAllCards()

    suspend fun addFlashcard(question: String, answer: String) {
        val cleanQuestion = question.trim()
        val cleanAnswer = answer.trim()
        if (cleanQuestion.isEmpty() || cleanAnswer.isEmpty()) return

        val now = System.currentTimeMillis()
        dao.insertCard(
            FlashcardEntity(
                question = cleanQuestion,
                answer = cleanAnswer,
                compartment = LeitnerConfig.STAGE_NEW,
                dueAtMillis = now,
                reviewCount = 0
            )
        )
    }

    suspend fun updateFlashcardContent(card: FlashcardEntity, question: String, answer: String) {
        val cleanQuestion = question.trim()
        val cleanAnswer = answer.trim()
        if (cleanQuestion.isEmpty() || cleanAnswer.isEmpty()) return

        dao.updateCard(
            card.copy(
                question = cleanQuestion,
                answer = cleanAnswer
            )
        )
    }

    suspend fun submitReview(card: FlashcardEntity, rating: ReviewRating) {
        val now = System.currentTimeMillis()
        val outcome = LeitnerEngine.evaluate(
            rating = rating,
            nowMillis = now
        )
        dao.updateCard(
            card.copy(
                compartment = outcome.nextStage,
                dueAtMillis = outcome.nextDueAtMillis,
                reviewCount = card.reviewCount + 1,
                lastReviewedAtMillis = now
            )
        )
    }

    suspend fun deleteFlashcard(id: Long) {
        dao.deleteCardById(id)
    }

    suspend fun getDueCountNow(nowMillis: Long = System.currentTimeMillis()): Int {
        return dao.getDueCardsCount(nowMillis)
    }

    suspend fun getNextDueAtMillis(nowMillis: Long = System.currentTimeMillis()): Long? {
        return dao.getNextDueAtMillis(nowMillis)
    }
}
