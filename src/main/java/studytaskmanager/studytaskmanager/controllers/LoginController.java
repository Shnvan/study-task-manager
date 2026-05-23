package studytaskmanager.studytaskmanager.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import studytaskmanager.studytaskmanager.dao.UserDAO;
import studytaskmanager.studytaskmanager.models.User;
import studytaskmanager.studytaskmanager.utils.PasswordUtil;
import studytaskmanager.studytaskmanager.utils.Session;

import java.util.Optional;

public class LoginController extends BaseController {
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        if (email.isEmpty() || password.isEmpty()) {
            showError("Missing details", "Enter your email and password.");
            return;
        }

        Optional<User> user = userDAO.findByEmail(email);
        if (user.isPresent() && PasswordUtil.matches(password, user.get().getPasswordHash())) {
            Session.setCurrentUser(user.get());
            navigate("dashboard", "Study Task Manager - Dashboard");
            return;
        }

        showError("Login failed", "The email or password is incorrect.");
    }

    @FXML
    private void goToRegister() {
        navigate("register", "Study Task Manager - Register");
    }
}
