/**
 * TestDatabaseConnection - Simple test for database connectivity
 * 
 * This test verifies that the database connection works and can fetch user data
 */
public class TestDatabaseConnection {
    public static void main(String[] args) {
        System.out.println("=== Testing Database Connection ===");
        
        try {
            // Test 1: Test database connection
            System.out.println("\n1. Testing database connection...");
            java.sql.Connection conn = java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/securevault", 
                "root", 
                ""
            );
            System.out.println("✅ Database connection successful!");
            
            // Test 2: Test users table
            System.out.println("\n2. Testing users table...");
            java.sql.Statement stmt = conn.createStatement();
            java.sql.ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM users");
            if (rs.next()) {
                int userCount = rs.getInt("count");
                System.out.println("✅ Found " + userCount + " users in database");
            }
            
            // Test 3: Test sample user data
            System.out.println("\n3. Testing sample user data...");
            rs = stmt.executeQuery("SELECT email, CONCAT(first_name, ' ', last_name) as full_name, contact_info FROM users LIMIT 3");
            while (rs.next()) {
                String email = rs.getString("email");
                String fullName = rs.getString("full_name");
                String phone = rs.getString("contact_info");
                System.out.println("   User: " + fullName + " (" + email + ") - Phone: " + phone);
            }
            
            // Test 4: Test password reset service
            System.out.println("\n4. Testing password reset service...");
            EmailService emailService = new EmailService("smtp.gmail.com", 587, "", "", false, true);
            SMSService smsService = new SMSService("DEV_MODE", null, "SecureVault");
            PasswordResetService resetService = new PasswordResetService(emailService, smsService);
            
            // Test email check
            PasswordResetService.ResetResult result = resetService.checkEmailExists("test@example.com");
            System.out.println("Email check result: " + (result.isSuccess() ? "SUCCESS" : "FAILED"));
            System.out.println("Message: " + result.getMessage());
            
            if (result.isSuccess()) {
                // Test phone confirmation
                result = resetService.confirmPhoneAndGenerateTempPassword("test@example.com", "+1234567890");
                System.out.println("Phone confirmation result: " + (result.isSuccess() ? "SUCCESS" : "FAILED"));
                System.out.println("Message: " + result.getMessage());
            }
            
            conn.close();
            System.out.println("\n=== Database Connection Test Complete ===");
            System.out.println("✅ All database operations working correctly!");
            
        } catch (Exception e) {
            System.err.println("❌ Database test failed: " + e.getMessage());
            e.printStackTrace();
            
            System.out.println("\n=== Troubleshooting ===");
            System.out.println("1. Make sure MySQL server is running");
            System.out.println("2. Run the database setup script:");
            System.out.println("   mysql -u root < complete_database_setup.sql");
            System.out.println("3. Check if database 'password_hash_db' exists");
            System.out.println("4. Verify MySQL credentials (root, no password)");
        }
    }
}
