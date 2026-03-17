import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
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
    private static final Color PH_COLOR  = new Color(0x7B7095); // placeholder gray
    private static final Color IN_COLOR  = new Color(0xF3EEFF); // real input white
    private final AnimatedBackground animBg = new AnimatedBackground();

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        animBg.paint(g2, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        animBg.startTimer(this);
    }

    @Override
    public void removeNotify() {
        animBg.stopTimer();
        super.removeNotify();
    }

    private static final String PH_FIRST   = "e.g. John";
    private static final String PH_LAST    = "e.g. Dela Cruz";
    private static final String PH_MIDDLE  = "e.g. Santos (optional)";
    private static final String PH_EMAIL   = "e.g. john@email.com";
    private static final String PH_AGE     = "e.g. 25";
    private static final String PH_CONTACT = "e.g. 09123456789";
    private static final String PH_ADDRESS = "e.g. 123 Main St, City, Province";

    private final AuthService authService;
    private final ScreenRouter router;

    private final JTextField firstNameField;
    private final JTextField lastNameField;
    private final JTextField middleNameField;
    private final JTextField emailField;
    private final JTextField ageField;
    private final JTextField addressField;
    private final JTextField contactField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;
    private final JCheckBox termsCheckBox;
    private final StyledButton signupButton;
    private final JLabel messageLabel;
    private final PasswordStrengthMeter strengthMeter;
    private final ValidationIndicator lengthIndicator;
    private final ValidationIndicator upperCaseIndicator;
    private final ValidationIndicator specialCharIndicator;
    private final javax.swing.text.DocumentFilter phoneFilter;

    public SignupPanel(AuthService authService, ScreenRouter router) {
        this.authService = authService;
        this.router = router;
        setOpaque(false);

        // Build the phone digit filter (stored as field so reset() can use it)
        phoneFilter = new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(javax.swing.text.DocumentFilter.FilterBypass fb,
                    int offset, String string, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {
                if (string == null) return;
                String digits = string.replaceAll("[^0-9]", "");
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                String next = current.substring(0, offset) + digits + current.substring(offset);
                if (next.length() <= 11 && (next.isEmpty() || next.startsWith("0")))
                    super.insertString(fb, offset, digits, attr);
            }
            @Override
            public void replace(javax.swing.text.DocumentFilter.FilterBypass fb,
                    int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                    throws javax.swing.text.BadLocationException {
                if (text == null) return;
                String digits = text.replaceAll("[^0-9]", "");
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                String next = current.substring(0, offset) + digits + current.substring(offset + length);
                if (next.length() <= 11 && (next.isEmpty() || next.startsWith("0")))
                    super.replace(fb, offset, length, digits, attrs);
            }
        };

        setLayout(new BorderLayout());
        setBackground(new Color(0x2F2A43));

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel mainCard = new JPanel(new BorderLayout());
        mainCard.setBackground(new Color(0x2F2A43));
        mainCard.setPreferredSize(new Dimension(1200, 860));

        SignupShowcasePanel leftPanel = new SignupShowcasePanel();
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setPreferredSize(new Dimension(550, 860));
        leftPanel.setBorder(new EmptyBorder(50, 40, 50, 40));
        mainCard.add(leftPanel, BorderLayout.EAST);

        RoundedPanel card = new RoundedPanel(0);
        card.setBackground(new Color(0x201D31));
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(90, 50, 110, 50));
        card.setPreferredSize(new Dimension(600, 920));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.weighty = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;

        // ── Title ─────────────────────────────────────────────────
        c.gridy = 0; c.gridwidth = 2; c.insets = new Insets(15, 0, 5, 0);
        JLabel title = new JLabel("Create Account");
        title.setForeground(new Color(0xF8F6FF));
        title.setFont(UiTheme.TITLE_LARGE);
        card.add(title, c);

        c.gridy = 1; c.insets = new Insets(0, 0, 18, 0);
        JLabel subtitle = new JLabel("Sign up to get started");
        subtitle.setForeground(new Color(0xB8B2D2));
        subtitle.setFont(UiTheme.SUBTITLE_LARGE);
        card.add(subtitle, c);

        // ── First Name | Last Name ─────────────────────────────────
        c.gridx = 0; c.gridy = 2; c.gridwidth = 1; c.weightx = 0.5;
        c.insets = new Insets(0, 0, 5, 8);
        card.add(fieldLabel("First Name"), c);

        c.gridx = 1; c.insets = new Insets(0, 8, 5, 0);
        card.add(fieldLabel("Last Name"), c);

        firstNameField = UiFactory.textField();
        styleSignupField(firstNameField);
        makePlaceholder(firstNameField, PH_FIRST);
        c.gridx = 0; c.gridy = 3; c.insets = new Insets(0, 0, 14, 8);
        card.add(firstNameField, c);

        lastNameField = UiFactory.textField();
        styleSignupField(lastNameField);
        makePlaceholder(lastNameField, PH_LAST);
        c.gridx = 1; c.insets = new Insets(0, 8, 14, 0);
        card.add(lastNameField, c);

        // ── Middle Name (optional) | Email ────────────────────────
        c.gridx = 0; c.gridy = 4; c.insets = new Insets(0, 0, 5, 8);
        card.add(fieldLabel("Middle Name (Optional)"), c);

        c.gridx = 1; c.insets = new Insets(0, 8, 5, 0);
        card.add(fieldLabel("Email Address"), c);

        middleNameField = UiFactory.textField();
        styleSignupField(middleNameField);
        makePlaceholder(middleNameField, PH_MIDDLE);
        c.gridx = 0; c.gridy = 5; c.insets = new Insets(0, 0, 14, 8);
        card.add(middleNameField, c);

        emailField = UiFactory.textField();
        styleSignupField(emailField);
        makePlaceholder(emailField, PH_EMAIL);
        c.gridx = 1; c.insets = new Insets(0, 8, 14, 0);
        card.add(emailField, c);

        // ── Age | Contact — wrapped in a sub-panel to avoid skewing column weights ──
        c.gridx = 0; c.gridy = 6; c.gridwidth = 2; c.weightx = 1;
        c.insets = new Insets(0, 0, 10, 0);

        JPanel ageContactPanel = new JPanel(new GridBagLayout());
        ageContactPanel.setOpaque(false);

        GridBagConstraints ac = new GridBagConstraints();
        ac.weighty = 0; ac.fill = GridBagConstraints.HORIZONTAL; ac.anchor = GridBagConstraints.NORTH;

        // Age label (30% width)
        ac.gridx = 0; ac.gridy = 0; ac.weightx = 0.3; ac.insets = new Insets(0, 0, 5, 10);
        ageContactPanel.add(fieldLabel("Age (18+)"), ac);

        // Contact label (70% width) — hint text kept small and muted
        ac.gridx = 1; ac.weightx = 0.7; ac.insets = new Insets(0, 0, 5, 0);
        JLabel contactLbl = new JLabel("<html>Contact Number <span style='font-size:10px; color:#7B7095;'>&nbsp;11 digits, starts with 0</span></html>");
        contactLbl.setForeground(new Color(0xE9E5F8));
        contactLbl.setFont(UiTheme.FONT_BOLD);
        ageContactPanel.add(contactLbl, ac);

        // Age field with digit-only filter
        ageField = UiFactory.textField();
        styleSignupField(ageField);
        // Create digit filter
        javax.swing.text.DocumentFilter digitFilter = new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(javax.swing.text.DocumentFilter.FilterBypass fb,
                    int offset, String string, javax.swing.text.AttributeSet attr)
                    throws javax.swing.text.BadLocationException {
                if (string == null) return;
                String digits = string.replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) super.insertString(fb, offset, digits, attr);
            }
            @Override
            public void replace(javax.swing.text.DocumentFilter.FilterBypass fb,
                    int offset, int length, String text, javax.swing.text.AttributeSet attrs)
                    throws javax.swing.text.BadLocationException {
                if (text == null) return;
                String digits = text.replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) super.replace(fb, offset, length, digits, attrs);
            }
        };
        // Set placeholder BEFORE adding the document filter
        setPlaceholderText(ageField, PH_AGE);
        // Attach focus listener that temporarily removes filter during placeholder ops
        ageField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (ageField.getForeground().equals(PH_COLOR)) {
                    setDocFilter(ageField, null);
                    ageField.setText("");
                    ageField.setForeground(IN_COLOR);
                    setDocFilter(ageField, digitFilter);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (ageField.getText().isEmpty()) {
                    setDocFilter(ageField, null);
                    setPlaceholderText(ageField, PH_AGE);
                    setDocFilter(ageField, digitFilter);
                }
            }
        });
        // Now attach filter
        setDocFilter(ageField, digitFilter);
        ac.gridx = 0; ac.gridy = 1; ac.weightx = 0.3; ac.insets = new Insets(0, 0, 0, 10);
        ageContactPanel.add(ageField, ac);

        // Contact field
        contactField = UiFactory.textField();
        styleSignupField(contactField);
        setPlaceholderText(contactField, PH_CONTACT);
        contactField.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (contactField.getForeground().equals(PH_COLOR)) {
                    setDocFilter(contactField, null);
                    contactField.setText("");
                    contactField.setForeground(IN_COLOR);
                    setDocFilter(contactField, phoneFilter);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (contactField.getText().isEmpty()) {
                    setDocFilter(contactField, null);
                    setPlaceholderText(contactField, PH_CONTACT);
                    setDocFilter(contactField, phoneFilter);
                }
            }
        });
        setDocFilter(contactField, phoneFilter);
        ac.gridx = 1; ac.weightx = 0.7; ac.insets = new Insets(0, 0, 0, 0);
        ageContactPanel.add(contactField, ac);

        card.add(ageContactPanel, c);

        // ── Address (full width, optional) ────────────────────────
        c.gridx = 0; c.gridy = 8; c.gridwidth = 2; c.weightx = 1;
        c.insets = new Insets(0, 0, 5, 0);
        card.add(fieldLabel("Address"), c);

        addressField = UiFactory.textField();
        styleSignupField(addressField);
        makePlaceholder(addressField, PH_ADDRESS);
        c.gridy = 9; c.insets = new Insets(0, 0, 14, 0);
        card.add(addressField, c);

        // ── Password (full width) ─────────────────────────────────────
        c.gridx = 0; c.gridy = 10; c.gridwidth = 2; c.weightx = 1;
        c.insets = new Insets(0, 0, 5, 0);
        card.add(fieldLabel("Password"), c);

        c.gridy = 11; c.insets = new Insets(0, 0, 8, 0);
        passwordField = UiFactory.passwordField();
        styleSignupField(passwordField);
        JPanel pwPanel = new JPanel(new BorderLayout());
        pwPanel.setOpaque(false);
        pwPanel.add(passwordField, BorderLayout.CENTER);
        pwPanel.add(new PasswordToggleButton(passwordField), BorderLayout.EAST);
        
        // Add Caps Lock indicator
        CapsLockIndicator capsIndicator1 = CapsLockIndicator.attachToPasswordField(passwordField);
        JPanel passwordContainer = new JPanel(new BorderLayout());
        passwordContainer.setOpaque(false);
        passwordContainer.add(pwPanel, BorderLayout.CENTER);
        passwordContainer.add(capsIndicator1, BorderLayout.SOUTH);
        card.add(passwordContainer, c);

        // ── Confirm Password (full width) ───────────────────────────
        c.gridy = 12; c.insets = new Insets(0, 0, 5, 0);
        card.add(fieldLabel("Confirm Password"), c);

        c.gridy = 13; c.insets = new Insets(0, 0, 8, 0);
        confirmPasswordField = UiFactory.passwordField();
        styleSignupField(confirmPasswordField);
        JPanel cpPanel = new JPanel(new BorderLayout());
        cpPanel.setOpaque(false);
        PasswordToggleButton toggle2 = new PasswordToggleButton(confirmPasswordField);
        styleSignupToggle(toggle2);
        cpPanel.add(confirmPasswordField, BorderLayout.CENTER);
        cpPanel.add(toggle2, BorderLayout.EAST);
        
        // Add Caps Lock indicator
        CapsLockIndicator capsIndicator2 = CapsLockIndicator.attachToPasswordField(confirmPasswordField);
        JPanel confirmContainer = new JPanel(new BorderLayout());
        confirmContainer.setOpaque(false);
        confirmContainer.add(cpPanel, BorderLayout.CENTER);
        confirmContainer.add(capsIndicator2, BorderLayout.SOUTH);
        card.add(confirmContainer, c);

        // ── Strength + Validation ─────────────────────────────────
        c.gridx = 0; c.gridy = 14; c.gridwidth = 2; c.weightx = 1;
        c.insets = new Insets(8, 0, 6, 0);
        strengthMeter = new PasswordStrengthMeter();
        card.add(strengthMeter, c);

        c.gridy = 15; c.insets = new Insets(0, 0, 10, 0);
        JPanel validationPanel = new JPanel(new GridBagLayout());
        validationPanel.setOpaque(false);
        GridBagConstraints vc = new GridBagConstraints();
        vc.gridx = 0; vc.weightx = 1; vc.fill = GridBagConstraints.HORIZONTAL;
        vc.anchor = GridBagConstraints.WEST; vc.insets = new Insets(0, 0, 3, 0);
        lengthIndicator      = new ValidationIndicator("At least 8 characters");
        upperCaseIndicator   = new ValidationIndicator("One uppercase letter");
        specialCharIndicator = new ValidationIndicator("One special character (!@#$%^&*)");
        vc.gridy = 0; validationPanel.add(lengthIndicator, vc);
        vc.gridy = 1; validationPanel.add(upperCaseIndicator, vc);
        vc.gridy = 2; vc.insets = new Insets(0, 0, 0, 0);
        validationPanel.add(specialCharIndicator, vc);
        card.add(validationPanel, c);

        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { updatePasswordValidation(); }
            @Override public void removeUpdate(DocumentEvent e)  { updatePasswordValidation(); }
            @Override public void changedUpdate(DocumentEvent e) { updatePasswordValidation(); }
        });

        // ── Message / Terms / Buttons ─────────────────────────────
        messageLabel = UiFactory.messageLabel();
        c.gridy = 16; c.insets = new Insets(0, 0, 5, 0);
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
            @Override public void mouseClicked(MouseEvent e) { showTermsDialog(); }
        });

        JPanel termsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        termsPanel.setOpaque(false);
        termsPanel.add(termsCheckBox);
        termsPanel.add(termsLink);
        c.gridy = 17; c.insets = new Insets(0, 0, 10, 0);
        card.add(termsPanel, c);

        signupButton = new StyledButton("Sign Up", 12);
        signupButton.setBackground(new Color(0x7B61FF));
        signupButton.setForeground(Color.WHITE);
        signupButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        signupButton.setPreferredSize(new Dimension(10, 46));
        signupButton.addActionListener(e -> doSignup());
        c.gridy = 18; c.insets = new Insets(0, 0, 8, 0);
        card.add(signupButton, c);

        JPanel divider = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        divider.setOpaque(false);
        JLabel orLabel = new JLabel("Already have an account?");
        orLabel.setForeground(new Color(0x9E96BF));
        orLabel.setFont(UiTheme.FONT);
        divider.add(orLabel);
        c.gridy = 19; c.insets = new Insets(0, 0, 5, 0);
        card.add(divider, c);

        StyledButton back = new StyledButton("Log In", 12);
        back.setBackground(new Color(0x2F2A45));
        back.setForeground(Color.WHITE);
        back.setFont(new Font("Segoe UI", Font.BOLD, 15));
        back.setPreferredSize(new Dimension(10, 42));
        back.addActionListener(e -> { clearMessage(); router.showLogin(); });
        c.gridy = 20; c.gridwidth = 2; c.fill = GridBagConstraints.HORIZONTAL; c.anchor = GridBagConstraints.CENTER; c.insets = new Insets(5, 0, 20, 0);
        card.add(back, c);

        mainCard.add(card, BorderLayout.CENTER);

        GridBagConstraints w = new GridBagConstraints();
        w.gridx = 0; w.gridy = 0; w.weightx = 1; w.weighty = 1;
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

    // ── Helpers ───────────────────────────────────────────────────

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(0xE9E5F8));
        lbl.setFont(UiTheme.FONT_BOLD);
        return lbl;
    }

    /** Returns "" if field still shows placeholder, otherwise trimmed value. */
    private String fieldValue(JTextField f, String hint) {
        String t = f.getText();
        return (t.equals(hint) || f.getForeground().equals(PH_COLOR)) ? "" : t.trim();
    }

    /** Sets up gray placeholder text + focus show/hide behavior for a plain text field. */
    private void makePlaceholder(JTextField f, String hint) {
        setPlaceholderText(f, hint);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (f.getForeground().equals(PH_COLOR)) {
                    f.setText("");
                    f.setForeground(IN_COLOR);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) {
                    setPlaceholderText(f, hint);
                }
            }
        });
    }

    private void setPlaceholderText(JTextField f, String hint) {
        f.setText(hint);
        f.setForeground(PH_COLOR);
    }

    private void setDocFilter(JTextField f, javax.swing.text.DocumentFilter filter) {
        ((javax.swing.text.AbstractDocument) f.getDocument()).setDocumentFilter(filter);
    }

    // ── Signup logic ──────────────────────────────────────────────

    private void doSignup() {
        clearMessage();

        String firstName  = fieldValue(firstNameField,  PH_FIRST);
        String lastName   = fieldValue(lastNameField,   PH_LAST);
        String middleName = fieldValue(middleNameField, PH_MIDDLE);
        String email      = fieldValue(emailField,      PH_EMAIL);
        String ageText    = fieldValue(ageField,        PH_AGE);
        String contact    = fieldValue(contactField,    PH_CONTACT);
        String address    = fieldValue(addressField,    PH_ADDRESS);
        String password   = new String(passwordField.getPassword());
        String confirmPw  = new String(confirmPasswordField.getPassword());

        // Required fields
        if (firstName.isEmpty())  { messageLabel.setText("First name is required."); firstNameField.requestFocusInWindow(); return; }
        if (lastName.isEmpty())   { messageLabel.setText("Last name is required.");  lastNameField.requestFocusInWindow();  return; }
        if (email.isEmpty())      { messageLabel.setText("Email address is required."); emailField.requestFocusInWindow(); return; }
        if (!email.contains("@")) { messageLabel.setText("Enter a valid email."); emailField.requestFocusInWindow(); return; }
        if (ageText.isEmpty())    { messageLabel.setText("Age is required."); ageField.requestFocusInWindow(); return; }
        if (contact.isEmpty())    { messageLabel.setText("Contact number is required."); contactField.requestFocusInWindow(); return; }
        if (address.isEmpty())    { messageLabel.setText("Address is required."); addressField.requestFocusInWindow(); return; }
        if (password.isEmpty())   { messageLabel.setText("Password is required."); passwordField.requestFocusInWindow(); return; }
        if (confirmPw.isEmpty())  { messageLabel.setText("Please confirm your password."); confirmPasswordField.requestFocusInWindow(); return; }

        // Age validation
        int age;
        try { age = Integer.parseInt(ageText); } catch (NumberFormatException ex) {
            messageLabel.setText("Please enter a valid age."); ageField.requestFocusInWindow(); return;
        }
        if (age < 18) { messageLabel.setText("You must be 18 or older to register."); ageField.requestFocusInWindow(); return; }

        // Contact validation
        if (contact.length() != 11) { messageLabel.setText("Contact number must be exactly 11 digits."); contactField.requestFocusInWindow(); return; }
        if (!contact.startsWith("0")) { messageLabel.setText("Contact number must start with 0."); contactField.requestFocusInWindow(); return; }

        // Password checks
        if (!password.equals(confirmPw)) { messageLabel.setText("Passwords do not match."); return; }
        if (!termsCheckBox.isSelected())  { messageLabel.setText("You must agree to the Terms and Conditions."); return; }

        // Additional validation for email and phone uniqueness (client-side check)
        String emailCheck = checkEmailAvailability(email);
        if (emailCheck != null) { messageLabel.setText(emailCheck); emailField.requestFocusInWindow(); return; }
        
        String phoneCheck = checkPhoneAvailability(contact);
        if (phoneCheck != null) { messageLabel.setText(phoneCheck); contactField.requestFocusInWindow(); return; }

        AuthResult r = authService.register(firstName, lastName, middleName, email, password, age, address, contact);
        if (!r.isSuccess()) { messageLabel.setText(r.getMessage()); return; }

        String displayName = (firstName + " " + lastName).trim();
        animateAuthButton(signupButton, () -> router.showDashboard(displayName.isEmpty() ? email : displayName));
    }

    // Check if email is already in use
    private String checkEmailAvailability(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email is required.";
        }
        
        try {
            // Simple client-side validation first
            String normalizedEmail = email.trim().toLowerCase();
            
            // Check with AuthService for database validation
            AuthResult result = authService.checkEmailExists(normalizedEmail);
            if (!result.isSuccess()) {
                return result.getMessage();
            }
            
            return null; // Email is available
        } catch (Exception e) {
            return null; // Skip client-side check if error, let server handle it
        }
    }

    // Check if phone number is already in use
    private String checkPhoneAvailability(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Phone number is required.";
        }
        
        try {
            // Simple client-side validation first
            String normalizedPhone = phone.trim();
            
            // Check with AuthService for database validation
            AuthResult result = authService.checkPhoneExists(normalizedPhone);
            if (!result.isSuccess()) {
                return result.getMessage();
            }
            
            return null; // Phone is available
        } catch (Exception e) {
            return null; // Skip client-side check if error, let server handle it
        }
    }

    private void updatePasswordValidation() {
        String password = new String(passwordField.getPassword());
        lengthIndicator.setValid(PasswordValidator.hasMinLength(password));
        upperCaseIndicator.setValid(PasswordValidator.hasUpperCase(password));
        specialCharIndicator.setValid(PasswordValidator.hasSpecialChar(password));
        strengthMeter.setStrength(PasswordValidator.calculateStrength(password));
    }

    public void reset() {
        clearMessage();
        setPlaceholderText(firstNameField,  PH_FIRST);
        setPlaceholderText(lastNameField,   PH_LAST);
        setPlaceholderText(middleNameField, PH_MIDDLE);
        setPlaceholderText(emailField,      PH_EMAIL);
        setPlaceholderText(ageField,        PH_AGE);
        setDocFilter(contactField, null);
        setPlaceholderText(contactField,    PH_CONTACT);
        setDocFilter(contactField, phoneFilter);
        setPlaceholderText(addressField,    PH_ADDRESS);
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

    private void clearMessage() { messageLabel.setText(" "); }

    private void showTermsDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Terms and Conditions", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(0x201D31));

        JLabel dlgTitle = new JLabel("Terms and Conditions");
        dlgTitle.setForeground(new Color(0xF8F6FF));
        dlgTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        dlgTitle.setBorder(new EmptyBorder(16, 18, 10, 18));
        dialog.add(dlgTitle, BorderLayout.NORTH);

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
        termsText.setEditable(false); termsText.setLineWrap(true); termsText.setWrapStyleWord(true);
        termsText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        termsText.setForeground(new Color(0xE4DFFF));
        termsText.setBackground(new Color(0x2A2540));
        termsText.setBorder(new EmptyBorder(14, 14, 14, 14));

        JScrollPane sp = new JScrollPane(termsText);
        sp.setBorder(new EmptyBorder(0, 18, 0, 18));
        sp.getViewport().setBackground(new Color(0x2A2540));
        dialog.add(sp, BorderLayout.CENTER);

        StyledButton close = new StyledButton("Close", 10);
        close.setBackground(new Color(0x7B61FF)); close.setForeground(Color.WHITE);
        close.setFont(new Font("Segoe UI", Font.BOLD, 13));
        close.setPreferredSize(new Dimension(120, 38));
        close.addActionListener(e -> dialog.dispose());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 14));
        footer.setOpaque(false); footer.add(close);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setSize(560, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setVisible(true);
    }

    private void styleSignupField(JTextField field) {
        field.setBackground(new Color(0x1E1B35));
        field.setForeground(IN_COLOR);
        field.setBorder(new javax.swing.border.CompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new Color(0x4E476A), 1, true),
            new EmptyBorder(12, 16, 12, 16)
        ));
        field.setCaretColor(IN_COLOR);
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                field.setBorder(new javax.swing.border.CompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new Color(0x7B61FF), 2, true),
                    new EmptyBorder(11, 15, 11, 15)));
            }
            @Override public void focusLost(FocusEvent e) {
                field.setBorder(new javax.swing.border.CompoundBorder(
                    javax.swing.BorderFactory.createLineBorder(new Color(0x4E476A), 1, true),
                    new EmptyBorder(12, 16, 12, 16)));
            }
        });
    }

    private void styleSignupToggle(PasswordToggleButton button) {
        button.setBackground(new Color(0x1E1B35));
        // Don't set foreground - let PasswordToggleButton handle its own colors
        // button.setForeground(new Color(0x9E96BF));
    }

    private void animateAuthButton(StyledButton button, Runnable onComplete) {
        button.setEnabled(false);
        button.setText("");
        final int durationMs = 260;
        final long start = System.currentTimeMillis();
        Timer timer = new Timer(16, e -> {
            float progress = Math.min(1f, (float)(System.currentTimeMillis() - start) / durationMs);
            button.setMorphProgress(progress);
            if (progress >= 1f) { ((Timer) e.getSource()).stop(); if (onComplete != null) onComplete.run(); }
        });
        timer.start();
    }
}
