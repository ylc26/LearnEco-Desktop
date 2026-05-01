package com.learneco.app.dao;

import com.learneco.app.model.MiniJeu;
import com.learneco.app.model.TentativeMiniJeu;

import java.util.List;
import java.util.Optional;

/**
 * Repository des mini-jeux.
 * Sépare le catalogue des jeux de l'historique des parties jouées.
 */
public interface MiniJeuDao {
    // Récupère les jeux actifs visibles selon le statut premium.
    List<MiniJeu> findActiveForPremium(boolean premium);

    // Charge un mini-jeu précis avant de lancer ou enregistrer une partie.
    Optional<MiniJeu> trouverParId(long id);

    // Enregistre le résultat d'une partie terminée.
    long createAttempt(TentativeMiniJeu attempt);

    // Compte les parties jouées par un enfant pour les statistiques.
    long countAttemptsByChild(long idProfilEnfant);
}
