package com.learneco.app.model;

/**
 * Mission écologique proposée à l'enfant, avec ses points et son état actif.
 */
public class Mission {
    private final long id;
    private final String titre;
    private final String description;
    private final String cleIcone;
    private final int points;
    private final boolean premium;
    private final Long idUtilisateurCreateur;
    private final boolean personnalise;
    private final boolean actif;

    public Mission(long id,
                   String titre,
                   String description,
                   String cleIcone,
                   int points,
                   boolean premium,
                   Long idUtilisateurCreateur,
                   boolean personnalise,
                   boolean actif) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.cleIcone = cleIcone;
        this.points = points;
        this.premium = premium;
        this.idUtilisateurCreateur = idUtilisateurCreateur;
        this.personnalise = personnalise;
        this.actif = actif;
    }

    public long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getCleIcone() {
        return cleIcone;
    }

    public int getPoints() {
        return points;
    }

    public boolean isPremium() {
        return premium;
    }

    public Long getIdUtilisateurCreateur() {
        return idUtilisateurCreateur;
    }

    public boolean isPersonnalise() {
        return personnalise;
    }

    public boolean isActif() {
        return actif;
    }
}
