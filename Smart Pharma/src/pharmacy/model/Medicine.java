package pharmacy.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;

/**
 * Represents a medicine/product in the pharmacy inventory.
 */
public class Medicine {
    private int id;
    private String name;
    private String batchNumber;
    private String category;
    private String manufacturer;
    private Date expiryDate;
    private BigDecimal price;
    private int quantity;
    private int lowStockThreshold;

    public Medicine() {}

    public Medicine(int id, String name, String batchNumber, String category,
                    String manufacturer, Date expiryDate, BigDecimal price,
                    int quantity, int lowStockThreshold) {
        this.id = id;
        this.name = name;
        this.batchNumber = batchNumber;
        this.category = category;
        this.manufacturer = manufacturer;
        this.expiryDate = expiryDate;
        this.price = price;
        this.quantity = quantity;
        this.lowStockThreshold = lowStockThreshold;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public Date getExpiryDate() { return expiryDate; }
    public void setExpiryDate(Date expiryDate) { this.expiryDate = expiryDate; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    // Status helpers
    public boolean isLowStock() {
        return quantity <= lowStockThreshold;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.toLocalDate().isBefore(LocalDate.now());
    }

    public boolean isNearExpiry() {
        if (expiryDate == null) return false;
        LocalDate today = LocalDate.now();
        LocalDate expiry = expiryDate.toLocalDate();
        return !expiry.isBefore(today) && expiry.isBefore(today.plusDays(90));
    }

    public String getStockStatus() {
        if (isExpired()) return "EXPIRED";
        if (isLowStock()) return "LOW STOCK";
        if (isNearExpiry()) return "NEAR EXPIRY";
        return "OK";
    }

    @Override
    public String toString() {
        return name + " [" + batchNumber + "]";
    }
}
