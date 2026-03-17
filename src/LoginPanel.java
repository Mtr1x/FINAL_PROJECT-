import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginPanel extends JPanel {
    private final AuthService authService;
    private final ScreenRouter router;
    private final AnimatedBackground animBg = new AnimatedBackground();

    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JLabel messageLabel;
    private final StyledButton loginButton;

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

    public LoginPanel(AuthService authService, ScreenRouter router) {
        this.authService = authService;
        this.router = router;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setOpaque(false);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel mainCard = new JPanel(new BorderLayout());
        mainCard.setBackground(UiTheme.CARD);
        mainCard.setPreferredSize(new Dimension(900, 590));

        GradientPanel leftPanel = new GradientPanel();
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setPreferredSize(new Dimension(400, 590));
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

        JLabel brandTagline = new JLabel("<html><center>Your trusted authentication<br>and security platform</center></html>");
        brandTagline.setForeground(new Color(255, 255, 255, 220));
        brandTagline.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        brandTagline.setHorizontalAlignment(JLabel.CENTER);
        lc.gridy = 2;
        lc.insets = new Insets(0, 0, 28, 0);
        leftPanel.add(brandTagline, lc);

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 10, 0));
        statsRow.setOpaque(false);
        statsRow.add(statBadge("10K+", "Users"));
        statsRow.add(statBadge("99.9%", "Uptime"));
        statsRow.add(statBadge("0", "Breaches"));
        lc.gridy = 3;
        lc.insets = new Insets(0, 0, 0, 0);
        leftPanel.add(statsRow, lc);

        mainCard.add(leftPanel, BorderLayout.WEST);

        RoundedPanel card = new RoundedPanel(0);
        card.setBackground(UiTheme.CARD);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(50, 50, 50, 50));
        card.setPreferredSize(new Dimension(500, 590));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);

        c.gridy = 0;
        JLabel title = new JLabel("Welcome Back");
        title.setForeground(Color.WHITE);
        title.setFont(UiTheme.TITLE_LARGE);
        card.add(title, c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 30, 0);
        JLabel subtitle = new JLabel("Log in to your account");
        subtitle.setForeground(UiTheme.MUTED);
        subtitle.setFont(UiTheme.SUBTITLE_LARGE);
        card.add(subtitle, c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel emailLabel = new JLabel("Email address");
        emailLabel.setForeground(Color.WHITE);
        emailLabel.setFont(UiTheme.FONT_BOLD);
        card.add(emailLabel, c);

        c.gridy = 3;
        c.insets = new Insets(0, 0, 16, 0);
        emailField = new PlaceholderTextField("e.g. john@example.com");
        styleLoginField(emailField);
        card.add(emailField, c);

        c.gridy = 4;
        c.insets = new Insets(0, 0, 6, 0);
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setForeground(Color.WHITE);
        passwordLabel.setFont(UiTheme.FONT_BOLD);
        card.add(passwordLabel, c);

        c.gridy = 5;
        c.insets = new Insets(0, 0, 10, 0);
        JPanel passwordPanel = new JPanel(new BorderLayout(0, 0));
        passwordPanel.setOpaque(false);
        passwordField = new PlaceholderPasswordField("Password");
        styleLoginField(passwordField);
        PasswordToggleButton toggleButton = new PasswordToggleButton(passwordField);
        toggleButton.setBackground(new Color(0x0D1829));
        toggleButton.setForeground(UiTheme.MUTED);
        
        // Add Caps Lock indicator
        CapsLockIndicator capsIndicator = CapsLockIndicator.attachToPasswordField(passwordField);
        JPanel passwordFieldPanel = new JPanel(new BorderLayout());
        passwordFieldPanel.setOpaque(false);
        passwordFieldPanel.add(passwordField, BorderLayout.CENTER);
        passwordFieldPanel.add(toggleButton, BorderLayout.EAST);
        
        passwordPanel.add(passwordFieldPanel, BorderLayout.CENTER);
        passwordPanel.add(capsIndicator, BorderLayout.SOUTH);
        card.add(passwordPanel, c);

        messageLabel = UiFactory.messageLabel();
        c.gridy = 6;
        c.insets = new Insets(0, 0, 16, 0);
        card.add(messageLabel, c);

        JLabel forgotPassword = new JLabel("<html><a href='#' style='color:#7B61FF; text-decoration:none;'>Forgot Password?</a></html>");
        forgotPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotPassword.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                showForgotPasswordDialog();
            }
        });
        c.gridy = 7;
        c.insets = new Insets(0, 0, 16, 0);
        card.add(forgotPassword, c);

        loginButton = new StyledButton("Log In", 12);
        loginButton.setBackground(UiTheme.ACCENT);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setPreferredSize(new Dimension(10, 48));
        loginButton.addActionListener(e -> doLogin());
        c.gridy = 8;
        c.insets = new Insets(0, 0, 16, 0);
        card.add(loginButton, c);

        JPanel divider = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        divider.setOpaque(false);
        JLabel orLabel = new JLabel("Don't have an account?");
        orLabel.setForeground(UiTheme.MUTED);
        orLabel.setFont(UiTheme.FONT);
        divider.add(orLabel);
        c.gridy = 9;
        c.insets = new Insets(0, 0, 12, 0);
        card.add(divider, c);

        StyledButton signup = new StyledButton("Create new account", 12);
        signup.setBackground(UiTheme.CARD_2);
        signup.setForeground(Color.WHITE);
        signup.setFont(new Font("Segoe UI", Font.BOLD, 15));
        signup.setPreferredSize(new Dimension(10, 48));
        signup.addActionListener(e -> {
            clearMessage();
            this.router.showSignup();
        });
        c.gridy = 10;
        c.insets = new Insets(0, 0, 0, 0);
        card.add(signup, c);

        mainCard.add(card, BorderLayout.CENTER);

        GridBagConstraints w = new GridBagConstraints();
        w.gridx = 0;
        w.gridy = 0;
        w.weightx = 1;
        w.weighty = 1;
        w.fill = GridBagConstraints.NONE;
        wrapper.add(mainCard, w);

        add(wrapper, BorderLayout.CENTER);

        SwingUtilities.invokeLater(emailField::requestFocusInWindow);
    }

    private void doLogin() {
        clearMessage();

        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        AuthResult r = authService.login(email, password);
        if (!r.isSuccess()) {
            messageLabel.setText(r.getMessage());
            return;
        }

        String role = r.getRole();
        animateAuthButton(loginButton, () -> router.showDashboard(email == null ? "" : email.trim(), role));
    }

    public void reset() {
        clearMessage();
        emailField.setText("");
        passwordField.setText("");
        loginButton.setEnabled(true);
        loginButton.setText("Log In");
        loginButton.setMorphProgress(0f);
        SwingUtilities.invokeLater(emailField::requestFocusInWindow);
    }

    private void clearMessage() {
        messageLabel.setText(" ");
    }

    private void styleLoginField(JTextField f) {
        f.setFont(UiTheme.FONT);
        f.setBackground(new Color(0x0D1829));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    BorderFactory.createLineBorder(UiTheme.ACCENT, 2, true),
                    new EmptyBorder(11, 13, 11, 13)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                f.setBorder(new CompoundBorder(
                    BorderFactory.createLineBorder(UiTheme.BORDER, 1, true),
                    new EmptyBorder(12, 14, 12, 14)
                ));
            }
        });
    }

    private JPanel statBadge(String value, String label) {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255,255,255,14));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(255,255,255,36));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 6, 10, 6));
        GridBagConstraints bc = new GridBagConstraints();
        bc.gridx = 0; bc.weightx = 1; bc.fill = GridBagConstraints.HORIZONTAL;
        JLabel v = new JLabel(value, JLabel.CENTER);
        v.setForeground(Color.WHITE); v.setFont(new Font("Segoe UI", Font.BOLD, 20));
        bc.gridy = 0; bc.insets = new Insets(0,0,2,0); p.add(v, bc);
        JLabel l = new JLabel(label, JLabel.CENTER);
        l.setForeground(new Color(150,175,220)); l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        bc.gridy = 1; bc.insets = new Insets(0,0,0,0); p.add(l, bc);
        return p;
    }

    private void showForgotPasswordDialog() {
        // Create and show the new password reset panel
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Password Reset", true);
        dialog.setSize(750, 750);  // Even bigger window to prevent button cutoff
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);
        
        // Create forget password panel
        SimpleForgetPasswordPanel forgetPanel = new SimpleForgetPasswordPanel(router);
        
        // Add panel to dialog
        dialog.add(forgetPanel);
        dialog.setVisible(true);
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
