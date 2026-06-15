package pharmacy.ui;

import pharmacy.dao.BillDAO;
import pharmacy.dao.MedicineDAO;
import pharmacy.model.Medicine;
import pharmacy.model.User;
import pharmacy.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Dashboard panel showing key metrics and real-time alerts.
 */
public class DashboardPanel extends JPanel {

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final BillDAO billDAO = new BillDAO();
    private final User currentUser;
    private final MainFrame mainFrame;

    // Stat labels
    private JLabel totalMedLabel, lowStockLabel, todayBillsLabel, todayRevenueLabel;
    private JPanel alertsContainer;

    public DashboardPanel(User user, MainFrame frame) {
        this.currentUser = user;
        this.mainFrame = frame;
        setBackground(UITheme.BODY_BG);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel content = new JPanel(new BorderLayout(0, 0));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Page header
        JLabel header = new JLabel("Dashboard Overview");
        header.setFont(UITheme.FONT_TITLE);
        header.setForeground(UITheme.TEXT_PRIMARY);
        content.add(header, BorderLayout.NORTH);

        // Main body: stats + alerts
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 0, 0, 0));

        body.add(buildStatsAndAlerts(), BorderLayout.CENTER);

        content.add(body, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildStatsAndAlerts() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        // Stats grid
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        totalMedLabel  = new JLabel("0");
        lowStockLabel  = new JLabel("0");
        todayBillsLabel = new JLabel("0");
        todayRevenueLabel = new JLabel("$0.00");

        statsGrid.add(buildStatCard("Total Medicines", totalMedLabel, "#", UITheme.PRIMARY, UITheme.PRIMARY_LIGHT));
        statsGrid.add(buildStatCard("Low Stock Alerts", lowStockLabel, "!", UITheme.WARNING, UITheme.WARNING_LIGHT));
        statsGrid.add(buildStatCard("Bills Today", todayBillsLabel, "$", UITheme.ACCENT, new Color(209, 250, 229)));
        statsGrid.add(buildStatCard("Revenue Today", todayRevenueLabel, "$", UITheme.DANGER, UITheme.DANGER_LIGHT));

        panel.add(statsGrid, BorderLayout.NORTH);

        // Alerts section
        JPanel alertsSection = new JPanel(new BorderLayout(0, 12));
        alertsSection.setOpaque(false);

        JLabel alertsTitle = new JLabel("Real-Time Alerts");
        alertsTitle.setFont(UITheme.FONT_HEADING);
        alertsTitle.setForeground(UITheme.TEXT_PRIMARY);
        alertsSection.add(alertsTitle, BorderLayout.NORTH);

        alertsContainer = new JPanel();
        alertsContainer.setLayout(new BoxLayout(alertsContainer, BoxLayout.Y_AXIS));
        alertsContainer.setOpaque(false);

        JScrollPane alertsScroll = new JScrollPane(alertsContainer);
        alertsScroll.setBorder(BorderFactory.createEmptyBorder());
        alertsScroll.setBackground(UITheme.BODY_BG);
        alertsScroll.getViewport().setBackground(UITheme.BODY_BG);
        alertsSection.add(alertsScroll, BorderLayout.CENTER);

        panel.add(alertsSection, BorderLayout.CENTER);

        // Quick action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);

        JButton goInventory = UITheme.createButton("Manage Inventory", UITheme.PRIMARY, Color.WHITE);
        goInventory.addActionListener(e -> mainFrame.showPanel(MainFrame.PANEL_INVENTORY));
        actions.add(goInventory);

        JButton goBilling = UITheme.createButton("New Sale", UITheme.ACCENT, Color.WHITE);
        goBilling.addActionListener(e -> mainFrame.showPanel(MainFrame.PANEL_BILLING));
        actions.add(goBilling);

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStatCard(String title, JLabel valueLabel, String icon, Color iconColor, Color bgColor) {
        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Left: icon circle
        JPanel iconCircle = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(52, 52));
        iconCircle.setLayout(new GridBagLayout());
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconCircle.add(iconLabel);

        card.add(iconCircle, BorderLayout.WEST);

        // Right: value + title
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(iconColor);
        textPanel.add(valueLabel);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_SMALL);
        titleLabel.setForeground(UITheme.TEXT_SECONDARY);
        textPanel.add(titleLabel);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildAlertRow(String icon, String text, Color bg, Color textColor) {
        JPanel row = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
        };
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(10, 16, 10, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        row.add(iconLbl, BorderLayout.WEST);

        JLabel textLbl = new JLabel(text);
        textLbl.setFont(UITheme.FONT_BODY);
        textLbl.setForeground(textColor);
        row.add(textLbl, BorderLayout.CENTER);

        return row;
    }

    public void refresh() {
        // Update stat cards
        int totalMeds = medicineDAO.getTotalCount();
        List<Medicine> lowStock = medicineDAO.getLowStockMedicines();
        int todayBills = billDAO.getTodayBillCount();
        BigDecimal todayRevenue = billDAO.getTodayRevenue();

        totalMedLabel.setText(String.valueOf(totalMeds));
        lowStockLabel.setText(String.valueOf(lowStock.size()));
        todayBillsLabel.setText(String.valueOf(todayBills));
        todayRevenueLabel.setText("$" + String.format("%.2f", todayRevenue));

        // Update alerts
        alertsContainer.removeAll();
        alertsContainer.add(Box.createVerticalStrut(4));

        List<Medicine> expiring = medicineDAO.getExpiringMedicines();

        if (lowStock.isEmpty() && expiring.isEmpty()) {
            JPanel ok = buildAlertRow("OK", "All stock levels are healthy and no medicines are near expiry.", new Color(209, 250, 229), new Color(6, 78, 59));
            alertsContainer.add(ok);
            alertsContainer.add(Box.createVerticalStrut(8));
        }

        for (Medicine m : lowStock) {
            String msg = String.format("LOW STOCK: %s (Batch: %s) — Only %d units remaining", m.getName(), m.getBatchNumber(), m.getQuantity());
            JPanel row = buildAlertRow("!", msg, UITheme.WARNING_LIGHT, new Color(92, 52, 12));
            alertsContainer.add(row);
            alertsContainer.add(Box.createVerticalStrut(8));
        }

        for (Medicine m : expiring) {
            String msg = String.format("NEAR EXPIRY: %s (Batch: %s) — Expires %s", m.getName(), m.getBatchNumber(), m.getExpiryDate());
            JPanel row = buildAlertRow("X", msg, UITheme.DANGER_LIGHT, new Color(127, 29, 29));
            alertsContainer.add(row);
            alertsContainer.add(Box.createVerticalStrut(8));
        }

        alertsContainer.revalidate();
        alertsContainer.repaint();
    }
}
