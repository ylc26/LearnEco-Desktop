package com.example.learnecofx;

import com.learneco.app.AppContext;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;

import java.util.Optional;

/**
 * Classe centrale qui représente l'état global de l'application.
 * Elle garde une référence vers le contexte backend (AppContext) et la session.
 *
 * Tout est static ici : on veut un état unique partagé entre tous les controllers.
 * C'est un peu comme un Singleton mais en plus simple.
 */
public final class EtatApplication {

    // On initialise le contexte une seule fois au démarrage (connexion BDD, création des services...)
    private static final AppContext APP_CONTEXT = AppContext.bootstrap();
    // Indique qu'un compte créé doit payer avant d'accéder au reste de l'application.
    private static boolean paymentMandatory;
    // Mémorise temporairement le mini-jeu choisi avant de charger son écran dédié.
    private static Long selectedMiniGameId;

    // Pas d'instanciation : cette classe est utilisée comme un "namespace" static
    private EtatApplication() {
    }

    /**
     * Donne accès à tous les services de l'application (authService, missionService, etc.)
     */
    public static AppContext context() {
        return APP_CONTEXT;
    }

    /**
     * Retourne l'utilisateur actuellement connecté, ou Optional.empty() si personne.
     */
    public static Optional<User> currentUser() {
        return APP_CONTEXT.getSessionManager().getCurrentUser();
    }

    /**
     * Retourne l'utilisateur connecté ou lance une exception si personne n'est connecté.
     * Utile dans les controllers où on est sûr qu'un user est connecté.
     */
    public static User requireUser() {
        return currentUser().orElseThrow(() -> new IllegalStateException("Aucun utilisateur connecte."));
    }

    // Vérifie rapidement si quelqu'un est connecté
    public static boolean isAuthenticated() {
        return APP_CONTEXT.getSessionManager().isAuthenticated();
    }

    // Déconnecte l'utilisateur courant (vide la session)
    public static void logout() {
        // Nettoie les états transitoires de navigation et de paiement.
        paymentMandatory = false;
        selectedMiniGameId = null;
        APP_CONTEXT.getSessionManager().clear();
    }

    public static void requirePaymentBeforeAccess() {
        // Utilisé par les flux parent premium et enseignant.
        paymentMandatory = true;
    }

    public static void clearPaymentRequirement() {
        // Appelé après paiement accepté.
        paymentMandatory = false;
    }

    public static boolean isPaymentMandatory() {
        return paymentMandatory;
    }

    public static void setSelectedMiniGameId(Long miniGameId) {
        // Permet au contrôleur du mini-jeu de savoir quel jeu lancer.
        selectedMiniGameId = miniGameId;
    }

    public static Long getSelectedMiniGameId() {
        return selectedMiniGameId;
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
        if (!isAuthenticated()) {
            RouteurScene.goTo("connexion.fxml");
            return;
        }
        User user = requireUser();
        // Routing selon le rôle de l'utilisateur
        if (user.getRole() == UserRole.CHILD) {
            RouteurScene.goTo("enfant_dashboard.fxml");
        } else {
            RouteurScene.goTo("parent_dashboard.fxml");
        }
    }
}
