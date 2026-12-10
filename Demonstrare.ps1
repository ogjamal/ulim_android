param([string]$Serial, [string]$AdbPath)
$ErrorActionPreference = 'Stop'
if (!$AdbPath) {
    $candidate = Get-Command adb -ErrorAction SilentlyContinue
    if ($candidate) { $AdbPath = $candidate.Source }
    else {
        foreach ($sdk in @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, "$env:LOCALAPPDATA\Android\Sdk")) {
            if ($sdk -and (Test-Path (Join-Path $sdk 'platform-tools\adb.exe'))) {
                $AdbPath = Join-Path $sdk 'platform-tools\adb.exe'
                break
            }
        }
    }
}
if (!$AdbPath -or !(Test-Path $AdbPath)) { throw 'ADB lipsește. Instalează Android SDK Platform-Tools din Android Studio.' }
$deviceArgs = @()
if ($Serial) { $deviceArgs = @('-s', $Serial) }
function Invoke-Adb {
    $lines = & $AdbPath @deviceArgs @args
    if ($LASTEXITCODE -ne 0) { throw ('ADB a oprit comanda ' + $args[0]) }
    return $lines
}
function Get-Tree {
    Invoke-Adb shell uiautomator dump /sdcard/window-notariat.xml | Out-Null
    return [xml]((Invoke-Adb shell cat /sdcard/window-notariat.xml) -join [Environment]::NewLine)
}
function Tap-Node($node) {
    $coords = [regex]::Matches($node.bounds, '\d+')
    if ($coords.Count -ne 4) { throw 'Controlul nu este vizibil.' }
    $x = [int](([int]$coords[0].Value + [int]$coords[2].Value) / 2)
    $y = [int](([int]$coords[1].Value + [int]$coords[3].Value) / 2)
    Invoke-Adb shell input tap $x $y | Out-Null
    Start-Sleep -Milliseconds 450
}
function Save-Screen($name) {
    $remote = '/sdcard/notariat-demo-' + $name + '.png'
    Invoke-Adb shell screencap -p $remote | Out-Null
    Invoke-Adb pull $remote (Join-Path $captureFolder ($name + '.png')) | Out-Null
    Invoke-Adb shell rm $remote | Out-Null
}
$device = Invoke-Adb get-state
if ($device -notcontains 'device') { throw 'Pornește emulatorul sau conectează și autorizează telefonul. Pentru mai multe dispozitive folosește -Serial.' }
$package = 'md.ulim.notariat'
$found = Invoke-Adb shell pm list packages $package
if ($found -notcontains ('package:' + $package)) {
    $result = Invoke-Adb install (Join-Path $PSScriptRoot 'distributie\BirouNotarial.apk')
    if ($result -notcontains 'Success') { throw ($result -join ' ') }
}
$captureFolder = Join-Path $PSScriptRoot ('Capturi-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))
New-Item -ItemType Directory -Path $captureFolder | Out-Null
Invoke-Adb shell am force-stop $package | Out-Null
Invoke-Adb shell am start -W -n "$package/.MainActivity" | Out-Null
$tree = Get-Tree
$add = $tree.SelectNodes('//node') | Where-Object { $_.text -ieq 'Adaugă' } | Select-Object -First 1
if (!$add) { throw 'Deblochează ecranul și deschide registrul operațiilor.' }
Save-Screen '01-registru'
Tap-Node $add
$tree = Get-Tree
if (!($tree.SelectNodes('//node') | Where-Object { $_.text -ieq 'Data operației' })) { throw 'Formularul de operație nu a fost identificat.' }
Save-Screen '02-formular'
Invoke-Adb shell input keyevent 4 | Out-Null
Start-Sleep -Milliseconds 400
$tree = Get-Tree
$row = $tree.SelectSingleNode('//node[@class="android.widget.ListView"]/node[1]')
if (!$row) {
    Invoke-Adb shell input keyevent 4 | Out-Null
    Start-Sleep -Milliseconds 400
    $tree = Get-Tree
    $row = $tree.SelectSingleNode('//node[@class="android.widget.ListView"]/node[1]')
}
if (!$row) { throw 'Registrul trebuie să conțină cel puțin o operație pentru captura fișei.' }
Tap-Node $row
$tree = Get-Tree
if (!($tree.SelectNodes('//node') | Where-Object { $_.text -ieq 'Modifică' })) { throw 'Fișa nu a fost identificată.' }
Save-Screen '03-fisa'
Invoke-Adb shell rm /sdcard/window-notariat.xml | Out-Null
$html = @"
<!doctype html><html lang="ro"><meta charset="utf-8"><title>Birou notarial – capturi Android</title>
<style>@page{size:A4;margin:18mm}body{font:15px Arial;color:#173d40}section{break-after:page}section:last-of-type{break-after:auto}img{display:block;max-width:100%;max-height:220mm;margin:10mm auto}h2{font-size:20px}</style>
<section><h2>Figura A1. Registrul operațiilor</h2><img src="01-registru.png"></section>
<section><h2>Figura A2. Introducerea unei operații</h2><img src="02-formular.png"></section>
<section><h2>Figura A3. Fișa operației selectate</h2><img src="03-fisa.png"></section></html>
"@
[IO.File]::WriteAllText((Join-Path $captureFolder 'Anexa.html'), $html, [Text.UTF8Encoding]::new($false))
Write-Host "Cele trei capturi și anexa imprimabilă sunt în $captureFolder."
