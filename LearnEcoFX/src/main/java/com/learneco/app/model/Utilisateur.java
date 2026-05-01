package com.learneco.app.model;

import com.learneco.app.model.enums.RoleUtilisateur;

/**
 * Modèle qui représente un utilisateur dans l'application.
 * Un utilisateur peut être un Parent, un Enseignant ou un Enfant (voir RoleUtilisateur).
 * Les champs sont final car on ne modifie pas un Utilisateur existant, on en crée un nouveau à la place.
 */
public class Utilisateur {

    private final long id;           // Identifiant unique dans la BDD
    private final String nomUtilisateur;   // Nom d'utilisateur (doit être unique)
    private final RoleUtilisateur role;     // PARENT, TEACHER ou CHILD
    private final boolean premium;   // true si l'utilisateur a payé l'abonnement
    private final boolean actif;    // false si le compte est désactivé

    public Utilisateur(long id, String nomUtilisateur, RoleUtilisateur role, boolean premium, boolean actif) {
        this.id = id;
        this.nomUtilisateur = nomUtilisateur;
        this.role = role;
        this.premium = premium;
        this.actif = actif;
    }

    // --- Getters ---

    public long getId() {
        return id;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public RoleUtilisateur getRole() {
        return role;
    }

    // On utilise "isPremium" et pas "getPremium" parce que c'est un boolean (convention Java)
    public boolean isPremium() {
        return premium;
    }

    public boolean isActif() {
        return actif;
    }
}
