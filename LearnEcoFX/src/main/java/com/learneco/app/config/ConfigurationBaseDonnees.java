package com.learneco.app.config;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Classe de configuration pour la base de données SQLite.
 * Elle construit l'URL JDBC qu'on utilise pour se connecter.
 * On a choisi SQLite parce que c'est léger et pas besoin d'installer un serveur séparé.
 */
public final class ConfigurationBaseDonnees {

    // Nom du fichier .db sur le disque
    private static final String DATABASE_FILE_NAME = "learneco.db";

    // Dossier local où on met la BDD si aucune BDD partagée n'existe
    private static final Path DATABASE_DIRECTORY = Path.of("data");

    // Chemin vers la BDD de l'autre module (javafx-app) si les deux projets tournent ensemble
    private static final Path SHARED_DATABASE_PATH = Path.of("..", "..", "javafx-app", "data", DATABASE_FILE_NAME);

    // Pas d'instanciation : toutes les méthodes sont static
    private ConfigurationBaseDonnees() {
    }

    /**
     * Retourne l'URL JDBC à utiliser pour la connexion SQLite.
     * On donne la priorité à la BDD partagée si elle existe déjà.
     */
    public static String defaultUrl() {
        // On vérifie d'abord si la BDD partagée avec l'autre module existe
        Path shared = SHARED_DATABASE_PATH.toAbsolutePath().normalize();
        if (Files.exists(shared)) {
            return "jdbc:sqlite:" + shared;
        }

        // Si elle existe pas, on crée le dossier "data/" localement
        try {
            Files.createDirectories(DATABASE_DIRECTORY);
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de creer le dossier de base de donnees.", exception);
        }

        // Et on retourne le chemin absolu vers notre fichier .db local
        Path databasePath = DATABASE_DIRECTORY.resolve(DATABASE_FILE_NAME).toAbsolutePath();
        return "jdbc:sqlite:" + databasePath;
    }
}
