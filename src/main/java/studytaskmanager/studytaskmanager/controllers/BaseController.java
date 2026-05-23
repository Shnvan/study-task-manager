package studytaskmanager.studytaskmanager.controllers;

import javafx.scene.control.Alert;
import studytaskmanager.studytaskmanager.HelloApplication;

import java.io.IOException;

abstract class BaseController {
    protected void navigate(String fxml, String title) {
        try {
            HelloApplication.showScene(fxml, title);
        } catch (IOException exception) {
            showError("Could not open screen", exception.getMessage());
        }
    }

    protected void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    protected void showInfo(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
