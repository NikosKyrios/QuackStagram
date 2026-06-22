package src.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static Connection connection;

    public static Connection establishConnection() {
        try {
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/quackstagram",
                "javauser",
                "1234"
            );
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    public static Connection getConnection() {

        try {

            if (connection == null || connection.isClosed()) {
                connection = establishConnection();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return connection;
    }
}
