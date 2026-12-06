import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens the configured MySQL database. */
public class DBConnection {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                requiredSetting("EMS_DB_URL"),
                requiredSetting("EMS_DB_USER"),
                requiredSetting("EMS_DB_PASSWORD"));
    }

    private static String requiredSetting(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException("Set the " + name + " environment variable before starting EMS.");
        }
        return value;
    }
}
