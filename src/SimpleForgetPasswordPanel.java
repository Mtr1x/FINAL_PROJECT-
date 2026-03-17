import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * SimpleForgetPasswordPanel - Simplified 2-step password reset interface
 * 
 * This panel handles a simple password reset process:
 * Step 1: Enter email address
 * Step 2: Enter phone number for confirmation
 * Step 3: Display temporary password
 */
public class SimpleForgetPasswordPanel extends JPanel {
    private final ScreenRouter router;
    private final PasswordResetService resetService;
    
    // UI Components
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    // Step 1 Components
    private JTextField emailField;
    private JButton nextBtn;
    
    // Step 2 Components
    private JTextField phoneField;
    private JButton confirmBtn;
    
    // Step 3 Components (Temp Password Display)
    private JLabel tempPasswordLabel;
    private JButton goToLoginBtn;
    
    // Common Components
    private JLabel messageLabel;
    private JButton backToLoginBtn;
    
    // Current state
    private String currentEmail;

    public SimpleForgetPasswordPanel(ScreenRouter router) {
        this.router = router;
        this.resetService = createPasswordResetService();
        initializeUI();
    }

    /**
     * Initialize the user interface
     */
    private void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(0x0A0A1A));
        
        // Create main card panel for steps
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setOpaque(false);
        
        // Add all step panels
        mainPanel.add(createStep1Panel(), "step1");
        mainPanel.add(createStep2Panel(), "step2");
        mainPanel.add(createStep3Panel(), "step3");
        
        // Add header
        add(createHeader(), BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
        
        // Show first step
        cardLayout.show(mainPanel, "step1");
    }

    /**
     * Create header panel
     */
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(40, 40, 20, 40));
        
        JLabel title = new JLabel("Password Reset");
        title.setForeground(new Color(0x6B7280));
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel subtitle = new JLabel("Reset your password in 2 simple steps");
        subtitle.setForeground(new Color(0x9CA3AF));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(8));
        titlePanel.add(subtitle);
        
        header.add(titlePanel, BorderLayout.CENTER);
        return header;
    }

    /**
     * Create Step 1 Panel - Email Entry
     */
    private JPanel createStep1Panel() {
        JPanel panel = createStepPanel();
        
        JLabel stepLabel = new JLabel("Step 1 of 2");
        stepLabel.setForeground(new Color(0x6B7280));
        stepLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JLabel titleLabel = new JLabel("Enter your email address");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        JLabel descLabel = new JLabel("We'll check if this email exists in our system");
        descLabel.setForeground(new Color(0x9CA3AF));
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        emailField = createStyledTextField("Enter your email address");
        
        nextBtn = createPrimaryButton("Continue");
        nextBtn.addActionListener(e -> handleNextStep());
        
        // Debug: Verify button creation
        System.out.println("DEBUG: Continue button created with text: " + nextBtn.getText());
        System.out.println("DEBUG: Button visible: " + nextBtn.isVisible());
        System.out.println("DEBUG: Button enabled: " + nextBtn.isEnabled());
        
        // Use GridBagLayout for better control
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 8, 0);
        
        // Step label
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(stepLabel, gbc);
        
        // Title label
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(titleLabel, gbc);
        
        // Description label
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 32, 0);
        formPanel.add(descLabel, gbc);
        
        // Email field
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(emailField, gbc);
        
        // Button
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 50, 0);  // Increased bottom padding
        gbc.weightx = 1.0;  // Give button horizontal space
        gbc.anchor = GridBagConstraints.CENTER;  // Center the button
        formPanel.add(nextBtn, gbc);
        
        // Debug: Ensure button is visible
        nextBtn.setVisible(true);
        nextBtn.setEnabled(true);
        System.out.println("DEBUG: Button added to GridBagLayout, button size: " + nextBtn.getSize());
        System.out.println("DEBUG: Button preferred size: " + nextBtn.getPreferredSize());
        
        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Create Step 2 Panel - Phone Confirmation
     */
    private JPanel createStep2Panel() {
        JPanel panel = createStepPanel();
        
        JLabel stepLabel = new JLabel("Step 2 of 2");
        stepLabel.setForeground(new Color(0x6B7280));
        stepLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JLabel titleLabel = new JLabel("Confirm your phone number");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        JLabel descLabel = new JLabel("Enter the phone number registered with your account");
        descLabel.setForeground(new Color(0x9CA3AF));
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        phoneField = createStyledTextField("Enter your phone number");
        
        confirmBtn = createPrimaryButton("Confirm & Generate Password");
        confirmBtn.addActionListener(e -> handlePhoneConfirmation());
        
        // Use GridBagLayout for consistency
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 8, 0);
        
        // Step label
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(stepLabel, gbc);
        
        // Title label
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(titleLabel, gbc);
        
        // Description label
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 32, 0);
        formPanel.add(descLabel, gbc);
        
        // Phone field
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(phoneField, gbc);
        
        // Button
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 50, 0);  // Increased bottom padding
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;  // Center the button
        formPanel.add(confirmBtn, gbc);
        
        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Create Step 3 Panel - Temporary Password Display
     */
    private JPanel createStep3Panel() {
        JPanel panel = createStepPanel();
        
        JLabel stepLabel = new JLabel("✅ Password Generated");
        stepLabel.setForeground(new Color(0x10B981));
        stepLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        JLabel titleLabel = new JLabel("Your Temporary Password");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        
        JLabel descLabel = new JLabel("Use this temporary password to log in and change your password");
        descLabel.setForeground(new Color(0x9CA3AF));
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Create panel for password and copy button
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.setOpaque(false);
        
        tempPasswordLabel = new JLabel("TEMP_PASSWORD_HERE");
        tempPasswordLabel.setForeground(Color.WHITE);
        tempPasswordLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));  // Much larger font
        tempPasswordLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tempPasswordLabel.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(0x4B5563), 3),  // Thicker border
            new EmptyBorder(30, 30, 30, 30)  // More padding
        ));
        tempPasswordLabel.setBackground(new Color(0x1F1F3D));
        tempPasswordLabel.setOpaque(true);
        tempPasswordLabel.setPreferredSize(new Dimension(500, 120));  // Much larger size
        tempPasswordLabel.setMaximumSize(new Dimension(500, 120));
        
        // Create copy button
        JButton copyButton = new JButton("📋 Copy");
        copyButton.setBackground(new Color(0x374151));
        copyButton.setForeground(Color.WHITE);
        copyButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        copyButton.setBorder(BorderFactory.createLineBorder(new Color(0x6B7280), 1));
        copyButton.setFocusPainted(false);
        copyButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        copyButton.setPreferredSize(new Dimension(80, 40));
        copyButton.addActionListener(e -> copyPasswordToClipboard());
        
        passwordPanel.add(tempPasswordLabel, BorderLayout.CENTER);
        passwordPanel.add(copyButton, BorderLayout.EAST);
        
        goToLoginBtn = createPrimaryButton("Go to Login");
        goToLoginBtn.addActionListener(e -> {
            System.out.println("DEBUG: Go to Login button clicked");
            
            // Use SwingUtilities.invokeLater for thread safety
            SwingUtilities.invokeLater(() -> {
                try {
                    // Close the parent dialog safely
                    java.awt.Window parentWindow = SwingUtilities.getWindowAncestor(this);
                    if (parentWindow != null && parentWindow instanceof java.awt.Dialog) {
                        System.out.println("DEBUG: Closing dialog safely");
                        ((java.awt.Dialog) parentWindow).dispose();
                    }
                    
                    // Navigate to login after a short delay
                    Timer timer = new Timer(200, timerEvent -> {
                        if (router != null) {
                            System.out.println("DEBUG: Calling router.showLogin()");
                            router.showLogin();
                        } else {
                            System.out.println("DEBUG: Router is null");
                        }
                    });
                    timer.setRepeats(false);
                    timer.start();
                    
                } catch (Exception ex) {
                    System.err.println("ERROR in Go to Login: " + ex.getMessage());
                    ex.printStackTrace();
                }
            });
        });
        
        // Use GridBagLayout for consistency
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 8, 0);
        
        // Step label
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(stepLabel, gbc);
        
        // Title label
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(titleLabel, gbc);
        
        // Description label
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 32, 0);
        formPanel.add(descLabel, gbc);
        
        // Temp password panel
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(passwordPanel, gbc);
        
        // Go to login button
        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 50, 0);  // Increased bottom padding
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;  // Center the button
        formPanel.add(goToLoginBtn, gbc);
        
        panel.add(formPanel, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Create common step panel
     */
    private JPanel createStepPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));
        return panel;
    }

    /**
     * Create footer panel
     */
    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(0, 40, 40, 40));
        
        backToLoginBtn = createSecondaryButton("← Back to Login");
        backToLoginBtn.addActionListener(e -> {
            System.out.println("DEBUG: Back to Login button clicked");
            
            // Close the parent dialog first
            SwingUtilities.invokeLater(() -> {
                try {
                    java.awt.Window parentWindow = SwingUtilities.getWindowAncestor(this);
                    if (parentWindow != null && parentWindow instanceof java.awt.Dialog) {
                        System.out.println("DEBUG: Closing dialog for Back to Login");
                        ((java.awt.Dialog) parentWindow).dispose();
                    }
                    
                    // Navigate to login after a short delay
                    Timer timer = new Timer(200, timerEvent -> {
                        if (router != null) {
                            System.out.println("DEBUG: Calling router.showLogin() from Back to Login");
                            router.showLogin();
                        }
                    });
                    timer.setRepeats(false);
                    timer.start();
                    
                } catch (Exception ex) {
                    System.err.println("ERROR in Back to Login: " + ex.getMessage());
                    ex.printStackTrace();
                }
            });
        });
        
        messageLabel = new JLabel("");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setOpaque(false);
        leftPanel.add(backToLoginBtn);
        
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerPanel.setOpaque(false);
        centerPanel.add(messageLabel);
        
        footer.add(leftPanel, BorderLayout.WEST);
        footer.add(centerPanel, BorderLayout.CENTER);
        
        return footer;
    }

    /**
     * Handle next step (email validation)
     */
    private void handleNextStep() {
        String email = emailField.getText().trim();
        
        if (email.isEmpty()) {
            showMessage("Please enter your email address", Color.RED);
            return;
        }
        
        if (!isValidEmail(email)) {
            showMessage("Please enter a valid email address", Color.RED);
            return;
        }
        
        // Show loading state
        nextBtn.setEnabled(false);
        nextBtn.setText("Checking...");
        showMessage("Checking email address...", new Color(0x6B7280));
        
        // Check email in background thread
        SwingWorker<PasswordResetService.ResetResult, Void> worker = new SwingWorker<>() {
            @Override
            protected PasswordResetService.ResetResult doInBackground() {
                return resetService.checkEmailExists(email);
            }
            
            @Override
            protected void done() {
                try {
                    PasswordResetService.ResetResult result = get();
                    nextBtn.setEnabled(true);
                    nextBtn.setText("Continue");
                    
                    if (result.isSuccess()) {
                        currentEmail = email;
                        showMessage(result.getMessage(), Color.GREEN);
                        // Move to step 2
                        cardLayout.show(mainPanel, "step2");
                    } else {
                        showMessage(result.getMessage(), Color.RED);
                    }
                } catch (Exception e) {
                    nextBtn.setEnabled(true);
                    nextBtn.setText("Continue");
                    showMessage("Error: " + e.getMessage(), Color.RED);
                }
            }
        };
        worker.execute();
    }

    /**
     * Handle phone confirmation
     */
    private void handlePhoneConfirmation() {
        String phone = phoneField.getText().trim();
        
        if (phone.isEmpty()) {
            showMessage("Please enter your phone number", Color.RED);
            return;
        }
        
        // Show loading state
        confirmBtn.setEnabled(false);
        confirmBtn.setText("Confirming...");
        showMessage("Confirming phone number...", new Color(0x6B7280));
        
        // Confirm phone and generate temp password
        SwingWorker<PasswordResetService.ResetResult, Void> worker = new SwingWorker<>() {
            @Override
            protected PasswordResetService.ResetResult doInBackground() {
                return resetService.confirmPhoneAndGenerateTempPassword(currentEmail, phone);
            }
            
            @Override
            protected void done() {
                try {
                    PasswordResetService.ResetResult result = get();
                    confirmBtn.setEnabled(true);
                    confirmBtn.setText("Confirm & Generate Password");
                    
                    if (result.isSuccess()) {
                        showMessage(result.getMessage(), Color.GREEN);
                        // Display temporary password
                        tempPasswordLabel.setText(result.getMessage());
                        cardLayout.show(mainPanel, "step3");
                    } else {
                        showMessage(result.getMessage(), Color.RED);
                    }
                } catch (Exception e) {
                    confirmBtn.setEnabled(true);
                    confirmBtn.setText("Confirm & Generate Password");
                    showMessage("Error: " + e.getMessage(), Color.RED);
                }
            }
        };
        worker.execute();
    }

    /**
     * Copy password to clipboard
     */
    private void copyPasswordToClipboard() {
        String password = tempPasswordLabel.getText();
        if (!password.equals("TEMP_PASSWORD_HERE")) {
            // Get clipboard
            java.awt.datatransfer.Clipboard clipboard = java.awt.Toolkit.getDefaultToolkit().getSystemClipboard();
            java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(password);
            clipboard.setContents(selection, null);
            
            // Show success message
            showMessage("Password copied to clipboard!", Color.GREEN);
        }
    }

    /**
     * Show message to user
     */
    private void showMessage(String message, Color color) {
        messageLabel.setText(message);
        messageLabel.setForeground(color);
    }

    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".") && email.indexOf("@") < email.lastIndexOf(".");
    }

    /**
     * Create styled text field
     */
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setBackground(new Color(0x1F1F3D));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(0x4B5563), 1),
            new EmptyBorder(12, 16, 12, 16)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        
        // Add placeholder functionality
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.WHITE);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(new Color(0x9CA3AF));
                }
            }
        });
        
        return field;
    }

    /**
     * Create primary button
     */
    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(Color.ORANGE);  // Very bright orange for maximum visibility
        button.setForeground(Color.BLACK);     // Black text for contrast
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));  // Even larger font
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.BLACK, 4),  // Thick black border
            new EmptyBorder(15, 30, 15, 30)
        ));
        button.setFocusPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setSize(350, 60);  // Even larger size
        button.setPreferredSize(new Dimension(350, 60));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        button.setMinimumSize(new Dimension(250, 60));
        
        // Force the button to be visible
        button.setVisible(true);
        button.setEnabled(true);
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Color.RED);  // Bright red on hover
                button.setForeground(Color.WHITE);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.ORANGE);  // Back to orange
                button.setForeground(Color.BLACK);
            }
        });
        
        // Debug output
        System.out.println("DEBUG: Created button: " + text + " with color: " + button.getBackground());
        System.out.println("DEBUG: Button opaque: " + button.isOpaque());
        System.out.println("DEBUG: Button visible: " + button.isVisible());
        
        return button;
    }

    /**
     * Create secondary button
     */
    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(0x1F1F3D));
        button.setForeground(new Color(0x9CA3AF));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setBorder(BorderFactory.createLineBorder(new Color(0x4B5563), 1));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(0x2D2D4D));
                button.setForeground(Color.WHITE);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(0x1F1F3D));
                button.setForeground(new Color(0x9CA3AF));
            }
        });
        
        return button;
    }

    /**
     * Create password reset service (mock implementation)
     */
    private PasswordResetService createPasswordResetService() {
        // Mock implementation - in production, use real services
        EmailService emailService = new EmailService("smtp.gmail.com", 587, "", "", false, true);
        SMSService smsService = new SMSService("DEV_MODE", null, "SecureVault");
        return new PasswordResetService(emailService, smsService);
    }
}
