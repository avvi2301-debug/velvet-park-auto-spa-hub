@echo off
title Smart Reservation Parking & Vehicle Service System
color 0b
echo ===================================================================
echo   SMART RESERVATION PARKING & VEHICLE SERVICE SYSTEM
echo   Executive Concierge & VIP Auto-Spa Platform
echo ===================================================================
echo.
echo [1/2] Checking Java & Maven runtime...
for /d %%J in ("%USERPROFILE%\.jdk\jdk-25*") do (
    if exist "%%~fJ\bin\java.exe" set "JAVA_HOME=%%~fJ"
)
if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH.
    pause
    exit /b %errorlevel%
)

echo.
echo [2/2] Launching Spring Boot Backend Engine...
echo Application URL: http://localhost:8081
echo.
mvn spring-boot:run
pause
