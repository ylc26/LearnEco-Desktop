package com.learneco.app.dao;

import com.learneco.app.model.MiniGame;
import com.learneco.app.model.MiniGameAttempt;

import java.util.List;
import java.util.Optional;

/**
 * Repository des mini-jeux.
 * Sépare le catalogue des jeux de l'historique des parties jouées.
 */
public interface MiniGameDao {
    // Récupère les jeux actifs visibles selon le statut premium.
    List<MiniGame> findActiveForPremium(boolean premium);

    // Charge un mini-jeu précis avant de lancer ou enregistrer une partie.
    Optional<MiniGame> findById(long id);

    // Enregistre le résultat d'une partie terminée.
    long createAttempt(MiniGameAttempt attempt);

    // Compte les parties jouées par un enfant pour les statistiques.
    long countAttemptsByChild(long childProfileId);
}
