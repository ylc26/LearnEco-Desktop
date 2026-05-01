package com.example.learnecofx;

import com.learneco.app.ContexteApplication;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;

import java.util.Optional;

/**
 * Classe centrale qui représente l'état global de l'application.
 * Elle garde une référence vers le contexte backend (ContexteApplication) et la session.
 *
 * Tout est static ici : on veut un état unique partagé entre tous les controllers.
 * C'est un peu comme un Singleton mais en plus simple.
 */
public final class EtatApplication {

    // On initialise le contexte une seule fois au démarrage (connexion BDD, création des services...)
    private static final ContexteApplication APP_CONTEXT = ContexteApplication.bootstrap();
    // Indique qu'un compte créé doit payer avant d'accéder au reste de l'application.
    private static boolean paiementObligatoire;
    // Mémorise temporairement le mini-jeu choisi avant de charger son écran dédié.
    private static Long idMiniJeuSelectionne;

    // Pas d'instanciation : cette classe est utilisée comme un "namespace" static
    private EtatApplication() {
    }

    /**
     * Donne accès à tous les services de l'application (authService, missionService, etc.)
     */
    public static ContexteApplication context() {
        return APP_CONTEXT;
    }

    /**
     * Retourne l'utilisateur actuellement connecté, ou Optional.empty() si personne.
     */
    public static Optional<Utilisateur> utilisateurCourant() {
        return APP_CONTEXT.getSessionManager().getCurrentUser();
    }

    /**
     * Retourne l'utilisateur connecté ou lance une exception si personne n'est connecté.
     * Utile dans les controllers où on est sûr qu'un user est connecté.
     */
    public static Utilisateur requireUser() {
        return utilisateurCourant().orElseThrow(() -> new IllegalStateException("Aucun utilisateur connecte."));
    }

    // Vérifie rapidement si quelqu'un est connecté
    public static boolean isAuthentifie() {
        return APP_CONTEXT.getSessionManager().isAuthentifie();
    }

    // Déconnecte l'utilisateur courant (vide la session)
    public static void deconnecter() {
        // Nettoie les états transitoires de navigation et de paiement.
        paiementObligatoire = false;
        idMiniJeuSelectionne = null;
        APP_CONTEXT.getSessionManager().clear();
    }

    public static void requirePaymentBeforeAccess() {
        // Utilisé par les flux parent premium et enseignant.
        paiementObligatoire = true;
    }

    public static void clearPaymentRequirement() {
        // Appelé après paiement accepté.
        paiementObligatoire = false;
    }

    public static boolean isPaymentMandatory() {
        return paiementObligatoire;
    }

    public static void setSelectedMiniGameId(Long idMiniJeu) {
        // Permet au contrôleur du mini-jeu de savoir quel jeu lancer.
        idMiniJeuSelectionne = idMiniJeu;
    }

    public static Long getSelectedMiniGameId() {
        return idMiniJeuSelectionne;
    }

    // Ferme proprement la BDD quand l'application se termine
    public static void shutdown() {
        APP_CONTEXT.shutdown();
    }

    /**
     * Redirige l'utilisateur vers sa page d'accueil selon son rôle.
     * Un enfant va sur son dashboard, un adulte (parent/enseignant) sur le sien.
     */
    public static void goToHomeForCurrentUser() {
        // Si personne n'est connecté, on renvoie vers la page de connexion
        if (!isAuthentifie()) {
            RouteurScene.goTo("connexion.fxml");
            return;
        }
        Utilisateur utilisateur = requireUser();
        // Routing selon le rôle de l'utilisateur
        if (utilisateur.getRole() == RoleUtilisateur.CHILD) {
            RouteurScene.goTo("tableau_bord_enfant.fxml");
        } else {
            RouteurScene.goTo("tableau_bord_parent.fxml");
        }
    }
}
