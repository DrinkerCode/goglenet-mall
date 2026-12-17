@echo off
chcp 65001
echo ============================================
echo   GogleNet Mall Database Setup Script
echo ============================================
echo.
echo Please make sure MySQL is running before continuing.
echo.
echo Enter your MySQL root password (default: empty, just press Enter):
set /p MYSQL_PASSWORD=REDACTED

echo.
echo Creating database and tables...
echo.

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p%MYSQL_PASSWORD% < "%~dp0\schema.sql" 2>nul
if %errorlevel% neq 0 (
    echo Trying alternative MySQL paths...
    "C:\Program Files\MySQL\MySQL Server 5.7\bin\mysql.exe" -u root -p%MYSQL_PASSWORD% < "%~dp0\schema.sql" 2>nul
)
if %errorlevel% neq 0 (
    echo.
    echo ERROR: Could not find mysql.exe
    echo.
    echo Please do one of the following:
    echo 1. Add MySQL bin folder to your PATH environment variable
    echo 2. Or manually execute the SQL script in MySQL Workbench or any MySQL client
    echo.
    echo The SQL file is located at:
    echo %~dp0\schema.sql
    echo.
    pause
    exit /b 1
)

echo.
echo ============================================
echo   Database setup completed!
echo ============================================
echo.
echo Default admin account:
echo   Username: admin
echo   Password: admin123
echo.
echo Please change the admin password after first login!
echo.
pause
