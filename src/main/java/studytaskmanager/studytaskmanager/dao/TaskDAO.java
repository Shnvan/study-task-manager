package studytaskmanager.studytaskmanager.dao;

import studytaskmanager.studytaskmanager.database.DatabaseConnection;
import studytaskmanager.studytaskmanager.models.StudyTask;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {
    public List<StudyTask> findByUser(int userId, String filter) {
        StringBuilder sql = new StringBuilder("""
                SELECT t.id, t.user_id, t.subject_id, s.name AS subject_name, t.title, t.description, t.deadline, t.status
                FROM tasks t
                LEFT JOIN subjects s ON s.id = t.subject_id
                WHERE t.user_id = ?
                """);
        if ("Pending".equals(filter) || "Completed".equals(filter)) {
            sql.append(" AND t.status = ?");
        }
        sql.append(" ORDER BY CASE WHEN t.deadline IS NULL OR t.deadline = '' THEN 1 ELSE 0 END, t.deadline, t.id DESC");

        List<StudyTask> tasks = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            statement.setInt(1, userId);
            if ("Pending".equals(filter) || "Completed".equals(filter)) {
                statement.setString(2, filter);
            }
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                tasks.add(mapTask(resultSet));
            }
            return tasks;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not load tasks", exception);
        }
    }

    public StudyTask create(int userId, Integer subjectId, String title, String description, String deadline, String status) {
        String sql = "INSERT INTO tasks (user_id, subject_id, title, description, deadline, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindTaskFields(statement, userId, subjectId, title, description, deadline, status);
            statement.executeUpdate();

            ResultSet keys = statement.getGeneratedKeys();
            if (keys.next()) {
                return findById(keys.getInt(1), userId);
            }
            throw new IllegalStateException("Task was created without an id");
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not create task", exception);
        }
    }

    public void update(StudyTask task, Integer subjectId, String title, String description, String deadline, String status) {
        String sql = "UPDATE tasks SET subject_id = ?, title = ?, description = ?, deadline = ?, status = ? WHERE id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (subjectId == null) {
                statement.setNull(1, java.sql.Types.INTEGER);
            } else {
                statement.setInt(1, subjectId);
            }
            statement.setString(2, title);
            statement.setString(3, description);
            statement.setString(4, deadline);
            statement.setString(5, status);
            statement.setInt(6, task.getId());
            statement.setInt(7, task.getUserId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not update task", exception);
        }
    }

    public void delete(int taskId, int userId) {
        String sql = "DELETE FROM tasks WHERE id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not delete task", exception);
        }
    }

    public int countByStatus(int userId, String status) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ? AND status = ?";
        return count(sql, userId, status);
    }

    public int countAll(int userId) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE user_id = ?";
        return count(sql, userId, null);
    }

    public int countUpcoming(int userId) {
        String sql = """
                SELECT COUNT(*) FROM tasks
                WHERE user_id = ?
                  AND status = 'Pending'
                  AND deadline BETWEEN ? AND ?
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setString(2, LocalDate.now().toString());
            statement.setString(3, LocalDate.now().plusDays(7).toString());
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? resultSet.getInt(1) : 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not count upcoming tasks", exception);
        }
    }

    private StudyTask findById(int taskId, int userId) throws SQLException {
        String sql = """
                SELECT t.id, t.user_id, t.subject_id, s.name AS subject_name, t.title, t.description, t.deadline, t.status
                FROM tasks t
                LEFT JOIN subjects s ON s.id = t.subject_id
                WHERE t.id = ? AND t.user_id = ?
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, taskId);
            statement.setInt(2, userId);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return mapTask(resultSet);
            }
            throw new IllegalStateException("Could not reload task");
        }
    }

    private int count(String sql, int userId, String status) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            if (status != null) {
                statement.setString(2, status);
            }
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? resultSet.getInt(1) : 0;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not count tasks", exception);
        }
    }

    private void bindTaskFields(PreparedStatement statement, int userId, Integer subjectId, String title, String description, String deadline, String status) throws SQLException {
        statement.setInt(1, userId);
        if (subjectId == null) {
            statement.setNull(2, java.sql.Types.INTEGER);
        } else {
            statement.setInt(2, subjectId);
        }
        statement.setString(3, title);
        statement.setString(4, description);
        statement.setString(5, deadline);
        statement.setString(6, status);
    }

    private StudyTask mapTask(ResultSet resultSet) throws SQLException {
        int subjectId = resultSet.getInt("subject_id");
        Integer nullableSubjectId = resultSet.wasNull() ? null : subjectId;
        return new StudyTask(
                resultSet.getInt("id"),
                resultSet.getInt("user_id"),
                nullableSubjectId,
                resultSet.getString("subject_name"),
                resultSet.getString("title"),
                resultSet.getString("description"),
                resultSet.getString("deadline"),
                resultSet.getString("status")
        );
    }
}
