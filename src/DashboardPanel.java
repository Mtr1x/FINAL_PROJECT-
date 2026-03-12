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
import javax.swing.border.EmptyBorder;

public class DashboardPanel extends JPanel {
    private final ScreenRouter router;

    private final JLabel welcome;

    public DashboardPanel(ScreenRouter router) {
        this.router = router;

        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(22, 22, 22, 22));

        JPanel left = new JPanel(new GridBagLayout());
        left.setOpaque(false);

        GridBagConstraints t = new GridBagConstraints();
        t.gridx = 0;
        t.weightx = 1;
        t.fill = GridBagConstraints.HORIZONTAL;
        t.insets = new Insets(0, 0, 6, 0);

        welcome = UiFactory.title("Dashboard");
        t.gridy = 0;
        left.add(welcome, t);

        JLabel sub = UiFactory.subtitle("Local system - static overview");
        t.gridy = 1;
        t.insets = new Insets(0, 0, 0, 0);
        left.add(sub, t);

        top.add(left, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        StyledButton logout = new StyledButton("Logout", 8);
        logout.setBackground(new Color(0xEF4444));
        logout.setForeground(Color.WHITE);
        logout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logout.setPreferredSize(new Dimension(120, 44));
        logout.addActionListener(e -> this.router.showLogin());
        actions.add(logout);
        top.add(actions, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(0, 22, 22, 22));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.weighty = 0;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 16, 16);

        grid.add(statCard("Projects", "12", "Active items", UiTheme.ACCENT), c);

        c.gridx = 1;
        c.insets = new Insets(0, 0, 16, 16);
        grid.add(statCard("Tasks", "48", "Pending", UiTheme.ACCENT_3), c);

        c.gridx = 2;
        c.insets = new Insets(0, 0, 16, 0);
        grid.add(statCard("Users", "1,234", "Registered", UiTheme.ACCENT_2), c);

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 2;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 16);
        grid.add(activityCard(), c);

        c.gridx = 2;
        c.gridwidth = 1;
        c.insets = new Insets(0, 0, 0, 0);
        grid.add(statsCard(), c);

        add(grid, BorderLayout.CENTER);
    }

    public void setUserDisplay(String display) {
        if (display == null || display.trim().isEmpty()) {
            welcome.setText("Dashboard");
            return;
        }
        welcome.setText("Welcome, " + display.trim());
    }

    private RoundedPanel statCard(String title, String value, String hint, Color accentColor) {
        RoundedPanel p = new RoundedPanel(16);
        p.setBackground(UiTheme.CARD);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(24, 24, 24, 24));
        p.setPreferredSize(new Dimension(10, 140));

        JPanel colorBar = new JPanel();
        colorBar.setBackground(accentColor);
        colorBar.setPreferredSize(new Dimension(4, 10));
        p.add(colorBar, BorderLayout.WEST);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 16, 0, 0));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 8, 0);

        JLabel t = new JLabel(title);
        t.setForeground(UiTheme.MUTED);
        t.setFont(new Font("Segoe UI", Font.BOLD, 13));
        c.gridy = 0;
        content.add(t, c);

        JLabel v = new JLabel(value);
        v.setForeground(UiTheme.TEXT);
        v.setFont(new Font("Segoe UI", Font.BOLD, 36));
        c.gridy = 1;
        c.insets = new Insets(0, 0, 4, 0);
        content.add(v, c);

        JLabel h = new JLabel(hint);
        h.setForeground(UiTheme.MUTED);
        h.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c.gridy = 2;
        c.insets = new Insets(0, 0, 0, 0);
        content.add(h, c);

        p.add(content, BorderLayout.CENTER);
        return p;
    }

    private RoundedPanel activityCard() {
        RoundedPanel p = new RoundedPanel(16);
        p.setBackground(UiTheme.CARD);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel t = new JLabel("Recent Activity");
        t.setForeground(UiTheme.TEXT);
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p.add(t, BorderLayout.NORTH);

        JPanel activities = new JPanel(new GridBagLayout());
        activities.setOpaque(false);
        activities.setBorder(new EmptyBorder(20, 0, 0, 0));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        String[] items = {
            "✓ Account created successfully",
            "✓ Security settings configured",
            "✓ Welcome email sent"
        };

        for (int i = 0; i < items.length; i++) {
            c.gridy = i;
            c.insets = new Insets(0, 0, i < items.length - 1 ? 12 : 0, 0);
            JLabel item = new JLabel(items[i]);
            item.setForeground(UiTheme.TEXT);
            item.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            activities.add(item, c);
        }

        p.add(activities, BorderLayout.CENTER);
        return p;
    }

    private RoundedPanel statsCard() {
        RoundedPanel p = new RoundedPanel(16);
        p.setBackground(UiTheme.CARD);
        p.setLayout(new BorderLayout());
        p.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel t = new JLabel("System Status");
        t.setForeground(UiTheme.TEXT);
        t.setFont(new Font("Segoe UI", Font.BOLD, 18));
        p.add(t, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridBagLayout());
        stats.setOpaque(false);
        stats.setBorder(new EmptyBorder(20, 0, 0, 0));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = 0;
        c.insets = new Insets(0, 0, 16, 0);
        stats.add(statusItem("Security", "Active", UiTheme.ACCENT_2), c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 16, 0);
        stats.add(statusItem("Auth Mode", "Local", UiTheme.ACCENT_3), c);

        c.gridy = 2;
        c.insets = new Insets(0, 0, 0, 0);
        stats.add(statusItem("Uptime", "99.9%", UiTheme.ACCENT), c);

        p.add(stats, BorderLayout.CENTER);
        return p;
    }

    private JPanel statusItem(String label, String value, Color color) {
        JPanel item = new JPanel(new BorderLayout(12, 0));
        item.setOpaque(false);

        JPanel indicator = new JPanel();
        indicator.setBackground(color);
        indicator.setPreferredSize(new Dimension(8, 8));
        item.add(indicator, BorderLayout.WEST);

        JPanel text = new JPanel(new GridBagLayout());
        text.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        JLabel l = new JLabel(label);
        l.setForeground(UiTheme.MUTED);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.gridy = 0;
        text.add(l, c);

        JLabel v = new JLabel(value);
        v.setForeground(UiTheme.TEXT);
        v.setFont(new Font("Segoe UI", Font.BOLD, 15));
        c.gridy = 1;
        text.add(v, c);

        item.add(text, BorderLayout.CENTER);
        return item;
    }

    private static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
