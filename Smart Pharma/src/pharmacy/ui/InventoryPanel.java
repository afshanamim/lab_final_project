package pharmacy.ui;

import pharmacy.dao.MedicineDAO;
import pharmacy.model.Medicine;
import pharmacy.model.User;
import pharmacy.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

/**
 * Inventory management panel — Add, Edit, Delete, Search medicines.
 */
public class InventoryPanel extends JPanel {

    private final MedicineDAO dao = new MedicineDAO();
    private final User currentUser;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    private static final String[] COLUMNS = {
        "ID", "Name", "Batch No.", "Category", "Manufacturer",
        "Expiry Date", "Price", "Qty", "Status"
    };

    public InventoryPanel(User user) {
        this.currentUser = user;
        setBackground(UITheme.BODY_BG);
        setLayout(new BorderLayout());
        buildUI();
    }

    private void buildUI() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 16));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header row
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Medicine Inventory");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);

        JButton addBtn = UITheme.createButton("+ Add Medicine", UITheme.PRIMARY, Color.WHITE);
        addBtn.addActionListener(e -> openMedicineDialog(null));
        btns.add(addBtn);

        header.add(btns, BorderLayout.EAST);
        wrapper.add(header, BorderLayout.NORTH);

        // Toolbar: search
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);

        JLabel searchIcon = new JLabel(" Search:");
        searchIcon.setFont(UITheme.FONT_BODY);
        searchIcon.setForeground(UITheme.TEXT_SECONDARY);
        toolbar.add(searchIcon);

        searchField = UITheme.createTextField();
        searchField.setPreferredSize(new Dimension(260, 34));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { loadData(searchField.getText().trim()); }
        });
        toolbar.add(searchField);

        JButton clearBtn = UITheme.createButton("Clear", UITheme.BODY_BG, UITheme.TEXT_SECONDARY);
        clearBtn.addActionListener(e -> { searchField.setText(""); loadData(""); });
        toolbar.add(clearBtn);

        wrapper.add(toolbar, BorderLayout.CENTER);

        // Table
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editSelected();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder()
        ));
        scroll.getViewport().setBackground(Color.WHITE);

        // Context menu
        JPopupMenu popup = new JPopupMenu();
        JMenuItem editItem   = new JMenuItem("  Edit");
        JMenuItem deleteItem = new JMenuItem("  Delete");
        editItem.addActionListener(e -> editSelected());
        deleteItem.addActionListener(e -> deleteSelected());
        popup.add(editItem); popup.add(deleteItem);
        table.setComponentPopupMenu(popup);
        table.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row >= 0) table.setRowSelectionInterval(row, row);
            }
        });

        // Action buttons below table
        JPanel tableActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tableActions.setOpaque(false);
        JButton editBtn   = UITheme.createButton(" Edit",   UITheme.PRIMARY, Color.WHITE);
        JButton deleteBtn = UITheme.createButton(" Delete", UITheme.DANGER, Color.WHITE);
        editBtn.addActionListener(e -> editSelected());
        deleteBtn.addActionListener(e -> deleteSelected());
        tableActions.add(editBtn);
        tableActions.add(deleteBtn);

        JPanel tablePanel = new JPanel(new BorderLayout(0, 8));
        tablePanel.setOpaque(false);
        tablePanel.add(scroll, BorderLayout.CENTER);
        tablePanel.add(tableActions, BorderLayout.SOUTH);

        wrapper.add(tablePanel, BorderLayout.SOUTH);

        // Combine toolbar + table
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setOpaque(false);
        main.add(toolbar, BorderLayout.NORTH);
        main.add(tablePanel, BorderLayout.CENTER);

        add(new JPanel(new BorderLayout()) {{
            setOpaque(false);
            add(header, BorderLayout.NORTH);
            add(main, BorderLayout.CENTER);
            setBorder(new EmptyBorder(24, 28, 24, 28));
        }});

        loadData("");
    }

    private void styleTable(JTable t) {
        t.setRowHeight(40);
        t.setFont(UITheme.FONT_BODY);
        t.setGridColor(UITheme.BORDER);
        t.setShowVerticalLines(false);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(UITheme.PRIMARY_LIGHT);
        t.setSelectionForeground(UITheme.TEXT_PRIMARY);
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setFont(UITheme.FONT_BOLD);
        h.setBackground(UITheme.TABLE_HEADER);
        h.setForeground(UITheme.TEXT_SECONDARY);
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER));
        h.setPreferredSize(new Dimension(h.getWidth(), 42));

        // Hide ID column
        t.getColumnModel().getColumn(0).setMinWidth(0);
        t.getColumnModel().getColumn(0).setMaxWidth(0);
        t.getColumnModel().getColumn(0).setWidth(0);

        // Status column renderer
        t.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean sel, boolean focus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, sel, focus, row, col);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(UITheme.FONT_BOLD);
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                String s = value == null ? "" : value.toString();
                switch (s) {
                    case "LOW STOCK"  -> { lbl.setForeground(UITheme.WARNING); lbl.setBackground(UITheme.WARNING_LIGHT); }
                    case "NEAR EXPIRY"-> { lbl.setForeground(UITheme.DANGER); lbl.setBackground(UITheme.DANGER_LIGHT); }
                    case "EXPIRED"    -> { lbl.setForeground(new Color(127,29,29)); lbl.setBackground(UITheme.DANGER_LIGHT); }
                    default           -> { lbl.setForeground(UITheme.ACCENT_DARK); lbl.setBackground(new Color(209,250,229)); }
                }
                lbl.setOpaque(true);
                return lbl;
            }
        });

        // Alternating row renderer
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, sel, focus, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.TABLE_STRIPE);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
        // Re-apply status renderer after default override
        t.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean sel, boolean focus, int row, int col) {
                JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
                wrapper.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.TABLE_STRIPE);
                if (sel) wrapper.setBackground(UITheme.PRIMARY_LIGHT);
                String s = value == null ? "" : value.toString();
                JLabel badge = new JLabel(s);
                badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
                badge.setBorder(new EmptyBorder(3, 10, 3, 10));
                badge.setOpaque(true);
                badge.setHorizontalAlignment(SwingConstants.CENTER);
                switch (s) {
                    case "LOW STOCK"  -> { badge.setForeground(UITheme.WARNING); badge.setBackground(UITheme.WARNING_LIGHT); }
                    case "NEAR EXPIRY"-> { badge.setForeground(UITheme.DANGER); badge.setBackground(UITheme.DANGER_LIGHT); }
                    case "EXPIRED"    -> { badge.setForeground(Color.WHITE); badge.setBackground(UITheme.DANGER); }
                    default           -> { badge.setForeground(UITheme.ACCENT_DARK); badge.setBackground(new Color(209,250,229)); }
                }
                wrapper.add(badge);
                return wrapper;
            }
        });
    }

    void loadData(String search) {
        tableModel.setRowCount(0);
        List<Medicine> list = search.isEmpty() ? dao.getAllMedicines() : dao.searchMedicines(search);
        for (Medicine m : list) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getBatchNumber(),
                m.getCategory(), m.getManufacturer(),
                m.getExpiryDate(), "$" + m.getPrice(),
                m.getQuantity(), m.getStockStatus()
            });
        }
    }

    private Medicine getSelectedMedicine() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Please select a medicine first.", "No Selection", JOptionPane.INFORMATION_MESSAGE); return null; }
        int id = (int) tableModel.getValueAt(row, 0);
        return dao.getMedicineById(id);
    }

    private void editSelected() {
        Medicine m = getSelectedMedicine();
        if (m != null) openMedicineDialog(m);
    }

    private void deleteSelected() {
        Medicine m = getSelectedMedicine();
        if (m == null) return;
        int c = JOptionPane.showConfirmDialog(this, "Delete medicine: " + m.getName() + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) {
            if (dao.deleteMedicine(m.getId())) {
                JOptionPane.showMessageDialog(this, "Medicine deleted successfully.");
                loadData("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete. It may be referenced in existing bills.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openMedicineDialog(Medicine existing) {
        boolean isEdit = existing != null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), isEdit ? "Edit Medicine" : "Add Medicine", true);
        dlg.setSize(480, 520);
        dlg.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(24, 28, 20, 28));
        form.setBackground(Color.WHITE);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {"Medicine Name *", "Batch Number *", "Category", "Manufacturer", "Expiry Date * (YYYY-MM-DD)", "Price * ($)", "Quantity *", "Low Stock Alert At"};
        JTextField[] fields = new JTextField[labels.length];
        String[] defaults = isEdit ? new String[]{
            existing.getName(), existing.getBatchNumber(),
            existing.getCategory(), existing.getManufacturer(),
            existing.getExpiryDate() != null ? existing.getExpiryDate().toString() : "",
            existing.getPrice().toPlainString(), String.valueOf(existing.getQuantity()),
            String.valueOf(existing.getLowStockThreshold())
        } : new String[]{"", "", "", "", "", "", "", "10"};

        for (int i = 0; i < labels.length; i++) {
            gc.gridy = i; gc.gridx = 0; gc.weightx = 0.3;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(UITheme.FONT_BOLD);
            lbl.setForeground(UITheme.TEXT_SECONDARY);
            form.add(lbl, gc);

            gc.gridx = 1; gc.weightx = 0.7;
            fields[i] = UITheme.createTextField();
            fields[i].setText(defaults[i]);
            form.add(fields[i], gc);
        }

        // Buttons
        gc.gridy = labels.length; gc.gridx = 0; gc.gridwidth = 2; gc.weightx = 1.0;
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        JButton cancelBtn = UITheme.createButton("Cancel", UITheme.BODY_BG, UITheme.TEXT_SECONDARY);
        JButton saveBtn   = UITheme.createButton(isEdit ? "Update" : "Save", UITheme.PRIMARY, Color.WHITE);
        btns.add(cancelBtn); btns.add(saveBtn);
        form.add(btns, gc);

        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            try {
                String name   = fields[0].getText().trim();
                String batch  = fields[1].getText().trim();
                String cat    = fields[2].getText().trim();
                String mfg    = fields[3].getText().trim();
                String expStr = fields[4].getText().trim();
                String priceStr = fields[5].getText().trim();
                String qtyStr   = fields[6].getText().trim();
                String threshStr = fields[7].getText().trim();

                if (name.isEmpty() || batch.isEmpty() || expStr.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Please fill in all required fields (*).", "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Medicine m = isEdit ? existing : new Medicine();
                m.setName(name); m.setBatchNumber(batch);
                m.setCategory(cat); m.setManufacturer(mfg);
                m.setExpiryDate(Date.valueOf(expStr));
                m.setPrice(new BigDecimal(priceStr));
                m.setQuantity(Integer.parseInt(qtyStr));
                m.setLowStockThreshold(threshStr.isEmpty() ? 10 : Integer.parseInt(threshStr));

                boolean ok = isEdit ? dao.updateMedicine(m) : dao.addMedicine(m);
                if (ok) {
                    JOptionPane.showMessageDialog(dlg, "Medicine " + (isEdit ? "updated" : "added") + " successfully!");
                    dlg.dispose();
                    loadData("");
                } else {
                    JOptionPane.showMessageDialog(dlg, "Operation failed. Check your input.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlg.setContentPane(form);
        dlg.setVisible(true);
    }

    public void refresh() { loadData(searchField != null ? searchField.getText().trim() : ""); }
}
