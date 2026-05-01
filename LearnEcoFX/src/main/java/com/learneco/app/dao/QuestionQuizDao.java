package com.learneco.app.dao;

import com.learneco.app.model.QuestionQuiz;

import java.util.List;

/**
 * Accès aux questions rattachées à un quiz.
 */
public interface QuestionQuizDao {
    List<QuestionQuiz> findByQuiz(long idQuiz);

    long create(QuestionQuiz question);
}
