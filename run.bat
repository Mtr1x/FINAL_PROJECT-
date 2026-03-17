@echo off
echo Starting SecureVault Application...
echo.

REM Set classpath with MySQL connector
set CLASSPATH=bin;lib\mysql-connector-j-8.1.0.jar

REM Compile the project
echo Compiling...
javac -cp "%CLASSPATH%" -d bin src\*.java
if %ERRORLEVEL% neq 0 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Compilation successful!
echo.

REM Run the application
echo Running application...
java -cp "%CLASSPATH%" App

pause
