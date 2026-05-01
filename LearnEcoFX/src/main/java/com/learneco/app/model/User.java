package com.learneco.app.model;

import com.learneco.app.model.enums.UserRole;

/**
 * Modèle qui représente un utilisateur dans l'application.
 * Un utilisateur peut être un Parent, un Enseignant ou un Enfant (voir UserRole).
 * Les champs sont final car on ne modifie pas un User existant, on en crée un nouveau à la place.
 */
public class User {

    private final long id;           // Identifiant unique dans la BDD
    private final String username;   // Nom d'utilisateur (doit être unique)
    private final UserRole role;     // PARENT, TEACHER ou CHILD
    private final boolean premium;   // true si l'utilisateur a payé l'abonnement
    private final boolean active;    // false si le compte est désactivé

    public User(long id, String username, UserRole role, boolean premium, boolean active) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.premium = premium;
        this.active = active;
    }

    // --- Getters ---

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    // On utilise "isPremium" et pas "getPremium" parce que c'est un boolean (convention Java)
    public boolean isPremium() {
        return premium;
    }

    public boolean isActive() {
        return active;
    }
}
