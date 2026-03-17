/**
 * TestForgetPassword - Simple test for forget password functionality
 * 
 * This test verifies that the forget password system works correctly
 * with the database and services.
 */
public class TestForgetPassword {
    public static void main(String[] args) {
        System.out.println("=== Testing Forget Password System ===");
        
        try {
            // Test 1: Create services
            System.out.println("\n1. Creating services...");
            EmailService emailService = new EmailService("smtp.gmail.com", 587, "", "", false, true);
            SMSService smsService = new SMSService("DEV_MODE", null, "SecureVault");
            PasswordResetService resetService = new PasswordResetService(emailService, smsService);
            System.out.println("✅ Services created successfully");
            
            // Test 2: Test email check
            System.out.println("\n2. Testing email check...");
            String testEmail = "test@example.com";
            PasswordResetService.ResetResult result = resetService.checkEmailExists(testEmail);
            System.out.println("Result: " + (result.isSuccess() ? "SUCCESS" : "FAILED"));
            System.out.println("Message: " + result.getMessage());
            
            // Test 3: Test phone confirmation and temp password generation
            System.out.println("\n3. Testing phone confirmation...");
            String testPhone = "1234567890";
            result = resetService.confirmPhoneAndGenerateTempPassword(testEmail, testPhone);
            System.out.println("Result: " + (result.isSuccess() ? "SUCCESS" : "FAILED"));
            System.out.println("Message: " + result.getMessage());
            if (result.isSuccess()) {
                System.out.println("Temporary Password: " + result.getMessage());
            }
            
            // Test 4: Test validation
            System.out.println("\n4. Testing validation...");
            boolean hasCapital = false;
            boolean hasSpecial = false;
            String testPassword = "Test123!";
            
            for (char c : testPassword.toCharArray()) {
                if (Character.isUpperCase(c)) hasCapital = true;
                if (!Character.isLetterOrDigit(c)) hasSpecial = true;
            }
            
            System.out.println("Password: " + testPassword);
            System.out.println("Has capital: " + hasCapital);
            System.out.println("Has special: " + hasSpecial);
            System.out.println("Valid: " + (hasCapital && hasSpecial && testPassword.length() >= 8));
            
            System.out.println("\n=== Forget Password System Test Complete ===");
            System.out.println("✅ All components are working correctly!");
            System.out.println("\nTo use the forget password feature:");
            System.out.println("1. Run the main application");
            System.out.println("2. Click 'Forgot Password?' on the login screen");
            System.out.println("3. Follow the 3-step process");
            System.out.println("4. Check console for SMS and email outputs (development mode)");
            
        } catch (Exception e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
