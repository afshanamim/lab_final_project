package pharmacy.dao;

import pharmacy.model.Medicine;
import pharmacy.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Medicine inventory operations.
 */
public class MedicineDAO {

    /** Fetch all medicines */
    public List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] getAllMedicines: " + e.getMessage());
        }
        return list;
    }

    /** Search medicines by name or batch number */
    public List<Medicine> searchMedicines(String keyword) {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE name LIKE ? OR batch_number LIKE ? OR category LIKE ? ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] searchMedicines: " + e.getMessage());
        }
        return list;
    }

    /** Get medicines that are low in stock */
    public List<Medicine> getLowStockMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE quantity <= low_stock_threshold ORDER BY quantity";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] getLowStock: " + e.getMessage());
        }
        return list;
    }

    /** Get medicines expiring within 90 days */
    public List<Medicine> getExpiringMedicines() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE expiry_date <= DATE_ADD(CURDATE(), INTERVAL 90 DAY) AND expiry_date >= CURDATE() ORDER BY expiry_date";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] getExpiring: " + e.getMessage());
        }
        return list;
    }

    /** Get medicine by ID */
    public Medicine getMedicineById(int id) {
        String sql = "SELECT * FROM medicines WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] getById: " + e.getMessage());
        }
        return null;
    }

    /** Add a new medicine */
    public boolean addMedicine(Medicine m) {
        String sql = "INSERT INTO medicines (name, batch_number, category, manufacturer, expiry_date, price, quantity, low_stock_threshold) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getBatchNumber());
            ps.setString(3, m.getCategory());
            ps.setString(4, m.getManufacturer());
            ps.setDate(5, m.getExpiryDate());
            ps.setBigDecimal(6, m.getPrice());
            ps.setInt(7, m.getQuantity());
            ps.setInt(8, m.getLowStockThreshold());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] addMedicine: " + e.getMessage());
            return false;
        }
    }

    /** Update an existing medicine */
    public boolean updateMedicine(Medicine m) {
        String sql = "UPDATE medicines SET name=?, batch_number=?, category=?, manufacturer=?, expiry_date=?, price=?, quantity=?, low_stock_threshold=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getBatchNumber());
            ps.setString(3, m.getCategory());
            ps.setString(4, m.getManufacturer());
            ps.setDate(5, m.getExpiryDate());
            ps.setBigDecimal(6, m.getPrice());
            ps.setInt(7, m.getQuantity());
            ps.setInt(8, m.getLowStockThreshold());
            ps.setInt(9, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] updateMedicine: " + e.getMessage());
            return false;
        }
    }

    /** Delete a medicine by ID */
    public boolean deleteMedicine(int id) {
        String sql = "DELETE FROM medicines WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] deleteMedicine: " + e.getMessage());
            return false;
        }
    }

    /** Deduct stock after a sale */
    public boolean deductStock(int medicineId, int quantitySold) {
        String sql = "UPDATE medicines SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantitySold);
            ps.setInt(2, medicineId);
            ps.setInt(3, quantitySold);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] deductStock: " + e.getMessage());
            return false;
        }
    }

    /** Total medicine count */
    public int getTotalCount() {
        String sql = "SELECT COUNT(*) FROM medicines";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("[MedicineDAO] getCount: " + e.getMessage());
        }
        return 0;
    }

    private Medicine mapRow(ResultSet rs) throws SQLException {
        return new Medicine(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("batch_number"),
            rs.getString("category"),
            rs.getString("manufacturer"),
            rs.getDate("expiry_date"),
            rs.getBigDecimal("price"),
            rs.getInt("quantity"),
            rs.getInt("low_stock_threshold")
        );
    }
}
