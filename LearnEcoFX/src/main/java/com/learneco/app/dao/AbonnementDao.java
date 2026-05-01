package com.learneco.app.dao;

import com.learneco.app.model.Abonnement;

import java.util.Optional;

/**
 * Accès aux abonnements premium simulés.
 */
public interface AbonnementDao {
    void create(long userId, double montant);
    Optional<Abonnement> findActiveByUser(long userId);
}
