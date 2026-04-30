package com.example.learnecofx;

import com.learneco.app.AppContext;
import com.learneco.app.model.User;
import com.learneco.app.model.enums.UserRole;

import java.util.Optional;

/**
 * Shared application state for the new integrated frontend.
 * Keeps a single backend context and exposes helpers for routing/session access.
 */
public final class EtatApplication {
    private static final AppContext APP_CONTEXT = AppContext.bootstrap();

    private EtatApplication() {
    }

    public static AppContext context() {
        return APP_CONTEXT;
    }

    public static Optional<User> currentUser() {
        return APP_CONTEXT.getSessionManager().getCurrentUser();
    }

    public static User requireUser() {
        return currentUser().orElseThrow(() -> new IllegalStateException("Aucun utilisateur connecte."));
    }

    public static boolean isAuthenticated() {
        return APP_CONTEXT.getSessionManager().isAuthenticated();
    }

    public static void logout() {
        APP_CONTEXT.getSessionManager().clear();
    }

    public static void shutdown() {
        APP_CONTEXT.shutdown();
    }

    public static void goToHomeForCurrentUser() {
        if (!isAuthenticated()) {
            RouteurScene.goTo("connexion.fxml");
            return;
        }
        User user = requireUser();
        if (user.getRole() == UserRole.CHILD) {
            RouteurScene.goTo("enfant_dashboard.fxml");
        } else {
            RouteurScene.goTo("parent_dashboard.fxml");
        }
    }
}
