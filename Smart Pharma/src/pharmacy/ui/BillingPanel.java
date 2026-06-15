package pharmacy.ui;

import pharmacy.dao.BillDAO;
import pharmacy.dao.MedicineDAO;
import pharmacy.model.Bill;
import pharmacy.model.Bill.BillItem;
import pharmacy.model.Medicine;
import pharmacy.model.User;
import pharmacy.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Point-of-Sale (POS) billing panel.
 */
public class BillingPanel extends JPanel {

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final BillDAO billDAO = new BillDAO();
    private final User currentUser;

    // Cart state
    private final List<BillItem> cartItems = new ArrayList<>();

    // Search / select
    private JTextField medSearchField;
    private JComboBox<String> medCombo;
    private List<Medicine> foundMedicines = new ArrayList<>();
    private JTextField qtyField;

    // Customer
    private JTextField custNameField;
    private JTextField custPhoneField;

    // Cart table
    private DefaultTableModel cartModel;
    private JTable cartTable;

    // Totals
    private JLabel subtotalLabel, discountAmtLabel, totalLabel;
    private JTextField discountField;
    private JComboBox<String> paymentCombo;

    public BillingPanel(User user) {
        this.currentUser = user;
        setBackground(UITheme.BODY_BG);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel wrapper = new JPanel(new BorderLayout(16, 0));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Title
        JLabel title = new JLabel("Billing / Point of Sale");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.WEST);

        JButton newSaleBtn = UITheme.createButton("New Sale", UITheme.WARNING, Color.WHITE);
        newSaleBtn.addActionListener(e -> clearAll());
        top.add(newSaleBtn, BorderLayout.EAST);
        wrapper.add(top, BorderLayout.NORTH);

        // Left: item selector + cart
        JPanel left = new JPanel(new BorderLayout(0, 16));
        left.setOpaque(false);
        left.add(buildItemSelector(), BorderLayout.NORTH);
        left.add(buildCart(), BorderLayout.CENTER);
        wrapper.add(left, BorderLayout.CENTER);

