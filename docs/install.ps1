# ==============================================================================
# SH7 Auto-Installer for Windows (PowerShell)
# One-liner: irm https://ksa1350.github.io/SH7/install.ps1 | iex
# Repo:      https://github.com/ksa1350/SH7
# ==============================================================================
$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 -bor 3072 } catch {
    try { [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12 } catch { }
}

function Download-FileSafe {
    param([string]$Url, [string]$OutFile)
    $curl = Get-Command curl.exe -ErrorAction SilentlyContinue
    if ($curl) {
        & $curl.Source -fsSL --retry 3 -o $OutFile $Url
        if ($LASTEXITCODE -eq 0 -and (Test-Path $OutFile) -and (Get-Item $OutFile).Length -gt 1024) { return }
    }
    Invoke-WebRequest -Uri $Url -OutFile $OutFile -UseBasicParsing
}

$Repo = "ksa1350/SH7"
$ApkUrl = "https://github.com/$Repo/releases/latest/download/SH7.apk"
$WorkDir = Join-Path $env:LOCALAPPDATA "SH7"
$AdbDir = Join-Path $WorkDir "platform-tools"
$AdbExe = Join-Path $AdbDir "adb.exe"
$ApkFile = Join-Path $WorkDir "SH7.apk"

New-Item -ItemType Directory -Force -Path $WorkDir | Out-Null

Write-Host ""
Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "   SH7 v7.3 — المثبّت الذكي التلقائي لتلفزيون Android TV" -ForegroundColor Yellow
Write-Host "   https://ksa1350.github.io/SH7/" -ForegroundColor DarkCyan
Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host ""

# 1. Ensure ADB is available
$sysAdb = Get-Command adb -ErrorAction SilentlyContinue
if ($sysAdb) {
    $AdbExe = $sysAdb.Source
    Write-Host "[1/6] ADB موجود: $AdbExe" -ForegroundColor Green
} elseif (Test-Path $AdbExe) {
    Write-Host "[1/6] ADB موجود: $AdbExe" -ForegroundColor Green
} else {
    Write-Host "[1/6] جاري تحميل Android Platform-Tools (ADB) تلقائياً..." -ForegroundColor Yellow
    $zip = Join-Path $WorkDir "platform-tools.zip"
    Download-FileSafe -Url "https://dl.google.com/android/repository/platform-tools-latest-windows.zip" -OutFile $zip
    Expand-Archive -Path $zip -DestinationPath $WorkDir -Force
    Remove-Item $zip -Force
    Write-Host "      تم تثبيت ADB بنجاح ✅" -ForegroundColor Green
}

# 2. Auto-discover TV (USB or LAN subnet port 5555 scan)
Write-Host "[2/6] جاري البحث التلقائي عن التلفزيون على الشبكة أو USB..." -ForegroundColor Yellow
$targetSerial = ""

$existing = @((& $AdbExe devices) -split "`n" | Where-Object { $_ -match "\tdevice\s*$" })
if ($existing.Count -gt 0) {
    $targetSerial = ($existing[0] -split "\t")[0].Trim()
    Write-Host "      تم العثور على جهاز متصل مسبقاً: $targetSerial ✅" -ForegroundColor Green
}

if (-not $targetSerial) {
    # Find local IPv4 subnets
    $localIps = [System.Net.NetworkInformation.NetworkInterface]::GetAllNetworkInterfaces() |
        Where-Object { $_.OperationalStatus -eq 'Up' -and $_.NetworkInterfaceType -ne 'Loopback' } |
        ForEach-Object { $_.GetIPProperties().UnicastAddresses } |
        Where-Object { $_.Address.AddressFamily -eq 'InterNetwork' } |
        ForEach-Object { $_.Address.IPAddressToString } |
        Where-Object { $_ -match '^(192\.168\.|10\.|172\.(1[6-9]|2[0-9]|3[0-1])\.)' }

    $foundIps = New-Object System.Collections.Generic.List[string]
    foreach ($lip in $localIps) {
        $prefix = ($lip -split '\.')[0..2] -join '.'
        Write-Host "      فحص الشبكة $prefix.0/24 على المنفذ 5555..." -ForegroundColor DarkGray
        $tasks = @()
        for ($i = 1; $i -le 254; $i++) {
            $ip = "$prefix.$i"
            if ($ip -eq $lip) { continue }
            $tcp = New-Object System.Net.Sockets.TcpClient
            $t = $tcp.ConnectAsync($ip, 5555)
            $tasks += [PSCustomObject]@{ IP = $ip; Tcp = $tcp; Task = $t }
        }
        $deadline = [DateTime]::UtcNow.AddMilliseconds(900)
        foreach ($item in $tasks) {
            $rem = [int][Math]::Max(0, ($deadline - [DateTime]::UtcNow).TotalMilliseconds)
            try { $item.Task.Wait($rem) | Out-Null } catch {}
            if ($item.Tcp.Connected) {
                $foundIps.Add($item.IP)
            }
            try { $item.Tcp.Close() } catch {}
        }
    }

    foreach ($cand in $foundIps) {
        $connOut = & $AdbExe connect "${cand}:5555" 2>&1
        if ($connOut -match "connected|already connected") {
            $targetSerial = "${cand}:5555"
            Write-Host "      تم اكتشاف التلفزيون والاتصال به: $targetSerial ✅" -ForegroundColor Green
            break
        }
    }
}

if (-not $targetSerial) {
    Write-Host ""
    Write-Host "لم يتم العثور على تلفزيون مفتوح عليه ADB تلقائياً." -ForegroundColor Yellow
    Write-Host "تأكد من تفعيل (خيارات المطوّر -> تصحيح USB / ADB عبر الشبكة) في التلفزيون." -ForegroundColor DarkYellow
    $manualIp = Read-Host "أدخل عنوان IP الخاص بالتلفزيون (مثال: 192.168.1.50)"
    if (-not $manualIp) { throw "تم الإلغاء: لم يتم إدخال IP." }
    if ($manualIp -notmatch ":") { $manualIp = "${manualIp}:5555" }
    & $AdbExe connect $manualIp | Out-Null
    $targetSerial = $manualIp
}

# Wait for user to approve RSA debugging prompt on TV if unauthorized
for ($w = 0; $w -lt 20; $w++) {
    $st = (& $AdbExe -s $targetSerial get-state 2>&1)
    if ($st -match "device") { break }
    if ($w -eq 0) { Write-Host "      ⚠️ وافق على رسالة «السماح بتصحيح USB» الظاهرة على شاشة التلفزيون..." -ForegroundColor Magenta }
    Start-Sleep -Seconds 2
}

$model = (& $AdbExe -s $targetSerial shell getprop ro.product.model).Trim()
$sdk = (& $AdbExe -s $targetSerial shell getprop ro.build.version.sdk).Trim()
$uid = (& $AdbExe -s $targetSerial shell id).Trim()
$isRoot = $uid -match "uid=0"
Write-Host "      التلفزيون: $model (Android SDK $sdk | Root=$isRoot)" -ForegroundColor Cyan

# 3. Download latest SH7.apk from GitHub Releases
Write-Host "[3/6] جاري تحميل أحدث نسخة من SH7.apk..." -ForegroundColor Yellow
Download-FileSafe -Url $ApkUrl -OutFile $ApkFile
$apkSizeMb = [Math]::Round((Get-Item $ApkFile).Length / 1MB, 1)
Write-Host "      تم التحميل بنجاح ($apkSizeMb MB) ✅" -ForegroundColor Green

# 4. Smart Install (Root priv-app vs Standard Android TV) + Auto-Backup
Write-Host "[4/6] جاري حفظ نسخة احتياطية ثم تثبيت SH7 على التلفزيون..." -ForegroundColor Yellow
try {
    $curIp = (& $AdbExe -s $targetSerial shell "ip -4 addr show | grep 'inet ' | grep -v '127.0.0.1' | head -n 1 | awk '{print `$2}' | cut -d/ -f1" 2>$null).Trim()
    if ($curIp) {
        Invoke-WebRequest -Uri "http://${curIp}:8765/api/backup" -OutFile (Join-Path $WorkDir "SH7_backup.json") -TimeoutSec 3 -UseBasicParsing -ErrorAction SilentlyContinue | Out-Null
    }
} catch {}
$installedPriv = $false
if ($isRoot) {
    $freeKb = (& $AdbExe -s $targetSerial shell "df /system | tail -n 1 | awk '{print `$4}'" 2>$null).Trim()
    if ($freeKb -match '^\d+$' -and [int]$freeKb -gt 22000) {
        & $AdbExe -s $targetSerial push $ApkFile /data/local/tmp/SH7.apk | Out-Null
        & $AdbExe -s $targetSerial shell "stop; sleep 2; mount -o rw,remount /system 2>/dev/null || mount -o rw,remount / /system 2>/dev/null || true; rm -rf /system/priv-app/UrTV7 /system/priv-app/SH7; mkdir -p /system/priv-app/SH7; chmod 0755 /system/priv-app/SH7; cp /data/local/tmp/SH7.apk /system/priv-app/SH7/SH7.apk && sync && rm -f /data/local/tmp/SH7.apk && chmod 0644 /system/priv-app/SH7/SH7.apk; start" | Out-Null
        Write-Host "      تم التثبيت كتطبيق نظام (/system/priv-app/SH7) — جاري انتظار إعادة الإقلاع..." -ForegroundColor Green
        Start-Sleep -Seconds 14
        for ($i = 0; $i -lt 30; $i++) {
            $pm = (& $AdbExe -s $targetSerial shell "pm path sa.urtv.tv7" 2>$null)
            if ($pm -match "SH7") { break }
            Start-Sleep -Seconds 2
        }
        $installedPriv = $true
    }
}

if (-not $installedPriv) {
    & $AdbExe -s $targetSerial install -r -g $ApkFile
    Write-Host "      تم التثبيت القياسي بنجاح ✅" -ForegroundColor Green
}

# 5. Disable old stock TV launchers safely (saving restore list) + set SH7 as sole Home launcher
Write-Host "[5/6] جاري حفظ ملف استرجاع الواجهة القديمة وتعطيلها وتعيين SH7 كواجهة وحيدة..." -ForegroundColor Yellow
$sh7Check = (& $AdbExe -s $targetSerial shell "pm path sa.urtv.tv7" 2>$null)
if ($sh7Check -match "package:") {
    $knownLaunchers = @(
        "com.google.android.tvlauncher",
        "com.google.android.apps.tv.launcherx",
        "com.google.android.leanbacklauncher",
        "com.cultraview.launcher.technical.hs551",
        "com.mitv.tvhome",
        "com.xiaomi.tv.launcher",
        "com.tcl.tv.launcher",
        "com.hisense.tv.launcher",
        "com.android.tv.launcher"
    )
    $detected = New-Object System.Collections.Generic.HashSet[string]
    try {
        $resolved = (& $AdbExe -s $targetSerial shell "cmd package query-activities -a android.intent.action.MAIN -c android.intent.category.HOME 2>/dev/null | grep 'packageName='" 2>$null)
        foreach ($line in ($resolved -split "`n")) {
            if ($line -match "packageName=([^\s\r]+)") {
                $pkg = $Matches[1].Trim()
                if ($pkg -and $pkg -ne "sa.urtv.tv7" -and $pkg -ne "android" -and $pkg -notmatch "settings") {
                    [void]$detected.Add($pkg)
                }
            }
        }
    } catch {}
    foreach ($kp in $knownLaunchers) {
        $hasPkg = (& $AdbExe -s $targetSerial shell "pm path $kp" 2>$null)
        if ($hasPkg -match "package:") { [void]$detected.Add($kp) }
    }
    $disabledList = New-Object System.Collections.Generic.List[string]
    foreach ($oldPkg in $detected) {
        & $AdbExe -s $targetSerial shell "pm disable-user --user 0 $oldPkg" 2>$null | Out-Null
        $disabledList.Add($oldPkg)
        Write-Host "      تم تعطيل الواجهة القديمة: $oldPkg (قابلة للاسترجاع عبر reset.ps1)" -ForegroundColor DarkYellow
    }
    if ($disabledList.Count -gt 0) {
        $restoreTxt = ($disabledList -join "`n")
        $localRestore = Join-Path $WorkDir "SH7_old_launchers.txt"
        [System.IO.File]::WriteAllText($localRestore, $restoreTxt, [System.Text.Encoding]::UTF8)
        & $AdbExe -s $targetSerial push $localRestore /sdcard/SH7_old_launchers.txt 2>$null | Out-Null
        Write-Host "      تم حفظ ملف استرجاع الواجهة القديمة: /sdcard/SH7_old_launchers.txt ✅" -ForegroundColor Green
    }
}
& $AdbExe -s $targetSerial shell "cmd package set-home-activity sa.urtv.tv7/.HomeActivity 2>/dev/null || true" 2>$null
& $AdbExe -s $targetSerial shell "appops set sa.urtv.tv7 SYSTEM_ALERT_WINDOW allow 2>/dev/null || true" 2>$null
& $AdbExe -s $targetSerial shell "am start -n sa.urtv.tv7/.HomeActivity" | Out-Null
Start-Sleep -Seconds 2
& $AdbExe -s $targetSerial shell "settings put secure enabled_accessibility_services sa.urtv.tv7/sa.urtv.tv7.HomeKeyAccessibilityService; settings put secure accessibility_enabled 1" 2>$null
Start-Sleep -Seconds 1

# 6. Detect TV IP & Print Control Center URLs
$tvIp = (& $AdbExe -s $targetSerial shell "ip -4 addr show | grep 'inet ' | grep -v '127.0.0.1' | head -n 1 | awk '{print `$2}' | cut -d/ -f1").Trim()
if (-not $tvIp -and $targetSerial -match "^([0-9\.]+):") { $tvIp = $Matches[1] }

Write-Host ""
Write-Host "==========================================================" -ForegroundColor Green
Write-Host "   🎉 تم تثبيت وضبط SH7 على التلفزيون بنجاح!" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green
if ($tvIp) {
    Write-Host "   📱 لوحة التحكم الشاملة من الجوال:  http://${tvIp}:8765" -ForegroundColor Cyan
    Write-Host "   🎮 صالة الألعاب الجماعية للجوال:   http://${tvIp}:8765/play" -ForegroundColor Yellow
    Write-Host "   🖼️ رفع صورك للخلفية من الجوال:    http://${tvIp}:8765/photos" -ForegroundColor Magenta
}
Write-Host ""
Write-Host "   💡 لإضافة مفتاح Groq AI للتحكيم الذكي والأدعية، افتح رابط الجوال أعلاه -> تبويب الألعاب." -ForegroundColor DarkGray
Write-Host ""
