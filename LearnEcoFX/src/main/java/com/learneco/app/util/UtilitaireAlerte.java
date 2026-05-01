package com.learneco.app.util;

import javafx.scene.control.Alert;

public final class UtilitaireAlerte {
    private UtilitaireAlerte() {
    }

    public static void showError(String titre, String entete, String contenu) {
        show(Alert.AlertType.ERROR, titre, entete, contenu);
    }

    public static void showWarning(String titre, String entete, String contenu) {
        show(Alert.AlertType.WARNING, titre, entete, contenu);
    }

    private static void show(Alert.AlertType type, String titre, String entete, String contenu) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(entete);
        alert.setContentText(contenu);
        alert.showAndWait();
    }
}
