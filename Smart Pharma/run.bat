@echo off
echo =============================================
echo   Smart Pharmacy Management System - Build
echo =============================================
echo.

REM Check if mysql-connector-java.jar exists in lib/
if not exist "lib\mysql-connector-java.jar" (
    echo [ERROR] mysql-connector-java.jar not found in lib/ folder!
    echo.
    echo  Please download it from:
    echo  https://dev.mysql.com/downloads/connector/j/
    echo  Choose "Platform Independent" -> ZIP -> extract the .jar
    echo  Then place it in the 'lib' folder.
    echo.
    pause
    exit /b 1
)

echo [1/3] Cleaning previous build...
if exist "out" rmdir /s /q out
mkdir out

echo [2/3] Compiling sources...
javac -cp "lib\mysql-connector-java.jar" -d out -sourcepath src ^
    src\pharmacy\Main.java ^
    src\pharmacy\util\DatabaseConnection.java ^
    src\pharmacy\util\UITheme.java ^
    src\pharmacy\model\User.java ^
    src\pharmacy\model\Medicine.java ^
    src\pharmacy\model\Bill.java ^
    src\pharmacy\dao\UserDAO.java ^
    src\pharmacy\dao\MedicineDAO.java ^
    src\pharmacy\dao\BillDAO.java ^
    src\pharmacy\ui\LoginFrame.java ^
    src\pharmacy\ui\MainFrame.java ^
    src\pharmacy\ui\DashboardPanel.java ^
    src\pharmacy\ui\InventoryPanel.java ^
    src\pharmacy\ui\BillingPanel.java ^
    src\pharmacy\ui\SalesHistoryPanel.java

if %ERRORLEVEL% neq 0 (
    echo [ERROR] Compilation failed. Check error messages above.
    pause
    exit /b 1
)

echo [3/3] Build successful!
echo.
echo =============================================
echo   Launching Smart Pharmacy...
echo =============================================
java -cp "out;lib\mysql-connector-java.jar" pharmacy.Main

pause
