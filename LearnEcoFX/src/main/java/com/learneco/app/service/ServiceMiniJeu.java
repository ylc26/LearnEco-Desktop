package com.learneco.app.service;

import com.learneco.app.dao.MiniJeuDao;
import com.learneco.app.model.MiniJeu;
import com.learneco.app.model.TentativeMiniJeu;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service métier des mini-jeux.
 * Il centralise les règles d'accès, le calcul des points et l'enregistrement
 * des parties pour éviter que les contrôleurs JavaFX modifient le score directement.
 */
public class ServiceMiniJeu {
    // Titres utilisés comme identifiants fonctionnels des mini-jeux réellement implémentés.
    public static final String CALCUL_ECO_TITLE = "Calcul eco express";
    public static final String MEMOIRE_ECO_TITLE = "Memoire eco";

    private final MiniJeuDao miniGameDao;
    private final ServiceProfilEnfant childProfileService;

    public ServiceMiniJeu(MiniJeuDao miniGameDao,
                           ServiceProfilEnfant childProfileService) {
        this.miniGameDao = miniGameDao;
        this.childProfileService = childProfileService;
    }

    public List<MiniJeu> listAvailableGames(Utilisateur utilisateur) {
        return miniGameDao.findActiveForPremium(utilisateur.isPremium());
    }

    /**
     * Vérifie qu'un mini-jeu peut réellement être joué par l'utilisateur courant.
     * Les adultes peuvent consulter le catalogue mais ne passent jamais cette méthode.
     */
    public MiniJeu requirePlayableGame(Utilisateur childUser, long gameId) {
        if (childUser.getRole() != RoleUtilisateur.CHILD) {
            throw new ExceptionMetier("Seul un enfant peut jouer aux mini-jeux.");
        }
        MiniJeu game = miniGameDao.trouverParId(gameId)
            .orElseThrow(() -> new ExceptionMetier("Mini-jeu introuvable."));
        if (!game.isActif()) {
            throw new ExceptionMetier("Ce mini-jeu n'est plus disponible.");
        }
        if (game.isPremium() && !childUser.isPremium()) {
            throw new ExceptionMetier("Mini-jeu reserve aux comptes Premium.");
        }
        if (!isImplemented(game)) {
            throw new ExceptionMetier("Ce mini-jeu n'est pas encore jouable.");
        }
        return game;
    }

    /**
     * Termine un mini-jeu avec attribution de points uniquement en cas de victoire.
     * Utilisé par Calcul eco express, où l'objectif minimal doit être atteint.
     */
    public CompletionResult completeGame(Utilisateur childUser, long gameId, int score, int scoreMax, boolean gagne) {
        MiniJeu game = requirePlayableGame(childUser, gameId);
        if (score < 0 || scoreMax <= 0 || score > scoreMax) {
            throw new ExceptionMetier("Score de mini-jeu invalide.");
        }

        int pointsAttribues = gagne ? Math.round((float) game.getPoints() * score / scoreMax) : 0;
        return saveCompletion(childUser, game, score, scoreMax, pointsAttribues, gagne);
    }

    /**
     * Termine un mini-jeu avec points proportionnels au score.
     * Utilisé par Mémoire éco pour récompenser chaque paire trouvée.
     */
    public CompletionResult completeGameWithPartialPoints(Utilisateur childUser, long gameId, int score, int scoreMax, boolean gagne) {
        MiniJeu game = requirePlayableGame(childUser, gameId);
        if (score < 0 || scoreMax <= 0 || score > scoreMax) {
            throw new ExceptionMetier("Score de mini-jeu invalide.");
        }

        int pointsAttribues = Math.round((float) game.getPoints() * score / scoreMax);
        return saveCompletion(childUser, game, score, scoreMax, pointsAttribues, gagne);
    }

    /**
     * Persiste la tentative puis ajoute les points gagnés au profil enfant.
     * Cette méthode est le seul endroit où une partie de mini-jeu impacte le score.
     */
    private CompletionResult saveCompletion(Utilisateur childUser, MiniJeu game, int score, int scoreMax, int pointsAttribues, boolean gagne) {
        miniGameDao.createAttempt(new TentativeMiniJeu(
            0L,
            game.getId(),
            childUser.getId(),
            score,
            scoreMax,
            pointsAttribues,
            gagne,
            LocalDateTime.now()
        ));
        if (pointsAttribues > 0) {
            childProfileService.ajouterScore(childUser.getId(), pointsAttribues);
        }
        return new CompletionResult(game, score, scoreMax, pointsAttribues, gagne);
    }

    public long countAttemptsByChild(long idProfilEnfant) {
        return miniGameDao.countAttemptsByChild(idProfilEnfant);
    }

    // Liste blanche des mini-jeux qui disposent d'un vrai écran jouable.
    public boolean isImplemented(MiniJeu game) {
        return game != null
            && (CALCUL_ECO_TITLE.equalsIgnoreCase(game.getTitre())
                || MEMOIRE_ECO_TITLE.equalsIgnoreCase(game.getTitre()));
    }

    // Méthode de lisibilité pour router vers l'écran mémoire.
    public boolean isMemoryGame(MiniJeu game) {
        return game != null && MEMOIRE_ECO_TITLE.equalsIgnoreCase(game.getTitre());
    }

    public record CompletionResult(MiniJeu game, int score, int scoreMax, int pointsAttribues, boolean gagne) {}
}
