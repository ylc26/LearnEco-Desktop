package com.learneco.app.dao;

import com.learneco.app.model.TentativeQuiz;

import java.util.List;

/**
 * Accès aux tentatives de quiz réalisées par les enfants.
 */
public interface TentativeQuizDao {
    long create(TentativeQuiz attempt);

    List<TentativeQuiz> trouverParEnfant(long idProfilEnfant);

    List<TentativeQuiz> trouverPourAdulteParEnfantSelectionne(long adultUserId, Long selectedChildId);

    long compterParEnfant(long idProfilEnfant);
}
