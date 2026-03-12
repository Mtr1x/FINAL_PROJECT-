import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MainFrame extends JFrame implements ScreenRouter {
    private static final String LOGIN = "login";
    private static final String SIGNUP = "signup";
    private static final String DASHBOARD = "dashboard";

    private final CardLayout cards;
    private final JPanel root;

    private final LoginPanel loginPanel;
    private final SignupPanel signupPanel;
    private final DashboardPanel dashboardPanel;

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

        cards = new CardLayout();
        root = new JPanel(cards);
        root.setBackground(UiTheme.BG);

        root.add(loginPanel, LOGIN);
        root.add(signupPanel, SIGNUP);
        root.add(dashboardPanel, DASHBOARD);

        setContentPane(root);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setLocationRelativeTo(null);

        showLogin();
    }

    @Override
    public void showLogin() {
        loginPanel.reset();
        cards.show(root, LOGIN);
    }

    @Override
    public void showSignup() {
        signupPanel.reset();
        cards.show(root, SIGNUP);
    }

    @Override
    public void showDashboard(String userDisplay) {
        dashboardPanel.setUserDisplay(userDisplay);
        cards.show(root, DASHBOARD);
    }

    public static void start() {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
