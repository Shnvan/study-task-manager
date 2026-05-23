package studytaskmanager.studytaskmanager.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import studytaskmanager.studytaskmanager.dao.SubjectDAO;
import studytaskmanager.studytaskmanager.models.StudySubject;
import studytaskmanager.studytaskmanager.utils.Session;

public class SubjectController extends BaseController {
    @FXML
    private TextField subjectNameField;
    @FXML
    private ListView<StudySubject> subjectListView;

    private final SubjectDAO subjectDAO = new SubjectDAO();

    @FXML
    private void initialize() {
        loadSubjects();
    }

    @FXML
    private void addSubject() {
        String name = subjectNameField.getText().trim();
        if (name.isEmpty()) {
            showError("Missing subject", "Enter a subject name.");
            return;
        }

        try {
            subjectDAO.create(Session.getCurrentUserId(), name);
            subjectNameField.clear();
            loadSubjects();
        } catch (IllegalStateException exception) {
            showError("Could not add subject", "That subject may already exist.");
        }
    }

    @FXML
    private void deleteSubject() {
        StudySubject selected = subjectListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No subject selected", "Select a subject to delete.");
            return;
        }
        subjectDAO.delete(selected.getId(), Session.getCurrentUserId());
        loadSubjects();
    }

    @FXML
    private void goToDashboard() {
        navigate("dashboard", "Study Task Manager - Dashboard");
    }

    @FXML
    private void goToTasks() {
        navigate("tasks", "Study Task Manager - Tasks");
    }

    private void loadSubjects() {
        subjectListView.setItems(FXCollections.observableArrayList(subjectDAO.findByUser(Session.getCurrentUserId())));
    }
}
