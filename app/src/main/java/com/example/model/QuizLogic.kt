package com.example.model

data class QuizResultStats(
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val percentage: Int
)

object QuizLogic {
    fun computeStats(total: Int, correct: Int): QuizResultStats {
        val safeTotal = total.coerceAtLeast(0)
        val safeCorrect = correct.coerceIn(0, safeTotal)
        val wrong = safeTotal - safeCorrect
        val percentage = if (safeTotal > 0) (safeCorrect * 100) / safeTotal else 0
        return QuizResultStats(
            total = safeTotal,
            correct = safeCorrect,
            wrong = wrong,
            percentage = percentage
        )
    }

    fun remainingAfterCurrent(currentIndexZeroBased: Int, total: Int): Int {
        val remaining = total - (currentIndexZeroBased + 1)
        return remaining.coerceAtLeast(0)
    }

    fun updateBestScore(previousBest: Int, newScore: Int): Int =
        if (newScore > previousBest) newScore else previousBest
}
