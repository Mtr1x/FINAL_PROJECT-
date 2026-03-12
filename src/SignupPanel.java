import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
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
    private final JCheckBox termsCheckBox;
    private final StyledButton signupButton;
    private final JLabel messageLabel;
    private final PasswordStrengthMeter strengthMeter;
    private final ValidationIndicator lengthIndicator;
    private final ValidationIndicator upperCaseIndicator;
    private final ValidationIndicator specialCharIndicator;

    public SignupPanel(AuthService authService, ScreenRouter router) {
        this.authService = authService;
        this.router = router;

        setLayout(new BorderLayout());
        setBackground(new Color(0x2F2A43));

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel mainCard = new JPanel(new BorderLayout());
        mainCard.setBackground(new Color(0x2F2A43));
        mainCard.setPreferredSize(new Dimension(900, 820));

        SignupShowcasePanel leftPanel = new SignupShowcasePanel();
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setPreferredSize(new Dimension(400, 820));
        leftPanel.setBorder(new EmptyBorder(50, 40, 50, 40));

        mainCard.add(leftPanel, BorderLayout.EAST);

        RoundedPanel card = new RoundedPanel(0);
        card.setBackground(new Color(0x201D31));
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
        title.setForeground(new Color(0xF8F6FF));
        title.setFont(UiTheme.TITLE_LARGE);
        card.add(title, c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 24, 0);
        JLabel subtitle = new JLabel("Sign up to get started");
        subtitle.setForeground(new Color(0xB8B2D2));
        subtitle.setFont(UiTheme.SUBTITLE_LARGE);
        card.add(subtitle, c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel firstNameLabel = new JLabel("First Name");
        firstNameLabel.setForeground(new Color(0xE9E5F8));
        firstNameLabel.setFont(UiTheme.FONT_BOLD);
        card.add(firstNameLabel, c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 12, 0);
        firstNameField = UiFactory.textField();
        styleSignupField(firstNameField);
        card.add(firstNameField, c);

        c.gridy = 4;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel lastNameLabel = new JLabel("Last Name");
        lastNameLabel.setForeground(new Color(0xE9E5F8));
        lastNameLabel.setFont(UiTheme.FONT_BOLD);
        card.add(lastNameLabel, c);

        c.gridy = 5;
        c.insets = new Insets(0, 0, 12, 0);
        lastNameField = UiFactory.textField();
        styleSignupField(lastNameField);
        card.add(lastNameField, c);

        c.gridy = 6;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel emailLabel = new JLabel("Email address");
        emailLabel.setForeground(new Color(0xE9E5F8));
        emailLabel.setFont(UiTheme.FONT_BOLD);
        card.add(emailLabel, c);

        c.gridy = 7;
        c.insets = new Insets(0, 0, 12, 0);
        emailField = UiFactory.textField();
        styleSignupField(emailField);
        card.add(emailField, c);

        c.gridy = 8;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(new Color(0xE9E5F8));
        passwordLabel.setFont(UiTheme.FONT_BOLD);
        card.add(passwordLabel, c);

        c.gridy = 9;
        c.insets = new Insets(0, 0, 8, 0);
        JPanel passwordPanel = new JPanel(new BorderLayout(0, 0));
        passwordPanel.setOpaque(false);
        passwordField = UiFactory.passwordField();
        styleSignupField(passwordField);
        PasswordToggleButton toggleButton1 = new PasswordToggleButton(passwordField);
        styleSignupToggle(toggleButton1);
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
        confirmPasswordLabel.setForeground(new Color(0xE9E5F8));
        confirmPasswordLabel.setFont(UiTheme.FONT_BOLD);
        card.add(confirmPasswordLabel, c);

        c.gridy = 13;
        c.insets = new Insets(0, 0, 12, 0);
        JPanel confirmPasswordPanel = new JPanel(new BorderLayout(0, 0));
        confirmPasswordPanel.setOpaque(false);
        confirmPasswordField = UiFactory.passwordField();
        styleSignupField(confirmPasswordField);
        PasswordToggleButton toggleButton2 = new PasswordToggleButton(confirmPasswordField);
        styleSignupToggle(toggleButton2);
        confirmPasswordPanel.add(confirmPasswordField, BorderLayout.CENTER);
        confirmPasswordPanel.add(toggleButton2, BorderLayout.EAST);
        card.add(confirmPasswordPanel, c);

        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updatePasswordValidation(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updatePasswordValidation(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updatePasswordValidation(); }
        });

        messageLabel = UiFactory.messageLabel();
        c.gridy = 14;
        c.insets = new Insets(0, 0, 8, 0);
        card.add(messageLabel, c);

        termsCheckBox = new JCheckBox("I agree to the");
        termsCheckBox.setOpaque(false);
        termsCheckBox.setForeground(new Color(0xCFC9E6));
        termsCheckBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        termsCheckBox.setFocusPainted(false);
        termsCheckBox.setBorder(new EmptyBorder(0, 0, 0, 0));

        JLabel termsLink = new JLabel("<html><u>Terms and Conditions</u></html>");
        termsLink.setForeground(new Color(0x9D8CFF));
        termsLink.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        termsLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        termsLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showTermsDialog();
            }
        });

        JPanel termsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        termsPanel.setOpaque(false);
        termsPanel.add(termsCheckBox);
        termsPanel.add(termsLink);
        c.gridy = 15;
        c.insets = new Insets(0, 0, 8, 0);
        card.add(termsPanel, c);

        signupButton = new StyledButton("Sign Up", 12);
        signupButton.setBackground(new Color(0x7B61FF));
        signupButton.setForeground(Color.WHITE);
        signupButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        signupButton.setPreferredSize(new Dimension(10, 48));
        signupButton.addActionListener(e -> doSignup());
        c.gridy = 16;
        c.insets = new Insets(0, 0, 8, 0);
        card.add(signupButton, c);

        JPanel divider = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        divider.setOpaque(false);
        JLabel orLabel = new JLabel("Already have an account?");
        orLabel.setForeground(new Color(0x9E96BF));
        orLabel.setFont(UiTheme.FONT);
        divider.add(orLabel);
        c.gridy = 17;
        c.insets = new Insets(0, 0, 6, 0);
        card.add(divider, c);

        StyledButton back = new StyledButton("Log In", 12);
        back.setBackground(new Color(0x2F2A45));
        back.setForeground(Color.WHITE);
        back.setFont(new Font("Segoe UI", Font.BOLD, 15));
        back.setPreferredSize(new Dimension(10, 44));
        back.addActionListener(e -> {
            clearMessage();
            this.router.showLogin();
        });
        c.gridy = 18;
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

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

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

        if (!termsCheckBox.isSelected()) {
            messageLabel.setText("You must agree to the Terms and Conditions.");
            return;
        }

        AuthResult r = authService.register(fullName, email, password);
        if (!r.isSuccess()) {
            messageLabel.setText(r.getMessage());
            return;
        }

        animateAuthButton(signupButton, () -> router.showDashboard(fullName.isEmpty() ? email : fullName));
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
        termsCheckBox.setSelected(false);
        signupButton.setEnabled(true);
        signupButton.setText("Sign Up");
        signupButton.setMorphProgress(0f);
        lengthIndicator.setValid(false);
        upperCaseIndicator.setValid(false);
        specialCharIndicator.setValid(false);
        strengthMeter.setStrength(0);
        SwingUtilities.invokeLater(firstNameField::requestFocusInWindow);
    }

    private void clearMessage() {
        messageLabel.setText(" ");
    }

    private void showTermsDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Terms and Conditions", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(0x201D31));

        JLabel title = new JLabel("Terms and Conditions");
        title.setForeground(new Color(0xF8F6FF));
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(new EmptyBorder(16, 18, 10, 18));
        dialog.add(title, BorderLayout.NORTH);

        JTextArea termsText = new JTextArea(
            "Welcome to SecureVault.\n\n"
            + "By creating an account, you agree to:\n"
            + "1. Provide accurate and complete information.\n"
            + "2. Keep your credentials secure and confidential.\n"
            + "3. Not use the service for unauthorized or illegal activities.\n"
            + "4. Respect privacy and data protection requirements.\n"
            + "5. Accept that account access may be restricted for policy violations.\n\n"
            + "Data & Security:\n"
            + "- Passwords are securely hashed before storage.\n"
            + "- We take reasonable measures to protect account data.\n"
            + "- You are responsible for activity under your account.\n\n"
            + "If you do not agree with these terms, please do not create an account."
        );
        termsText.setEditable(false);
        termsText.setLineWrap(true);
        termsText.setWrapStyleWord(true);
        termsText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        termsText.setForeground(new Color(0xE4DFFF));
        termsText.setBackground(new Color(0x2A2540));
        termsText.setBorder(new EmptyBorder(14, 14, 14, 14));

        JScrollPane scrollPane = new JScrollPane(termsText);
        scrollPane.setBorder(new EmptyBorder(0, 18, 0, 18));
        scrollPane.getViewport().setBackground(new Color(0x2A2540));
        dialog.add(scrollPane, BorderLayout.CENTER);

        StyledButton close = new StyledButton("Close", 10);
        close.setBackground(new Color(0x7B61FF));
        close.setForeground(Color.WHITE);
        close.setFont(new Font("Segoe UI", Font.BOLD, 13));
        close.setPreferredSize(new Dimension(120, 38));
        close.addActionListener(e -> dialog.dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 14));
        footer.setOpaque(false);
        footer.add(close);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setSize(560, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setVisible(true);
    }

    private void styleSignupField(JTextField field) {
        field.setBackground(new Color(0x2A2540));
        field.setForeground(new Color(0xF3EEFF));
        field.setBorder(new javax.swing.border.CompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new Color(0x4E476A), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));
        field.setCaretColor(new Color(0xF3EEFF));
    }

    private void styleSignupToggle(PasswordToggleButton button) {
        button.setBackground(new Color(0x2A2540));
        button.setForeground(new Color(0x9E96BF));
    }

    private void animateAuthButton(StyledButton button, Runnable onComplete) {
        button.setEnabled(false);
        button.setText("");
        final int durationMs = 260;
        final int frameMs = 16;
        final long start = System.currentTimeMillis();

        Timer timer = new Timer(frameMs, e -> {
            long elapsed = System.currentTimeMillis() - start;
            float progress = Math.min(1f, (float) elapsed / durationMs);
            button.setMorphProgress(progress);

            if (progress >= 1f) {
                ((Timer) e.getSource()).stop();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        });
        timer.start();
    }
}
