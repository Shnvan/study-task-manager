package studytaskmanager.studytaskmanager.dao;

import studytaskmanager.studytaskmanager.database.DatabaseConnection;
import studytaskmanager.studytaskmanager.models.StudySubject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {
    public List<StudySubject> findByUser(int userId) {
        String sql = "SELECT id, user_id, name FROM subjects WHERE user_id = ? ORDER BY name";
        List<StudySubject> subjects = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                subjects.add(mapSubject(resultSet));
            }
            return subjects;
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not load subjects", exception);
        }
    }

    public StudySubject create(int userId, String name) {
        String sql = "INSERT INTO subjects (user_id, name) VALUES (?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setString(2, name);
            statement.executeUpdate();

            ResultSet keys = statement.getGeneratedKeys();
            if (keys.next()) {
                return new StudySubject(keys.getInt(1), userId, name);
            }
            throw new IllegalStateException("Subject was created without an id");
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not create subject", exception);
        }
    }

    public void delete(int subjectId, int userId) {
        String sql = "DELETE FROM subjects WHERE id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, subjectId);
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not delete subject", exception);
        }
    }

    private StudySubject mapSubject(ResultSet resultSet) throws SQLException {
        return new StudySubject(
                resultSet.getInt("id"),
                resultSet.getInt("user_id"),
                resultSet.getString("name")
        );
    }
}
