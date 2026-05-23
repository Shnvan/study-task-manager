package studytaskmanager.studytaskmanager.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import studytaskmanager.studytaskmanager.dao.UserDAO;
import studytaskmanager.studytaskmanager.models.User;
import studytaskmanager.studytaskmanager.utils.PasswordUtil;
import studytaskmanager.studytaskmanager.utils.Session;

public class RegisterController extends BaseController {
    @FXML
    private TextField nameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleRegister() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("Missing details", "Complete all fields.");
            return;
        }
        if (!email.contains("@")) {
            showError("Invalid email", "Enter a valid email address.");
            return;
        }
        if (password.length() < 6) {
            showError("Weak password", "Use at least 6 characters.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showError("Password mismatch", "The passwords do not match.");
            return;
        }
        if (userDAO.findByEmail(email).isPresent()) {
            showError("Account exists", "An account with this email already exists.");
            return;
        }

        User user = userDAO.create(name, email, PasswordUtil.hashPassword(password));
        Session.setCurrentUser(user);
        navigate("dashboard", "Study Task Manager - Dashboard");
    }

    @FXML
    private void goToLogin() {
        navigate("login", "Study Task Manager - Login");
    }
}
