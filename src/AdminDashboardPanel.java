import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class AdminDashboardPanel extends JPanel {
    private final ScreenRouter router;
    private final AuthService authService;
    private JLabel welcome;
    private String currentEmail = "";
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JLabel totalUsersLabel;
    private JLabel totalAdminsLabel;
    private JLabel totalStaffLabel;
    private JTextField searchField;
    private DefaultTableModel logsTableModel;

    static final Color BG        = new Color(0x0B0D1A);
    static final Color SIDEBAR   = new Color(0x0F1120);
    static final Color CARD      = new Color(0x151728);
    static final Color CARD2     = new Color(0x1C1E30);
    static final Color PURPLE    = new Color(0x7B61FF);
    static final Color PURPLE_DIM= new Color(0x2E2560);
    static final Color GOLD      = new Color(0xF5A623);
    static final Color GOLD_DIM  = new Color(0x3D2A0A);
    static final Color CYAN      = new Color(0x00C9B1);
    static final Color CYAN_DIM  = new Color(0x063330);
    static final Color TEXT      = new Color(0xECE9FF);
    static final Color MUTED     = new Color(0x7A76A0);
    static final Color BORDER    = new Color(0x22203A);
    static final Color RED       = new Color(0xFF4D6A);
    static final Color RED_DIM   = new Color(0x3A0D18);
    static final Color GREEN     = new Color(0x00D4A0); // used in change password success
    static final Color ROW_ALT   = new Color(0x13152A);

    public AdminDashboardPanel(ScreenRouter router, AuthService authService) {
        this.router = router;
        this.authService = authService;
        setLayout(new BorderLayout());
        setBackground(BG);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainContent(), BorderLayout.CENTER);
    }

    public void setUserDisplay(String display) {
        if (welcome == null) return;
        currentEmail = display == null ? "" : display.trim();
        welcome.setText(currentEmail.isEmpty() ? "Admin" : currentEmail);
        refreshUserTable();
        refreshLogsTable();
    }

    // ── SIDEBAR ──────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel(new BorderLayout());
        sb.setBackground(SIDEBAR);
        sb.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));
        sb.setPreferredSize(new Dimension(210, 0)); // Tighter sidebar width

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(24, 0, 16, 0));

        // Logo section
        JPanel logoSection = new JPanel(new BorderLayout());
        logoSection.setOpaque(false);
        logoSection.setBorder(new EmptyBorder(0, 12, 0, 12));
        
        JLabel logo = new JLabel("SecureVault");
        logo.setForeground(TEXT);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel logoSubtitle = new JLabel("Admin Dashboard");
        logoSubtitle.setForeground(new Color(0x6B7280));
        logoSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        logoSubtitle.setAlignmentX(LEFT_ALIGNMENT);
        
        JPanel logoText = new JPanel();
        logoText.setLayout(new BoxLayout(logoText, BoxLayout.Y_AXIS));
        logoText.setOpaque(false);
        logoText.add(logo);
        logoText.add(logoSubtitle);
        
        // Profile avatar
        JPanel avatarPanel = createProfileAvatar();
        
        logoSection.add(logoText, BorderLayout.WEST);
        logoSection.add(avatarPanel, BorderLayout.EAST);
        top.add(logoSection);
        top.add(Box.createVerticalStrut(40));

        // User info
        JPanel roleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleRow.setOpaque(false);
        roleRow.setAlignmentX(LEFT_ALIGNMENT);
        roleRow.setBorder(new EmptyBorder(0, 12, 0, 0));
        JLabel roleTag = makeTag("ADMIN", GOLD, GOLD_DIM);
        roleRow.add(roleTag);
        top.add(roleRow);
        top.add(Box.createVerticalStrut(32));

        // Navigation
        addSection(top, "MAIN");
        addNavItem(top, "• Dashboard", true);
        top.add(Box.createVerticalStrut(8));
        addNavItem(top, "• Users", false);
        addNavItem(top, "• Activity Logs", false);
        top.add(Box.createVerticalStrut(16));
        
        addSection(top, "MANAGEMENT");
        addNavItem(top, "• Settings", false);
        addNavItem(top, "• Reports", false);
        top.add(Box.createVerticalStrut(16));
        
        addSection(top, "SYSTEM");
        addNavItem(top, "• Backup", false);
        addNavItem(top, "• Maintenance", false);

        sb.add(top, BorderLayout.NORTH);

        // Logout button at bottom
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            new EmptyBorder(12, 12, 16, 12)
        ));
        JPanel btnStack = new JPanel();
        btnStack.setLayout(new BoxLayout(btnStack, BoxLayout.Y_AXIS));
        btnStack.setOpaque(false);
        JButton changePwBtn = new JButton("🔑  Change Password");
        changePwBtn.setForeground(new Color(0x7B61FF));
        changePwBtn.setBackground(new Color(0x1C1840));
        changePwBtn.setBorder(new EmptyBorder(9, 14, 9, 14));
        changePwBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        changePwBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        changePwBtn.setFocusPainted(false);
        changePwBtn.setOpaque(true);
        changePwBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        changePwBtn.addActionListener(e -> showChangePasswordDialog());
        btnStack.add(changePwBtn);
        btnStack.add(Box.createVerticalStrut(6));
        JButton logoutBtn = new JButton("↩  Log Out");
        logoutBtn.setForeground(new Color(0xFF6B6B));
        logoutBtn.setBackground(new Color(0x2A0D1A));
        logoutBtn.setBorder(new EmptyBorder(9, 14, 9, 14));
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setFocusPainted(false);
        logoutBtn.setOpaque(true);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        logoutBtn.addActionListener(e -> router.showLogin());
        btnStack.add(logoutBtn);
        bottom.add(btnStack, BorderLayout.CENTER);
        sb.add(bottom, BorderLayout.SOUTH);
        return sb;
    }

    private JLabel makeTag(String text, Color fg, Color bg) {
        JLabel tag = new JLabel("  " + text + "  ") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tag.setForeground(fg);
        tag.setFont(new Font("Segoe UI", Font.BOLD, 10));
        tag.setOpaque(false);
        return tag;
    }

    private JPanel createModernAdminHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        // Left side - Welcome section
        JPanel leftHeader = new JPanel();
        leftHeader.setLayout(new BoxLayout(leftHeader, BoxLayout.Y_AXIS));
        leftHeader.setOpaque(false);
        
        JLabel greeting = new JLabel("Welcome back,");
        greeting.setForeground(MUTED);
        greeting.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        greeting.setAlignmentX(LEFT_ALIGNMENT);
        
        welcome = new JLabel("Admin");
        welcome.setForeground(TEXT);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setAlignmentX(LEFT_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Manage users and monitor system activity");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        
        leftHeader.add(greeting);
        leftHeader.add(Box.createVerticalStrut(2));
        leftHeader.add(welcome);
        leftHeader.add(Box.createVerticalStrut(4));
        leftHeader.add(subtitle);
        
        header.add(leftHeader, BorderLayout.WEST);

        // Right side - Admin badge and status
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setOpaque(false);
        
        // Status indicator
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        statusPanel.setOpaque(false);
        
        JLabel statusDot = new JLabel("●");
        statusDot.setForeground(new Color(0x10B981));
        statusDot.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JLabel statusText = new JLabel("System Online");
        statusText.setForeground(new Color(0x10B981));
        statusText.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        statusPanel.add(statusDot);
        statusPanel.add(statusText);
        
        // Admin badge
        JLabel adminBadge = makeTag("● ADMIN", GOLD, GOLD_DIM);
        adminBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        rightHeader.add(statusPanel);
        rightHeader.add(adminBadge);
        header.add(rightHeader, BorderLayout.EAST);

        return header;
    }

    private JPanel createModernStatCard(String title, String subtitle, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Enhanced gradient background with better contrast
                GradientPaint bg = new GradientPaint(0, 0, new Color(0x1E1F3A), 0, getHeight(), new Color(0x2A2B4A));
                g2.setPaint(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Border for better visibility
                g2.setColor(new Color(0x3A3B5A));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                
                // Top accent line - brighter
                g2.setColor(accent);
                g2.fillRect(0, 0, getWidth(), 4);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(24, 24, 24, 24));
        card.setPreferredSize(new Dimension(0, 140));

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(TEXT);  // Brighter text for better visibility
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        valueLabel.setForeground(accent);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));  // Larger value
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setForeground(MUTED);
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

    private void addSection(JPanel p, String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(0x44416A));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        lbl.setBorder(new EmptyBorder(0, 12, 0, 0));
        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
    }

    private void addNavItem(JPanel p, String text, boolean active) {
        String labelText = text.replace("• ", "");

        JPanel item = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (active) {
                    GradientPaint gradient = new GradientPaint(0, 0, new Color(0x6D28D9), 0, getHeight(), new Color(0x8B5CF6));
                    g2.setPaint(gradient);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(new Color(0xA78BFA));
                    g2.fillRect(0, 3, 3, getHeight() - 6);
                } else if (getClientProperty("hovered") == Boolean.TRUE) {
                    g2.setColor(new Color(0x1A1A35));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2.dispose();
            }
        };
        item.setOpaque(false);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        item.setPreferredSize(new Dimension(Integer.MAX_VALUE, 36));
        item.setAlignmentX(LEFT_ALIGNMENT);

        // Bullet dot
        JLabel dot = new JLabel("\u25CF");
        dot.setForeground(active ? new Color(0xA78BFA) : new Color(0x44416A));
        dot.setFont(new Font("Segoe UI", Font.BOLD, 7));

        // Nav label
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(active ? Color.WHITE : new Color(0x9CA3AF));
        lbl.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));

        GridBagConstraints dotGbc = new GridBagConstraints();
        dotGbc.gridx = 0;
        dotGbc.gridy = 0;
        dotGbc.insets = new Insets(0, 10, 0, 6);
        dotGbc.anchor = GridBagConstraints.WEST;

        GridBagConstraints lblGbc = new GridBagConstraints();
        lblGbc.gridx = 1;
        lblGbc.gridy = 0;
        lblGbc.weightx = 1.0;
        lblGbc.fill = GridBagConstraints.HORIZONTAL;
        lblGbc.insets = new Insets(0, 0, 0, 8);
        lblGbc.anchor = GridBagConstraints.WEST;

        item.add(dot, dotGbc);
        item.add(lbl, lblGbc);

        if (!active) {
            item.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    item.putClientProperty("hovered", Boolean.TRUE);
                    item.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    item.repaint();
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    item.putClientProperty("hovered", Boolean.FALSE);
                    item.repaint();
                }
            });
        }

        p.add(item);
        p.add(Box.createVerticalStrut(2));
    }


    private JPanel createProfileAvatar() {
        JPanel avatar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Avatar circle with gradient
                GradientPaint gradient = new GradientPaint(0, 0, new Color(0x8B5CF6), 0, getHeight(), new Color(0x6D28D9));
                g2.setPaint(gradient);
                g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
                
                // Admin icon
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String text = "A";
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(text, x, y);
                
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(36, 36));
        return avatar;
    }

    private JPanel createStatsSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setOpaque(false);
        section.setAlignmentX(LEFT_ALIGNMENT);  // Force left alignment

        // Section title
        JLabel sectionTitle = new JLabel("System Overview");
        sectionTitle.setForeground(TEXT);
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        sectionTitle.setBorder(new EmptyBorder(0, 0, 24, 0));
        sectionTitle.setAlignmentX(LEFT_ALIGNMENT);  // Left align title
        section.add(sectionTitle);

        // Stats cards container
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 24, 0));
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        statsRow.setOpaque(false);
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        totalUsersLabel = new JLabel("0");
        totalAdminsLabel = new JLabel("0");
        totalStaffLabel = new JLabel("0");
        
        statsRow.add(createModernStatCard("Total Users", "All registered accounts", totalUsersLabel, new Color(0x8B5CF6)));
        statsRow.add(createModernStatCard("Admins", "Accounts with admin access", totalAdminsLabel, new Color(0xF59E0B)));
        statsRow.add(createModernStatCard("Staff", "Accounts with staff access", totalStaffLabel, new Color(0x06B6D4)));
        
        section.add(statsRow);
        return section;
    }

    // ── MAIN CONTENT ─────────────────────────────────────────────────────────
    private JPanel buildMainContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(0x0A0A1A));
        content.setBorder(new EmptyBorder(28, 32, 28, 32));  // Uniform generous padding

        // ── Modern Header ───────────────────────────────────────────────────
        JPanel header = createModernAdminHeader();
        header.setAlignmentX(LEFT_ALIGNMENT);
        content.add(header);
        content.add(Box.createVerticalStrut(40));

        // ── Stats Overview Section ───────────────────────────────────────────
        JPanel statsSection = createStatsSection();
        statsSection.setAlignmentX(LEFT_ALIGNMENT);
        content.add(statsSection);
        content.add(Box.createVerticalStrut(40));

        // ── Section Header ───────────────────────────────────────────────────────
        JPanel sectionHeader = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Enhanced background with gradient
                GradientPaint bg = new GradientPaint(0, 0, CARD, 0, getHeight(), CARD2);
                g2.setPaint(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                // Subtle border
                g2.setColor(new Color(0x3A3B5A));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        sectionHeader.setOpaque(false);
        sectionHeader.setBorder(new EmptyBorder(20, 24, 20, 24));
        sectionHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        sectionHeader.setAlignmentX(LEFT_ALIGNMENT);

        JLabel tableTitle = new JLabel("User Management");
        tableTitle.setForeground(TEXT);
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sectionHeader.add(tableTitle, BorderLayout.WEST);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(240, 36));
        searchField.setBackground(CARD2);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(new Color(0x00FFFF));  // Bright cyan caret
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(0x4A4B6A), 1, true),
            new EmptyBorder(8, 14, 8, 14)
        ));
        searchField.putClientProperty("JTextField.placeholderText", "Search users...");
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { filterTable(); }
        });

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setOpaque(false);
        searchWrap.add(searchField, BorderLayout.EAST);
        sectionHeader.add(searchWrap, BorderLayout.EAST);
        content.add(sectionHeader);
        content.add(Box.createVerticalStrut(12));

        // ── Toolbar buttons ───────────────────────────────────────────────
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        toolbar.setAlignmentX(LEFT_ALIGNMENT);

        toolbar.add(toolbarBtn("↻ Refresh", new Color(0x00D4FF), new Color(0x0099CC), e -> refreshUserTable()));
        toolbar.add(toolbarBtn("✏️ Edit User", new Color(0x00FF88), new Color(0x00AA55), e -> editSelectedUser()));
        toolbar.add(toolbarBtn("⇄ Change Role", new Color(0xFFB800), new Color(0xCC8800), e -> changeSelectedUserRole()));
        toolbar.add(toolbarBtn("✕ Delete User", new Color(0xFF6B6B), new Color(0xCC3333), e -> deleteSelectedUser()));

        content.add(toolbar);
        content.add(Box.createVerticalStrut(10));

        // ── Table ─────────────────────────────────────────────────────────
        String[] columns = {"#", "Full Name", "Email Address", "Age", "Contact", "Role", "Registered"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        userTable = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    // Enhanced striped rows with better contrast
                    c.setBackground(row % 2 == 0 ? new Color(0x1E1F3A) : new Color(0x252642));
                    c.setForeground(TEXT);
                } else {
                    // Bright selected row highlight
                    c.setBackground(new Color(0x7B3FF2));
                    c.setForeground(Color.WHITE);
                }
                
                // Add hover effect simulation
                if (c instanceof JComponent) {
                    ((JComponent) c).setBorder(new EmptyBorder(8, 12, 8, 12));
                }
                
                return c;
            }
            
            @Override public void changeSelection(int row, int col, boolean toggle, boolean extend) {
                super.changeSelection(row, col, toggle, extend);
                // Button states will be handled by the existing selection listener
            }
        };
        userTable.setBackground(new Color(0x1A1A2E));
        userTable.setForeground(TEXT);
        userTable.setSelectionBackground(new Color(0x6D28D9));
        userTable.setSelectionForeground(Color.WHITE);
        userTable.setRowHeight(40);
        userTable.setShowVerticalLines(false);
        userTable.setShowHorizontalLines(true);
        userTable.setIntercellSpacing(new Dimension(0, 1));
        userTable.setFocusable(false);
        userTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        userTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Column widths - adjusted for better alignment
        int[] widths = {50, 180, 250, 60, 140, 100, 150};
        for (int i = 0; i < widths.length; i++) {
            userTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JTableHeader header2 = userTable.getTableHeader();
        header2.setBackground(new Color(0x1F1F3D));
        header2.setForeground(new Color(0x9CA3AF));
        header2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header2.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(0x6D28D9)));
        header2.setReorderingAllowed(false);

        userTable.getColumnModel().getColumn(5).setCellRenderer(new RoleCellRenderer());

