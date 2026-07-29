Write-Host "Starting DarkPrince VPN Tests"
Write-Host "=============================="
Write-Host ""

# Step 1: Unit Tests
Write-Host "Step 1: Running Unit Tests..."
./gradlew testDebugUnitTest

if ($LASTEXITCODE -ne 0) {
    Write-Host "Unit Tests FAILED" -ForegroundColor Red
    exit 1
}
Write-Host "Unit Tests PASSED" -ForegroundColor Green
Write-Host ""

# Step 2: Check for emulator
Write-Host "Step 2: Checking for emulator..."
$emulators = adb devices | Select-String "emulator"

if ($emulators.Count -eq 0) {
    Write-Host "No emulator found. Skipping UI tests." -ForegroundColor Yellow
} else {
    Write-Host "Running UI Tests..."
    ./gradlew connectedAndroidTest
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "UI Tests FAILED" -ForegroundColor Red
        exit 1
    }
    Write-Host "UI Tests PASSED" -ForegroundColor Green
}

Write-Host ""
Write-Host "All tests completed successfully" -ForegroundColor Green
Write-Host "Reports:"
Write-Host "  Unit: app/build/reports/tests/testDebugUnitTest/index.html"
Write-Host "  UI: app/build/reports/androidTest/connected/index.html"