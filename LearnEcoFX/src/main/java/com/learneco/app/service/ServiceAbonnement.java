package com.learneco.app.service;

import com.learneco.app.dao.AbonnementDao;
import com.learneco.app.model.Abonnement;
import com.learneco.app.model.Utilisateur;

import java.util.Optional;

/**
 * Service d'abonnement premium.
 * Il simule le paiement, crée l'abonnement et active le statut premium du compte adulte.
 */
public class ServiceAbonnement {

    public static final double MONTHLY_PRICE = 4.99;

    private final AbonnementDao subscriptionDao;
    private final ServiceAuthentification authService;

    public ServiceAbonnement(AbonnementDao subscriptionDao, ServiceAuthentification authService) {
        this.subscriptionDao = subscriptionDao;
        this.authService = authService;
    }

    /**
     * Valide les champs de carte, crée l'abonnement et active le premium.
     * Retourne l'utilisateur mis à jour avec premium=true.
     */
    public Utilisateur pay(Utilisateur utilisateur, String cardNumber, String expiry, String cvv, String cardHolder) {
        if (utilisateur.isPremium()) {
            throw new ExceptionMetier("Ce compte est deja premium.");
        }
        validateCard(cardNumber, expiry, cvv, cardHolder);
        subscriptionDao.create(utilisateur.getId(), MONTHLY_PRICE);
        return authService.upgradeToPremium(utilisateur);
    }

    public Optional<Abonnement> findActive(Utilisateur utilisateur) {
        return subscriptionDao.findActiveByUser(utilisateur.getId());
    }

    private void validateCard(String cardNumber, String expiry, String cvv, String cardHolder) {
        // Validation volontairement simple : le projet simule un paiement local.
        String digits = cardNumber == null ? "" : cardNumber.replaceAll("\\s", "");
        if (digits.length() != 16 || !digits.matches("\\d+")) {
            throw new ExceptionMetier("Numero de carte invalide. Saisissez 16 chiffres.");
        }
        if (cardHolder == null || cardHolder.trim().length() < 2) {
            throw new ExceptionMetier("Nom du titulaire invalide.");
        }
        if (expiry == null || !expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            throw new ExceptionMetier("Date d'expiration invalide. Format attendu : MM/AA.");
        }
        if (!isExpiryValid(expiry)) {
            throw new ExceptionMetier("Carte expiree.");
        }
        if (cvv == null || !cvv.matches("\\d{3}")) {
            throw new ExceptionMetier("CVV invalide. Saisissez 3 chiffres.");
        }
    }

    private boolean isExpiryValid(String expiry) {
        // Compare le mois d'expiration avec le mois courant.
        String[] parts = expiry.split("/");
        int month = Integer.parseInt(parts[0]);
        int year = 2000 + Integer.parseInt(parts[1]);
        java.time.YearMonth cardExpiry = java.time.YearMonth.of(year, month);
        return !cardExpiry.isBefore(java.time.YearMonth.now());
    }
}
