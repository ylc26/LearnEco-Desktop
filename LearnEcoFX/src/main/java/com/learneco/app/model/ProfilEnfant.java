package com.learneco.app.model;

/**
 * Profil enfant rattaché à un adulte, utilisé pour le score, le niveau et la connexion enfant.
 */
public class ProfilEnfant {
    private final long id;
    private final long idAdulteResponsable;
    private final String nomAffiche;
    private final int age;
    private final String avatar;
    private final String couleurTheme;
    private final String identifiantConnexion;
    private final int score;
    private final int niveau;
    private final boolean actif;

    public ProfilEnfant(long id,
                        long idAdulteResponsable,
                        String nomAffiche,
                        int age,
                        String avatar,
                        String couleurTheme,
                        String identifiantConnexion,
                        int score,
                        int niveau,
                        boolean actif) {
        this.id = id;
        this.idAdulteResponsable = idAdulteResponsable;
        this.nomAffiche = nomAffiche;
        this.age = age;
        this.avatar = avatar;
        this.couleurTheme = couleurTheme;
        this.identifiantConnexion = identifiantConnexion;
        this.score = score;
        this.niveau = niveau;
        this.actif = actif;
    }

    public long getId() {
        return id;
    }

    public long getIdAdulteResponsable() {
        return idAdulteResponsable;
    }

    public String getNomAffiche() {
        return nomAffiche;
    }

    public int getAge() {
        return age;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getCouleurTheme() {
        return couleurTheme;
    }

    public String getIdentifiantConnexion() {
        return identifiantConnexion;
    }

    public int getScore() {
        return score;
    }

    public int getNiveau() {
        return niveau;
    }

    public boolean isActif() {
        return actif;
    }
}
