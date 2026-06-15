package pharmacy.dao;

import pharmacy.model.Bill;
import pharmacy.model.Bill.BillItem;
import pharmacy.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for billing and sales operations.
 */
public class BillDAO {

    /**
     * Save a complete bill with its items. Uses a transaction.
     */
    public boolean saveBill(Bill bill) {
        String billSql = "INSERT INTO bills (bill_number, customer_name, customer_phone, subtotal, discount, total_amount, payment_method, sold_by) VALUES (?,?,?,?,?,?,?,?)";
        String itemSql = "INSERT INTO bill_items (bill_id, medicine_id, medicine_name, quantity, unit_price, total_price) VALUES (?,?,?,?,?,?)";
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Insert bill header
            PreparedStatement billPs = conn.prepareStatement(billSql, Statement.RETURN_GENERATED_KEYS);
            billPs.setString(1, bill.getBillNumber());
            billPs.setString(2, bill.getCustomerName());
            billPs.setString(3, bill.getCustomerPhone());
            billPs.setBigDecimal(4, bill.getSubtotal());
            billPs.setBigDecimal(5, bill.getDiscount());
            billPs.setBigDecimal(6, bill.getTotalAmount());
            billPs.setString(7, bill.getPaymentMethod());
            billPs.setInt(8, bill.getSoldBy());
            billPs.executeUpdate();

            ResultSet keys = billPs.getGeneratedKeys();
            if (!keys.next()) { conn.rollback(); return false; }
            int billId = keys.getInt(1);

            // Insert each bill item
            for (BillItem item : bill.getItems()) {
                PreparedStatement itemPs = conn.prepareStatement(itemSql);
                itemPs.setInt(1, billId);
                itemPs.setInt(2, item.getMedicineId());
                itemPs.setString(3, item.getMedicineName());
                itemPs.setInt(4, item.getQuantity());
                itemPs.setBigDecimal(5, item.getUnitPrice());
                itemPs.setBigDecimal(6, item.getTotalPrice());
                itemPs.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("[BillDAO] saveBill: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    /** Fetch all bills (summary) */
    public List<Bill> getAllBills() {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name as sold_by_name FROM bills b LEFT JOIN users u ON b.sold_by = u.id ORDER BY b.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapBillRow(rs));
        } catch (SQLException e) {
            System.err.println("[BillDAO] getAllBills: " + e.getMessage());
        }
        return list;
    }

    /** Fetch bills filtered by date range */
    public List<Bill> getBillsByDateRange(String startDate, String endDate) {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.*, u.full_name as sold_by_name FROM bills b LEFT JOIN users u ON b.sold_by = u.id WHERE DATE(b.created_at) BETWEEN ? AND ? ORDER BY b.created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, startDate);
            ps.setString(2, endDate);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapBillRow(rs));
        } catch (SQLException e) {
            System.err.println("[BillDAO] getBillsByDate: " + e.getMessage());
        }
        return list;
    }

    /** Fetch bill items for a specific bill */
    public List<BillItem> getBillItems(int billId) {
        List<BillItem> items = new ArrayList<>();
        String sql = "SELECT * FROM bill_items WHERE bill_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                BillItem item = new BillItem();
                item.setId(rs.getInt("id"));
                item.setBillId(rs.getInt("bill_id"));
                item.setMedicineId(rs.getInt("medicine_id"));
                item.setMedicineName(rs.getString("medicine_name"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getBigDecimal("unit_price"));
                item.setTotalPrice(rs.getBigDecimal("total_price"));
                items.add(item);
            }
        } catch (SQLException e) {
            System.err.println("[BillDAO] getBillItems: " + e.getMessage());
        }
        return items;
    }

    /** Get today's total revenue */
    public BigDecimal getTodayRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM bills WHERE DATE(created_at) = CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getBigDecimal(1);
        } catch (SQLException e) {
            System.err.println("[BillDAO] getTodayRevenue: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    /** Get total bills count today */
    public int getTodayBillCount() {
        String sql = "SELECT COUNT(*) FROM bills WHERE DATE(created_at) = CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[BillDAO] getTodayCount: " + e.getMessage());
        }
        return 0;
    }

    /** Get monthly revenue summary */
    public List<Object[]> getMonthlyRevenueSummary() {
        List<Object[]> data = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(created_at,'%Y-%m') as month, COUNT(*) as bills, SUM(total_amount) as revenue FROM bills GROUP BY DATE_FORMAT(created_at,'%Y-%m') ORDER BY month DESC LIMIT 12";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                data.add(new Object[]{rs.getString("month"), rs.getInt("bills"), rs.getBigDecimal("revenue")});
            }
        } catch (SQLException e) {
            System.err.println("[BillDAO] getMonthly: " + e.getMessage());
        }
        return data;
    }

    /** Generate next bill number */
    public String generateBillNumber() {
        String sql = "SELECT COUNT(*) FROM bills WHERE DATE(created_at) = CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt(1) + 1;
                java.time.LocalDate today = java.time.LocalDate.now();
                return String.format("BILL-%d%02d%02d-%04d", today.getYear(), today.getMonthValue(), today.getDayOfMonth(), count);
            }
        } catch (SQLException e) {
            System.err.println("[BillDAO] generateBillNumber: " + e.getMessage());
        }
        return "BILL-" + System.currentTimeMillis();
    }

    private Bill mapBillRow(ResultSet rs) throws SQLException {
        Bill bill = new Bill();
        bill.setId(rs.getInt("id"));
        bill.setBillNumber(rs.getString("bill_number"));
        bill.setCustomerName(rs.getString("customer_name"));
        bill.setCustomerPhone(rs.getString("customer_phone"));
        bill.setSubtotal(rs.getBigDecimal("subtotal"));
        bill.setDiscount(rs.getBigDecimal("discount"));
        bill.setTotalAmount(rs.getBigDecimal("total_amount"));
        bill.setPaymentMethod(rs.getString("payment_method"));
        bill.setSoldBy(rs.getInt("sold_by"));
        bill.setSoldByName(rs.getString("sold_by_name"));
        bill.setCreatedAt(rs.getTimestamp("created_at"));
        return bill;
    }
}