// ... (rest of the code remains the same)
        JScrollPane tableScroll = new JScrollPane(userTable);
        tableScroll.setBackground(CARD);
        tableScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        tableScroll.getViewport().setBackground(CARD);
        tableScroll.setAlignmentX(LEFT_ALIGNMENT);
        tableScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setOpaque(false);
        tableWrapper.setAlignmentX(LEFT_ALIGNMENT);
        tableWrapper.setPreferredSize(new Dimension(0, 240));
        tableWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        tableWrapper.add(tableScroll, BorderLayout.CENTER);
        content.add(tableWrapper);
        content.add(Box.createVerticalStrut(30));

        // ── Activity Log Section ───────────────────────────────────────────
        JPanel logHeader = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Enhanced background
                GradientPaint bg = new GradientPaint(0, 0, CARD, 0, getHeight(), CARD2);
                g2.setPaint(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                
                // Border
                g2.setColor(new Color(0x3A3B5A));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logHeader.setOpaque(false);
        logHeader.setBorder(new EmptyBorder(16, 24, 16, 24));
        logHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        logHeader.setAlignmentX(LEFT_ALIGNMENT);

        JLabel logTitle = new JLabel("Activity Log");
        logTitle.setForeground(TEXT);
        logTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logHeader.add(logTitle, BorderLayout.WEST);

        JPanel logBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        logBtns.setOpaque(false);
        logBtns.add(toolbarBtn("↻  Refresh Logs", CYAN, CYAN_DIM, e -> refreshLogsTable()));
        JButton clearBtn = toolbarBtn("✕  Clear Logs", RED, RED_DIM, e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Delete all activity logs? This cannot be undone.",
                "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) clearAllLogs();
        });
        logBtns.add(clearBtn);
        logHeader.add(logBtns, BorderLayout.EAST);
        content.add(logHeader);
        content.add(Box.createVerticalStrut(10));

        // Log filter row
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);
        filterRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        filterRow.setAlignmentX(LEFT_ALIGNMENT);
        String[] filterOpts = {"All Actions", "LOGIN", "CHANGE_PASSWORD", "PASSWORD_RESET"};
        JComboBox<String> filterBox = new JComboBox<>(filterOpts);
        filterBox.setBackground(CARD2);
        filterBox.setForeground(TEXT);
        filterBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterBox.setPreferredSize(new Dimension(180, 30));
        filterBox.addActionListener(e -> refreshLogsTable((String) filterBox.getSelectedItem()));
        filterRow.add(new JLabel("Filter: ") {{
            setForeground(MUTED); setFont(new Font("Segoe UI", Font.PLAIN, 12));
        }});
        filterRow.add(filterBox);
        content.add(filterRow);
        content.add(Box.createVerticalStrut(8));

        // Logs table
        String[] logCols = {"#", "Email", "Action", "Details", "Timestamp"};
        logsTableModel = new DefaultTableModel(logCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable logsTable = new JTable(logsTableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) c.setBackground(row % 2 == 0 ? CARD : ROW_ALT);
                return c;
            }
        };
        logsTable.setBackground(CARD);
        logsTable.setForeground(TEXT);
        logsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        logsTable.setRowHeight(32);
        logsTable.setGridColor(BORDER);
        logsTable.setSelectionBackground(CYAN_DIM);
        logsTable.setSelectionForeground(TEXT);
        logsTable.setShowVerticalLines(false);
        logsTable.setShowHorizontalLines(true);
        logsTable.setIntercellSpacing(new Dimension(0, 0));
        logsTable.setFocusable(false);

        int[] logWidths = {40, 200, 140, 260, 160};
        for (int i = 0; i < logWidths.length; i++)
            logsTable.getColumnModel().getColumn(i).setPreferredWidth(logWidths[i]);

        JTableHeader logTableHeader = logsTable.getTableHeader();
        logTableHeader.setBackground(new Color(0x0E1020));
        logTableHeader.setForeground(MUTED);
        logTableHeader.setFont(new Font("Segoe UI", Font.BOLD, 11));
        logTableHeader.setPreferredSize(new Dimension(0, 38));
        logTableHeader.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        logTableHeader.setReorderingAllowed(false);
        logsTable.getColumnModel().getColumn(2).setCellRenderer(new ActionCellRenderer());

        JScrollPane logsScroll = new JScrollPane(logsTable);
        logsScroll.setBackground(CARD);
        logsScroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        logsScroll.getViewport().setBackground(CARD);
        logsScroll.setAlignmentX(LEFT_ALIGNMENT);
        logsScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel logsWrapper = new JPanel(new BorderLayout());
        logsWrapper.setOpaque(false);
        logsWrapper.setAlignmentX(LEFT_ALIGNMENT);
        logsWrapper.setPreferredSize(new Dimension(0, 240));
        logsWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        logsWrapper.add(logsScroll, BorderLayout.CENTER);
        content.add(logsWrapper);

        JScrollPane outerScroll = new JScrollPane(content);
        outerScroll.setBorder(null);
        outerScroll.setOpaque(false);
        outerScroll.getViewport().setOpaque(false);
        outerScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.add(outerScroll, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton toolbarBtn(String text, Color fg, Color bg, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Modern button styling with gradient
                Color fillColor = bg;
                if (getModel().isRollover()) {
                    fillColor = fg.brighter();
                } else if (getModel().isPressed()) {
                    fillColor = fg.darker();
                }
                
                GradientPaint gradient = new GradientPaint(0, 0, fillColor, 0, getHeight(), fillColor.darker());
                g2.setPaint(gradient);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Subtle border
                g2.setColor(fg);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(action);
        return btn;
    }

    private JPanel statCard(String title, String subtitle, JLabel valueLabel, Color accent, Color dimBg) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, dimBg, getWidth(), getHeight(), CARD);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setForeground(TEXT);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel subLbl = new JLabel(subtitle);
        subLbl.setForeground(MUTED);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        left.add(titleLbl);
        left.add(Box.createVerticalStrut(3));
        left.add(subLbl);
        card.add(left, BorderLayout.CENTER);

        valueLabel.setForeground(accent);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        valueLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        card.add(valueLabel, BorderLayout.EAST);
        return card;
    }

    // ── CHANGE PASSWORD ───────────────────────────────────────────────────────
    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Change Password", true);
        dialog.setResizable(false);
        dialog.setSize(650, 550);  // Even larger size to prevent button cutoff
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(CARD);
        mainPanel.setBorder(new EmptyBorder(32, 36, 32, 36));

        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);

        JLabel titleLbl = new JLabel("Change Password");
        titleLbl.setForeground(TEXT); titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLbl.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(titleLbl);
        formPanel.add(Box.createVerticalStrut(4));
        JLabel sub = new JLabel("Logged in as: " + currentEmail);
        sub.setForeground(MUTED); sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sub.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(sub);
        formPanel.add(Box.createVerticalStrut(20));

        JPasswordField currentPwField = makePassField(formPanel, "Current Password");
        formPanel.add(Box.createVerticalStrut(10));
        JPasswordField newPwField = makePassField(formPanel, "New Password (min 8 chars)");
        formPanel.add(Box.createVerticalStrut(10));
        JPasswordField confirmPwField = makePassField(formPanel, "Confirm New Password");
        formPanel.add(Box.createVerticalStrut(8));

        JLabel msgLabel = new JLabel(" ");
        msgLabel.setForeground(RED); msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        msgLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(msgLabel);

        // Button panel
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        btns.setOpaque(false);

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
                Color bgColor = getModel().isRollover() ? new Color(0x8B5CF6) : new Color(0x6D28D9);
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
            String current = new String(currentPwField.getPassword());
            String newPw   = new String(newPwField.getPassword());
            String confirm = new String(confirmPwField.getPassword());
            
            // Validation
            if (!newPw.equals(confirm)) {
                msgLabel.setForeground(RED); msgLabel.setText("New passwords do not match."); return;
            }
            
            if (newPw.length() < 8) {
                msgLabel.setForeground(RED); msgLabel.setText("Password must be at least 8 characters."); return;
            }
            
            boolean hasCapital = false;
            boolean hasSpecial = false;
            for (char c : newPw.toCharArray()) {
                if (Character.isUpperCase(c)) hasCapital = true;
                if (!Character.isLetterOrDigit(c)) hasSpecial = true;
            }
            
            if (!hasCapital) {
                msgLabel.setForeground(RED); msgLabel.setText("Password must contain at least 1 capital letter."); return;
            }
            
            if (!hasSpecial) {
                msgLabel.setForeground(RED); msgLabel.setText("Password must contain at least 1 special character."); return;
            }
            
            AuthResult result = authService.changePassword(currentEmail, current, newPw);
            if (result.isSuccess()) {
                msgLabel.setForeground(GREEN); msgLabel.setText("Password changed successfully!");
                javax.swing.Timer t = new javax.swing.Timer(1200, ev -> dialog.dispose());
                t.setRepeats(false); t.start();
            } else {
                msgLabel.setForeground(RED); msgLabel.setText(result.getMessage());
            }
        });

        btns.add(cancelBtn); btns.add(saveBtn);
        
        // Add content to center and buttons to south
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(btns, BorderLayout.SOUTH);
        
        dialog.add(mainPanel);
        dialog.setLocationRelativeTo(this);
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) {
                SwingUtilities.invokeLater(() -> currentPwField.requestFocusInWindow());
            }
        });
        dialog.setVisible(true);
    }

    private JPasswordField makePassField(JPanel parent, String labelText) {
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(TEXT); lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(lbl);
        parent.add(Box.createVerticalStrut(4));
        JPasswordField field = new JPasswordField();
        field.setBackground(new Color(0x0D1018)); field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            new EmptyBorder(8, 10, 8, 10)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(field);
        
        // Add Caps Lock indicator
        CapsLockIndicator capsIndicator = CapsLockIndicator.attachToPasswordField(field);
        capsIndicator.setAlignmentX(LEFT_ALIGNMENT);
        parent.add(capsIndicator);
        parent.add(Box.createVerticalStrut(8));
        
        return field;
    }

    // ── DATA ─────────────────────────────────────────────────────────────────
    private void refreshUserTable() {
        tableModel.setRowCount(0);
        int total = 0, admins = 0, staff = 0;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id, first_name, last_name, email, age, contact_info, role, created_at FROM users ORDER BY id")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("first_name") + " " + rs.getString("last_name");
                    String role = rs.getString("role");
                    java.sql.Timestamp created = rs.getTimestamp("created_at");
                    String createdStr = created != null ? PH_FMT.format(created) : "-";
                    tableModel.addRow(new Object[]{
                        rs.getInt("id"), name, rs.getString("email"),
                        rs.getInt("age"), rs.getString("contact_info"),
                        role, createdStr
                    });
                    total++;
                    if ("admin".equalsIgnoreCase(role)) admins++; else staff++;
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load users: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
        totalUsersLabel.setText(String.valueOf(total));
        totalAdminsLabel.setText(String.valueOf(admins));
        totalStaffLabel.setText(String.valueOf(staff));
        if (searchField != null) searchField.setText("");
    }

    private void filterTable() {
        String query = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id, first_name, last_name, email, age, contact_info, role, created_at FROM users ORDER BY id")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("first_name") + " " + rs.getString("last_name");
                    String email = rs.getString("email");
                    String role = rs.getString("role");
                    if (query.isEmpty() || name.toLowerCase().contains(query)
                            || email.toLowerCase().contains(query)
                            || (role != null && role.toLowerCase().contains(query))) {
                        tableModel.addRow(new Object[]{
                            rs.getInt("id"), name, email,
                            rs.getInt("age"), rs.getString("contact_info"),
                            role, rs.getTimestamp("created_at") != null ? PH_FMT.format(rs.getTimestamp("created_at")) : "-"
                        });
                    }
                }
            }
        } catch (SQLException ignored) {}
    }

    private void changeSelectedUserRole() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.",
                "No Selection", JOptionPane.WARNING_MESSAGE); return;
        }
        int userId = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        String currentRole = (String) tableModel.getValueAt(row, 5);
        String newRole = "admin".equalsIgnoreCase(currentRole) ? "staff" : "admin";
        int confirm = JOptionPane.showConfirmDialog(this,
            "Change \"" + name + "\" from  " + currentRole.toUpperCase() + "  →  " + newRole.toUpperCase() + "?",
            "Confirm Role Change", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET role = ? WHERE id = ?")) {
            ps.setString(1, newRole); ps.setInt(2, userId); ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Role updated to \"" + newRole + "\" successfully.",
                "Done", JOptionPane.INFORMATION_MESSAGE);
            refreshUserTable();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not update role: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedUser() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.",
                "No Selection", JOptionPane.WARNING_MESSAGE); return;
        }
        int userId = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete user \"" + name + "\"? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setInt(1, userId); ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "User deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            refreshUserTable();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not delete: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── LOGS DATA ─────────────────────────────────────────────────────────────
    private void refreshLogsTable() {
        refreshLogsTable("All Actions");
    }

    private static final java.text.SimpleDateFormat PH_FMT = new java.text.SimpleDateFormat("yyyy-MM-dd hh:mm:ss a") {{
        setTimeZone(java.util.TimeZone.getTimeZone("Asia/Manila"));
    }};

    private void refreshLogsTable(String filter) {
        if (logsTableModel == null) return;
        logsTableModel.setRowCount(0);
        String sql = "SELECT id, user_email, action, description, created_at FROM user_logs"
            + ("All Actions".equals(filter) ? "" : " WHERE action = ?")
            + " ORDER BY created_at DESC LIMIT 200";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!"All Actions".equals(filter)) ps.setString(1, filter);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Timestamp ts = rs.getTimestamp("created_at");
                    String formattedTime = ts != null ? PH_FMT.format(ts) + " (PHT)" : "-";
                    logsTableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("user_email"),
                        rs.getString("action"),
                        rs.getString("description"),
                        formattedTime
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load logs: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearAllLogs() {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM user_logs")) {
            ps.executeUpdate();
            refreshLogsTable();
            JOptionPane.showMessageDialog(this, "All logs cleared.", "Done", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not clear logs: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── ACTION BADGE RENDERER ─────────────────────────────────────────────────
    private static class ActionCellRenderer extends DefaultTableCellRenderer {
        private static final Color ROW_EVEN = new Color(0x1E1F3A);
        private static final Color ROW_ODD  = new Color(0x252642);

        @Override public Component getTableCellRendererComponent(
                JTable table, Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, focus, row, col);
            String action = value == null ? "" : value.toString();
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            switch (action) {
                case "LOGIN":
                    setForeground(sel ? Color.WHITE : GREEN); break;
                case "CHANGE_PASSWORD":
                    setForeground(sel ? Color.WHITE : GOLD); break;
                case "PASSWORD_RESET":
                    setForeground(sel ? Color.WHITE : CYAN); break;
                default:
                    setForeground(sel ? Color.WHITE : MUTED); break;
            }
            if (!sel) setBackground(row % 2 == 0 ? CARD : ROW_ALT);
            return this;
        }
    }

    // ── ROLE BADGE RENDERER ───────────────────────────────────────────────────
    private static class RoleCellRenderer extends DefaultTableCellRenderer {
        private static final Color ROW_EVEN = new Color(0x1E1F3A);
        private static final Color ROW_ODD  = new Color(0x252642);

        @Override public Component getTableCellRendererComponent(
                JTable table, Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, focus, row, col);
            String role = value == null ? "" : value.toString();
            setHorizontalAlignment(SwingConstants.CENTER);
            if ("admin".equalsIgnoreCase(role)) {
                setForeground(sel ? Color.WHITE : GOLD);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setText("⬤  admin");
            } else {
                setForeground(sel ? Color.WHITE : CYAN);
                setFont(new Font("Segoe UI", Font.PLAIN, 12));
                setText("⬤  staff");
            }
            if (!sel) setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
            return this;
        }
    }

    private void editSelectedUser() {
        int row = userTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a user from the table first.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get user data
        int userId = (int) tableModel.getValueAt(row, 0);
        String fullName = (String) tableModel.getValueAt(row, 1);
        String email = (String) tableModel.getValueAt(row, 2);
        int age = (int) tableModel.getValueAt(row, 3);
        String contact = (String) tableModel.getValueAt(row, 4);
        String role = (String) tableModel.getValueAt(row, 5);

        showEditUserDialog(userId, fullName, email, age, contact, role);
    }

    private void showEditUserDialog(int userId, String fullName, String email, int age, String contact, String role) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit User Information", true);
        dialog.setSize(700, 800);  // Increased size to prevent layout issues
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(true);  // Allow resizing in case of issues

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(CARD);
        mainPanel.setBorder(new EmptyBorder(32, 36, 32, 36));

        // Form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);

        // Title
        JLabel title = new JLabel("Edit User Information");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(title);
        formPanel.add(Box.createVerticalStrut(20));

        // User ID (read-only)
        JLabel userIdLabel = new JLabel("User ID: " + userId);
        userIdLabel.setForeground(TEXT);
        userIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userIdLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(userIdLabel);
        formPanel.add(Box.createVerticalStrut(10));
        
        // Full Name
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setForeground(TEXT);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(nameLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        JTextField nameField = UiFactory.textField();
        nameField.setText(fullName);
        nameField.setBackground(new Color(0x0D1018));
        nameField.setForeground(Color.WHITE);
        nameField.setCaretColor(Color.WHITE);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        nameField.setBorder(BorderFactory.createLineBorder(new Color(0x3A3456), 1));
        nameField.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(nameField);
        formPanel.add(Box.createVerticalStrut(15));

        // Email
        JLabel emailLabel = new JLabel("Email Address:");
        emailLabel.setForeground(TEXT);
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        emailLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(emailLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        JTextField emailField = UiFactory.textField();
        emailField.setText(email);
        emailField.setBackground(new Color(0x0D1018));
        emailField.setForeground(Color.WHITE);
        emailField.setCaretColor(Color.WHITE);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        emailField.setBorder(BorderFactory.createLineBorder(new Color(0x3A3456), 1));
        emailField.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(emailField);
        formPanel.add(Box.createVerticalStrut(15));

        // Age
        JLabel ageLabel = new JLabel("Age:");
        ageLabel.setForeground(TEXT);
        ageLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ageLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(ageLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        JTextField ageField = UiFactory.textField();
        ageField.setText(String.valueOf(age));
        ageField.setBackground(new Color(0x0D1018));
        ageField.setForeground(Color.WHITE);
        ageField.setCaretColor(Color.WHITE);
        ageField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        ageField.setBorder(BorderFactory.createLineBorder(new Color(0x3A3456), 1));
        ageField.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(ageField);
        formPanel.add(Box.createVerticalStrut(15));

        // Contact
        JLabel contactLabel = new JLabel("Contact Number:");
        contactLabel.setForeground(TEXT);
        contactLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        contactLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(contactLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        JTextField contactField = UiFactory.textField();
        contactField.setText(contact);
        contactField.setBackground(new Color(0x0D1018));
        contactField.setForeground(Color.WHITE);
        contactField.setCaretColor(Color.WHITE);
        contactField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        contactField.setBorder(BorderFactory.createLineBorder(new Color(0x3A3456), 1));
        contactField.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(contactField);
        formPanel.add(Box.createVerticalStrut(15));

        // Role
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setForeground(TEXT);
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(roleLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        String[] roles = {"admin", "staff"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        roleCombo.setSelectedItem(role != null ? role.toLowerCase() : "staff");
        roleCombo.setBackground(new Color(0x1C1840));
        roleCombo.setForeground(GOLD);
        roleCombo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        roleCombo.setOpaque(true);
        roleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        roleCombo.setPreferredSize(new Dimension(250, 40));
        roleCombo.setBorder(BorderFactory.createLineBorder(new Color(0x3A3456), 1));
        roleCombo.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(roleCombo);
        formPanel.add(Box.createVerticalStrut(20));

        // Password section
        formPanel.add(Box.createVerticalStrut(20));
        JLabel passwordTitle = new JLabel("Change Password (leave blank to keep current)");
        passwordTitle.setForeground(new Color(0x8FA3BF));
        passwordTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        passwordTitle.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(passwordTitle);
        formPanel.add(Box.createVerticalStrut(10));

        // New Password
        JLabel newPassLabel = new JLabel("New Password:");
        newPassLabel.setForeground(TEXT);
        newPassLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        newPassLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(newPassLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        JPasswordField newPassField = UiFactory.passwordField();
        newPassField.setBackground(new Color(0x0D1018));
        newPassField.setForeground(Color.WHITE);
        newPassField.setCaretColor(Color.WHITE);
        newPassField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        newPassField.setBorder(BorderFactory.createLineBorder(new Color(0x3A3456), 1));
        newPassField.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(newPassField);
        formPanel.add(Box.createVerticalStrut(15));

        // Confirm Password
        JLabel confirmPassLabel = new JLabel("Confirm New Password:");
        confirmPassLabel.setForeground(TEXT);
        confirmPassLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        confirmPassLabel.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(confirmPassLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        JPasswordField confirmPassField = UiFactory.passwordField();
        confirmPassField.setBackground(new Color(0x0D1018));
        confirmPassField.setForeground(Color.WHITE);
        confirmPassField.setCaretColor(Color.WHITE);
        confirmPassField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        confirmPassField.setBorder(BorderFactory.createLineBorder(new Color(0x3A3456), 1));
        confirmPassField.setAlignmentX(LEFT_ALIGNMENT);
        formPanel.add(confirmPassField);
        formPanel.add(Box.createVerticalStrut(20));

        // Add scroll pane to prevent layout issues
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonPanel.setOpaque(false);
        
        JButton cancelBtn = new JButton("Cancel") {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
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

        JButton saveBtn = new JButton("Save Changes") {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bgColor = getModel().isRollover() ? new Color(0x059669) : new Color(0x10B981);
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
            try {
                // Validate input
                String newEmail = emailField.getText().trim();
                String newName = nameField.getText().trim();
                String newAge = ageField.getText().trim();
                String newContact = contactField.getText().trim();
                String newRole = (String) roleCombo.getSelectedItem();
                String newPassword = new String(newPassField.getPassword());
                String confirmPassword = new String(confirmPassField.getPassword());

                if (newEmail.isEmpty() || newName.isEmpty() || newAge.isEmpty() || newContact.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "All fields except password are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!newPassword.isEmpty() && !newPassword.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(dialog, "New passwords do not match.", "Password Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!newPassword.isEmpty() && newPassword.length() < 8) {
                    JOptionPane.showMessageDialog(dialog, "Password must be at least 8 characters.", "Password Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update user in database
                try (Connection conn = Database.getConnection()) {
                    String sql = "UPDATE users SET first_name = ?, last_name = ?, email = ?, age = ?, contact_info = ?, role = ? WHERE id = ?";
                    
                    // Split full name into first and last name
                    String[] nameParts = newName.split(" ", 2);
                    String firstName = nameParts[0];
                    String lastName = nameParts.length > 1 ? nameParts[1] : "";
                    
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, firstName);
                        ps.setString(2, lastName);
                        ps.setString(3, newEmail);
                        ps.setInt(4, Integer.parseInt(newAge));
                        ps.setString(5, newContact);
                        ps.setString(6, newRole);
                        ps.setInt(7, userId);
                        ps.executeUpdate();
                    }

                    // Update password if provided
                    if (!newPassword.isEmpty()) {
                        String passwordSql = "UPDATE users SET password_hash = ? WHERE id = ?";
                        try (PreparedStatement ps = conn.prepareStatement(passwordSql)) {
                            ps.setString(1, PasswordHasher.hash(newPassword));
                            ps.setInt(2, userId);
                            ps.executeUpdate();
                        }
                    }

                    JOptionPane.showMessageDialog(dialog, "User information updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshUserTable();
                    dialog.dispose();

                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error updating user: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid age.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        dialog.add(mainPanel);
        dialog.setVisible(true);
    }
}