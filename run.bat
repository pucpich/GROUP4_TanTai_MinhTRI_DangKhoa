@echo off
title Electricity Billing System - Build & Run
color 0B

echo ============================================
echo   Electricity Billing System
echo   Dang bien dich va khoi dong...
echo ============================================

:: Tao thu muc output
if not exist out mkdir out

:: Tim tat ca file .java
set "SRC_DIR=src\main\java"
set "CLASSES_DIR=out"

:: Bien dich
echo.
echo [1/2] Dang bien dich (javac)...
javac -encoding UTF-8 -d %CLASSES_DIR% ^
  %SRC_DIR%\com\example\electricitybilling\Customer.java ^
  %SRC_DIR%\com\example\electricitybilling\ElectricityMeter.java ^
  %SRC_DIR%\com\example\electricitybilling\Bill.java ^
  %SRC_DIR%\com\example\electricitybilling\BillingService.java ^
  %SRC_DIR%\com\example\electricitybilling\ui\UITheme.java ^
  %SRC_DIR%\com\example\electricitybilling\ui\MainFrame.java ^
  %SRC_DIR%\com\example\electricitybilling\ui\DashboardPanel.java ^
  %SRC_DIR%\com\example\electricitybilling\ui\CustomerPanel.java ^
  %SRC_DIR%\com\example\electricitybilling\ui\MeterPanel.java ^
  %SRC_DIR%\com\example\electricitybilling\ui\BillPanel.java ^
  %SRC_DIR%\com\example\electricitybilling\Main.java

if %errorlevel% neq 0 (
    echo.
    echo [LOI] Bien dich that bai! Kiem tra lai code.
    pause
    exit /b 1
)

echo [OK] Bien dich thanh cong!
echo.
echo [2/2] Dang khoi dong ung dung...
java -Dfile.encoding=UTF-8 -cp %CLASSES_DIR% com.example.electricitybilling.Main

pause
