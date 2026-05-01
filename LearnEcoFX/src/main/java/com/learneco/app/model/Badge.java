package com.learneco.app.model;

/**
 * Badge pouvant être attribué à un enfant après progression ou action adulte.
 */
public class Badge {
    private final long id;
    private final String nom;
    private final String description;
    private final String icone;
    private final Long idUtilisateurCreateur;
    private final Long missionId;
    private final boolean personnalise;
    private final boolean actif;

    public Badge(long id,
                 String nom,
                 String description,
                 String icone,
                 Long idUtilisateurCreateur,
                 Long missionId,
                 boolean personnalise,
                 boolean actif) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.icone = icone;
        this.idUtilisateurCreateur = idUtilisateurCreateur;
        this.missionId = missionId;
        this.personnalise = personnalise;
        this.actif = actif;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icone;
    }

    public Long getIdUtilisateurCreateur() {
        return idUtilisateurCreateur;
    }

    public Long getMissionId() {
        return missionId;
    }

    public boolean isPersonnalise() {
        return personnalise;
    }

    public boolean isActif() {
        return actif;
    }
}
