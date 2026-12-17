# GogleNet Mall Database Setup Script

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "  GogleNet Mall Database Setup" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

$mysqlPassword = "REDACTED"
$schemaPath = "e:\GogleNet\backend\src\main\resources\db\schema.sql"

$mysqlPaths = @(
    "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "C:\Program Files\MySQL\MySQL Server 5.7\bin\mysql.exe",
    "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe",
    "C:\xampp\mysql\bin\mysql.exe"
)

$mysqlExe = $null

foreach ($path in $mysqlPaths) {
    if (Test-Path $path) {
        $mysqlExe = $path
        Write-Host "Found MySQL at: $path" -ForegroundColor Green
        break
    }
}

if (-not $mysqlExe) {
    Write-Host "Searching for MySQL..." -ForegroundColor Yellow
    $found = Get-ChildItem -Path "C:\Program Files" -Filter "mysql.exe" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($found) {
        $mysqlExe = $found.FullName
        Write-Host "Found MySQL at: $mysqlExe" -ForegroundColor Green
    }
}

if (-not $mysqlExe) {
    Write-Host ""
    Write-Host "ERROR: MySQL not found!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please manually execute the SQL script in MySQL Workbench or any MySQL client." -ForegroundColor Yellow
    Write-Host "SQL file location: $schemaPath"
    Write-Host ""
    exit 1
}

Write-Host ""
Write-Host "Executing database schema..." -ForegroundColor Yellow
Write-Host ""

$sqlContent = Get-Content $schemaPath -Raw
$sqlContent | & $mysqlExe -u root -p$mysqlPassword

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "============================================" -ForegroundColor Green
    Write-Host "  Database setup completed!" -ForegroundColor Green
    Write-Host "============================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Database goglenet_mall has been created with all tables."
    Write-Host ""
    Write-Host "Default admin credentials:" -ForegroundColor Cyan
    Write-Host "  Username: admin"
    Write-Host "  Password: admin123"
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "ERROR: Failed to execute SQL script" -ForegroundColor Red
    Write-Host ""
}

exit $LASTEXITCODE
