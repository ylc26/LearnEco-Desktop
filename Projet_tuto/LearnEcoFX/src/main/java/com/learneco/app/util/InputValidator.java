package com.learneco.app.util;

public final class InputValidator {
    private InputValidator() {
    }

    public static void requireNonBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }
}
