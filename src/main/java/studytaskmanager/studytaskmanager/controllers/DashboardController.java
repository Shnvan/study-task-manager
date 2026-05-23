package studytaskmanager.studytaskmanager.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import studytaskmanager.studytaskmanager.dao.TaskDAO;
import studytaskmanager.studytaskmanager.models.User;
import studytaskmanager.studytaskmanager.utils.Session;

public class DashboardController extends BaseController {
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label totalTasksLabel;
    @FXML
    private Label pendingTasksLabel;
    @FXML
    private Label completedTasksLabel;
    @FXML
    private Label upcomingTasksLabel;

    private final TaskDAO taskDAO = new TaskDAO();

    @FXML
    private void initialize() {
        User user = Session.getCurrentUser();
        if (user == null) {
            navigate("login", "Study Task Manager - Login");
            return;
        }
        int userId = user.getId();
        welcomeLabel.setText("Welcome, " + user.getName());
        totalTasksLabel.setText(String.valueOf(taskDAO.countAll(userId)));
        pendingTasksLabel.setText(String.valueOf(taskDAO.countByStatus(userId, "Pending")));
        completedTasksLabel.setText(String.valueOf(taskDAO.countByStatus(userId, "Completed")));
        upcomingTasksLabel.setText(String.valueOf(taskDAO.countUpcoming(userId)));
    }

    @FXML
    private void goToTasks() {
        navigate("tasks", "Study Task Manager - Tasks");
    }

    @FXML
    private void goToSubjects() {
        navigate("subjects", "Study Task Manager - Subjects");
    }

    @FXML
    private void goToProfile() {
        navigate("profile", "Study Task Manager - Profile");
    }

    @FXML
    private void logout() {
        Session.clear();
        navigate("login", "Study Task Manager - Login");
    }
}
