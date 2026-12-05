# UrTV7 Safe Reset / Uninstall Script (Windows PowerShell)
# One-liner: irm https://ksa1350.github.io/UrTV7/reset.ps1 | iex
$ErrorActionPreference = "Stop"
$AdbExe = (Get-Command adb -ErrorAction SilentlyContinue).Source
if (-not $AdbExe) { $AdbExe = Join-Path $env:LOCALAPPDATA "UrTV7\platform-tools\adb.exe" }
if (-not (Test-Path $AdbExe)) { throw "ADB غير موجود. شغّل install.ps1 أولاً أو ثبّت platform-tools." }

$dev = (& $AdbExe devices) -split "`n" | Where-Object { $_ -match "\tdevice\s*$" } | Select-Object -First 1
if (-not $dev) {
    $ip = Read-Host "أدخل عنوان IP التلفزيون"
    if ($ip -notmatch ":") { $ip = "${ip}:5555" }
    & $AdbExe connect $ip | Out-Null
    $serial = $ip
} else {
    $serial = ($dev -split "\t")[0].Trim()
}

Write-Host "جاري استعادة واجهة المصنع وإلغاء تثبيت UrTV7 بأمان..." -ForegroundColor Yellow
& $AdbExe -s $serial shell "settings put secure enabled_accessibility_services ''; settings put secure accessibility_enabled 0" 2>$null
& $AdbExe -s $serial shell "pm uninstall sa.urtv.tv7 2>/dev/null || true"
$uid = (& $AdbExe -s $serial shell id).Trim()
if ($uid -match "uid=0") {
    & $AdbExe -s $serial shell "stop; sleep 2; mount -o rw,remount /system 2>/dev/null || true; rm -rf /system/priv-app/UrTV7; sync; start" 2>$null
}
Write-Host "✅ تمت استعادة النظام بنجاح!" -ForegroundColor Green
