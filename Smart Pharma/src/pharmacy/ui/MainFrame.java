package pharmacy.ui;

import pharmacy.model.User;
import pharmacy.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Main application window with sidebar navigation and content panels.
 */
public class MainFrame extends JFrame {

    private final User currentUser;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    private JButton activeButton;

    // Panel names
    public static final String PANEL_DASHBOARD = "DASHBOARD";
    public static final String PANEL_INVENTORY  = "INVENTORY";
    public static final String PANEL_BILLING    = "BILLING";
    public static final String PANEL_HISTORY    = "HISTORY";

    // Sub-panels (created lazily)
    private DashboardPanel dashboardPanel;
    private InventoryPanel inventoryPanel;
    private BillingPanel   billingPanel;
    private SalesHistoryPanel historyPanel;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("Pharmacy Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BODY_BG);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildTopbar(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);

        setContentPane(root);

        // Show dashboard first
        showPanel(PANEL_DASHBOARD);
    }

    // ─── Sidebar ─────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Logo section
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(new Color(10, 15, 30));
        logoPanel.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 70));
        logoPanel.setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH, 70));
        logoPanel.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel logo = new JLabel("City Pharmacy");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logo.setForeground(Color.WHITE);
        logoPanel.add(logo, BorderLayout.CENTER);
        sidebar.add(logoPanel);

        // Nav section label
        sidebar.add(navSectionLabel("NAVIGATION"));

        // Nav items
        JButton dashBtn = createNavButton("  Dashboard",   PANEL_DASHBOARD);
        JButton invBtn  = createNavButton("  Inventory",    PANEL_INVENTORY);
        JButton billBtn = createNavButton("  Billing / POS", PANEL_BILLING);
        JButton histBtn = createNavButton("  Sales History", PANEL_HISTORY);

        sidebar.add(dashBtn);
        sidebar.add(invBtn);
        sidebar.add(billBtn);
        sidebar.add(histBtn);

        sidebar.add(Box.createVerticalGlue());

        // User info at bottom
        JPanel userPanel = new JPanel(new BorderLayout());
        userPanel.setBackground(new Color(20, 30, 50));
        userPanel.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 64));
        userPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel nameLabel = new JLabel(currentUser.getFullName());
        nameLabel.setFont(UITheme.FONT_SIDEBAR_BOLD);
        nameLabel.setForeground(Color.WHITE);

        JLabel roleLabel = new JLabel(currentUser.getRole());
        roleLabel.setFont(UITheme.FONT_SMALL);
        roleLabel.setForeground(new Color(148, 163, 184));

        JPanel nameBox = new JPanel(new GridLayout(2, 1, 0, 2));
        nameBox.setOpaque(false);
        nameBox.add(nameLabel);
        nameBox.add(roleLabel);
        userPanel.add(nameBox, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("<");
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 16));
        logoutBtn.setForeground(new Color(148, 163, 184));
        logoutBtn.setOpaque(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setToolTipText("Logout");
        logoutBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            }
        });
        userPanel.add(logoutBtn, BorderLayout.EAST);
        sidebar.add(userPanel);

        activeButton = dashBtn;
        return sidebar;
    }

    private JLabel navSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(new Color(71, 85, 105));
        label.setBorder(new EmptyBorder(20, 20, 6, 20));
        label.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 36));
        return label;
    }

    private JButton createNavButton(String text, String panelName) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg;
                if (this == activeButton) {
                    bg = UITheme.SIDEBAR_ACTIVE;
                } else if (getModel().isRollover()) {
                    bg = UITheme.SIDEBAR_HOVER;
                } else {
                    bg = UITheme.SIDEBAR_BG;
                }
                g2.setColor(bg);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Active indicator bar
                if (this == activeButton) {
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(getWidth() - 4, 8, 4, getHeight() - 16, 4, 4);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_SIDEBAR);
        btn.setForeground(Color.WHITE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(UITheme.SIDEBAR_WIDTH, 44));
        btn.setPreferredSize(new Dimension(UITheme.SIDEBAR_WIDTH, 44));
        btn.setBorder(new EmptyBorder(0, 20, 0, 20));

        btn.addActionListener(e -> {
            activeButton = btn;
            showPanel(panelName);
            btn.getParent().repaint();
        });
        return btn;
    }

    // ─── Top bar ─────────────────────────────────────────────────────────────

    private JPanel buildTopbar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(new Dimension(0, UITheme.TOPBAR_HEIGHT));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
            new EmptyBorder(0, 24, 0, 24)
        ));

        JLabel dateLabel = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d yyyy")));
        dateLabel.setFont(UITheme.FONT_SMALL);
        dateLabel.setForeground(UITheme.TEXT_SECONDARY);
        bar.add(dateLabel, BorderLayout.EAST);

        JLabel welcome = new JLabel("Welcome, " + currentUser.getFullName());
        welcome.setFont(UITheme.FONT_SUBHEADING);
        welcome.setForeground(UITheme.TEXT_PRIMARY);
        bar.add(welcome, BorderLayout.WEST);

        return bar;
    }

    // ─── Content area ─────────────────────────────────────────────────────────

    private JPanel buildContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(UITheme.BODY_BG);

        dashboardPanel = new DashboardPanel(currentUser, this);
        inventoryPanel = new InventoryPanel(currentUser);
        billingPanel   = new BillingPanel(currentUser);
        historyPanel   = new SalesHistoryPanel();

        contentPanel.add(dashboardPanel, PANEL_DASHBOARD);
        contentPanel.add(inventoryPanel, PANEL_INVENTORY);
        contentPanel.add(billingPanel,   PANEL_BILLING);
        contentPanel.add(historyPanel,   PANEL_HISTORY);

        return contentPanel;
    }

    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
        // Refresh data on switch
        switch (name) {
            case PANEL_DASHBOARD -> dashboardPanel.refresh();
            case PANEL_INVENTORY -> inventoryPanel.refresh();
            case PANEL_HISTORY   -> historyPanel.refresh();
        }
    }

    public User getCurrentUser() { return currentUser; }
}
