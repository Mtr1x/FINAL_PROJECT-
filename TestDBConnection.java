import java.sql.Connection;
import java.sql.SQLException;

public class TestDBConnection {
    public static void main(String[] args) {
        try {
            System.out.println("Testing database connection...");
            Database.initialize();
            System.out.println("Database initialized successfully.");
            
            Connection conn = Database.getConnection();
            System.out.println("Connection established successfully!");
            System.out.println("Connection valid: " + conn.isValid(5));
            conn.close();
            System.out.println("Test completed successfully.");
        } catch (SQLException e) {
            System.out.println("Database connection failed:");
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
