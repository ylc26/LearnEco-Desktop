package com.learneco.app.service;

import com.learneco.app.model.Utilisateur;
import com.learneco.app.model.enums.RoleUtilisateur;

public class ServiceControleAcces {
    public void requireAdult(Utilisateur utilisateur) {
        if (utilisateur.getRole() == RoleUtilisateur.CHILD) {
            throw new ExceptionMetier("Action reservee aux adultes.");
        }
    }

    public void exigerPremium(Utilisateur utilisateur, String featureLabel) {
        if (!utilisateur.isPremium()) {
            throw new ExceptionMetier("Fonctionnalite Premium requise: " + featureLabel + ".");
        }
    }
}
