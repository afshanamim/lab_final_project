@echo off
echo =============================================
echo   City Pharmacy - Building Executable JAR
echo =============================================
echo.

REM Check for connector jar
if not exist "lib\mysql-connector-java.jar" (
    echo [ERROR] mysql-connector-java.jar not found in lib/ folder!
    pause
    exit /b 1
)

echo [1/4] Cleaning previous build...
if exist "out" rmdir /s /q out
if exist "CityPharmacy.jar" del CityPharmacy.jar
mkdir out

echo [2/4] Compiling sources...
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
    echo [ERROR] Compilation failed.
    pause
    exit /b 1
)

echo [3/4] Extracting MySQL connector...
cd out
jar xf ..\lib\mysql-connector-java.jar
REM Remove module-info to avoid conflicts
if exist module-info.class del module-info.class
cd ..

echo [4/4] Packaging into CityPharmacy.jar...
echo Main-Class: pharmacy.Main > manifest.txt
jar cfm CityPharmacy.jar manifest.txt -C out .
del manifest.txt

echo.
echo =============================================
echo   SUCCESS! CityPharmacy.jar is ready.
echo   Double-click CityPharmacy.jar to run it.
echo =============================================
echo.
pause
