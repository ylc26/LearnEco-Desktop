package com.learneco.app.model;

import com.learneco.app.model.enums.StatutMission;

import java.time.LocalDateTime;

/**
 * Demande de validation d'une mission enfant, relue ensuite par un adulte.
 */
public class ValidationMission {
    private final long id;
    private final long missionId;
    private final long idProfilEnfant;
    private final StatutMission statut;
    private final LocalDateTime dateDemande;
    private final LocalDateTime dateTraitement;
    private final Long idUtilisateurValidateur;
    private final String note;

    public ValidationMission(long id,
                             long missionId,
                             long idProfilEnfant,
                             StatutMission statut,
                             LocalDateTime dateDemande,
                             LocalDateTime dateTraitement,
                             Long idUtilisateurValidateur,
                             String note) {
        this.id = id;
        this.missionId = missionId;
        this.idProfilEnfant = idProfilEnfant;
        this.statut = statut;
        this.dateDemande = dateDemande;
        this.dateTraitement = dateTraitement;
        this.idUtilisateurValidateur = idUtilisateurValidateur;
        this.note = note;
    }

    public long getId() {
        return id;
    }

    public long getMissionId() {
        return missionId;
    }

    public long getIdProfilEnfant() {
        return idProfilEnfant;
    }

    public StatutMission getStatut() {
        return statut;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public Long getIdUtilisateurValidateur() {
        return idUtilisateurValidateur;
    }

    public String getNote() {
        return note;
    }
}
