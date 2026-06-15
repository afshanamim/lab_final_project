package pharmacy.ui;

import pharmacy.dao.BillDAO;
import pharmacy.model.Bill;
import pharmacy.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Sales history and reporting panel.
 */
public class SalesHistoryPanel extends JPanel {

    private final BillDAO billDAO = new BillDAO();

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField fromDateField;
    private JTextField toDateField;
    private JLabel totalRevenueLabel;
    private JLabel totalBillsLabel;

    private static final String[] COLS = {
        "Bill No.", "Customer", "Phone", "Subtotal", "Discount %",
        "Total", "Payment", "Sold By", "Date & Time"
    };

    public SalesHistoryPanel() {
        setBackground(UITheme.BODY_BG);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header
        JLabel title = new JLabel("Sales History & Reports");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        wrapper.add(title, BorderLayout.NORTH);

        // Summary cards
        JPanel summaryRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        summaryRow.setOpaque(false);

        totalBillsLabel   = new JLabel("0");
        totalRevenueLabel = new JLabel("$0.00");

        summaryRow.add(buildMiniCard("Total Bills", totalBillsLabel, UITheme.PRIMARY));
        summaryRow.add(buildMiniCard("Total Revenue", totalRevenueLabel, UITheme.ACCENT));

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);

        filterBar.add(makeLabel("From:"));
        fromDateField = UITheme.createTextField();
        fromDateField.setPreferredSize(new Dimension(120, 34));
        fromDateField.setText(LocalDate.now().withDayOfMonth(1).toString());
        filterBar.add(fromDateField);

        filterBar.add(makeLabel("To:"));
        toDateField = UITheme.createTextField();
        toDateField.setPreferredSize(new Dimension(120, 34));
        toDateField.setText(LocalDate.now().toString());
        filterBar.add(toDateField);

        JButton filterBtn = UITheme.createButton(" Filter", UITheme.PRIMARY, Color.WHITE);
        filterBtn.addActionListener(e -> loadFiltered());
        filterBar.add(filterBtn);

        JButton allBtn = UITheme.createButton("Show All", UITheme.BODY_BG, UITheme.TEXT_SECONDARY);
        allBtn.addActionListener(e -> loadAll());
        filterBar.add(allBtn);

        JButton todayBtn = UITheme.createButton("Today", UITheme.WARNING, Color.WHITE);
        todayBtn.addActionListener(e -> {
            String today = LocalDate.now().toString();
            fromDateField.setText(today);
            toDateField.setText(today);
            loadFiltered();
        });
        filterBar.add(todayBtn);

        JPanel controlBar = new JPanel(new BorderLayout(0, 8));
        controlBar.setOpaque(false);
        controlBar.add(summaryRow, BorderLayout.NORTH);
        controlBar.add(filterBar, BorderLayout.SOUTH);
        wrapper.add(controlBar, BorderLayout.CENTER);

        // Table
        tableModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        // Double-click to view items
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) viewBillItems();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(scroll, BorderLayout.CENTER);

        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableActions.setOpaque(false);
        JButton viewItemsBtn = UITheme.createButton(" View Items", UITheme.PRIMARY, Color.WHITE);
        viewItemsBtn.addActionListener(e -> viewBillItems());
        tableActions.add(viewItemsBtn);
        tableActions.add(new JLabel("  (Double-click a row to view bill items)"));
        bottom.add(tableActions, BorderLayout.SOUTH);

        wrapper.add(bottom, BorderLayout.SOUTH);

        add(wrapper);
        loadAll();
    }

    private JPanel buildMiniCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 20, 14, 20));
        card.setPreferredSize(new Dimension(180, 70));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(color);
        card.add(valueLabel);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        card.add(lbl);
        return card;
    }

    private void styleTable(JTable t) {
        t.setRowHeight(38);
        t.setFont(UITheme.FONT_BODY);
        t.setGridColor(UITheme.BORDER);
        t.setShowVerticalLines(false);
        t.setSelectionBackground(UITheme.PRIMARY_LIGHT);
        t.setSelectionForeground(UITheme.TEXT_PRIMARY);
        JTableHeader h = t.getTableHeader();
        h.setFont(UITheme.FONT_BOLD);
        h.setBackground(UITheme.TABLE_HEADER);
        h.setForeground(UITheme.TEXT_SECONDARY);
        h.setPreferredSize(new Dimension(0, 42));

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object v, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, v, sel, focus, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.TABLE_STRIPE);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }

    private void loadAll() {
        List<Bill> bills = billDAO.getAllBills();
        populateTable(bills);
    }

    private void loadFiltered() {
        String from = fromDateField.getText().trim();
        String to   = toDateField.getText().trim();
        if (from.isEmpty() || to.isEmpty()) { loadAll(); return; }
        List<Bill> bills = billDAO.getBillsByDateRange(from, to);
        populateTable(bills);
    }

    private void populateTable(List<Bill> bills) {
        tableModel.setRowCount(0);
        BigDecimal totalRev = BigDecimal.ZERO;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Bill b : bills) {
            String dt = b.getCreatedAt() != null ? b.getCreatedAt().toLocalDateTime().format(fmt) : "";
            tableModel.addRow(new Object[]{
                b.getBillNumber(), b.getCustomerName(), b.getCustomerPhone(),
                "$" + b.getSubtotal().setScale(2, RoundingMode.HALF_UP),
                b.getDiscount() + "%",
                "$" + b.getTotalAmount().setScale(2, RoundingMode.HALF_UP),
                b.getPaymentMethod(), b.getSoldByName(), dt
            });
            totalRev = totalRev.add(b.getTotalAmount());
        }

        totalBillsLabel.setText(String.valueOf(bills.size()));
        totalRevenueLabel.setText("$" + totalRev.setScale(2, RoundingMode.HALF_UP));
    }

    private void viewBillItems() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a bill to view its items."); return; }
        String billNo = (String) tableModel.getValueAt(row, 0);

        // Find the bill ID — need to reload
        List<Bill> allBills = billDAO.getAllBills();
        Bill selected = allBills.stream().filter(b -> b.getBillNumber().equals(billNo)).findFirst().orElse(null);
        if (selected == null) return;

        List<Bill.BillItem> items = billDAO.getBillItems(selected.getId());

        String[] cols = {"Medicine", "Qty", "Unit Price", "Total"};
        DefaultTableModel m = new DefaultTableModel(cols, 0);
        for (Bill.BillItem item : items) {
            m.addRow(new Object[]{
                item.getMedicineName(), item.getQuantity(),
                "$" + item.getUnitPrice().setScale(2, RoundingMode.HALF_UP),
                "$" + item.getTotalPrice().setScale(2, RoundingMode.HALF_UP)
            });
        }

        JTable t = new JTable(m);
        t.setRowHeight(34);
        t.setFont(UITheme.FONT_BODY);
        JScrollPane scroll = new JScrollPane(t);
        scroll.setPreferredSize(new Dimension(480, 250));

        JOptionPane.showMessageDialog(this, scroll,
            "Items for Bill: " + billNo, JOptionPane.PLAIN_MESSAGE);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BODY);
        l.setForeground(UITheme.TEXT_SECONDARY);
        return l;
    }

    public void refresh() { loadAll(); }
}
