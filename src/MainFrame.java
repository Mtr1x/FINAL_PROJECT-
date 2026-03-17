import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.AlphaComposite;
import java.awt.image.BufferedImage;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JFrame;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

public class MainFrame extends JFrame implements ScreenRouter {
    private static final String LOGIN = "login";
    private static final String SIGNUP = "signup";
    private static final String DASHBOARD = "dashboard";
    private static final String ADMIN = "admin";

    private final CardLayout cards;
    private final JPanel root;
    private final TransitionGlassPane transitionGlass;
    private boolean transitioning;
    private String currentCard = LOGIN;

    private final LoginPanel loginPanel;
    private final SignupPanel signupPanel;
    private final DashboardPanel dashboardPanel;
    private final AdminDashboardPanel adminDashboardPanel;

    public MainFrame() {
        super("SecureVault - Authentication");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        AuthService authService = new AuthService();

        loginPanel = new LoginPanel(authService, this);
        signupPanel = new SignupPanel(authService, this);
        dashboardPanel = new DashboardPanel(this);
        adminDashboardPanel = new AdminDashboardPanel(this, authService);

        cards = new CardLayout();
        root = new JPanel(cards);
        root.setBackground(UiTheme.BG);

        root.add(loginPanel, LOGIN);
        root.add(signupPanel, SIGNUP);
        root.add(dashboardPanel, DASHBOARD);
        root.add(adminDashboardPanel, ADMIN);

        setContentPane(root);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        transitionGlass = new TransitionGlassPane();
        setGlassPane(transitionGlass);

        loginPanel.reset();
        cards.show(root, LOGIN);
    }

    @Override
    public void showLogin() {
        if (transitioning) {
            return;
        }
        if (LOGIN.equals(currentCard)) {
            loginPanel.reset();
            return;
        }
        if (SIGNUP.equals(currentCard)) {
            animateAuthSwapTo(LOGIN, loginPanel::reset);
            return;
        }
        animateFadeTo(LOGIN, loginPanel::reset);
    }

    @Override
    public void showSignup() {
        if (transitioning) {
            return;
        }
        if (SIGNUP.equals(currentCard)) {
            signupPanel.reset();
            return;
        }
        if (LOGIN.equals(currentCard)) {
            animateAuthSwapTo(SIGNUP, signupPanel::reset);
            return;
        }
        animateFadeTo(SIGNUP, signupPanel::reset);
    }

    @Override
    public void showDashboard(String userDisplay) {
        showDashboard(userDisplay, "staff");
    }

    @Override
    public void showDashboard(String userDisplay, String role) {
        if (transitioning) {
            return;
        }
        if ("admin".equalsIgnoreCase(role)) {
            animateFadeTo(ADMIN, () -> adminDashboardPanel.setUserDisplay(userDisplay));
        } else {
            animateFadeTo(DASHBOARD, () -> dashboardPanel.setUserDisplay(userDisplay));
        }
    }