        // Right: customer + totals + checkout
        JPanel right = new JPanel(new BorderLayout(0, 16));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(280, 0));
        right.add(buildCustomerPanel(), BorderLayout.NORTH);
        right.add(buildTotalsPanel(), BorderLayout.CENTER);
        wrapper.add(right, BorderLayout.EAST);

        add(wrapper);
    }

    // ── Item selector panel ─────────────────────────────────────────────────
    private JPanel buildItemSelector() {
        JPanel card = buildCard("Add Item to Cart");
        card.setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        // Search
        gc.gridy = 0; gc.gridx = 0; gc.weightx = 0;
        card.add(makeLabel("Search Medicine:"), gc);
        gc.gridx = 1; gc.weightx = 1.0;
        medSearchField = UITheme.createTextField();
        medSearchField.setToolTipText("Type name or batch to search");
        card.add(medSearchField, gc);
        gc.gridx = 2; gc.weightx = 0;
        JButton searchBtn = UITheme.createButton("Search", UITheme.PRIMARY, Color.WHITE);
        searchBtn.setPreferredSize(new Dimension(90, 34));
        card.add(searchBtn, gc);

        // Dropdown of results
        gc.gridy = 1; gc.gridx = 0; gc.weightx = 0;
        card.add(makeLabel("Select:"), gc);
        gc.gridx = 1; gc.gridwidth = 2; gc.weightx = 1.0;
        medCombo = new JComboBox<>();
        medCombo.setFont(UITheme.FONT_BODY);
        card.add(medCombo, gc);
        gc.gridwidth = 1;

        // Qty
        gc.gridy = 2; gc.gridx = 0; gc.weightx = 0;
        card.add(makeLabel("Quantity:"), gc);
        gc.gridx = 1; gc.weightx = 0.5;
        qtyField = UITheme.createTextField();
        qtyField.setText("1");
        card.add(qtyField, gc);
        gc.gridx = 2; gc.weightx = 0.5;
        JButton addToCartBtn = UITheme.createButton("+ Add", UITheme.ACCENT, Color.WHITE);
        addToCartBtn.setPreferredSize(new Dimension(90, 34));
        card.add(addToCartBtn, gc);

        searchBtn.addActionListener(e -> searchMedicines());
        medSearchField.addActionListener(e -> searchMedicines());
        addToCartBtn.addActionListener(e -> addToCart());

        return card;
    }

    private void searchMedicines() {
        String kw = medSearchField.getText().trim();
        if (kw.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter a search keyword."); return; }
        foundMedicines = medicineDAO.searchMedicines(kw);
        medCombo.removeAllItems();
        if (foundMedicines.isEmpty()) {
            medCombo.addItem("-- No results found --");
        } else {
            for (Medicine m : foundMedicines) {
                medCombo.addItem(m.getName() + " | Batch: " + m.getBatchNumber() + " | $" + m.getPrice() + " | Stock: " + m.getQuantity());
            }
        }
    }

    private void addToCart() {
        if (foundMedicines.isEmpty() || medCombo.getSelectedIndex() < 0 || medCombo.getSelectedIndex() >= foundMedicines.size()) {
            JOptionPane.showMessageDialog(this, "Please search and select a medicine first."); return;
        }
        int qty;
        try { qty = Integer.parseInt(qtyField.getText().trim()); if (qty <= 0) throw new NumberFormatException(); }
        catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Enter a valid quantity (> 0)."); return; }

        Medicine m = foundMedicines.get(medCombo.getSelectedIndex());
        if (qty > m.getQuantity()) {
            JOptionPane.showMessageDialog(this, "Insufficient stock! Available: " + m.getQuantity(), "Stock Error", JOptionPane.WARNING_MESSAGE); return;
        }
        if (m.isExpired()) {
            JOptionPane.showMessageDialog(this, "Cannot sell expired medicine!", "Expired", JOptionPane.WARNING_MESSAGE); return;
        }

        // Check if already in cart
        for (BillItem item : cartItems) {
            if (item.getMedicineId() == m.getId()) {
                item.setQuantity(item.getQuantity() + qty);
                item.setTotalPrice(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                refreshCart();
                return;
            }
        }

        BillItem item = new BillItem(m.getId(), m.getName(), qty, m.getPrice());
        cartItems.add(item);
        refreshCart();
    }

    // ── Cart table ──────────────────────────────────────────────────────────
    private JPanel buildCart() {
        JPanel card = buildCard("Shopping Cart");
        card.setLayout(new BorderLayout(0, 8));

        String[] cols = {"Medicine", "Unit Price", "Qty", "Total"};
        cartModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        cartTable.setRowHeight(38);
        cartTable.setFont(UITheme.FONT_BODY);
        cartTable.setGridColor(UITheme.BORDER);
        cartTable.setSelectionBackground(UITheme.PRIMARY_LIGHT);
        cartTable.setShowVerticalLines(false);
        JTableHeader h = cartTable.getTableHeader();
        h.setFont(UITheme.FONT_BOLD);
        h.setBackground(UITheme.TABLE_HEADER);
        h.setForeground(UITheme.TEXT_SECONDARY);

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));
        card.add(scroll, BorderLayout.CENTER);

        JButton removeBtn = UITheme.createButton(" Remove Item", UITheme.DANGER, Color.WHITE);
        removeBtn.addActionListener(e -> {
            int row = cartTable.getSelectedRow();
            if (row >= 0) { cartItems.remove(row); refreshCart(); }
            else JOptionPane.showMessageDialog(this, "Select an item to remove.");
        });
        card.add(removeBtn, BorderLayout.SOUTH);

        return card;
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        BigDecimal sub = BigDecimal.ZERO;
        for (BillItem item : cartItems) {
            cartModel.addRow(new Object[]{
                item.getMedicineName(),
                "$" + item.getUnitPrice(),
                item.getQuantity(),
                "$" + item.getTotalPrice().setScale(2, RoundingMode.HALF_UP)
            });
            sub = sub.add(item.getTotalPrice());
        }
        subtotalLabel.setText("$" + sub.setScale(2, RoundingMode.HALF_UP));
        recalcTotal(sub);
    }

    private void recalcTotal(BigDecimal sub) {
        try {
            BigDecimal discPct = new BigDecimal(discountField.getText().trim().isEmpty() ? "0" : discountField.getText().trim());
            BigDecimal discAmt = sub.multiply(discPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal total   = sub.subtract(discAmt);
            discountAmtLabel.setText("-$" + discAmt);
            totalLabel.setText("$" + total.setScale(2, RoundingMode.HALF_UP));
        } catch (Exception e) {
            totalLabel.setText("$" + sub.setScale(2, RoundingMode.HALF_UP));
        }
    }

    // ── Customer panel ──────────────────────────────────────────────────────
    private JPanel buildCustomerPanel() {
        JPanel card = buildCard("Customer Details");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 6, 5, 6); gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridy = 0; gc.gridx = 0; gc.weightx = 0.4; card.add(makeLabel("Name:"), gc);
        gc.gridx = 1; gc.weightx = 0.6;
        custNameField = UITheme.createTextField(); custNameField.setText("Walk-in");
        card.add(custNameField, gc);

        gc.gridy = 1; gc.gridx = 0; gc.weightx = 0.4; card.add(makeLabel("Phone:"), gc);
        gc.gridx = 1; gc.weightx = 0.6;
        custPhoneField = UITheme.createTextField();
        card.add(custPhoneField, gc);

        return card;
    }

    // ── Totals panel ────────────────────────────────────────────────────────
    private JPanel buildTotalsPanel() {
        JPanel card = buildCard("Order Summary");
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6); gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1.0;

        subtotalLabel   = totalValueLabel("$0.00");
        discountAmtLabel = totalValueLabel("-$0.00");
        totalLabel      = totalValueLabel("$0.00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalLabel.setForeground(UITheme.PRIMARY);

        addSummaryRow(card, gc, 0, "Subtotal:", subtotalLabel);

        // Discount field
        gc.gridy = 1; gc.gridx = 0; gc.weightx = 0.5; card.add(makeLabel("Discount (%):"), gc);
        gc.gridx = 1; gc.weightx = 0.5;
        discountField = UITheme.createTextField(); discountField.setText("0");
        discountField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                BigDecimal sub = BigDecimal.ZERO;
                for (BillItem i : cartItems) sub = sub.add(i.getTotalPrice());
                recalcTotal(sub);
            }
        });
        card.add(discountField, gc);

        addSummaryRow(card, gc, 2, "Discount Amt:", discountAmtLabel);

        // Separator
        gc.gridy = 3; gc.gridx = 0; gc.gridwidth = 2;
        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER);
        card.add(sep, gc);
        gc.gridwidth = 1;

        addSummaryRow(card, gc, 4, "TOTAL:", totalLabel);

        // Payment
        gc.gridy = 5; gc.gridx = 0; gc.weightx = 0.5; card.add(makeLabel("Payment:"), gc);
        gc.gridx = 1; gc.weightx = 0.5;
        paymentCombo = new JComboBox<>(new String[]{"CASH", "CARD", "UPI"});
        paymentCombo.setFont(UITheme.FONT_BODY);
        card.add(paymentCombo, gc);

        // Checkout button
        gc.gridy = 6; gc.gridx = 0; gc.gridwidth = 2; gc.insets = new Insets(16, 6, 6, 6);
        JButton checkoutBtn = UITheme.createButton(" Checkout & Print Bill", UITheme.ACCENT, Color.WHITE);
        checkoutBtn.setPreferredSize(new Dimension(0, 44));
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkoutBtn.addActionListener(e -> checkout());
        card.add(checkoutBtn, gc);

        return card;
    }

    private void addSummaryRow(JPanel p, GridBagConstraints gc, int row, String lbl, JLabel val) {
        gc.gridy = row; gc.gridx = 0; gc.weightx = 0.5; p.add(makeLabel(lbl), gc);
        gc.gridx = 1; gc.weightx = 0.5; p.add(val, gc);
    }

    private JLabel totalValueLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.RIGHT);
        l.setFont(UITheme.FONT_HEADING);
        l.setForeground(UITheme.TEXT_PRIMARY);
        return l;
    }

    private void checkout() {
        if (cartItems.isEmpty()) { JOptionPane.showMessageDialog(this, "Cart is empty. Add items before checkout."); return; }

        // Build bill
        BigDecimal sub = BigDecimal.ZERO;
        for (BillItem i : cartItems) sub = sub.add(i.getTotalPrice());
        BigDecimal discPct = BigDecimal.ZERO;
        try { discPct = new BigDecimal(discountField.getText().trim()); } catch (Exception ignored) {}
        BigDecimal discAmt = sub.multiply(discPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal total = sub.subtract(discAmt);

        Bill bill = new Bill();
        bill.setBillNumber(billDAO.generateBillNumber());
        bill.setCustomerName(custNameField.getText().trim().isEmpty() ? "Walk-in" : custNameField.getText().trim());
        bill.setCustomerPhone(custPhoneField.getText().trim());
        bill.setSubtotal(sub);
        bill.setDiscount(discPct);
        bill.setTotalAmount(total);
        bill.setPaymentMethod((String) paymentCombo.getSelectedItem());
        bill.setSoldBy(currentUser.getId());
        bill.setItems(new ArrayList<>(cartItems));

        // Deduct stock first
        boolean stockOk = true;
        for (BillItem item : cartItems) {
            if (!medicineDAO.deductStock(item.getMedicineId(), item.getQuantity())) {
                stockOk = false;
                JOptionPane.showMessageDialog(this, "Stock deduction failed for: " + item.getMedicineName(), "Error", JOptionPane.ERROR_MESSAGE);
                break;
            }
        }

        if (!stockOk) return;

        if (billDAO.saveBill(bill)) {
            printReceiptDialog(bill, discAmt);
            clearAll();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save bill. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void printReceiptDialog(Bill bill, BigDecimal discAmt) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════╗\n");
        sb.append("║          CITY PHARMACY RECEIPT        ║\n");
        sb.append("╚══════════════════════════════════════╝\n\n");
        sb.append(String.format("  Bill No : %s%n", bill.getBillNumber()));
        sb.append(String.format("  Customer: %s%n", bill.getCustomerName()));
        sb.append(String.format("  Phone   : %s%n", bill.getCustomerPhone().isEmpty() ? "N/A" : bill.getCustomerPhone()));
        sb.append(String.format("  Cashier : %s%n", currentUser.getFullName()));
        sb.append(String.format("  Payment : %s%n", bill.getPaymentMethod()));
        sb.append("\n  ────────────────────────────────────\n");
        sb.append(String.format("  %-22s %5s %8s%n", "ITEM", "QTY", "TOTAL"));
        sb.append("  ────────────────────────────────────\n");
        for (BillItem item : bill.getItems()) {
            sb.append(String.format("  %-22s %5d %8s%n",
                item.getMedicineName().length() > 22 ? item.getMedicineName().substring(0, 22) : item.getMedicineName(),
                item.getQuantity(), "$" + item.getTotalPrice().setScale(2, RoundingMode.HALF_UP)));
        }
        sb.append("  ────────────────────────────────────\n");
        sb.append(String.format("  %-22s        %s%n", "Subtotal:", "$" + bill.getSubtotal().setScale(2, RoundingMode.HALF_UP)));
        sb.append(String.format("  %-22s        %s%n", "Discount (" + bill.getDiscount() + "%):", "-$" + discAmt.setScale(2, RoundingMode.HALF_UP)));
        sb.append(String.format("  %-22s        %s%n", "TOTAL:", "$" + bill.getTotalAmount().setScale(2, RoundingMode.HALF_UP)));
        sb.append("\n  ════════════════════════════════════\n");
        sb.append("        Thank you for your visit!\n");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(Color.WHITE);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Receipt — " + bill.getBillNumber(), JOptionPane.PLAIN_MESSAGE);
    }

    private void clearAll() {
        cartItems.clear();
        cartModel.setRowCount(0);
        subtotalLabel.setText("$0.00");
        discountAmtLabel.setText("-$0.00");
        totalLabel.setText("$0.00");
        discountField.setText("0");
        custNameField.setText("Walk-in");
        custPhoneField.setText("");
        medSearchField.setText("");
        medCombo.removeAllItems();
        qtyField.setText("1");
        foundMedicines.clear();
    }

    private JPanel buildCard(String title) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        TitledBorder tb = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true), "  " + title + "  ");
        tb.setTitleFont(UITheme.FONT_SUBHEADING);
        tb.setTitleColor(UITheme.TEXT_PRIMARY);
        card.setBorder(BorderFactory.createCompoundBorder(tb, new EmptyBorder(8, 10, 10, 10)));
        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_BODY);
        l.setForeground(UITheme.TEXT_SECONDARY);
        return l;
    }
}
