@echo off
echo ========================================
echo Database Setup for Password Reset System
echo ========================================
echo.

echo Checking MySQL connection...
mysql -u root -e "SELECT 'MySQL connection successful!' as status;" 2>nul
if errorlevel 1 (
    echo ERROR: Cannot connect to MySQL server
    echo Please make sure MySQL is running and try again
    echo.
    echo Troubleshooting:
    echo 1. Start MySQL service: net start mysql
    echo 2. Check if MySQL is installed
    echo 3. Verify username/password (default: root, no password)
    pause
    exit /b 1
)

echo MySQL connection OK!
echo.

echo Setting up database and tables...
mysql -u root < complete_database_setup.sql

if errorlevel 1 (
    echo ERROR: Database setup failed
    pause
    exit /b 1
)

echo.
echo ========================================
echo Database Setup Complete!
echo ========================================
echo.
echo Test users created:
echo - test@example.com (Phone: +1234567890)
echo - john.doe@example.com (Phone: +1987654321)
echo - jane.smith@example.com (Phone: +1122334455)
echo.
echo Default password for all: password123
echo.
echo Testing database connection...
java -cp "bin;lib\mysql-connector-j-8.1.0.jar" TestDatabaseConnection

echo.
echo Setup complete! You can now test the forget password system.
pause
