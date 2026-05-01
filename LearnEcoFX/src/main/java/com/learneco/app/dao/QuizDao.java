package com.learneco.app.dao;

import com.learneco.app.model.Quiz;

import java.util.List;
import java.util.Optional;

public interface QuizDao {
    Optional<Quiz> trouverParId(long id);

    /**
     * Ancienne méthode conservée pour compatibilité.
     * Préférer {@link #findAvailableForUser(boolean, Long)}.
     */
    List<Quiz> findActiveForPremium(boolean premium);

    /**
     * Retourne les quiz actifs visibles pour un utilisateur :
     * - les quiz standards filtrés selon le statut premium ;
     * - les quiz personnalisés uniquement s'ils appartiennent au créateur demandé.
     *
     * @param premium       vrai si l'utilisateur possède un compte premium.
     * @param creatorUserId identifiant adulte dont les quiz personnalisés sont visibles.
     */
    List<Quiz> trouverDisponiblesPourUtilisateur(boolean premium, Long creatorUserId);

    long creerQuizPersonnalise(Quiz quiz);

    /**
     * Supprime un quiz par identifiant.
     * Les questions et réponses sont supprimées par cascade en base.
     */
    void supprimerParId(long idQuiz);
}
