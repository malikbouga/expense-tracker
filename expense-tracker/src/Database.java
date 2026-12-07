import java.sql.*;

public class Database {
    private static final String URL = "jdbc:postgresql://localhost:5432/expense_tracker";
    private static final String USER = "postgres";
    // Das Passwort steht nicht im Code, sondern kommt aus der Umgebungsvariable DB_PASSWORD
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new SQLException("Umgebungsvariable DB_PASSWORD ist nicht gesetzt.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}