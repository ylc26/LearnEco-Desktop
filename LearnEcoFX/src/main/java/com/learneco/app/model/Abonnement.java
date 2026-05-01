package com.learneco.app.model;

import com.learneco.app.model.enums.StatutAbonnement;

import java.time.LocalDateTime;

/**
 * Abonnement premium simulé, lié à un utilisateur parent ou enseignant.
 */
public class Abonnement {
    private final long id;
    private final long userId;
    private final LocalDateTime dateDebut;
    private final LocalDateTime dateFin;
    private final double montant;
    private final StatutAbonnement statut;

    public Abonnement(long id, long userId, LocalDateTime dateDebut, LocalDateTime dateFin,
                        double montant, StatutAbonnement statut) {
        this.id = id;
        this.userId = userId;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.montant = montant;
        this.statut = statut;
    }

    public long getId() { return id; }
    public long getUserId() { return userId; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public double getMontant() { return montant; }
    public StatutAbonnement getStatut() { return statut; }
}
