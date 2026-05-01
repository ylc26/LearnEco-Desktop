package com.learneco.app.model;

import com.learneco.app.model.enums.TypeProprietaireParametres;

/**
 * Préférences d'affichage et de notifications associées à un utilisateur ou profil.
 */
public class Parametres {
    private final long id;
    private final TypeProprietaireParametres typeProprietaire;
    private final long idProprietaire;
    private final boolean notificationsMissions;
    private final boolean notificationsValidation;
    private final boolean notificationsClassement;
    private final boolean modeConfidentialite;
    private final boolean controleParentalActif;

    public Parametres(long id,
                    TypeProprietaireParametres typeProprietaire,
                    long idProprietaire,
                    boolean notificationsMissions,
                    boolean notificationsValidation,
                    boolean notificationsClassement,
                    boolean modeConfidentialite,
                    boolean controleParentalActif) {
        this.id = id;
        this.typeProprietaire = typeProprietaire;
        this.idProprietaire = idProprietaire;
        this.notificationsMissions = notificationsMissions;
        this.notificationsValidation = notificationsValidation;
        this.notificationsClassement = notificationsClassement;
        this.modeConfidentialite = modeConfidentialite;
        this.controleParentalActif = controleParentalActif;
    }

    public long getId() {
        return id;
    }

    public TypeProprietaireParametres getTypeProprietaire() {
        return typeProprietaire;
    }

    public long getIdProprietaire() {
        return idProprietaire;
    }

    public boolean isNotificationsMissions() {
        return notificationsMissions;
    }

    public boolean isNotificationsValidation() {
        return notificationsValidation;
    }

    public boolean isNotificationsClassement() {
        return notificationsClassement;
    }

    public boolean isModeConfidentialite() {
        return modeConfidentialite;
    }

    public boolean isControleParentalActif() {
        return controleParentalActif;
    }
}
