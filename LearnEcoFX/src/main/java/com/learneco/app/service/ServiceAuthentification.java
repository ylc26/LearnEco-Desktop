package com.learneco.app.service;

import com.learneco.app.dao.UtilisateurDao;
import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;
import com.learneco.app.util.ValidateurSaisie;
import com.learneco.app.util.UtilitaireMotDePasse;

import java.util.Optional;

/**
 * Service qui gère tout ce qui concerne l'authentification des utilisateurs.
 * Connexion, création de compte, passage en premium... c'est ici que ça se passe.
 * On s'appuie sur le DAO pour accéder à la BDD.
 */
public class ServiceAuthentification {

    // Le DAO qui fait les requêtes SQL sur la table users
    private final UtilisateurDao userDao;

    // Injection de dépendance par constructeur (bonne pratique pour les tests)
    public ServiceAuthentification(UtilisateurDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Tente de connecter un utilisateur avec ses identifiants.
     * Retourne un Optional vide si les identifiants sont incorrects.
     * La logique diffère selon que c'est un enfant ou un adulte (requête SQL différente).
     */
    public Optional<Utilisateur> connecter(String nomUtilisateur, String motDePasse, RoleUtilisateur role) {
        // On vérifie que les champs ne sont pas vides avant même d'aller en BDD
        ValidateurSaisie.requireNonBlank(nomUtilisateur, "Nom d'utilisateur requis.");
        ValidateurSaisie.requireNonBlank(motDePasse, "Mot de passe requis.");

        // Les enfants ont leur propre logique de connexion (pas de hash de mot de passe)
        return switch (role) {
            case CHILD -> userDao.trouverEnfantParIdentifiants(nomUtilisateur.trim(), motDePasse);
            case PARENT, TEACHER -> userDao.trouverAdulteParIdentifiants(nomUtilisateur.trim(), motDePasse, role);
        };
    }

    /**
     * Crée un nouveau compte adulte (Parent ou Enseignant).
     * Les enfants ne peuvent pas créer de compte directement, ils passent par un parent.
     */
    public Utilisateur createAdultAccount(String nomUtilisateur, String motDePasse, RoleUtilisateur role, boolean premium) {
        ValidateurSaisie.requireNonBlank(nomUtilisateur, "Nom d'utilisateur requis.");
        ValidateurSaisie.requireNonBlank(motDePasse, "Mot de passe requis.");

        // On interdit la création directe d'un compte enfant par cette méthode
        if (role == RoleUtilisateur.CHILD) {
            throw new IllegalArgumentException("La création directe de compte enfant n'est pas autorisée.");
        }

        String normalise = nomUtilisateur.trim();

        // On vérifie que le nom d'utilisateur n'est pas déjà pris
        if (userDao.existeNomUtilisateurAdulte(normalise)) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà utilisé.");
        }

        // Le mot de passe est hashé avant d'être stocké (sécurité basique avec SHA-256)
        long id = userDao.creerUtilisateurAdulte(normalise, UtilitaireMotDePasse.hash(motDePasse), role, premium);
        return new Utilisateur(id, normalise, role, premium, true);
    }

    /**
     * Passe un utilisateur en premium en cherchant d'abord par son ID.
     * Pratique quand on a juste l'ID et pas l'objet Utilisateur complet.
     */
    public Utilisateur upgradeToPremiumById(long userId) {
        Utilisateur utilisateur = userDao.trouverParId(userId)
            .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable."));
        return upgradeToPremium(utilisateur);
    }

    /**
     * Active le statut premium pour un utilisateur adulte.
     * Si l'utilisateur est déjà premium, on retourne juste l'objet sans rien faire.
     */
    public Utilisateur upgradeToPremium(Utilisateur adultUser) {
        // Un enfant ne peut pas être premium directement
        if (adultUser.getRole() == RoleUtilisateur.CHILD) {
            throw new IllegalArgumentException("Le statut premium se gere depuis un compte adulte.");
        }
        // Si déjà premium, pas la peine de faire une requête inutile
        if (adultUser.isPremium()) {
            return adultUser;
        }
        if (!userDao.mettreAJourPremium(adultUser.getId(), true)) {
            throw new IllegalStateException("Impossible d'activer le statut premium.");
        }
        // On retourne un nouvel objet Utilisateur avec premium=true (les objets sont immutables)
        return new Utilisateur(adultUser.getId(), adultUser.getNomUtilisateur(), adultUser.getRole(), true, adultUser.isActif());
    }
}
