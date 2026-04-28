package com.learneco.app.dao;

import com.learneco.app.model.Quiz;

import java.util.List;
import java.util.Optional;

public interface QuizDao {
    Optional<Quiz> findById(long id);

    /**
     * Legacy method kept for backward compatibility. Prefer {@link #findAvailableForUser}.
     */
    List<Quiz> findActiveForPremium(boolean premium);

    /**
     * Returns active quizzes visible to a specific user:
     * - non-custom quizzes filtered by premium tier
     * - custom quizzes ONLY if created by creatorUserId (enforces creator isolation)
     *
     * @param premium       true if the user has a premium account
     * @param creatorUserId the user ID whose custom quizzes are visible (adult ID or parent ID for children)
     */
    List<Quiz> findAvailableForUser(boolean premium, Long creatorUserId);

    long createCustomQuiz(Quiz quiz);

    /**
     * Deletes a quiz by ID. Cascades to quiz_questions and quiz_answers via FK.
     * Used for rollback when quiz creation fails after the header row is inserted.
     */
    void deleteById(long quizId);
}
