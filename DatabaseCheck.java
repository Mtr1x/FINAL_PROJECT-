import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseCheck {
    public static void main(String[] args) {
        System.out.println("=== Database Connection Check ===");
        
        // Check if MySQL JDBC driver is available
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✓ MySQL JDBC Driver found");
        } catch (ClassNotFoundException e) {
            System.out.println("✗ MySQL JDBC Driver NOT found");
            System.out.println("  Please add mysql-connector-j.jar to your classpath");
            return;
        }
        
        // Test connection without database first
        String serverUrl = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        String dbName = "securevault";
        String user = "root";
        String password = "";
        
        System.out.println("\nTesting connection to MySQL server...");
        
        try (Connection conn = DriverManager.getConnection(serverUrl, user, password)) {
            System.out.println("✓ Connected to MySQL server successfully");
            
            // Check if database exists
            try (Statement st = conn.createStatement()) {
                ResultSet rs = st.executeQuery("SHOW DATABASES LIKE '" + dbName + "'");
                if (rs.next()) {
                    System.out.println("✓ Database '" + dbName + "' exists");
                    
                    // Connect to the specific database
                    String dbUrl = "jdbc:mysql://localhost:3306/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
                    try (Connection dbConn = DriverManager.getConnection(dbUrl, user, password)) {
                        System.out.println("✓ Connected to database '" + dbName + "' successfully");
                        
                        // Check if users table exists
                        try (Statement dbSt = dbConn.createStatement()) {
                            ResultSet tables = dbSt.executeQuery("SHOW TABLES LIKE 'users'");
                            if (tables.next()) {
                                System.out.println("✓ 'users' table exists");
                                
                                // Check table structure
                                ResultSet columns = dbSt.executeQuery("DESCRIBE users");
                                System.out.println("\nTable structure:");
                                while (columns.next()) {
                                    System.out.println("  - " + columns.getString("Field") + 
                                                     " (" + columns.getString("Type") + ")");
                                }
                                
                                // Check if there are any users
                                ResultSet count = dbSt.executeQuery("SELECT COUNT(*) as count FROM users");
                                if (count.next()) {
                                    int userCount = count.getInt("count");
                                    System.out.println("\n✓ Table contains " + userCount + " user(s)");
                                }
                                
                            } else {
                                System.out.println("✗ 'users' table does not exist");
                                System.out.println("  The application will create it automatically on first run");
                            }
                        }
                    }
                } else {
                    System.out.println("✗ Database '" + dbName + "' does NOT exist");
                    System.out.println("\nTo create the database, run these SQL commands in phpMyAdmin or MySQL console:");
                    System.out.println("CREATE DATABASE securevault;");
                    System.out.println("USE securevault;");
                    System.out.println("CREATE TABLE users (");
                    System.out.println("    id INT AUTO_INCREMENT PRIMARY KEY,");
                    System.out.println("    first_name VARCHAR(60) NOT NULL,");
                    System.out.println("    last_name VARCHAR(60) NOT NULL,");
                    System.out.println("    middle_name VARCHAR(60) NULL,");
                    System.out.println("    email VARCHAR(255) NOT NULL UNIQUE,");
                    System.out.println("    password_hash VARCHAR(255) NOT NULL,");
                    System.out.println("    age INT NULL,");
                    System.out.println("    address VARCHAR(255) NULL,");
                    System.out.println("    contact_info VARCHAR(120) NULL,");
                    System.out.println("    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
                    System.out.println(");");
                }
            }
            
        } catch (SQLException e) {
            System.out.println("✗ Failed to connect to MySQL server");
            System.out.println("  Error: " + e.getMessage());
            System.out.println("\nPossible solutions:");
            System.out.println("1. Make sure XAMPP is installed and running");
            System.out.println("2. Start Apache and MySQL services in XAMPP Control Panel");
            System.out.println("3. Check that MySQL is running on port 3306");
            System.out.println("4. Verify username/password (default: root/empty)");
            System.out.println("5. Check if any other application is using port 3306");
            
            if (e.getMessage().contains("Communications link failure")) {
                System.out.println("\nThis usually means MySQL server is not running.");
                System.out.println("Open XAMPP Control Panel and start the MySQL service.");
            }
        }
        
        System.out.println("\n=== Check Complete ===");
    }
}
