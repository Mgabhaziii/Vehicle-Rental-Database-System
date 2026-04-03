package vrms.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager for Mgabhazi Vehicle System.
 */
public class DBConnection {

        private static String URL, USER, PASSWORD;
    static {
        try {
            java.util.Properties props = new java.util.Properties();
            props.load(new java.io.FileInputStream("db.properties"));
            URL      = props.getProperty("db.url");
            USER     = props.getProperty("db.user");
            PASSWORD = props.getProperty("db.password");
        } catch (Exception e) {
            throw new RuntimeException("Could not load db.properties", e);
        }
    }

    private static Connection instance;

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found.", e);
            }
            instance = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return instance;
    }

    public static void close() {
        if (instance != null) {
            try {
                if (!instance.isClosed()) instance.close();
            } catch (SQLException ignored) {}
        }
    }
}
