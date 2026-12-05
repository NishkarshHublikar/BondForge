$ErrorActionPreference = "Stop"
$timer = [System.Diagnostics.Stopwatch]::StartNew()
$baseUrl = "http://localhost:8080"
$valuationDate = "2026-12-06"
$bondId = "BOND-EVAL-$((Get-Date).ToString('yyyyMMddHHmmss'))"

Write-Host "`n=== BondForge Sample Evaluation ===" -ForegroundColor Cyan

Write-Host "`n[1/5] Starting application and database..."
docker compose up --build -d
if ($LASTEXITCODE -ne 0) {
    throw "Docker Compose failed to start."
}

Write-Host "`n[2/5] Waiting for application health..."
$healthy = $false
for ($i = 0; $i -lt 90; $i++) {
    try {
        $health = Invoke-RestMethod "$baseUrl/actuator/health" -TimeoutSec 3
        if ($health.status -eq "UP") {
            $healthy = $true
            break
        }
    } catch {
        Start-Sleep -Seconds 2
    }
}
if (-not $healthy) {
    throw "Application did not become healthy within 180 seconds."
}
Write-Host "Application is UP." -ForegroundColor Green

Write-Host "`n[3/5] Registering sample bond..."
$bond = @{
    bondId = $bondId
    faceValue = 1000
    annualCouponRate = 0.08
    issueDate = "2024-01-01"
    maturityDate = "2034-01-01"
    couponFrequency = 2
    dayCountConvention = "ACT_365_FIXED"
    currency = "INR"
} | ConvertTo-Json

$registration = Invoke-RestMethod `
    -Uri "$baseUrl/api/v1/bonds" `
    -Method Post -ContentType "application/json" -Body $bond
$registration | ConvertTo-Json -Depth 8

Write-Host "`n[4/5] Saving market data and pricing bond..."
$marketData = @{
    valuationDate = $valuationDate
    annualMarketYield = 0.075
    source = "BondForge sample evaluation"
} | ConvertTo-Json

$quote = Invoke-RestMethod `
    -Uri "$baseUrl/api/v1/bonds/$bondId/market-data" `
    -Method Post -ContentType "application/json" -Body $marketData
Write-Host "Market data:"
$quote | ConvertTo-Json -Depth 8

$pricing = Invoke-RestMethod `
    -Uri "$baseUrl/api/v1/bonds/$bondId/price-from-market?valuationDate=$valuationDate" `
    -Method Post
Write-Host "Market-based pricing:"
$pricing | ConvertTo-Json -Depth 10

Write-Host "`n[5/5] Evaluating price elasticity..."
$elasticityRequest = @{
    price1 = 100
    quantity1 = 1000
    price2 = 95
    quantity2 = 1100
} | ConvertTo-Json

$elasticity = Invoke-RestMethod `
    -Uri "$baseUrl/api/v1/bonds/elasticity" `
    -Method Post -ContentType "application/json" -Body $elasticityRequest
$elasticity | ConvertTo-Json -Depth 8

$timer.Stop()
Write-Host "`nEvaluation completed in $([math]::Round($timer.Elapsed.TotalSeconds, 2)) seconds." -ForegroundColor Cyan
Write-Host "Sample bond ID: $bondId"
