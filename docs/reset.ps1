# SH7 Safe Reset / Uninstall Script (Windows PowerShell)
# One-liner: irm https://ksa1350.github.io/SH7/reset.ps1 | iex
$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$WorkDir = Join-Path $env:LOCALAPPDATA "SH7"
$AdbExe = (Get-Command adb -ErrorAction SilentlyContinue).Source
if (-not $AdbExe) { $AdbExe = Join-Path $WorkDir "platform-tools\adb.exe" }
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

Write-Host "جاري استعادة واجهة المصنع الأصلية أولاً ثم إلغاء تثبيت SH7 بأمان..." -ForegroundColor Yellow

# 1. Re-enable old stock launchers from restore file + known list BEFORE uninstalling SH7!
$toEnable = New-Object System.Collections.Generic.HashSet[string]
$tvSaved = (& $AdbExe -s $serial shell "cat /sdcard/SH7_old_launchers.txt 2>/dev/null" 2>$null)
foreach ($line in ($tvSaved -split "`n")) {
    $p = $line.Trim()
    if ($p) { [void]$toEnable.Add($p) }
}
$localRestore = Join-Path $WorkDir "SH7_old_launchers.txt"
if (Test-Path $localRestore) {
    foreach ($line in (Get-Content $localRestore)) {
        $p = $line.Trim()
        if ($p) { [void]$toEnable.Add($p) }
    }
}
foreach ($kp in @(
    "com.google.android.tvlauncher",
    "com.google.android.apps.tv.launcherx",
    "com.google.android.leanbacklauncher",
    "com.cultraview.launcher.technical.hs551",
    "com.mitv.tvhome",
    "com.xiaomi.tv.launcher",
    "com.tcl.tv.launcher",
    "com.hisense.tv.launcher",
    "com.android.tv.launcher"
)) {
    [void]$toEnable.Add($kp)
}

foreach ($pkg in $toEnable) {
    & $AdbExe -s $serial shell "pm enable $pkg 2>/dev/null || true" 2>$null | Out-Null
}
Write-Host "تمت إعادة تفعيل واجهة المصنع الأصلية ✅" -ForegroundColor Green

# 2. Disable accessibility service & uninstall SH7
& $AdbExe -s $serial shell "settings put secure enabled_accessibility_services ''; settings put secure accessibility_enabled 0" 2>$null
& $AdbExe -s $serial shell "pm uninstall sa.urtv.tv7 2>/dev/null || true"
$uid = (& $AdbExe -s $serial shell id).Trim()
if ($uid -match "uid=0") {
    & $AdbExe -s $serial shell "stop; sleep 2; mount -o rw,remount /system 2>/dev/null || true; rm -rf /system/priv-app/SH7 /system/priv-app/UrTV7; sync; start" 2>$null
}
& $AdbExe -s $serial shell "input keyevent KEYCODE_HOME" 2>$null | Out-Null
Write-Host "✅ تمت استعادة واجهة المصنع بنجاح!" -ForegroundColor Green
