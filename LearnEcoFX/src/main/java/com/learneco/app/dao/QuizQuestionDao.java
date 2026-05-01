package com.learneco.app.dao;

import com.learneco.app.model.QuizQuestion;

import java.util.List;

/**
 * Accès aux questions rattachées à un quiz.
 */
public interface QuizQuestionDao {
    List<QuizQuestion> findByQuiz(long quizId);

    long create(QuizQuestion question);
}
