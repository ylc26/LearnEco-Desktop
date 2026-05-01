package com.learneco.app.model;

/**
 * Mini-jeu disponible dans le catalogue.
 * Les données décrivent ce qui est affiché dans l'interface, pas l'état
 * d'une partie jouée par un enfant.
 */
public class MiniJeu {
    // Identifiant du mini-jeu dans la table mini_games.
    private final long id;
    // Nom affiché dans les cartes de jeux.
    private final String titre;
    // Description courte présentée aux enfants et aux adultes en lecture seule.
    private final String description;
    // Clé d'icône résolue par CatalogueRessources.
    private final String cleIcone;
    // Nombre maximal de points attribuables par partie.
    private final int points;
    // Vrai si le mini-jeu est réservé aux comptes premium.
    private final boolean premium;
    // Permet de masquer proprement un ancien jeu sans supprimer son historique.
    private final boolean actif;

    public MiniJeu(long id, String titre, String description, String cleIcone, int points, boolean premium, boolean actif) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.cleIcone = cleIcone;
        this.points = points;
        this.premium = premium;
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

    public boolean isActif() {
        return actif;
    }
}
