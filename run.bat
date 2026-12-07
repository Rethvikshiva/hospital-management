@echo off
echo Building Hospital Management System...
mvn clean compile

if %errorlevel% neq 0 (
    echo Build failed!
    pause
    exit /b 1
)

echo.
echo Starting Hospital Management System...
echo.
mvn exec:java -Dexec.mainClass="com.hospital.Main"

if %errorlevel% neq 0 (
    echo.
    echo Error running application.
    echo Make sure MySQL is running and db.properties is configured correctly.
)
pause