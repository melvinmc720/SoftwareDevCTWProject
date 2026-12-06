import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Opens the connection to your MySQL database.
 * >>> EDIT THESE THREE VALUES to match your DBeaver connection. <<<
 */
public class DBConnection {

    // Local MySQL:
    //   jdbc:mysql://localhost:3306/employeedata3?useSSL=false&allowPublicKeyRetrieval=true
    // FreeSQLDatabase.com (use the host, database name, user and password from their email):
    //   jdbc:mysql://sql5.freesqldatabase.com:3306/sql5123456?useSSL=false&allowPublicKeyRetrieval=true
    private static final String URL =
            "jdbc:mysql://sql5.freesqldatabase.com:3306/sql5842119?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "sql5842119";
    private static final String PASSWORD = "2XhxZkFVgu";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
