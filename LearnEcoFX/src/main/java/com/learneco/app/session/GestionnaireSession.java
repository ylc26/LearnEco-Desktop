package com.learneco.app.session;

import com.learneco.app.model.Utilisateur;

import java.util.Optional;

/**
 * Gère la session de l'utilisateur actuellement connecté.
 * C'est une sorte de "mémoire" de qui est connecté dans l'application.
 * On stocke aussi l'enfant sélectionné quand un parent navigue vers un profil enfant.
 */
public class GestionnaireSession {

    // L'utilisateur connecté (null si personne n'est connecté)
    private Utilisateur utilisateurCourant;

    // L'ID de l'enfant sélectionné dans l'interface (null si aucun sélectionné)
    private Long selectedChildId;

    /**
     * Ouvre une session pour un utilisateur.
     * On réinitialise l'enfant sélectionné à chaque nouvelle connexion.
     */
    public void open(Utilisateur utilisateur) {
        this.utilisateurCourant = utilisateur;
        this.selectedChildId = null; // on reset la sélection à chaque connexion
    }

    /**
     * Retourne l'utilisateur courant dans un Optional.
     * On utilise Optional pour éviter les NullPointerException dans le code qui appelle ça.
     */
    public Optional<Utilisateur> getCurrentUser() {
        return Optional.ofNullable(utilisateurCourant);
    }

    // Vérifie si quelqu'un est connecté
    public boolean isAuthentifie() {
        return utilisateurCourant != null;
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
        this.utilisateurCourant = null;
        this.selectedChildId = null;
    }
}
