package studytaskmanager.studytaskmanager.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import studytaskmanager.studytaskmanager.dao.UserDAO;
import studytaskmanager.studytaskmanager.models.User;
import studytaskmanager.studytaskmanager.utils.PasswordUtil;
import studytaskmanager.studytaskmanager.utils.Session;

public class ProfileController extends BaseController {
    @FXML
    private Label nameLabel;
    @FXML
    private Label emailLabel;
    @FXML
    private PasswordField currentPasswordField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField confirmPasswordField;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void initialize() {
        User user = Session.getCurrentUser();
        if (user == null) {
            navigate("login", "Study Task Manager - Login");
            return;
        }
        nameLabel.setText(user.getName());
        emailLabel.setText(user.getEmail());
    }

    @FXML
    private void changePassword() {
        User user = Session.getCurrentUser();
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            showError("Missing password", "Complete all password fields.");
            return;
        }
        if (!PasswordUtil.matches(currentPassword, user.getPasswordHash())) {
            showError("Incorrect password", "The current password is incorrect.");
            return;
        }
        if (newPassword.length() < 6) {
            showError("Weak password", "Use at least 6 characters.");
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            showError("Password mismatch", "The new passwords do not match.");
            return;
        }

        String hash = PasswordUtil.hashPassword(newPassword);
        userDAO.updatePassword(user.getId(), hash);
        Session.setCurrentUser(new User(user.getId(), user.getName(), user.getEmail(), hash));
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        showInfo("Password changed", "Your password has been updated.");
    }

    @FXML
    private void goToDashboard() {
        navigate("dashboard", "Study Task Manager - Dashboard");
    }
}
