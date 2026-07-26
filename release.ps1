param (
    [string]$Version = $(Get-Date -Format "v1.0.yyyyMMddHHmm")
)

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "🚀 Starting Build & Release for $Version" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

Write-Host "`n[1/4] Committing and Pushing Changes..." -ForegroundColor Yellow
git add .
git commit -m "Auto-commit for release $Version"
git push origin main
if ($LASTEXITCODE -ne 0) {
    Write-Host "⚠️ Failed to push changes. Make sure you are authenticated with git." -ForegroundColor Red
}

Write-Host "`n[2/4] Building APK..." -ForegroundColor Yellow
.\gradlew.bat assembleDebug
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Build failed! Exiting." -ForegroundColor Red
    exit $LASTEXITCODE
}

$apkPath = "app\build\outputs\apk\debug\app-debug.apk"
if (-not (Test-Path $apkPath)) {
    Write-Host "❌ APK not found at $apkPath" -ForegroundColor Red
    exit 1
}
Write-Host "✅ Build successful!" -ForegroundColor Green

Write-Host "`n[3/4] Installing on Connected Device..." -ForegroundColor Yellow
adb install -r $apkPath
if ($LASTEXITCODE -ne 0) {
    Write-Host "⚠️ Install failed! Is your phone connected and unlocked?" -ForegroundColor Red
} else {
    Write-Host "✅ Install successful!" -ForegroundColor Green
}

Write-Host "`n[4/4] Creating GitHub Release..." -ForegroundColor Yellow
git tag $Version
git push origin $Version

# Create the release and upload the APK
gh release create $Version $apkPath --title "Release $Version" --notes "Automated release build"
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Failed to create GitHub Release. Check your gh CLI auth." -ForegroundColor Red
} else {
    Write-Host "✅ Release created successfully!" -ForegroundColor Green
}

Write-Host "`n🎉 All Done!" -ForegroundColor Cyan
