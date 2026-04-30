package com.learneco.app.service;

import com.learneco.app.dao.UserDao;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;
import com.learneco.app.util.InputValidator;
import com.learneco.app.util.PasswordUtil;

import java.util.Optional;

public class AuthService {
    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public Optional<User> login(String username, String password, UserRole role) {
        InputValidator.requireNonBlank(username, "Nom d'utilisateur requis.");
        InputValidator.requireNonBlank(password, "Mot de passe requis.");

        return switch (role) {
            case CHILD -> userDao.findChildByCredentials(username.trim(), password);
            case PARENT, TEACHER -> userDao.findAdultByCredentials(username.trim(), password, role);
        };
    }

    public User createAdultAccount(String username, String password, UserRole role, boolean premium) {
        InputValidator.requireNonBlank(username, "Nom d'utilisateur requis.");
        InputValidator.requireNonBlank(password, "Mot de passe requis.");
        if (role == UserRole.CHILD) {
            throw new IllegalArgumentException("La création directe de compte enfant n'est pas autorisée.");
        }

        String normalized = username.trim();
        if (userDao.existsAdultUsername(normalized)) {
            throw new IllegalArgumentException("Ce nom d'utilisateur est déjà utilisé.");
        }

        long id = userDao.createAdultUser(normalized, PasswordUtil.hash(password), role, premium);
        return new User(id, normalized, role, premium, true);
    }

    public User upgradeToPremiumById(long userId) {
        User user = userDao.findById(userId)
            .orElseThrow(() -> new IllegalStateException("Utilisateur introuvable."));
        return upgradeToPremium(user);
    }

    public User upgradeToPremium(User adultUser) {
        if (adultUser.getRole() == UserRole.CHILD) {
            throw new IllegalArgumentException("Le statut premium se gere depuis un compte adulte.");
        }
        if (adultUser.isPremium()) {
            return adultUser;
        }
        if (!userDao.updatePremium(adultUser.getId(), true)) {
            throw new IllegalStateException("Impossible d'activer le statut premium.");
        }
        return new User(adultUser.getId(), adultUser.getUsername(), adultUser.getRole(), true, adultUser.isActive());
    }
}
