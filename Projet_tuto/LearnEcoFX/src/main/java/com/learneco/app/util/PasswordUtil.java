package com.learneco.app.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class PasswordUtil {
    private PasswordUtil() {
    }

    public static String hash(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de chiffrer le mot de passe.", exception);
        }
    }

    public static boolean verify(String rawPassword, String stored) {
        if (stored == null) {
            return false;
        }
        String hashed = hash(rawPassword);
        if (stored.length() == 64 && stored.matches("[a-f0-9]{64}")) {
            return hashed.equals(stored);
        }
        // Compatibilite transitoire avec anciens mots de passe en clair.
        return stored.equals(rawPassword) || stored.equals(hashed);
    }
}