    private void animateFadeTo(String targetCard, Runnable beforeShow) {
        if (targetCard.equals(currentCard)) {
            if (beforeShow != null) {
                beforeShow.run();
            }
            return;
        }
        transitioning = true;
        final int durationMs = 260;
        final int frameMs = 16;
        final long start = System.currentTimeMillis();
        final boolean[] switched = {false};

        transitionGlass.setVisible(true);
        transitionGlass.setAlpha(0f);

        Timer timer = new Timer(frameMs, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long elapsed = System.currentTimeMillis() - start;
                float progress = Math.min(1f, (float) elapsed / durationMs);

                if (progress < 0.5f) {
                    transitionGlass.setAlpha(progress * 0.55f);
                } else {
                    if (!switched[0]) {
                        if (beforeShow != null) {
                            beforeShow.run();
                        }
                        cards.show(root, targetCard);
                        currentCard = targetCard;
                        switched[0] = true;
                    }
                    transitionGlass.setAlpha((1f - progress) * 0.55f);
                }

                if (progress >= 1f) {
                    ((Timer) e.getSource()).stop();
                    transitionGlass.clearAndHide();
                    transitioning = false;
                }
            }
        });
        timer.start();
    }

    private void animateAuthSwapTo(String targetCard, Runnable beforeShow) {
        if (targetCard.equals(currentCard)) {
            if (beforeShow != null) {
                beforeShow.run();
            }
            return;
        }
        if (root.getWidth() <= 0 || root.getHeight() <= 0) {
            if (beforeShow != null) {
                beforeShow.run();
            }
            cards.show(root, targetCard);
            currentCard = targetCard;
            return;
        }

        transitioning = true;
        final int durationMs = 480;
        final int frameMs = 16;
        final long start = System.currentTimeMillis();

        BufferedImage fromImage = captureRootImage();
        if (beforeShow != null) {
            beforeShow.run();
        }
        cards.show(root, targetCard);
        root.revalidate();
        root.repaint();
        BufferedImage toImage = captureRootImage();

        cards.show(root, currentCard);
        root.revalidate();
        root.repaint();

        transitionGlass.startAuthSwap(fromImage, toImage);

        Timer timer = new Timer(frameMs, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                long elapsed = System.currentTimeMillis() - start;
                float progress = Math.min(1f, (float) elapsed / durationMs);
                transitionGlass.setSwapProgress(easeInOutQuint(progress));

                if (progress >= 1f) {
                    ((Timer) e.getSource()).stop();
                    cards.show(root, targetCard);
                    currentCard = targetCard;
                    transitionGlass.clearAndHide();
                    transitioning = false;
                }
            }
        });
        timer.start();
    }

    private BufferedImage captureRootImage() {
        BufferedImage image = new BufferedImage(root.getWidth(), root.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            root.paint(g2);
        } finally {
            g2.dispose();
        }
        return image;
    }

    private static float easeInOutQuint(float t) {
        return t < 0.5f
            ? 16f * t * t * t * t * t
            : 1f - (float) Math.pow(-2f * t + 2f, 5f) / 2f;
    }

    private static class TransitionGlassPane extends JComponent {
        private float alpha;
        private BufferedImage fromImage;
        private BufferedImage toImage;
        private float swapProgress;

        public void setAlpha(float alpha) {
            this.alpha = Math.max(0f, Math.min(1f, alpha));
            repaint();
        }

        public void startAuthSwap(BufferedImage fromImage, BufferedImage toImage) {
            this.fromImage = fromImage;
            this.toImage = toImage;
            this.swapProgress = 0f;
            this.alpha = 0f;
            setVisible(true);
            repaint();
        }

        public void setSwapProgress(float progress) {
            this.swapProgress = Math.max(0f, Math.min(1f, progress));
            repaint();
        }

        public void clearAndHide() {
            this.alpha = 0f;
            this.fromImage = null;
            this.toImage = null;
            this.swapProgress = 0f;
            setVisible(false);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (fromImage != null && toImage != null) {
                    int w = getWidth();
                    int h = getHeight();
                    int half = w / 2;
                    float p = swapProgress;

                    int fromLeftX = Math.round(p * half);
                    int fromRightX = Math.round(half - (p * half));
                    int toLeftX = Math.round(half - (p * half));
                    int toRightX = Math.round(p * half);

                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, 1f - p)));
                    g2.drawImage(fromImage, fromLeftX, 0, fromLeftX + half, h, 0, 0, half, h, null);
                    g2.drawImage(fromImage, fromRightX, 0, fromRightX + half, h, half, 0, w, h, null);

                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, p)));
                    g2.drawImage(toImage, toLeftX, 0, toLeftX + half, h, 0, 0, half, h, null);
                    g2.drawImage(toImage, toRightX, 0, toRightX + half, h, half, 0, w, h, null);
                    return;
                }

                g2.setColor(new Color(6, 12, 22, (int) (alpha * 255)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            } finally {
                g2.dispose();
            }
        }
    }

    public static void start() {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
