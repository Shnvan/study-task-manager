package studytaskmanager.studytaskmanager.controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import studytaskmanager.studytaskmanager.dao.SubjectDAO;
import studytaskmanager.studytaskmanager.dao.TaskDAO;
import studytaskmanager.studytaskmanager.models.StudySubject;
import studytaskmanager.studytaskmanager.models.StudyTask;
import studytaskmanager.studytaskmanager.utils.Session;

import java.time.LocalDate;
import java.util.List;

public class TaskController extends BaseController {
    @FXML
    private TableView<StudyTask> taskTable;
    @FXML
    private TableColumn<StudyTask, String> titleColumn;
    @FXML
    private TableColumn<StudyTask, String> subjectColumn;
    @FXML
    private TableColumn<StudyTask, String> deadlineColumn;
    @FXML
    private TableColumn<StudyTask, String> statusColumn;
    @FXML
    private TextField titleField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private DatePicker deadlinePicker;
    @FXML
    private ComboBox<StudySubject> subjectComboBox;
    @FXML
    private ComboBox<String> statusComboBox;
    @FXML
    private ComboBox<String> filterComboBox;

    private final TaskDAO taskDAO = new TaskDAO();
    private final SubjectDAO subjectDAO = new SubjectDAO();

    @FXML
    private void initialize() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subjectName"));
        deadlineColumn.setCellValueFactory(new PropertyValueFactory<>("deadline"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        statusComboBox.setItems(FXCollections.observableArrayList("Pending", "Completed"));
        statusComboBox.getSelectionModel().select("Pending");
        filterComboBox.setItems(FXCollections.observableArrayList("All", "Pending", "Completed"));
        filterComboBox.getSelectionModel().select("All");
        filterComboBox.setOnAction(event -> loadTasks());

        taskTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, task) -> populateForm(task));
        loadSubjects();
        loadTasks();
    }

    @FXML
    private void addTask() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Missing title", "Enter a task title.");
            return;
        }

        StudySubject subject = subjectComboBox.getSelectionModel().getSelectedItem();
        taskDAO.create(
                Session.getCurrentUserId(),
                subject == null ? null : subject.getId(),
                title,
                descriptionArea.getText().trim(),
                deadlinePicker.getValue() == null ? "" : deadlinePicker.getValue().toString(),
                statusComboBox.getValue()
        );
        clearForm();
        loadTasks();
    }

    @FXML
    private void updateTask() {
        StudyTask selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No task selected", "Select a task to update.");
            return;
        }
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Missing title", "Enter a task title.");
            return;
        }

        StudySubject subject = subjectComboBox.getSelectionModel().getSelectedItem();
        taskDAO.update(
                selected,
                subject == null ? null : subject.getId(),
                title,
                descriptionArea.getText().trim(),
                deadlinePicker.getValue() == null ? "" : deadlinePicker.getValue().toString(),
                statusComboBox.getValue()
        );
        clearForm();
        loadTasks();
    }

    @FXML
    private void deleteTask() {
        StudyTask selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No task selected", "Select a task to delete.");
            return;
        }
        taskDAO.delete(selected.getId(), Session.getCurrentUserId());
        clearForm();
        loadTasks();
    }

    @FXML
    private void markCompleted() {
        StudyTask selected = taskTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("No task selected", "Select a task to mark completed.");
            return;
        }
        taskDAO.update(selected, selected.getSubjectId(), selected.getTitle(), selected.getDescription(), selected.getDeadline(), "Completed");
        clearForm();
        loadTasks();
    }

    @FXML
    private void clearForm() {
        taskTable.getSelectionModel().clearSelection();
        titleField.clear();
        descriptionArea.clear();
        deadlinePicker.setValue(null);
        subjectComboBox.getSelectionModel().clearSelection();
        statusComboBox.getSelectionModel().select("Pending");
    }

    @FXML
    private void goToDashboard() {
        navigate("dashboard", "Study Task Manager - Dashboard");
    }

    @FXML
    private void goToSubjects() {
        navigate("subjects", "Study Task Manager - Subjects");
    }

    private void loadSubjects() {
        subjectComboBox.setItems(FXCollections.observableArrayList(subjectDAO.findByUser(Session.getCurrentUserId())));
    }

    private void loadTasks() {
        String filter = filterComboBox.getValue() == null ? "All" : filterComboBox.getValue();
        taskTable.setItems(FXCollections.observableArrayList(taskDAO.findByUser(Session.getCurrentUserId(), filter)));
    }

    private void populateForm(StudyTask task) {
        if (task == null) {
            return;
        }
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        deadlinePicker.setValue(task.getDeadline().isEmpty() ? null : LocalDate.parse(task.getDeadline()));
        statusComboBox.getSelectionModel().select(task.getStatus());
        selectSubject(task.getSubjectId());
    }

    private void selectSubject(Integer subjectId) {
        subjectComboBox.getSelectionModel().clearSelection();
        if (subjectId == null) {
            return;
        }
        List<StudySubject> subjects = subjectComboBox.getItems();
        for (StudySubject subject : subjects) {
            if (subject.getId() == subjectId) {
                subjectComboBox.getSelectionModel().select(subject);
                return;
            }
        }
    }
}
