import Database;
import java.sql.Connection;

public class TestDatabase {
    public static void main(String[] args) {
        System.out.println("Testing Database class...");
        
        try {
            Database.initialize();
            System.out.println("✓ Database initialized successfully");
            
            Connection conn = Database.getConnection();
            System.out.println("✓ Database connection successful");
            conn.close();
            System.out.println("✓ Connection closed successfully");
            
        } catch (Exception e) {
            System.out.println("✗ Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
