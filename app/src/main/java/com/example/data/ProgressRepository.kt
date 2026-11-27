package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.QuizQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_shield_progress")

data class UserProgressSnapshot(
    val readLessonIds: Set<String> = emptySet(),
    val bookmarkedLessonIds: Set<String> = emptySet(),
    val bestQuizScore: Int = 0,
    val totalQuizScore: Int = 0,
    val lastQuizScore: Int = 0,
    val hasCompletedQuiz: Boolean = false,
    val unlockedBadges: Set<String> = emptySet(),
    val seenChallengeIds: Set<String> = emptySet(),
    val checkedFamilyQuestions: Set<String> = emptySet()
)

class ProgressRepository(private val context: Context) {
    companion object {
        private val READ_LESSON_IDS = stringSetPreferencesKey("read_lesson_ids")
        private val BOOKMARKED_LESSON_IDS = stringSetPreferencesKey("bookmarked_lesson_ids")
        private val BEST_QUIZ_SCORE = intPreferencesKey("best_quiz_score")
        private val TOTAL_QUIZ_SCORE = intPreferencesKey("total_quiz_score")
        private val LAST_QUIZ_SCORE = intPreferencesKey("last_quiz_score")
        private val HAS_COMPLETED_QUIZ = booleanPreferencesKey("has_completed_quiz")
        private val UNLOCKED_BADGES = stringSetPreferencesKey("unlocked_badges")
        // Matches requested key name: seen_challenge_ids
        private val SEEN_CHALLENGE_IDS = stringSetPreferencesKey("seen_challenge_ids")
        private val CHECKED_FAMILY_QUESTIONS = stringSetPreferencesKey("checked_family_questions")
    }

    val progressFlow: Flow<UserProgressSnapshot> = context.progressDataStore.data.map { prefs ->
        UserProgressSnapshot(
            readLessonIds = prefs[READ_LESSON_IDS] ?: emptySet(),
            bookmarkedLessonIds = prefs[BOOKMARKED_LESSON_IDS] ?: emptySet(),
            bestQuizScore = prefs[BEST_QUIZ_SCORE] ?: 0,
            totalQuizScore = prefs[TOTAL_QUIZ_SCORE] ?: 0,
            lastQuizScore = prefs[LAST_QUIZ_SCORE] ?: 0,
            hasCompletedQuiz = prefs[HAS_COMPLETED_QUIZ] ?: false,
            unlockedBadges = prefs[UNLOCKED_BADGES] ?: emptySet(),
            seenChallengeIds = prefs[SEEN_CHALLENGE_IDS] ?: emptySet(),
            checkedFamilyQuestions = prefs[CHECKED_FAMILY_QUESTIONS] ?: emptySet()
        )
    }

    suspend fun toggleLessonRead(lessonId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[READ_LESSON_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(lessonId)) {
                current.remove(lessonId)
            }
            prefs[READ_LESSON_IDS] = current
        }
    }

    suspend fun toggleLessonBookmark(lessonId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[BOOKMARKED_LESSON_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(lessonId)) {
                current.remove(lessonId)
            }
            prefs[BOOKMARKED_LESSON_IDS] = current
        }
    }

    suspend fun drawNextNonRepeatingRound(
        bank: List<QuizQuestion>,
        roundSize: Int = 5
    ): List<QuizQuestion> {
        val currentSeen = context.progressDataStore.data.first()[SEEN_CHALLENGE_IDS] ?: emptySet()
        val selection = selectNonRepeatingQuestions(
            bank = bank,
            seenIds = currentSeen,
            roundSize = roundSize
        )
        context.progressDataStore.edit { prefs ->
            prefs[SEEN_CHALLENGE_IDS] = selection.updatedSeenIds
        }
        return selection.questions
    }

    suspend fun recordQuizAnswer(
        pointsEarned: Int,
        roundScore: Int,
        completed: Boolean
    ) {
        context.progressDataStore.edit { prefs ->
            val prevBest = prefs[BEST_QUIZ_SCORE] ?: 0
            val newBest = maxOf(prevBest, roundScore)
            val prevTotal = prefs[TOTAL_QUIZ_SCORE] ?: 0
            val newTotal = prevTotal + pointsEarned

            prefs[BEST_QUIZ_SCORE] = newBest
            prefs[TOTAL_QUIZ_SCORE] = newTotal
            prefs[LAST_QUIZ_SCORE] = roundScore
            if (completed) {
                prefs[HAS_COMPLETED_QUIZ] = true
            }

            val badges = prefs[UNLOCKED_BADGES]?.toMutableSet() ?: mutableSetOf()
            if (newBest >= 40 || newTotal >= 40) badges.add("کارآگاه سایبری")
            if (newBest >= 60 || newTotal >= 120) badges.add("سپر خانواده")
            if (newBest >= 80 || newTotal >= 200) badges.add("استاد راستی‌آزمایی")
            prefs[UNLOCKED_BADGES] = badges
        }
    }

    suspend fun toggleFamilyChecklistItem(questionId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[CHECKED_FAMILY_QUESTIONS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(questionId)) {
                current.remove(questionId)
            }
            prefs[CHECKED_FAMILY_QUESTIONS] = current
        }
    }

    suspend fun clearFamilyChecklist() {
        context.progressDataStore.edit { prefs ->
            prefs[CHECKED_FAMILY_QUESTIONS] = emptySet()
        }
    }
}

data class ChallengeRoundSelection(
    val questions: List<QuizQuestion>,
    val updatedSeenIds: Set<String>
)

fun selectNonRepeatingQuestions(
    bank: List<QuizQuestion>,
    seenIds: Set<String>,
    roundSize: Int = 5
): ChallengeRoundSelection {
    if (bank.isEmpty()) return ChallengeRoundSelection(emptyList(), emptySet())

    val targetSize = roundSize.coerceAtMost(bank.size)
    val unseen = bank.filter { it.id !in seenIds }.shuffled()

    if (unseen.size >= targetSize) {
        val picked = unseen.take(targetSize)
        val newSeen = seenIds + picked.map { it.id }
        // If every single question in the bank has now been played, reset seen pool for future rounds
        val finalSeen = if (newSeen.size >= bank.size) emptySet() else newSeen
        return ChallengeRoundSelection(questions = picked, updatedSeenIds = finalSeen)
    }

    // Fewer than roundSize unseen remain: take all unseen first, reset seen pool, then top up without duplicates
    val pickedIds = unseen.map { it.id }.toSet()
    val refill = bank.filter { it.id !in pickedIds }.shuffled().take(targetSize - unseen.size)
    val picked = (unseen + refill).shuffled()
    // Mark only the refill items as seen in the newly reset cycle (unseen finished the previous cycle)
    val finalSeen = refill.map { it.id }.toSet()
    return ChallengeRoundSelection(questions = picked, updatedSeenIds = finalSeen)
}
