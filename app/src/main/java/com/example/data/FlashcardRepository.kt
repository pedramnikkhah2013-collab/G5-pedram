package com.example.data

import com.example.data.local.FlashcardDao
import com.example.data.local.FlashcardEntity
import com.example.data.local.ReviewLogDao
import com.example.data.local.ReviewLogEntity
import com.example.domain.LeitnerConfig
import com.example.domain.LeitnerEngine
import com.example.domain.ReviewRating
import com.example.util.currentLocalEpochDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FlashcardRepository(
    private val dao: FlashcardDao,
    private val reviewLogDao: ReviewLogDao? = null
) {
    val allCards: Flow<List<FlashcardEntity>> = dao.observeAllCards()
    val allReviewLogs: Flow<List<ReviewLogEntity>> =
        reviewLogDao?.observeAllReviewLogs() ?: flowOf(emptyList())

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

    suspend fun submitReview(
        card: FlashcardEntity,
        rating: ReviewRating,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val outcome = LeitnerEngine.evaluate(
            rating = rating,
            nowMillis = nowMillis
        )
        dao.updateCard(
            card.copy(
                compartment = outcome.nextStage,
                dueAtMillis = outcome.nextDueAtMillis,
                reviewCount = card.reviewCount + 1,
                lastReviewedAtMillis = nowMillis
            )
        )
        reviewLogDao?.insertReviewLog(
            ReviewLogEntity(
                cardId = card.id,
                cardQuestion = card.question,
                rating = rating.name,
                reviewedAtMillis = nowMillis,
                epochDay = currentLocalEpochDay(nowMillis)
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
