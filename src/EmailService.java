/**
 * EmailService - Simplified email service for demonstration
 * 
 * This is a mock implementation that logs emails to console
 * instead of sending real emails. In production, you would
 * integrate with a real email service.
 */
public class EmailService {
    private final String host;
    private final int port;
    private final String username;
    private final String password;
    private final boolean useSSL;
    private final boolean useTLS;
    private final boolean isDevelopmentMode;

    public EmailService(String host, int port, String username, String password, boolean useSSL, boolean useTLS) {
        this.host = host;
        this.port = port;
        this.username = username;
        this.password = password;
        this.useSSL = useSSL;
        this.useTLS = useTLS;
        this.isDevelopmentMode = (username == null || username.isEmpty());
    }

    /**
     * Send temporary password to user's email
     */
    public boolean sendTemporaryPassword(String email, String fullName, String tempPassword) {
        if (isDevelopmentMode) {
            // Development mode - log to console
            System.out.println("=== EMAIL DEVELOPMENT MODE ===");
            System.out.println("To: " + email);
            System.out.println("Name: " + fullName);
            System.out.println("Subject: SecureVault - Temporary Password");
            System.out.println("Temporary Password: " + tempPassword);
            System.out.println("Message: Your temporary password for SecureVault is: " + tempPassword);
            System.out.println("==========================");
            return true;
        }

        // In production, integrate with real email service
        try {
            return sendRealEmail(email, fullName, tempPassword);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            return false;
        }
    }

    /**
     * Send password reset confirmation
     */
    public boolean sendPasswordResetConfirmation(String email, String fullName) {
        if (isDevelopmentMode) {
            System.out.println("=== EMAIL DEVELOPMENT MODE ===");
            System.out.println("To: " + email);
            System.out.println("Name: " + fullName);
            System.out.println("Subject: SecureVault - Password Changed Successfully");
            System.out.println("Message: Your password has been successfully changed.");
            System.out.println("==========================");
            return true;
        }

        try {
            return sendRealConfirmationEmail(email, fullName);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
            return false;
        }
    }

    /**
     * Send real email (mock implementation)
     */
    private boolean sendRealEmail(String email, String fullName, String tempPassword) throws Exception {
        // Mock implementation - in production, use JavaMail or other email service
        System.out.println("MOCK: Sending temporary password email to " + email);
        System.out.println("MOCK: Temporary password: " + tempPassword);
        return true;
    }

    /**
     * Send real confirmation email (mock implementation)
     */
    private boolean sendRealConfirmationEmail(String email, String fullName) throws Exception {
        // Mock implementation - in production, use JavaMail or other email service
        System.out.println("MOCK: Sending password change confirmation to " + email);
        return true;
    }
}
