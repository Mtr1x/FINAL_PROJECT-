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
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class LoginPanel extends JPanel {
    private final AuthService authService;
    private final ScreenRouter router;

    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JLabel messageLabel;
    private final StyledButton loginButton;

    public LoginPanel(AuthService authService, ScreenRouter router) {
        this.authService = authService;
        this.router = router;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel mainCard = new JPanel(new BorderLayout());
        mainCard.setBackground(UiTheme.CARD);
        mainCard.setPreferredSize(new Dimension(900, 550));

        GradientPanel leftPanel = new GradientPanel();
        leftPanel.setLayout(new GridBagLayout());
        leftPanel.setPreferredSize(new Dimension(400, 550));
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
        lc.insets = new Insets(0, 0, 0, 0);
        leftPanel.add(brandTagline, lc);

        mainCard.add(leftPanel, BorderLayout.WEST);

        RoundedPanel card = new RoundedPanel(0);
        card.setBackground(UiTheme.CARD);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(50, 50, 50, 50));
        card.setPreferredSize(new Dimension(500, 550));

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
        emailField = UiFactory.textField();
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
        passwordField = UiFactory.passwordField();
        PasswordToggleButton toggleButton = new PasswordToggleButton(passwordField);
        passwordPanel.add(passwordField, BorderLayout.CENTER);
        passwordPanel.add(toggleButton, BorderLayout.EAST);
        card.add(passwordPanel, c);

        messageLabel = UiFactory.messageLabel();
        c.gridy = 6;
        c.insets = new Insets(0, 0, 16, 0);
        card.add(messageLabel, c);

        loginButton = new StyledButton("Log In", 12);
        loginButton.setBackground(UiTheme.ACCENT);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginButton.setPreferredSize(new Dimension(10, 48));
        loginButton.addActionListener(e -> doLogin());
        c.gridy = 7;
        c.insets = new Insets(0, 0, 16, 0);
        card.add(loginButton, c);

        JPanel divider = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        divider.setOpaque(false);
        JLabel orLabel = new JLabel("Don't have an account?");
        orLabel.setForeground(UiTheme.MUTED);
        orLabel.setFont(UiTheme.FONT);
        divider.add(orLabel);
        c.gridy = 8;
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
        c.gridy = 9;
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

        animateAuthButton(loginButton, () -> router.showDashboard(email == null ? "" : email.trim()));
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
