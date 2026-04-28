package com.learneco.app.service;

import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;

public class AccessControlService {
    public void requireAdult(User user) {
        if (user.getRole() == UserRole.CHILD) {
            throw new BusinessException("Action reservee aux adultes.");
        }
    }

    public void requirePremium(User user, String featureLabel) {
        if (!user.isPremium()) {
            throw new BusinessException("Fonctionnalite Premium requise: " + featureLabel + ".");
        }
    }
}
