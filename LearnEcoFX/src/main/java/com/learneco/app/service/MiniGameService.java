package com.learneco.app.service;

import com.learneco.app.dao.MiniGameDao;
import com.learneco.app.model.MiniGame;
import com.learneco.app.model.MiniGameAttempt;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service métier des mini-jeux.
 * Il centralise les règles d'accès, le calcul des points et l'enregistrement
 * des parties pour éviter que les contrôleurs JavaFX modifient le score directement.
 */
public class MiniGameService {
    // Titres utilisés comme identifiants fonctionnels des mini-jeux réellement implémentés.
    public static final String CALCUL_ECO_TITLE = "Calcul eco express";
    public static final String MEMOIRE_ECO_TITLE = "Memoire eco";

    private final MiniGameDao miniGameDao;
    private final ChildProfileService childProfileService;

    public MiniGameService(MiniGameDao miniGameDao,
                           ChildProfileService childProfileService) {
        this.miniGameDao = miniGameDao;
        this.childProfileService = childProfileService;
    }

    public List<MiniGame> listAvailableGames(User user) {
        return miniGameDao.findActiveForPremium(user.isPremium());
    }

    /**
     * Vérifie qu'un mini-jeu peut réellement être joué par l'utilisateur courant.
     * Les adultes peuvent consulter le catalogue mais ne passent jamais cette méthode.
     */
    public MiniGame requirePlayableGame(User childUser, long gameId) {
        if (childUser.getRole() != UserRole.CHILD) {
            throw new BusinessException("Seul un enfant peut jouer aux mini-jeux.");
        }
        MiniGame game = miniGameDao.findById(gameId)
            .orElseThrow(() -> new BusinessException("Mini-jeu introuvable."));
        if (!game.isActive()) {
            throw new BusinessException("Ce mini-jeu n'est plus disponible.");
        }
        if (game.isPremium() && !childUser.isPremium()) {
            throw new BusinessException("Mini-jeu reserve aux comptes Premium.");
        }
        if (!isImplemented(game)) {
            throw new BusinessException("Ce mini-jeu n'est pas encore jouable.");
        }
        return game;
    }

    /**
     * Termine un mini-jeu avec attribution de points uniquement en cas de victoire.
     * Utilisé par Calcul eco express, où l'objectif minimal doit être atteint.
     */
    public CompletionResult completeGame(User childUser, long gameId, int score, int maxScore, boolean won) {
        MiniGame game = requirePlayableGame(childUser, gameId);
        if (score < 0 || maxScore <= 0 || score > maxScore) {
            throw new BusinessException("Score de mini-jeu invalide.");
        }

        int pointsAwarded = won ? Math.round((float) game.getPoints() * score / maxScore) : 0;
        return saveCompletion(childUser, game, score, maxScore, pointsAwarded, won);
    }

    /**
     * Termine un mini-jeu avec points proportionnels au score.
     * Utilisé par Mémoire éco pour récompenser chaque paire trouvée.
     */
    public CompletionResult completeGameWithPartialPoints(User childUser, long gameId, int score, int maxScore, boolean won) {
        MiniGame game = requirePlayableGame(childUser, gameId);
        if (score < 0 || maxScore <= 0 || score > maxScore) {
            throw new BusinessException("Score de mini-jeu invalide.");
        }

        int pointsAwarded = Math.round((float) game.getPoints() * score / maxScore);
        return saveCompletion(childUser, game, score, maxScore, pointsAwarded, won);
    }

    /**
     * Persiste la tentative puis ajoute les points gagnés au profil enfant.
     * Cette méthode est le seul endroit où une partie de mini-jeu impacte le score.
     */
    private CompletionResult saveCompletion(User childUser, MiniGame game, int score, int maxScore, int pointsAwarded, boolean won) {
        miniGameDao.createAttempt(new MiniGameAttempt(
            0L,
            game.getId(),
            childUser.getId(),
            score,
            maxScore,
            pointsAwarded,
            won,
            LocalDateTime.now()
        ));
        if (pointsAwarded > 0) {
            childProfileService.addScore(childUser.getId(), pointsAwarded);
        }
        return new CompletionResult(game, score, maxScore, pointsAwarded, won);
    }

    public long countAttemptsByChild(long childProfileId) {
        return miniGameDao.countAttemptsByChild(childProfileId);
    }

    // Liste blanche des mini-jeux qui disposent d'un vrai écran jouable.
    public boolean isImplemented(MiniGame game) {
        return game != null
            && (CALCUL_ECO_TITLE.equalsIgnoreCase(game.getTitle())
                || MEMOIRE_ECO_TITLE.equalsIgnoreCase(game.getTitle()));
    }

    // Méthode de lisibilité pour router vers l'écran mémoire.
    public boolean isMemoryGame(MiniGame game) {
        return game != null && MEMOIRE_ECO_TITLE.equalsIgnoreCase(game.getTitle());
    }

    public record CompletionResult(MiniGame game, int score, int maxScore, int pointsAwarded, boolean won) {}
}
