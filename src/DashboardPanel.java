import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class DashboardPanel extends JPanel {
    private final ScreenRouter router;
    private final AuthService authService;
    private JLabel welcome;
    private String currentEmail = "";

    public DashboardPanel(ScreenRouter router) {
        this.router = router;
        this.authService = new AuthService();
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);

        add(buildSidebar(), BorderLayout.WEST);
        JScrollPane scroll = new JScrollPane(buildContent());
        scroll.setBorder(null); scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    public void setUserDisplay(String display) {
        if (welcome == null) return;
        currentEmail = display == null ? "" : display.trim();
        welcome.setText(currentEmail.isEmpty() ? "User" : currentEmail);
    }

    // ── SIDEBAR ─────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel(new BorderLayout());
        sb.setBackground(new Color(0x100F1F));
        sb.setPreferredSize(new Dimension(240, 0));
        sb.setMinimumSize(new Dimension(240, 0));
        sb.setMaximumSize(new Dimension(240, Integer.MAX_VALUE));
        // Ensure sidebar is flush with the left edge — no outer margin
        sb.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0x2A2050)));

        JPanel top = new JPanel(); top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false); top.setBorder(new EmptyBorder(26, 16, 10, 12));

        JLabel title = new JLabel("SecureVault");
        title.setForeground(UiTheme.TEXT); title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setAlignmentX(LEFT_ALIGNMENT); top.add(title);
        top.add(Box.createVerticalStrut(28));

        addSection(top, "MAIN");
        addItem(top, "• Dashboard", true);
        addItem(top, "• Profile", false);
        addItem(top, "• Settings", false);
        top.add(Box.createVerticalStrut(14));
        
        addSection(top, "SECURITY");
        addItem(top, "• Passwords", false);
        addItem(top, "• Vault", false);
        addItem(top, "• Activity Log", false);
        addItem(top, "• Change Password", false);
        top.add(Box.createVerticalStrut(14));
        
        addSection(top, "ANALYTICS");
        addItem(top, "• Overview", false);
        addItem(top, "• Reports", false);
        addItem(top, "• Statistics", false);
        top.add(Box.createVerticalStrut(14));
        
        addSection(top, "SYSTEM");
        addItem(top, "• Backup", false);
        addItem(top, "• Logs", false);
        addItem(top, "• Maintenance", false);
        sb.add(top, BorderLayout.NORTH);

        JPanel bot = new JPanel(new GridBagLayout());
        bot.setOpaque(false); bot.setBorder(new EmptyBorder(12, 16, 22, 16));
        GridBagConstraints bc = new GridBagConstraints();
        bc.gridx = 0; bc.weightx = 1; bc.fill = GridBagConstraints.HORIZONTAL;
        welcome = new JLabel("User");
        welcome.setForeground(UiTheme.MUTED); welcome.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bc.gridy = 0; bc.insets = new Insets(0, 0, 10, 0); bot.add(welcome, bc);
        StyledButton lo = new StyledButton("Logout", 8);
        lo.setBackground(new Color(0x3D1F5C)); lo.setForeground(Color.WHITE);
        lo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lo.setPreferredSize(new Dimension(160, 38));
        lo.addActionListener(e -> router.showLogin());
        bc.gridy = 1; bc.insets = new Insets(0, 0, 0, 0); bot.add(lo, bc);
        sb.add(bot, BorderLayout.SOUTH);
        return sb;
    }
    private void addSection(JPanel p, String t) {
        JLabel l = new JLabel(t); l.setForeground(UiTheme.ACCENT);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10)); l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(5));
    }
    private void addItem(JPanel p, String t, boolean active) {
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setOpaque(false);
        itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        itemPanel.setAlignmentX(LEFT_ALIGNMENT);
        
        // Create icon panel
        JPanel iconPanel = createNavIcon(t, active);
        
        JLabel l = new JLabel(t.replace("• ", ""));
        l.setForeground(active ? UiTheme.TEXT : UiTheme.MUTED);
        l.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
        l.setAlignmentX(LEFT_ALIGNMENT);
        
        // Add hover effect and click handler
        if (t.contains("Change Password")) {
            itemPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            itemPanel.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (!active) {
                        itemPanel.setOpaque(true);
                        itemPanel.setBackground(new Color(0x2A2050, false));
                        itemPanel.repaint();
                    }
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (!active) {
                        itemPanel.setOpaque(false);
                        itemPanel.repaint();
                    }
                }
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    showChangePasswordDialog();
                }
            });
        }
        
        if (active) { 
            itemPanel.setOpaque(true); 
            itemPanel.setBackground(new Color(0x2A2050)); 
            itemPanel.setBorder(new EmptyBorder(4,8,4,8)); 
        } else {
            itemPanel.setBorder(new EmptyBorder(4,8,4,8));
        }
        
        itemPanel.add(iconPanel, BorderLayout.WEST);
        itemPanel.add(l, BorderLayout.CENTER);
        p.add(itemPanel); 
        p.add(Box.createVerticalStrut(4));
    }

    private JPanel createNavIcon(String text, boolean active) {
        JPanel iconPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int size = 24;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                
                Color iconColor = active ? new Color(0x60A5FA) : new Color(0x6B7280);
                g2.setColor(iconColor);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                if (text.contains("Dashboard")) {
                    // Home icon - filled design
                    g2.fillPolygon(new int[]{x + 12, x + 4, x + 20}, new int[]{y + 4, y + 12, y + 12}, 3);
                    g2.fillRect(x + 4, y + 12, 16, 10);
                    g2.setColor(new Color(0x1A1A2E));
                    g2.fillRect(x + 8, y + 16, 8, 6);
                } else if (text.contains("Profile")) {
                    // User icon - filled design
                    g2.fillOval(x + 8, y + 3, 8, 8);
                    g2.fillRoundRect(x + 4, y + 11, 16, 10, 6, 6);
                } else if (text.contains("Settings")) {
                    // Gear icon - filled design
                    g2.fillOval(x + 8, y + 8, 8, 8);
                    g2.setColor(new Color(0x1A1A2E));
                    g2.fillOval(x + 10, y + 10, 4, 4);
                    g2.setColor(iconColor);
                    g2.fillRect(x + 11, y + 2, 2, 20);
                    g2.fillRect(x + 2, y + 11, 20, 2);
                } else if (text.contains("Passwords") || text.contains("Change Password")) {
                    // Lock icon - filled design
                    g2.fillRoundRect(x + 6, y + 10, 12, 12, 3, 3);
                    g2.fillRect(x + 8, y + 4, 8, 8);
                    g2.setColor(new Color(0x1A1A2E));
                    g2.fillOval(x + 11, y + 14, 2, 2);
                } else if (text.contains("Vault")) {
                    // Shield icon - filled design
                    int[] xPoints = {x + 12, x + 4, x + 4, x + 12, x + 20, x + 20};
                    int[] yPoints = {y + 2, y + 8, y + 16, y + 22, y + 16, y + 8};
                    g2.fillPolygon(xPoints, yPoints, 6);
                } else if (text.contains("Activity")) {
                    // Chart icon - filled bars
                    g2.fillRect(x + 4, y + 14, 5, 6);
                    g2.fillRect(x + 10, y + 10, 5, 10);
                    g2.fillRect(x + 16, y + 6, 5, 14);
                } else if (text.contains("Overview") || text.contains("Reports") || text.contains("Statistics")) {
                    // Document icon - filled design
                    g2.fillRect(x + 4, y + 2, 16, 18);
                    g2.setColor(new Color(0x1A1A2E));
                    g2.fillRect(x + 7, y + 6, 10, 2);
                    g2.fillRect(x + 7, y + 11, 10, 2);
                    g2.fillRect(x + 7, y + 16, 10, 2);
                } else if (text.contains("Backup")) {
                    // Database icon - filled design
                    g2.fillOval(x + 2, y + 10, 20, 10);
                    g2.setColor(new Color(0x1A1A2E));
                    g2.fillOval(x + 6, y + 12, 12, 6);
                    g2.setColor(iconColor);
                    g2.fillRect(x + 6, y + 4, 12, 8);
                } else if (text.contains("Logs") || text.contains("Maintenance")) {
                    // File icon - filled design
                    g2.fillRect(x + 4, y + 2, 16, 18);
                    g2.setColor(new Color(0x1A1A2E));
                    g2.fillRect(x + 7, y + 6, 10, 2);
                    g2.fillRect(x + 7, y + 11, 10, 2);
                    g2.fillRect(x + 7, y + 16, 10, 2);
                } else {
                    // Default circle
                    g2.fillOval(x + 8, y + 8, 8, 8);
                }
                
                g2.dispose();
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(32, 32));
        return iconPanel;
    }

    // ── CONTENT ─────────────────────────────────────────────────────────────
    private JPanel buildContent() {
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(32, 32, 32, 32));

        // ── Top Bar ───────────────────────────────────────────────────────
        JPanel topBar = createTopBar();
        mainContent.add(topBar);
        mainContent.add(Box.createVerticalStrut(32));

        // ── Stats Overview ─────────────────────────────────────────────────
        JPanel statsSection = createStatsSection();
        mainContent.add(statsSection);
        mainContent.add(Box.createVerticalStrut(32));

        // ── Main Content Grid ───────────────────────────────────────────────
        JPanel contentGrid = createContentGrid();
        mainContent.add(contentGrid);

        return mainContent;
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        // Left side - Welcome message
        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setOpaque(false);

        JLabel welcomeTitle = new JLabel("Welcome to Your Dashboard");
        welcomeTitle.setForeground(UiTheme.TEXT);
        welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcomeTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel welcomeSubtitle = new JLabel("Monitor your account security and activity at a glance");
        welcomeSubtitle.setForeground(UiTheme.MUTED);
        welcomeSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcomeSubtitle.setAlignmentX(LEFT_ALIGNMENT);

        welcomePanel.add(welcomeTitle);
        welcomePanel.add(Box.createVerticalStrut(4));
        welcomePanel.add(welcomeSubtitle);

        // Right side - Status indicator
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusPanel.setOpaque(false);

        JPanel statusIndicator = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        statusIndicator.setOpaque(false);

        JLabel statusDot = new JLabel("●");
        statusDot.setForeground(new Color(0x10B981));
        statusDot.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel statusText = new JLabel("All Systems Operational");
        statusText.setForeground(new Color(0x10B981));
        statusText.setFont(new Font("Segoe UI", Font.BOLD, 13));

        statusIndicator.add(statusDot);
        statusIndicator.add(statusText);
        statusPanel.add(statusIndicator);

        topBar.add(welcomePanel, BorderLayout.WEST);
        topBar.add(statusPanel, BorderLayout.EAST);

        return topBar;
    }

    private JPanel createStatsSection() {
        JPanel statsContainer = new JPanel();
        statsContainer.setLayout(new BoxLayout(statsContainer, BoxLayout.Y_AXIS));
        statsContainer.setOpaque(false);

        JLabel sectionTitle = new JLabel("Overview");
        sectionTitle.setForeground(UiTheme.TEXT);
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionTitle.setBorder(new EmptyBorder(0, 0, 16, 0));
        statsContainer.add(sectionTitle);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 20, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        // Modern stat cards
        statsRow.add(createModernStatCard("Account Security", "Strong", "2FA Enabled", new Color(0x10B981)));
        statsRow.add(createModernStatCard("Password Health", "Good", "Last changed 7d ago", new Color(0x06B6D4)));
        statsRow.add(createModernStatCard("Login Count", "142", "This month", new Color(0x8B5CF6)));
        statsRow.add(createModernStatCard("Account Age", "3", "Months active", new Color(0xF59E0B)));

        statsContainer.add(statsRow);
        return statsContainer;
    }

    private JPanel createContentGrid() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        // Security Overview Card
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.4; gbc.weighty = 0.5;
        gbc.insets = new Insets(0, 0, 0, 20);
        grid.add(createModernCard("🔐 Security Overview", buildSecurityOverview()), gbc);

        // Activity Chart
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.6; gbc.weighty = 0.5;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(createModernCard("📊 Activity Chart", new ModernActivityChart()), gbc);

        // Recent Activity
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.4; gbc.weighty = 0.5;
        gbc.insets = new Insets(20, 0, 0, 20);
        grid.add(createModernCard("📋 Recent Activity", buildRecentActivity()), gbc);

        // Quick Actions
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.6; gbc.weighty = 0.5;
        gbc.insets = new Insets(20, 0, 0, 0);
        grid.add(createModernCard("⚡ Quick Actions", buildQuickActions()), gbc);

        return grid;
    }

    private JPanel createModernStatCard(String title, String value, String subtitle, Color accent) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Subtle gradient background
                GradientPaint bg = new GradientPaint(0, 0, new Color(0x1A1A2E), 0, getHeight(), new Color(0x16213E));
                g2.setPaint(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Top accent line
                g2.setColor(accent);
                g2.fillRect(0, 0, getWidth(), 3);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(UiTheme.MUTED);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setForeground(accent);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(UiTheme.MUTED);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setAlignmentX(LEFT_ALIGNMENT);

        content.add(titleLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(valueLabel);
        content.add(Box.createVerticalStrut(4));
        content.add(subtitleLabel);

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createModernCard(String title, JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiTheme.CARD);
        wrapper.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x2A2650), 1),
            new EmptyBorder(24, 24, 24, 24)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(UiTheme.TEXT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        wrapper.add(titleLabel, BorderLayout.NORTH);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildSecurityOverview() {
        JPanel overview = new JPanel();
        overview.setLayout(new BoxLayout(overview, BoxLayout.Y_AXIS));
        overview.setOpaque(false);

        String[] items = {
            "✅ Two-Factor Authentication: Enabled",
            "✅ Password Strength: Strong",
            "✅ Last Login: Today, 9:30 AM",
            "✅ No Suspicious Activity Detected",
            "⚠️ Backup Email: Not Verified"
        };

        for (String item : items) {
            JLabel label = new JLabel(item);
            label.setForeground(item.startsWith("✅") ? new Color(0x10B981) : new Color(0xF59E0B));
            label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            label.setBorder(new EmptyBorder(8, 0, 8, 0));
            overview.add(label);
        }

        return overview;
    }

    private JPanel buildRecentActivity() {
        JPanel activity = new JPanel();
        activity.setLayout(new BoxLayout(activity, BoxLayout.Y_AXIS));
        activity.setOpaque(false);

        String[] activities = {
            "🔐 Password changed successfully",
            "📱 Login from new device (Mobile)",
            "✅ 2FA setup completed",
            "🔑 Password reset requested",
            "👤 Profile information updated"
        };

        for (String act : activities) {
            JLabel label = new JLabel(act);
            label.setForeground(UiTheme.MUTED);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            label.setBorder(new EmptyBorder(10, 0, 10, 0));
            activity.add(label);
        }

        return activity;
    }

    private JPanel buildQuickActions() {
        JPanel actions = new JPanel(new GridLayout(2, 2, 16, 16));
        actions.setOpaque(false);

        StyledButton btn1 = new StyledButton("🔐 Change Password", 8);
        btn1.setBackground(UiTheme.ACCENT);
        btn1.setForeground(Color.WHITE);
        btn1.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn1.addActionListener(e -> showChangePasswordDialog());

        StyledButton btn2 = new StyledButton("📊 View Activity", 8);
        btn2.setBackground(UiTheme.ACCENT_3);
        btn2.setForeground(Color.WHITE);
        btn2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn2.addActionListener(e -> JOptionPane.showMessageDialog(this, "Activity log feature coming soon!", "Info", JOptionPane.INFORMATION_MESSAGE));

        StyledButton btn3 = new StyledButton("⚙️ Settings", 8);
        btn3.setBackground(new Color(0x6B7280));
        btn3.setForeground(Color.WHITE);
        btn3.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn3.addActionListener(e -> JOptionPane.showMessageDialog(this, "Settings feature coming soon!", "Info", JOptionPane.INFORMATION_MESSAGE));

        StyledButton btn4 = new StyledButton("📱 2FA Backup", 8);
        btn4.setBackground(new Color(0x8B5CF6));
        btn4.setForeground(Color.WHITE);
        btn4.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn4.addActionListener(e -> JOptionPane.showMessageDialog(this, "2FA backup feature coming soon!", "Info", JOptionPane.INFORMATION_MESSAGE));

        actions.add(btn1);
        actions.add(btn2);
        actions.add(btn3);
        actions.add(btn4);

        return actions;
    }

    private JPanel gradCard(String title,String n1,String u1,String n2,String u2,Color c1,Color c2) {
        return new JPanel() {
            { setPreferredSize(new Dimension(10,110)); setOpaque(false); }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w=getWidth(),h=getHeight();
                g2.setPaint(new GradientPaint(0,0,c1,w,h,c2)); g2.fillRoundRect(0,0,w,h,16,16);
                g2.setColor(new Color(255,255,255,170)); g2.setFont(new Font("Segoe UI",Font.PLAIN,12));
                g2.drawString(title,18,26);
                g2.setColor(Color.WHITE); g2.setFont(new Font("Segoe UI",Font.BOLD,44));
                FontMetrics fm=g2.getFontMetrics(); int y=h-16,x=18;
                g2.drawString(n1,x,y); x+=fm.stringWidth(n1)+3;
                g2.setFont(new Font("Segoe UI",Font.PLAIN,13)); g2.setColor(new Color(220,215,255));
                g2.drawString(u1,x,y-10); x+=g2.getFontMetrics().stringWidth(u1)+12;
                g2.setFont(new Font("Segoe UI",Font.BOLD,44)); g2.setColor(Color.WHITE);
                g2.drawString(n2,x,y); x+=fm.stringWidth(n2)+3;
                g2.setFont(new Font("Segoe UI",Font.PLAIN,13)); g2.setColor(new Color(220,215,255));
                g2.drawString(u2,x,y-10); g2.dispose();
            }
        };
    }
    private JPanel metricCard(String name,String badge,Color col) {
        RoundedPanel p=new RoundedPanel(14); p.setBackground(UiTheme.CARD);
        p.setLayout(new BorderLayout()); p.setBorder(new EmptyBorder(16,18,16,18));
        p.setPreferredSize(new Dimension(10,110));
        JLabel nm=new JLabel(name); nm.setForeground(UiTheme.MUTED); nm.setFont(new Font("Segoe UI",Font.BOLD,13));
        JLabel bg=new JLabel(badge); bg.setForeground(col); bg.setFont(new Font("Segoe UI",Font.BOLD,28));
        p.add(nm,BorderLayout.NORTH); p.add(bg,BorderLayout.CENTER); return p;
    }
    private JPanel wrap(String title,JPanel chart) {
        RoundedPanel p=new RoundedPanel(14); p.setBackground(UiTheme.CARD);
        p.setLayout(new BorderLayout(0,8)); p.setBorder(new EmptyBorder(14,14,12,14));
        JLabel t=new JLabel(title); t.setForeground(UiTheme.TEXT); t.setFont(new Font("Segoe UI",Font.BOLD,13));
        p.add(t,BorderLayout.NORTH); p.add(chart,BorderLayout.CENTER); return p;
    }

    // ── MODERN ACTIVITY CHART ───────────────────────────────────────────────────
    static class ModernActivityChart extends JPanel {
        private static final int[] data = {12,15,8,22,18,25,20};
        ModernActivityChart(){setOpaque(false);setPreferredSize(new Dimension(0,120));}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(),pad=20,px=pad,py=pad,pw=w-2*pad,ph=h-2*pad;
            if(pw<10||ph<10){g2.dispose();return;}
            // Background
            g2.setColor(new Color(0x1A1A2E)); g2.fillRoundRect(0,0,w,h,12,12);
            // Grid lines
            g2.setColor(new Color(0x2A2650, false)); g2.setStroke(new BasicStroke(0.5f));
            for(int i=0;i<=4;i++){int y=py+ph-i*ph/4; g2.drawLine(px,y,px+pw,y);}
            // Draw line chart
            int max=30; g2.setColor(UiTheme.ACCENT); g2.setStroke(new BasicStroke(3f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=0;i<data.length-1;i++){
                int x1=px+i*pw/(data.length-1),y1=py+ph-data[i]*ph/max;
                int x2=px+(i+1)*pw/(data.length-1),y2=py+ph-data[i+1]*ph/max;
                g2.drawLine(x1,y1,x2,y2);
            }
            // Draw points
            g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(1));
            for(int i=0;i<data.length;i++){
                int x=px+i*pw/(data.length-1),y=py+ph-data[i]*ph/max;
                g2.fillOval(x-4,y-4,8,8);
                g2.setColor(UiTheme.ACCENT); g2.drawOval(x-4,y-4,8,8);
                g2.setColor(Color.WHITE);
            }
            // Labels
            g2.setColor(UiTheme.MUTED); g2.setFont(new Font("Segoe UI",Font.PLAIN,10));
            String[] days={"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
            for(int i=0;i<days.length;i++){int x=px+i*pw/(days.length-1); g2.drawString(days[i],x-10,py+ph+15);}
            g2.dispose();
        }
    }

    // ── LEGACY CHARTS (unused but kept for compatibility) ───────────────────────
    static class LineChart extends JPanel {
        private static final int[] sol={30,45,35,50,68,55,60,48,52,65,58,70};
        private static final int[] cre={20,35,28,42,55,40,50,38,45,55,48,60};
        private static final String[] mo={"Jan","Feb","Mar","Apr","May","Jun","Jul"};
        LineChart(){setOpaque(false);setPreferredSize(new Dimension(0,160));}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(),px=28,py=8,pw=w-px-8,ph=h-py-28;
            if(pw<10||ph<10){g2.dispose();return;}
            g2.setColor(new Color(0x2A2650));
            for(int i=0;i<=4;i++){int y=py+ph-i*ph/4; g2.drawLine(px,y,px+pw,y);}
            drawL(g2,sol,UiTheme.ACCENT,px,py,pw,ph,true); drawL(g2,cre,UiTheme.ACCENT_3,px,py,pw,ph,false);
            g2.setColor(UiTheme.MUTED); g2.setFont(new Font("Segoe UI",Font.PLAIN,10));
            for(int i=0;i<mo.length;i++){int x=px+i*pw/(mo.length-1); g2.drawString(mo[i],x-8,py+ph+18);}
            g2.dispose();
        }
        private void drawL(Graphics2D g2,int[] d,Color col,int px,int py,int pw,int ph,boolean fill){
            int n=d.length,max=80; int[]xs=new int[n],ys=new int[n];
            for(int i=0;i<n;i++){xs[i]=px+i*pw/(n-1);ys[i]=py+ph-d[i]*ph/max;}
            if(fill){
                int[]fx=java.util.Arrays.copyOf(xs,n+2),fy=java.util.Arrays.copyOf(ys,n+2);
                fx[n]=xs[n-1];fy[n]=py+ph;fx[n+1]=xs[0];fy[n+1]=py+ph;
                g2.setPaint(new GradientPaint(0,py,new Color(col.getRed(),col.getGreen(),col.getBlue(),50),0,py+ph,new Color(0,0,0,0)));
                g2.fillPolygon(fx,fy,n+2);
            }
            g2.setColor(col); g2.setStroke(new BasicStroke(2.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=0;i<n-1;i++) g2.drawLine(xs[i],ys[i],xs[i+1],ys[i+1]);
            int hi=4; g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(1));
            g2.fillOval(xs[hi]-5,ys[hi]-5,10,10); g2.setColor(col); g2.drawOval(xs[hi]-5,ys[hi]-5,10,10);
        }
    }
    static class AreaChart extends JPanel {
        AreaChart(){setOpaque(false);}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            drawA(g2,new int[]{20,35,25,50,40,60,45,55,30,50},UiTheme.ACCENT,w,h);
            drawA(g2,new int[]{10,20,15,30,25,45,30,40,20,35},UiTheme.ACCENT_3,w,h); g2.dispose();
        }
        private void drawA(Graphics2D g2,int[]d,Color col,int w,int h){
            int n=d.length,max=70,px=8,py=14,pw=w-16,ph=h-28;
            if(pw<=0||ph<=0) return;
            int[]xs=new int[n],ys=new int[n];
            for(int i=0;i<n;i++){xs[i]=px+i*pw/(n-1);ys[i]=py+ph-d[i]*ph/max;}
            int[]fx=java.util.Arrays.copyOf(xs,n+2),fy=java.util.Arrays.copyOf(ys,n+2);
            fx[n]=xs[n-1];fy[n]=py+ph;fx[n+1]=xs[0];fy[n+1]=py+ph;
            g2.setPaint(new GradientPaint(0,py,new Color(col.getRed(),col.getGreen(),col.getBlue(),80),0,py+ph,new Color(0,0,0,0)));
            g2.fillPolygon(fx,fy,n+2);
            g2.setColor(col); g2.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=0;i<n-1;i++) g2.drawLine(xs[i],ys[i],xs[i+1],ys[i+1]);
        }
    }
    static class DonutChart extends JPanel {
        private final int[]vals; private final Color[]cols; private final String[]labs;
        DonutChart(int[]v,Color[]c,String[]l){vals=v;cols=c;labs=l;setOpaque(false);}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(),size=Math.min(w*55/100,h-16);
            if(size<20){g2.dispose();return;}
            int cx=size/2+6,cy=h/2,total=0; for(int v:vals) total+=v;
            float start=-90; g2.setStroke(new BasicStroke(20,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER));
            for(int i=0;i<vals.length;i++){
                float sw=360f*vals[i]/total; g2.setColor(cols[i]);
                g2.drawArc(cx-size/2,cy-size/2,size,size,(int)start,(int)sw-2); start+=sw;
            }
            g2.setFont(new Font("Segoe UI",Font.PLAIN,11));
            int lx=cx+size/2+10,ly=cy-labs.length*16/2;
            for(int i=0;i<labs.length;i++){
                g2.setColor(cols[i]); g2.fillOval(lx,ly+i*18+2,8,8);
                g2.setColor(UiTheme.MUTED); g2.drawString(labs[i],lx+13,ly+i*18+11);
            }
            g2.dispose();
        }
    }
    static class BarChart extends JPanel {
        private static final int[]a={45,20,55,70,90,65,50},b={30,15,40,55,75,50,35};
        private static final String[]days={"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
        BarChart(){setOpaque(false);setPreferredSize(new Dimension(0,160));}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(),n=days.length,max=100,px=10,py=10,pw=w-20,ph=h-30;
            if(pw<=0||ph<=0){g2.dispose();return;}
            int bw=pw/(n*3),gap=bw;
            for(int i=0;i<n;i++){
                int x=px+gap/2+i*(bw*2+gap+4),bh1=a[i]*ph/max,bh2=b[i]*ph/max;
                g2.setPaint(new GradientPaint(x,py+ph-bh1,UiTheme.ACCENT_3,x,py+ph,UiTheme.ACCENT));
                g2.fillRoundRect(x,py+ph-bh1,bw,bh1,4,4);
                g2.setPaint(new GradientPaint(x+bw+2,py+ph-bh2,new Color(0xA78BFF),x+bw+2,py+ph,new Color(0x5B3CCC)));
                g2.fillRoundRect(x+bw+2,py+ph-bh2,bw,bh2,4,4);
                g2.setColor(UiTheme.MUTED); g2.setFont(new Font("Segoe UI",Font.PLAIN,9));
                g2.drawString(days[i],x-1,py+ph+18);
            }
            g2.dispose();
        }
    }

    // ── CHANGE PASSWORD DIALOG ───────────────────────────────────────────────
    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Change Password", true);
        dialog.setSize(650, 550);  // Even larger size to prevent button cutoff
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(UiTheme.CARD);
        mainPanel.setBorder(new EmptyBorder(32, 36, 32, 36));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 16, 0);

        JLabel title = new JLabel("Change Password");
        title.setForeground(UiTheme.TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridy = 0;
        formPanel.add(title, c);

        JLabel subtitle = new JLabel("Enter your current and new password");
        subtitle.setForeground(UiTheme.MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.gridy = 1;
        c.insets = new Insets(0, 0, 20, 0);
        formPanel.add(subtitle, c);

        JPasswordField currentField = new JPasswordField();
        currentField.setBackground(new Color(0x2A2650));
        currentField.setForeground(UiTheme.TEXT);
        currentField.setCaretColor(UiTheme.TEXT);
        currentField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        currentField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x3A3456), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        
        // Add Caps Lock indicator
        CapsLockIndicator capsIndicator1 = CapsLockIndicator.attachToPasswordField(currentField);
        JPanel currentContainer = new JPanel(new BorderLayout());
        currentContainer.setOpaque(false);
        currentContainer.add(createLabeledField("Current Password", currentField), BorderLayout.CENTER);
        currentContainer.add(capsIndicator1, BorderLayout.SOUTH);
        
        c.gridy = 2;
        c.insets = new Insets(0, 0, 12, 0);
        formPanel.add(currentContainer, c);

        JPasswordField newField = new JPasswordField();
        newField.setBackground(new Color(0x2A2650));
        newField.setForeground(UiTheme.TEXT);
        newField.setCaretColor(UiTheme.TEXT);
        newField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x3A3456), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        newField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Add Caps Lock indicator
        CapsLockIndicator capsIndicator2 = CapsLockIndicator.attachToPasswordField(newField);
        JPanel newContainer = new JPanel(new BorderLayout());
        newContainer.setOpaque(false);
        newContainer.add(createLabeledField("New Password", newField), BorderLayout.CENTER);
        newContainer.add(capsIndicator2, BorderLayout.SOUTH);
        
        c.gridy = 3;
        c.insets = new Insets(0, 0, 12, 0);
        formPanel.add(newContainer, c);

        JPasswordField confirmField = new JPasswordField();
        confirmField.setBackground(new Color(0x2A2650));
        confirmField.setForeground(UiTheme.TEXT);
        confirmField.setCaretColor(UiTheme.TEXT);
        confirmField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0x3A3456), 1),
            new EmptyBorder(8, 12, 8, 12)
        ));
        confirmField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Add Caps Lock indicator
        CapsLockIndicator capsIndicator3 = CapsLockIndicator.attachToPasswordField(confirmField);
        JPanel confirmContainer = new JPanel(new BorderLayout());
        confirmContainer.setOpaque(false);
        confirmContainer.add(createLabeledField("Confirm New Password", confirmField), BorderLayout.CENTER);
        confirmContainer.add(capsIndicator3, BorderLayout.SOUTH);
        
        c.gridy = 4;
        c.insets = new Insets(0, 0, 20, 0);
        formPanel.add(confirmContainer, c);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        buttonPanel.setBorder(new EmptyBorder(30, 0, 30, 0));  // Increased padding
        
        JButton cancelBtn = new JButton("Cancel") {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Modern button styling
                Color bgColor = getModel().isRollover() ? new Color(0x4B5563) : new Color(0x374151);
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), x, y);
                
                g2.dispose();
            }
        };
        cancelBtn.setContentAreaFilled(false);
        cancelBtn.setBorder(new EmptyBorder(10, 24, 10, 24));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = new JButton("Save") {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Modern save button styling
                Color bgColor = getModel().isRollover() ? UiTheme.ACCENT.brighter() : UiTheme.ACCENT;
                g2.setColor(bgColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), x, y);
                
                g2.dispose();
            }
        };
        saveBtn.setContentAreaFilled(false);
        saveBtn.setBorder(new EmptyBorder(10, 24, 10, 24));
        saveBtn.setFocusPainted(false);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveBtn.addActionListener(e -> {
            String current = new String(currentField.getPassword());
            String newPwd = new String(newField.getPassword());
            String confirm = new String(confirmField.getPassword());

            // Debug output
            System.out.println("DEBUG: New password length: " + newPwd.length());
            System.out.println("DEBUG: Confirm password length: " + confirm.length());
            System.out.println("DEBUG: New password: '" + newPwd + "'");
            System.out.println("DEBUG: Confirm password: '" + confirm + "'");
            System.out.println("DEBUG: Passwords equal: " + newPwd.equals(confirm));

            if (current.isEmpty() || newPwd.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!newPwd.equals(confirm)) {
                JOptionPane.showMessageDialog(dialog, "New passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (newPwd.length() < 8) {
                JOptionPane.showMessageDialog(dialog, "Password must be at least 8 characters.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            boolean hasCapital = false;
            boolean hasSpecial = false;
            for (char ch : newPwd.toCharArray()) {
                if (Character.isUpperCase(ch)) hasCapital = true;
                if (!Character.isLetterOrDigit(ch)) hasSpecial = true;
            }
            
            if (!hasCapital) {
                JOptionPane.showMessageDialog(dialog, "Password must contain at least 1 capital letter.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!hasSpecial) {
                JOptionPane.showMessageDialog(dialog, "Password must contain at least 1 special character.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            AuthResult result = authService.changePassword(currentEmail, current, newPwd);
            if (result.isSuccess()) {
                JOptionPane.showMessageDialog(dialog, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, result.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);

        // Buttons will be added to the south of the main panel instead

        // Add content to center and buttons to south
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    private JPanel createLabeledField(String labelText, JPasswordField field) {
        JPanel container = new JPanel(new BorderLayout());
        container.setOpaque(false);
        
        JLabel label = new JLabel(labelText);
        label.setForeground(UiTheme.MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setBorder(new EmptyBorder(0, 0, 6, 0));
        
        container.add(label, BorderLayout.NORTH);
        container.add(field, BorderLayout.CENTER);
        return container;
    }

}