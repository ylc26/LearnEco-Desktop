package com.learneco.app.model;

/**
 * Mini-jeu disponible dans le catalogue.
 * Les données décrivent ce qui est affiché dans l'interface, pas l'état
 * d'une partie jouée par un enfant.
 */
public class MiniGame {
    // Identifiant du mini-jeu dans la table mini_games.
    private final long id;
    // Nom affiché dans les cartes de jeux.
    private final String title;
    // Description courte présentée aux enfants et aux adultes en lecture seule.
    private final String description;
    // Clé d'icône résolue par AssetCatalog.
    private final String iconKey;
    // Nombre maximal de points attribuables par partie.
    private final int points;
    // Vrai si le mini-jeu est réservé aux comptes premium.
    private final boolean premium;
    // Permet de masquer proprement un ancien jeu sans supprimer son historique.
    private final boolean active;

    public MiniGame(long id, String title, String description, String iconKey, int points, boolean premium, boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.iconKey = iconKey;
        this.points = points;
        this.premium = premium;
        this.active = active;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getIconKey() {
        return iconKey;
    }

    public int getPoints() {
        return points;
    }

    public boolean isPremium() {
        return premium;
    }

    public boolean isActive() {
        return active;
    }
}
