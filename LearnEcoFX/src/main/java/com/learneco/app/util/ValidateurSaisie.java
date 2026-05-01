package com.learneco.app.util;

public final class ValidateurSaisie {
    private ValidateurSaisie() {
    }

    public static void requireNonBlank(String valeur, String message) {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }
}
