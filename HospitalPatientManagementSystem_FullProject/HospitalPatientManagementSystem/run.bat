@echo off
rem Compiles and starts the Hospital Patient Management System against XAMPP MySQL.
rem Needs: JDK 21 on PATH, XAMPP MySQL running, database/database.sql imported once.
setlocal
cd /d "%~dp0"

set "M2=%USERPROFILE%\.m2\repository"
set "LIBS=%M2%\com\formdev\flatlaf\3.5.4\flatlaf-3.5.4.jar;%M2%\com\h2database\h2\2.2.224\h2-2.2.224.jar;%M2%\com\mysql\mysql-connector-j\9.5.0\mysql-connector-j-9.5.0.jar"
set "OUT=out\classes"

echo Compiling...
if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"
dir /s /b src\main\java\*.java > out\sources.txt
javac --release 21 -encoding UTF-8 -d "%OUT%" -cp "%LIBS%" @out\sources.txt
if errorlevel 1 (
    echo Compile failed.
    pause
    exit /b 1
)

rem XAMPP defaults: user root, empty password. HPMS_DB=mysql means no silent fallback to H2.
set "HPMS_DB=mysql"
set "DB_USER=root"
set "DB_PASSWORD="
set "DB_URL=jdbc:mysql://localhost:3306/hospital_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"

echo Starting Hospital PMS (XAMPP MySQL)... make sure MySQL is started in the XAMPP Control Panel.
java -cp "%OUT%;%LIBS%" com.hospital.Main
if errorlevel 1 pause
