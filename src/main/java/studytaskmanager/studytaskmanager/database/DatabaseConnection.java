package studytaskmanager.studytaskmanager.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DATABASE_URL = "jdbc:sqlite:study_task_manager.db";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(DATABASE_URL);
        connection.createStatement().execute("PRAGMA foreign_keys = ON");
        return connection;
    }
}
