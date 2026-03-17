import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * SMSService - Handles SMS sending functionality
 * 
 * This service manages sending SMS messages for phone verification
 * during the password reset process.
 * 
 * Note: This is a mock implementation for demonstration.
 * In production, you would integrate with a real SMS service like:
 * - Twilio
 * - AWS SNS
 * - Nexmo
 * - ClickSend
 * - etc.
 */
public class SMSService {
    private final String apiKey;
    private final String apiSecret;
    private final String senderId;
    private final boolean isDevelopmentMode;

    public SMSService(String apiKey, String apiSecret, String senderId) {
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.senderId = senderId;
        this.isDevelopmentMode = (apiKey == null || apiKey.equals("DEV_MODE"));
    }

    /**
     * Send verification code via SMS
     * 
     * @param phoneNumber User's phone number
     * @param verificationCode 6-digit verification code
     * @param fullName User's full name
     * @return true if SMS sent successfully, false otherwise
     */
    public boolean sendVerificationCode(String phoneNumber, String verificationCode, String fullName) {
        if (isDevelopmentMode) {
            // Development mode - log to console instead of sending real SMS
            System.out.println("=== SMS DEVELOPMENT MODE ===");
            System.out.println("To: " + phoneNumber);
            System.out.println("Name: " + fullName);
            System.out.println("Verification Code: " + verificationCode);
            System.out.println("==========================");
            return true;
        }

        String message = buildVerificationMessage(fullName, verificationCode);
        
        try {
            // Mock implementation - in production, integrate with real SMS API
            return sendRealSMS(phoneNumber, message);
        } catch (Exception e) {
            System.err.println("Failed to send SMS: " + e.getMessage());
            return false;
        }
    }

    /**
     * Build verification message
     */
    private String buildVerificationMessage(String fullName, String verificationCode) {
        return "SecureVault - Your verification code is: " + verificationCode + 
               ". This code will expire in 1 hour. Do not share this code with anyone.";
    }

    /**
     * Send SMS using real SMS service (mock implementation)
     * 
     * In production, replace this with actual SMS service integration
     */
    private boolean sendRealSMS(String phoneNumber, String message) throws Exception {
        // Example Twilio implementation (would require Twilio Java SDK):
        /*
        Twilio.init(accountSid, authToken);
        Message.creator(
            new PhoneNumber(phoneNumber),
            new PhoneNumber(senderId),
            message
        ).create();
        return true;
        */

        // Example HTTP API implementation:
        String apiUrl = "https://api.sms-service.com/send";
        String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8.toString());
        String urlParameters = "api_key=" + apiKey + 
                             "&api_secret=" + apiSecret + 
                             "&to=" + phoneNumber + 
                             "&from=" + senderId + 
                             "&message=" + encodedMessage;

        URL url = new URL(apiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        connection.setDoOutput(true);

        // Send request
        connection.getOutputStream().write(urlParameters.getBytes(StandardCharsets.UTF_8));

        // Check response
        int responseCode = connection.getResponseCode();
        if (responseCode == 200) {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream())
            );
            String response = reader.readLine();
            reader.close();
            
            // Parse response based on SMS service API format
            return parseSuccessResponse(response);
        } else {
            System.err.println("SMS API returned error code: " + responseCode);
            return false;
        }
    }

    /**
     * Parse SMS service response (mock implementation)
     */
    private boolean parseSuccessResponse(String response) {
        // Example response parsing - adjust based on your SMS service
        if (response.contains("\"status\":\"success\"") || 
            response.contains("\"sent\":true") || 
            response.contains("OK")) {
            return true;
        }
        return false;
    }

    /**
     * Validate phone number format
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        // Remove all non-digit characters
        String cleanNumber = phoneNumber.replaceAll("[^0-9+]", "");
        
        // Basic validation - adjust based on your requirements
        return cleanNumber.length() >= 10 && 
               cleanNumber.length() <= 15 && 
               (cleanNumber.startsWith("+") || cleanNumber.matches("[0-9]+"));
    }

    /**
     * Format phone number for display
     */
    public static String formatPhoneNumber(String phoneNumber) {
        // Remove all non-digit characters
        String cleanNumber = phoneNumber.replaceAll("[^0-9+]", "");
        
        // Basic formatting - adjust based on your requirements
        if (cleanNumber.startsWith("+") && cleanNumber.length() > 10) {
            return cleanNumber;
        } else if (cleanNumber.length() == 10) {
            return "+1" + cleanNumber; // Assume US number
        }
        
        return cleanNumber;
    }
}
