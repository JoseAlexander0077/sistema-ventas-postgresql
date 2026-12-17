param(
    [string]$DbPassword = $env:DB_PASSWORD
)

if (-not $DbPassword) {
    $DbPassword = "postgres"
    Write-Host "DB_PASSWORD no definida; usando valor por defecto 'postgres'." -ForegroundColor Yellow
}

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$services = @(
    @{ Name = "client-service (8081)";  Dir = "client-service" },
    @{ Name = "product-service (8082)"; Dir = "product-service" },
    @{ Name = "order-service (8083)";   Dir = "order-service" },
    @{ Name = "api-gateway (8080)";     Dir = "api-gateway" }
)

foreach ($svc in $services) {
    $svcPath = Join-Path $root $svc.Dir
    Write-Host "Iniciando $($svc.Name)..." -ForegroundColor Cyan
    Start-Process powershell -ArgumentList @(
        "-NoExit",
        "-Command",
        "`$env:DB_PASSWORD='$DbPassword'; Set-Location '$svcPath'; Write-Host '=== $($svc.Name) ===' -ForegroundColor Green; mvn spring-boot:run"
    )
}

Write-Host "`nTodos los servicios fueron lanzados. API Gateway disponible en: http://localhost:8080" -ForegroundColor Green
