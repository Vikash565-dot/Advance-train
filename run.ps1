# Compile and run script for Windows PowerShell

# Create bin directory if it doesn't exist
if (!(Test-Path "bin")) {
    New-Item -ItemType Directory -Path "bin"
    Write-Host "Created bin directory" -ForegroundColor Green
}

# Compile all Java files
Write-Host "Compiling Java files..." -ForegroundColor Yellow
javac -d bin -cp src src/models/*.java src/services/*.java src/utils/*.java src/exceptions/*.java src/MainApp.java

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful!" -ForegroundColor Green
    Write-Host "Running Advanced Rail Ticket Booking System..." -ForegroundColor Cyan
    Write-Host "=================================================" -ForegroundColor Cyan
    
    # Run the application
    java -cp bin MainApp
} else {
    Write-Host "Compilation failed!" -ForegroundColor Red
    Write-Host "Please check for syntax errors and try again." -ForegroundColor Red
}
