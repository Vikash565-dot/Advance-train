@echo off
echo Compiling and Running Advanced Rail Ticket Booking System
echo =========================================================

REM Create bin directory if it doesn't exist
if not exist "bin" mkdir bin

REM Compile all Java files
echo Compiling Java files...
javac -d bin -cp src src/models/*.java src/services/*.java src/utils/*.java src/exceptions/*.java src/MainApp.java

if %errorlevel% == 0 (
    echo Compilation successful!
    echo.
    echo Running Advanced Rail Ticket Booking System...
    echo ==============================================
    java -cp bin MainApp
) else (
    echo Compilation failed!
    echo Please check for syntax errors and try again.
    pause
)
