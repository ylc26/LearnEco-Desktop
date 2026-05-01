package com.learneco.app.service;

import com.learneco.app.dao.UserDao;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.InputValidator;
import com.learneco.app.util.PasswordUtil;

import java.util.Optional;

/**
 * Service qui gère tout ce qui concerne l'authentification des utilisateurs.
 * Connexion, création de compte, passage en premium... c'est ici que ça se passe.
 * On s'appuie sur le DAO pour accéder à la BDD.
 */
public class AuthService {

    // Le DAO qui fait les requêtes SQL sur la table users
    private final UserDao userDao;

    // Injection de dépendance par constructeur (bonne pratique pour les tests)
    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Tente de connecter un utilisateur avec ses identifiants.
     * Retourne un Optional vide si les identifiants sont incorrects.
     * La logique diffère selon que c'est un enfant ou un adulte (requête SQL différente).
     */
    public Optional<User> login(String username, String password, UserRole role) {
        // On vérifie que les champs ne sont pas vides avant même d'aller en BDD
        InputValidator.requireNonBlank(username, "Nom d'utilisateur requis.");
        InputValidator.requireNonBlank(password, "Mot de passe requis.");

        // Les enfants ont leur propre logique de connexion (pas de hash de mot de passe)
        return switch (role) {
            case CHILD -> userDao.findChildByCredentials(username.trim(), password);
            case PARENT, TEACHER -> userDao.findAdultByCredentials(username.trim(), password, role);
        };
    }

    /**
     * Crée un nouveau compte adulte (Parent ou Enseignant).
     * Les enfants ne peuvent pas créer de compte directement, ils passent par un parent.
     */
    public User createAdultAccount(String username, String password, UserRole role, boolean premium) {
        InputValidator.requireNonBlank(username, "Nom d'utilisateur requis.");
        InputValidator.requireNonBlank(password, "Mot de passe requis.");

        // On interdit la création directe d'un compte enfant par cette méthode
        if (role == UserRole.CHILD) {
            throw new IllegalArgumentException("La création directe de compte enfant n'est pas autorisée.");
        }

        String normalized = username.trim();

        // On vérifie que le nom d'utilisateur n'est pas déjà pris
        if (userDao.existsAdultUsername(normalized)) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà utilisé.");
        }

        // Le mot de passe est hashé avant d'être stocké (sécurité basique avec SHA-256)
        long id = userDao.createAdultUser(normalized, PasswordUtil.hash(password), role, premium);
        return new User(id, normalized, role, premium, true);
    }

    /**
     * Passe un utilisateur en premium en cherchant d'abord par son ID.
     * Pratique quand on a juste l'ID et pas l'objet User complet.
     */
    public User upgradeToPremiumById(long userId) {
        User user = userDao.findById(userId)
            .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable."));
        return upgradeToPremium(user);
    }

    /**
     * Active le statut premium pour un utilisateur adulte.
     * Si l'utilisateur est déjà premium, on retourne juste l'objet sans rien faire.
     */
    public User upgradeToPremium(User adultUser) {
        // Un enfant ne peut pas être premium directement
        if (adultUser.getRole() == UserRole.CHILD) {
            throw new IllegalArgumentException("Le statut premium se gere depuis un compte adulte.");
        }
        // Si déjà premium, pas la peine de faire une requête inutile
        if (adultUser.isPremium()) {
            return adultUser;
        }
        if (!userDao.updatePremium(adultUser.getId(), true)) {
            throw new IllegalStateException("Impossible d'activer le statut premium.");
        }
        // On retourne un nouvel objet User avec premium=true (les objets sont immutables)
        return new User(adultUser.getId(), adultUser.getUsername(), adultUser.getRole(), true, adultUser.isActive());
    }
}
