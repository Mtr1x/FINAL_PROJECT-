import java.sql.*;

public class test_simple {
    public static void main(String[] args) {
        try {
            System.out.println("Testing MySQL connection...");
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/securevault?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root", 
                ""
            );
            
            System.out.println("✅ Connection successful!");
            
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT 'Database working!' as status");
            if (rs.next()) {
                System.out.println("✅ Query successful: " + rs.getString("status"));
            }
            
            conn.close();
            System.out.println("✅ Test completed successfully!");
            
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
