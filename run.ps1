# Amethyst DB - Build and Run Script
# PowerShell script to compile and run the LSM Tree database

Write-Host "Building Amethyst DB..." -ForegroundColor Cyan
Write-Host ""

# Create output directory
New-Item -ItemType Directory -Force -Path "out" | Out-Null

# Compile Java files
Write-Host "Compiling..." -ForegroundColor Yellow
javac -d out -sourcepath src\main\java src\main\java\com\amethyst\db\*.java

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful!" -ForegroundColor Green
    Write-Host "Starting Amethyst DB..
    ." -ForegroundColor Yellow
    Write-Host ""
    java -cp out com.amethyst.db.Main
} else {
    Write-Host "Compilation failed!" -ForegroundColor Red
    exit 1
}