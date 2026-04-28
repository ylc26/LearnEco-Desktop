package com.learneco.app.config;

import java.nio.file.Files;
import java.nio.file.Path;

public final class DatabaseConfig {
    private static final String DATABASE_FILE_NAME = "learneco.db";
    private static final Path DATABASE_DIRECTORY = Path.of("data");
    private static final Path SHARED_DATABASE_PATH = Path.of("..", "..", "javafx-app", "data", DATABASE_FILE_NAME);

    private DatabaseConfig() {
    }

    public static String defaultUrl() {
        // Prefer the existing database from the functional javafx-app project.
        // This keeps front-javafx connected to the same source-of-truth SQLite file.
        Path shared = SHARED_DATABASE_PATH.toAbsolutePath().normalize();
        if (Files.exists(shared)) {
            return "jdbc:sqlite:" + shared;
        }

        try {
            Files.createDirectories(DATABASE_DIRECTORY);
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de creer le dossier de base de donnees.", exception);
        }
        Path databasePath = DATABASE_DIRECTORY.resolve(DATABASE_FILE_NAME).toAbsolutePath();
        return "jdbc:sqlite:" + databasePath;
    }
}
