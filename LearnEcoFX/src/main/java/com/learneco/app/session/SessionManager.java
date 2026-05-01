package com.learneco.app.session;

import com.learneco.app.model.User;

import java.util.Optional;

/**
 * Gère la session de l'utilisateur actuellement connecté.
 * C'est une sorte de "mémoire" de qui est connecté dans l'application.
 * On stocke aussi l'enfant sélectionné quand un parent navigue vers un profil enfant.
 */
public class SessionManager {

    // L'utilisateur connecté (null si personne n'est connecté)
    private User currentUser;

    // L'ID de l'enfant sélectionné dans l'interface (null si aucun sélectionné)
    private Long selectedChildId;

    /**
     * Ouvre une session pour un utilisateur.
     * On réinitialise l'enfant sélectionné à chaque nouvelle connexion.
     */
    public void open(User user) {
        this.currentUser = user;
        this.selectedChildId = null; // on reset la sélection à chaque connexion
    }

    /**
     * Retourne l'utilisateur courant dans un Optional.
     * On utilise Optional pour éviter les NullPointerException dans le code qui appelle ça.
     */
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    // Vérifie si quelqu'un est connecté
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    // L'enfant actuellement sélectionné par le parent dans l'interface
    public Optional<Long> getSelectedChildId() {
        return Optional.ofNullable(selectedChildId);
    }

    public void setSelectedChildId(Long selectedChildId) {
        this.selectedChildId = selectedChildId;
    }

    /**
     * Déconnecte l'utilisateur : on remet tout à null.
     * Appelé lors du logout ou en cas d'erreur d'authentification.
     */
    public void clear() {
        this.currentUser = null;
        this.selectedChildId = null;
    }
}
