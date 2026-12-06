import java.security.spec.KeySpec;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Logon: checks a username/password against the users table (salted PBKDF2 hashes). */
public class Auth {

    /** The logged-in user. role is HR_ADMIN or EMPLOYEE; empID is null for an admin. */
    public record User(String username, String role, Integer empID) {
        public boolean isAdmin() { return "HR_ADMIN".equals(role); }
    }

    private final Connection conn;

    public Auth(Connection conn) { this.conn = conn; }

    /** Returns the user if the password is right, otherwise null. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT username, password_hash, salt, role, empid FROM users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                if (!hash(password, rs.getString("salt")).equalsIgnoreCase(rs.getString("password_hash"))) return null;
                Integer empID = rs.getObject("empid", Integer.class);
                String role = rs.getString("role");
                if ("EMPLOYEE".equals(role) && empID == null) return null;
                return new User(rs.getString("username"), role, empID);
            }
        }
    }

    /** PBKDF2-HMAC-SHA256, 65536 iterations, 32-byte key, hex output. */
    public static String hash(String password, String saltHex) {
        try {
            KeySpec spec = new PBEKeySpec(password.toCharArray(), HexFormat.of().parseHex(saltHex), 65536, 256);
            byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return HexFormat.of().formatHex(key);
        } catch (Exception e) {
            throw new IllegalStateException("Hashing failed", e);
        }
    }
}
