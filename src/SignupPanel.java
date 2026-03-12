import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class SignupPanel extends JPanel {
    private final AuthService authService;
    private final ScreenRouter router;

    private final JTextField firstNameField;
    private final JTextField lastNameField;
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;
    private final JLabel messageLabel;
    private final PasswordStrengthMeter strengthMeter;
    private final ValidationIndicator lengthIndicator;
    private final ValidationIndicator upperCaseIndicator;
    private final ValidationIndicator specialCharIndicator;

    public SignupPanel(AuthService authService, ScreenRouter router) {
        this.authService = authService;
        this.router = router;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel mainCard = new JPanel(new BorderLayout());
        mainCard.setBackground(new Color(0x1A3F44));
        mainCard.setPreferredSize(new Dimension(900, 820));

        GradientPanel leftPanel = new GradientPanel();
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setPreferredSize(new Dimension(400, 820));
        leftPanel.setBorder(new EmptyBorder(50, 40, 50, 40));

        GridBagConstraints lc = new GridBagConstraints();
        lc.gridx = 0;
        lc.weightx = 1;
        lc.fill = GridBagConstraints.HORIZONTAL;
        lc.anchor = GridBagConstraints.CENTER;

        ModernLogo logo = new ModernLogo(100);
        lc.gridy = 0;
        lc.insets = new Insets(0, 0, 30, 0);
        leftPanel.add(logo, lc);

        JLabel brandName = new JLabel("SecureVault");
        brandName.setForeground(Color.WHITE);
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 32));
        brandName.setHorizontalAlignment(JLabel.CENTER);
        lc.gridy = 1;
        lc.insets = new Insets(0, 0, 16, 0);
        leftPanel.add(brandName, lc);

        JLabel brandTagline = new JLabel("<html><center>Join thousands of users<br>protecting their data</center></html>");
        brandTagline.setForeground(new Color(255, 255, 255, 220));
        brandTagline.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        brandTagline.setHorizontalAlignment(JLabel.CENTER);
        lc.gridy = 2;
        lc.insets = new Insets(0, 0, 0, 0);
        leftPanel.add(brandTagline, lc);

        mainCard.add(leftPanel, BorderLayout.WEST);

        RoundedPanel card = new RoundedPanel(0);
        card.setBackground(new Color(0x1A3F44));
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(30, 50, 30, 50));
        card.setPreferredSize(new Dimension(500, 820));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.weighty = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;
        c.insets = new Insets(0, 0, 10, 0);

        c.gridy = 0;
        c.gridwidth = 2;
        JLabel title = new JLabel("Create Account");
        title.setForeground(UiTheme.TEXT);
        title.setFont(UiTheme.TITLE_LARGE);
        card.add(title, c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 24, 0);
        JLabel subtitle = new JLabel("Sign up to get started");
        subtitle.setForeground(new Color(0x93B1B5));
        subtitle.setFont(UiTheme.SUBTITLE_LARGE);
        card.add(subtitle, c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel firstNameLabel = new JLabel("First Name");
        firstNameLabel.setForeground(UiTheme.TEXT);
        firstNameLabel.setFont(UiTheme.FONT_BOLD);
        card.add(firstNameLabel, c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 12, 0);
        firstNameField = UiFactory.textField();
        card.add(firstNameField, c);

        c.gridy = 4;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel lastNameLabel = new JLabel("Last Name");
        lastNameLabel.setForeground(Color.WHITE);
        lastNameLabel.setFont(UiTheme.FONT_BOLD);
        card.add(lastNameLabel, c);

        c.gridy = 5;
        c.insets = new Insets(0, 0, 12, 0);
        lastNameField = UiFactory.textField();
        card.add(lastNameField, c);

        c.gridy = 6;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel emailLabel = new JLabel("Email address");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setFont(UiTheme.FONT_BOLD);
        card.add(emailLabel, c);

        c.gridy = 7;
        c.insets = new Insets(0, 0, 12, 0);
        emailField = UiFactory.textField();
        card.add(emailField, c);

        c.gridy = 8;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(Color.WHITE);
        passwordLabel.setFont(UiTheme.FONT_BOLD);
        card.add(passwordLabel, c);

        c.gridy = 9;
        c.insets = new Insets(0, 0, 8, 0);
        JPanel passwordPanel = new JPanel(new BorderLayout(0, 0));
        passwordPanel.setOpaque(false);
        passwordField = UiFactory.passwordField();
        PasswordToggleButton toggleButton1 = new PasswordToggleButton(passwordField);
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(toggleButton1, BorderLayout.EAST);
        card.add(passwordPanel, c);

        c.gridy = 10;
        c.insets = new Insets(0, 0, 10, 0);
        strengthMeter = new PasswordStrengthMeter();
        card.add(strengthMeter, c);

        c.gridy = 11;
        c.insets = new Insets(0, 0, 12, 0);
        JPanel validationPanel = new JPanel(new GridBagLayout());
        validationPanel.setOpaque(false);

        GridBagConstraints vc = new GridBagConstraints();
        vc.gridx = 0;
        vc.weightx = 1;
        vc.fill = GridBagConstraints.HORIZONTAL;
        vc.anchor = GridBagConstraints.WEST;
        vc.insets = new Insets(0, 0, 4, 0);

        lengthIndicator = new ValidationIndicator("At least 8 characters");
        upperCaseIndicator = new ValidationIndicator("One uppercase letter");
        specialCharIndicator = new ValidationIndicator("One special character (!@#$%^&*)");

        vc.gridy = 0;
        validationPanel.add(lengthIndicator, vc);
        vc.gridy = 1;
        validationPanel.add(upperCaseIndicator, vc);
        vc.gridy = 2;
        vc.insets = new Insets(0, 0, 0, 0);
        validationPanel.add(specialCharIndicator, vc);

        card.add(validationPanel, c);

        c.gridy = 12;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel confirmPasswordLabel = new JLabel("Confirm Password");
        confirmPasswordLabel.setForeground(Color.WHITE);
        confirmPasswordLabel.setFont(UiTheme.FONT_BOLD);
        card.add(confirmPasswordLabel, c);

        c.gridy = 13;
        c.insets = new Insets(0, 0, 12, 0);
        JPanel confirmPasswordPanel = new JPanel(new BorderLayout(0, 0));
        confirmPasswordPanel.setOpaque(false);
        confirmPasswordField = UiFactory.passwordField();
        PasswordToggleButton toggleButton2 = new PasswordToggleButton(confirmPasswordField);
        confirmPasswordPanel.add(confirmPasswordField, BorderLayout.CENTER);
        confirmPasswordPanel.add(toggleButton2, BorderLayout.EAST);
        card.add(confirmPasswordPanel, c);

        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePasswordValidation(); }
            public void removeUpdate(DocumentEvent e) { updatePasswordValidation(); }
            public void changedUpdate(DocumentEvent e) { updatePasswordValidation(); }
        });

        messageLabel = UiFactory.messageLabel();
        c.gridy = 14;
        c.insets = new Insets(0, 0, 14, 0);
        card.add(messageLabel, c);

        StyledButton signup = new StyledButton("Sign Up", 12);
        signup.setBackground(new Color(0xB8E3E9));
        signup.setForeground(new Color(0x0B2E33));
        signup.setFont(new Font("Segoe UI", Font.BOLD, 15));
        signup.setPreferredSize(new Dimension(10, 48));
        signup.addActionListener(e -> doSignup());
        c.gridy = 15;
        c.insets = new Insets(0, 0, 14, 0);
        card.add(signup, c);

        JPanel divider = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        divider.setOpaque(false);
        JLabel orLabel = new JLabel("Already have an account?");
        orLabel.setForeground(new Color(0x93B1B5));
        orLabel.setFont(UiTheme.FONT);
        divider.add(orLabel);
        c.gridy = 16;
        c.insets = new Insets(0, 0, 10, 0);
        card.add(divider, c);

        StyledButton back = new StyledButton("Log In", 12);
        back.setBackground(new Color(0x4F7C82));
        back.setForeground(Color.WHITE);
        back.setFont(new Font("Segoe UI", Font.BOLD, 15));
        back.setPreferredSize(new Dimension(10, 48));
        back.addActionListener(e -> {
            clearMessage();
            this.router.showLogin();
        });
        c.gridy = 17;
        c.insets = new Insets(0, 0, 0, 0);
        card.add(back, c);

        mainCard.add(card, BorderLayout.CENTER);

        GridBagConstraints w = new GridBagConstraints();
        w.gridx = 0;
        w.gridy = 0;
        w.weightx = 1;
        w.weighty = 1;
        w.fill = GridBagConstraints.NONE;
        wrapper.add(mainCard, w);

        add(wrapper, BorderLayout.CENTER);

        SwingUtilities.invokeLater(firstNameField::requestFocusInWindow);
    }

    private void doSignup() {
        clearMessage();

        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String fullName = (firstName + " " + lastName).trim();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Passwords do not match.");
            return;
        }

        AuthResult r = authService.register(fullName, email, password);
        if (!r.isSuccess()) {
            messageLabel.setText(r.getMessage());
            return;
        }

        router.showDashboard(fullName.isEmpty() ? email : fullName);
    }

    private void updatePasswordValidation() {
        String password = new String(passwordField.getPassword());
        
        lengthIndicator.setValid(PasswordValidator.hasMinLength(password));
        upperCaseIndicator.setValid(PasswordValidator.hasUpperCase(password));
        specialCharIndicator.setValid(PasswordValidator.hasSpecialChar(password));
        
        int strength = PasswordValidator.calculateStrength(password);
        strengthMeter.setStrength(strength);
    }

    public void reset() {
        clearMessage();
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        lengthIndicator.setValid(false);
        upperCaseIndicator.setValid(false);
        specialCharIndicator.setValid(false);
        strengthMeter.setStrength(0);
        SwingUtilities.invokeLater(firstNameField::requestFocusInWindow);
    }

    private void clearMessage() {
        messageLabel.setText(" ");
    }
}
