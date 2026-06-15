# 💊 Smart Pharmacy Management System

A desktop application built with **Java Swing + JDBC + MySQL** that automates daily pharmacy operations — inventory management, billing, stock alerts, and sales reporting.

---

## 📋 Features

| Feature | Description |
|---|---|
| 🔐 Secure Login | Admin & Pharmacist roles with credential validation |
| 📦 Inventory Management | Add, Edit, Delete medicines with all details |
| ⚠️ Real-time Alerts | Low stock and near-expiry notifications on the dashboard |
| 🧾 POS Billing | Search medicines, build cart, apply discounts, generate receipt |
| 📊 Sales History | Filter by date range, view bill items, revenue totals |

---

## 📁 Project Structure

```
SmartPharmacy/
├── src/
│   └── pharmacy/
│       ├── Main.java                  ← Entry point
│       ├── model/
│       │   ├── User.java
│       │   ├── Medicine.java
│       │   └── Bill.java
│       ├── dao/
│       │   ├── UserDAO.java
│       │   ├── MedicineDAO.java
│       │   └── BillDAO.java
│       ├── ui/
│       │   ├── LoginFrame.java        ← Login screen
│       │   ├── MainFrame.java         ← Main window + sidebar
│       │   ├── DashboardPanel.java    ← Stats + alerts
│       │   ├── InventoryPanel.java    ← Medicine CRUD
│       │   ├── BillingPanel.java      ← POS / checkout
│       │   └── SalesHistoryPanel.java ← Reports
│       └── util/
│           ├── DatabaseConnection.java
│           └── UITheme.java
├── lib/
│   └── mysql-connector-java.jar    ← (you must add this)
├── database_setup.sql              ← Run this first in MySQL
├── run.bat                         ← Windows: compile + run
├── run.sh                          ← Linux/Mac: compile + run
└── README.md
```

---

## ⚙️ Setup Instructions

### Step 1 — Prerequisites

- **Java JDK 17+** installed ([download](https://adoptium.net/))
- **MySQL 8.0+** installed and running ([download](https://dev.mysql.com/downloads/mysql/))
- **MySQL Connector/J** JAR ([download](https://dev.mysql.com/downloads/connector/j/))

---

### Step 2 — Database Setup

1. Open **MySQL Workbench** or your MySQL client
2. Run the file `database_setup.sql`

```sql
-- In MySQL Workbench, open database_setup.sql and click Execute (⚡)
-- Or in terminal:
mysql -u root -p < database_setup.sql
```

This creates:
- Database: `smart_pharmacy`
- Tables: `users`, `medicines`, `bills`, `bill_items`
- Sample data (8 medicines, 2 default users)

---

### Step 3 — Add MySQL Connector JAR

1. Download from: https://dev.mysql.com/downloads/connector/j/
2. Select **"Platform Independent"** → Download the ZIP
3. Extract the ZIP → find the `.jar` file (e.g., `mysql-connector-java-8.x.x.jar`)
4. **Rename it** to `mysql-connector-java.jar`
5. Place it in the `lib/` folder of this project

---

### Step 4 — Configure Database Password

Open: `src/pharmacy/util/DatabaseConnection.java`

```java
private static final String USERNAME = "root";      // your MySQL username
private static final String PASSWORD = "";          // ← set your MySQL password here
```

---

### Step 5 — Compile & Run

**Windows:**
```
Double-click run.bat
```
Or in Command Prompt:
```cmd
run.bat
```

**Linux / Mac:**
```bash
chmod +x run.sh
./run.sh
```

**Manual (any OS):**
```bash
# Compile
javac -cp "lib/mysql-connector-java.jar" -d out -sourcepath src src/pharmacy/Main.java

# Run (Windows)
java -cp "out;lib/mysql-connector-java.jar" pharmacy.Main

# Run (Linux/Mac)
java -cp "out:lib/mysql-connector-java.jar" pharmacy.Main
```

---

### Step 6 — Login

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Pharmacist | `pharmacist` | `pharma123` |

---

## 🖥️ Using the Application

### Dashboard
- View total medicines, low-stock count, today's bills, and revenue at a glance
- Real-time alert cards for low stock and near-expiry medicines

### Inventory
- **Add**: Click "Add Medicine" → fill in details → Save
- **Edit**: Double-click a row (or select → Edit button)
- **Delete**: Select a row → Delete button (right-click menu also available)
- **Search**: Type in the search box — filters live by name, batch, or category

### Billing / POS
1. Enter customer name (optional — defaults to "Walk-in")
2. Search for a medicine by name or batch number
3. Select from the dropdown → enter quantity → click "Add"
4. Repeat for more items
5. Enter discount % (if any) and choose payment method
6. Click **Checkout & Print Bill** — stock is deducted automatically

### Sales History
- See all past bills with totals
- Filter by date range (YYYY-MM-DD format)
- Double-click any bill to see its line items

---

## 🗂️ Database Schema

```
users            medicines           bills              bill_items
─────────        ─────────────       ──────────         ──────────────
id               id                  id                 id
username         name                bill_number        bill_id
password         batch_number        customer_name      medicine_id
role             category            customer_phone     medicine_name
full_name        manufacturer        subtotal           quantity
                 expiry_date         discount           unit_price
                 price               total_amount       total_price
                 quantity            payment_method
                 low_stock_threshold sold_by
                                     created_at
```

---

## 👥 Team

| Member | Student ID |
|---|---|
|  |  |
|  |  |
|  |  |
|  |  |

*(Fill in your group member names and IDs)*

---

## 📅 Project Timeline

- **Proposal Deadline:** 24 May 2026
- **Presentation Date:** 15 June 2026

---

## 🛠️ Tech Stack

- **Language:** Java 17
- **UI Framework:** Java Swing
- **Database:** MySQL 8.0
- **Connectivity:** JDBC (MySQL Connector/J)
- **Build:** Manual javac / batch scripts
