package com.learneco.app.model;

/**
 * Quiz disponible dans le catalogue, standard ou premium, commun ou personnalisé.
 */
public class Quiz {
    private final long id;
    private final String titre;
    private final String description;
    private final boolean premium;
    private final Long idUtilisateurCreateur;
    private final boolean personnalise;
    private final boolean actif;

    public Quiz(long id,
                String titre,
                String description,
                boolean premium,
                Long idUtilisateurCreateur,
                boolean personnalise,
                boolean actif) {
        this.id = id;
        this.titre = titre;
        this.description = description;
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
