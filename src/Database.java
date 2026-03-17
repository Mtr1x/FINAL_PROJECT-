import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/securevault?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=" + java.time.ZoneId.systemDefault();
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";
    // Note: Make sure MySQL server is running on localhost:3306
    // For XAMPP: Start Apache & MySQL services
    // Database 'securevault' will be created automatically

    private static final String URL = envOrDefault("DB_URL", DEFAULT_URL);
    private static final String USER = envOrDefault("DB_USER", DEFAULT_USER);
    private static final String PASSWORD = envOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initialize() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
        }

        String sql = "CREATE TABLE IF NOT EXISTS users ("
            + "id INT AUTO_INCREMENT PRIMARY KEY, "
            + "first_name VARCHAR(60) NOT NULL, "
            + "last_name VARCHAR(60) NOT NULL, "
            + "middle_name VARCHAR(60) NULL, "
            + "email VARCHAR(255) NOT NULL UNIQUE, "
            + "password_hash VARCHAR(255) NOT NULL, "
            + "age INT NULL, "
            + "address VARCHAR(255) NULL, "
            + "contact_info VARCHAR(120) NULL, "
            + "role VARCHAR(20) NOT NULL DEFAULT 'staff', "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
            + ")";

        // Drop and recreate user_logs table to ensure correct schema
        String dropLogsSql = "DROP TABLE IF EXISTS user_logs";
        String logsSql = "CREATE TABLE user_logs ("
            + "id INT AUTO_INCREMENT PRIMARY KEY, "
            + "user_id INT NOT NULL, "
            + "user_email VARCHAR(255) NOT NULL, "
            + "action VARCHAR(50) NOT NULL, "
            + "description TEXT, "
            + "ip_address VARCHAR(45), "
            + "success BOOLEAN DEFAULT TRUE, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
            + ")";

        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute(sql);
            st.execute(dropLogsSql);  // Drop old user_logs table
            st.execute(logsSql);
            // Add role column to existing tables that don't have it yet
            try {
                st.execute("ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'staff'");
            } catch (Exception ignored) {
                // Column already exists, ignore
            }
        }
    }

    private static String envOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
