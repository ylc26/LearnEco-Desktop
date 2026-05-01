package com.learneco.app.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe qui gère la connexion à la base de données SQLite via JDBC.
 * On crée une nouvelle connexion à chaque appel de getConnection().
 * C'est pas le plus optimisé (pas de pool de connexions) mais pour ce projet ça marche bien.
 */
public class GestionnaireConnexion {

    // L'URL JDBC de la forme "jdbc:sqlite:chemin/vers/fichier.db"
    private final String jdbcUrl;

    // On passe l'URL en paramètre pour pouvoir changer de BDD facilement (utile pour les tests)
    public GestionnaireConnexion(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    /**
     * Ouvre une nouvelle connexion à SQLite.
     * Important : toujours utiliser dans un try-with-resources pour que la connexion se ferme bien.
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    // Rien à faire ici : SQLite ferme les connexions courtes automatiquement
    public void close() {
        // SQLite JDBC uses short-lived connections in this app.
    }
}
