package com.learneco.app.dao;

import com.learneco.app.model.ReponseQuiz;

import java.util.List;

/**
 * Accès aux réponses possibles des questions de quiz.
 */
public interface ReponseQuizDao {
    List<ReponseQuiz> findByQuestion(long idQuestion);

    long create(ReponseQuiz answer);
}
