package com.learneco.app.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Utilitaire pour hasher et vérifier les mots de passe.
 * On utilise SHA-256 qui est un algorithme de hachage standard.
 * Note : pour un vrai projet en prod, on utiliserait BCrypt qui est plus sécurisé,
 * mais SHA-256 est suffisant pour un projet universitaire.
 */
public final class UtilitaireMotDePasse {

    // Classe utilitaire : pas d'instanciation
    private UtilitaireMotDePasse() {
    }

    /**
     * Hashe un mot de passe en clair avec SHA-256.
     * Retourne une chaîne hexadécimale de 64 caractères.
     * Ex: "abc" -> "ba7816bf8f01cfea414140de5dae2ec73b00361bbef0469348423f656b6..."
     */
    public static String hash(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            // On encode d'abord en UTF-8 pour avoir des bytes cohérents peu importe la plateforme
            byte[] bytes = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));

            // On convertit chaque byte en sa représentation hex sur 2 caractères
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de chiffrer le mot de passe.", exception);
        }
    }

    /**
     * Vérifie si un mot de passe en clair correspond au hash stocké en BDD.
     * Supporte aussi l'ancienne façon (mots de passe en clair) pour la compatibilité.
     */
    public static boolean verify(String rawPassword, String stored) {
        if (stored == null) {
            return false;
        }
        String hashed = hash(rawPassword);

        // Si le mot de passe stocké ressemble à un hash SHA-256 (64 chars hexa), on compare les hashs
        if (stored.length() == 64 && stored.matches("[a-f0-9]{64}")) {
            return hashed.equals(stored);
        }

        // Compatibilite transitoire avec anciens mots de passe en clair.
        return stored.equals(rawPassword) || stored.equals(hashed);
    }
}
