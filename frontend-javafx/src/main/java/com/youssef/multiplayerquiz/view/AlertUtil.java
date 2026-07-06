package com.youssef.multiplayerquiz.view;

import javafx.scene.control.Alert;

public class AlertUtil {
    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, "Information", message);
    }

    public static void success(String message) {
        show(Alert.AlertType.INFORMATION, "Succès", message);
    }

    public static void error(String message) {
        if (message == null || message.isBlank() || "null".equalsIgnoreCase(message)) {
            message = "Erreur inconnue. Lancez le backend avec: php -S 127.0.0.1:8000 index.php et vérifiez MySQL.";
        }
        show(Alert.AlertType.ERROR, "Erreur", message);
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
