package com.learneco.app.dao;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;

import java.util.Optional;

/**
 * Accès aux comptes parent, enseignant et enfant.
 */
public interface UserDao {
    Optional<User> findAdultByCredentials(String username, String password, UserRole role);

    Optional<User> findChildByCredentials(String username, String password);

    boolean existsAdultUsername(String username);

    long createAdultUser(String username, String password, UserRole role, boolean premium);

    boolean updatePremium(long userId, boolean premium);

    Optional<User> findById(long userId);
}
