package com.learneco.app.dao;

import com.learneco.app.model.QuizAnswer;

import java.util.List;

/**
 * Accès aux réponses possibles des questions de quiz.
 */
public interface QuizAnswerDao {
    List<QuizAnswer> findByQuestion(long questionId);

    long create(QuizAnswer answer);
}
