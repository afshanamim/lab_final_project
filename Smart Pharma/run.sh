#!/bin/bash
echo "============================================="
echo "  Smart Pharmacy Management System - Build"
echo "============================================="
echo

# Check for connector jar
if [ ! -f "lib/mysql-connector-java.jar" ]; then
    echo "[ERROR] mysql-connector-java.jar not found in lib/ folder!"
    echo
    echo "  Download from: https://dev.mysql.com/downloads/connector/j/"
    echo "  Choose 'Platform Independent' -> ZIP -> extract .jar -> place in lib/"
    echo
    exit 1
fi

echo "[1/3] Cleaning previous build..."
rm -rf out && mkdir out

echo "[2/3] Compiling sources..."
javac -cp "lib/mysql-connector-java.jar" -d out -sourcepath src \
    src/pharmacy/Main.java \
    src/pharmacy/util/DatabaseConnection.java \
    src/pharmacy/util/UITheme.java \
    src/pharmacy/model/User.java \
    src/pharmacy/model/Medicine.java \
    src/pharmacy/model/Bill.java \
    src/pharmacy/dao/UserDAO.java \
    src/pharmacy/dao/MedicineDAO.java \
    src/pharmacy/dao/BillDAO.java \
    src/pharmacy/ui/LoginFrame.java \
    src/pharmacy/ui/MainFrame.java \
    src/pharmacy/ui/DashboardPanel.java \
    src/pharmacy/ui/InventoryPanel.java \
    src/pharmacy/ui/BillingPanel.java \
    src/pharmacy/ui/SalesHistoryPanel.java

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilation failed."
    exit 1
fi

echo "[3/3] Build successful!"
echo
echo "============================================="
echo "  Launching Smart Pharmacy..."
echo "============================================="
java -cp "out:lib/mysql-connector-java.jar" pharmacy.Main
