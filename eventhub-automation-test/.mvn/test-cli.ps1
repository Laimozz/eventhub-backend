param(
    [Parameter(Mandatory = $true)]
    [string]$MvnCmd,

    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$RawArgs
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$TestsRoot = Join-Path $ProjectRoot "src\test\java\com\eventhub\automation\tests"

$SuiteCatalog = [ordered]@{
    "01" = @{ Pkg = "register";             Role = "Guest";     Label = "Dang ky tai khoan" }
    "02" = @{ Pkg = "login";                Role = "Guest";     Label = "Dang nhap" }
    "03" = @{ Pkg = "explore";              Role = "Customer";  Label = "Tim kiem va loc su kien" }
    "04" = @{ Pkg = "booking";              Role = "Customer";  Label = "Dat ve va thanh toan" }
    "05" = @{ Pkg = "my_tickets";           Role = "Customer";  Label = "Xem ve dien tu va ma QR" }
    "06" = @{ Pkg = "staff_checkin";        Role = "Staff";     Label = "Soat ve (Check-in)" }
    "07" = @{ Pkg = "create_event";         Role = "Organizer"; Label = "Tao su kien" }
    "08" = @{ Pkg = "cancel_event";         Role = "Organizer"; Label = "Huy su kien" }
    "09" = @{ Pkg = "organizer_bookings";   Role = "Organizer"; Label = "Quan ly don dat ve" }
    "10" = @{ Pkg = "organizer_wallet";     Role = "Organizer"; Label = "Quan ly vi va yeu cau rut tien" }
    "11" = @{ Pkg = "admin_event_approval"; Role = "Admin";     Label = "Xet duyet su kien" }
    "12" = @{ Pkg = "admin_payout";         Role = "Admin";     Label = "Xet duyet yeu cau rut tien" }
    "13" = @{ Pkg = "admin_refunds";        Role = "Admin";     Label = "Hoan tien su kien da huy" }
}

$PkgToCode = @{}
foreach ($k in $SuiteCatalog.Keys) {
    $PkgToCode[$SuiteCatalog[$k].Pkg] = $k
}

function Get-TestsInPackage {
    param([string]$Pkg)
    $dir = Join-Path $TestsRoot $Pkg
    if (-not (Test-Path $dir)) { return @() }
    return @(Get-ChildItem -Path $dir -Filter "*Test.java" | Sort-Object Name)
}

function Show-PackageTests {
    param([string]$Code)
    $padded = $Code.PadLeft(2, '0')
    if (-not $SuiteCatalog.Contains($padded)) {
        Write-Host "[EventHub Test] Khong tim thay nhom so $padded. Go '.\mvnw test list' de xem danh sach." -ForegroundColor Red
        exit 1
    }
    $entry = $SuiteCatalog[$padded]
    $tests = Get-TestsInPackage $entry.Pkg
    Write-Host ""
    Write-Host ("=== Nhom {0}: {1} (package: {2}) ===" -f $padded, $entry.Label, $entry.Pkg) -ForegroundColor Cyan
    $idx = 0
    foreach ($t in $tests) {
        $idx++
        $cls = [System.IO.Path]::GetFileNameWithoutExtension($t.Name)
        Write-Host ("  {0}.{1}  ->  {2}" -f [int]$padded, $idx, $cls)
    }
    Write-Host ""
    Write-Host ("Chay ca nhom:   .\mvnw test {0}   hoac   .\mvnw test {1}" -f [int]$padded, $entry.Pkg) -ForegroundColor Yellow
    Write-Host ("Chay 1 test:    .\mvnw test {0}.1  hoac   .\mvnw test <TenClassTest>" -f [int]$padded) -ForegroundColor Yellow
    Write-Host ""
}

function Show-Usage {
    Write-Host ""
    Write-Host "=== EventHub Automation Test CLI ===" -ForegroundColor Cyan
    Write-Host "Cu phap: .\mvnw test <muc-tieu> [tuy-chon]" -ForegroundColor White
    Write-Host ""
    Write-Host "Vi du nhanh:" -ForegroundColor Yellow
    Write-Host "  .\mvnw test list                   Xem danh sach 13 nhom chuc nang cot loi (01 - 13)"
    Write-Host "  .\mvnw test list 4                 Xem danh sach tung test case trong nhom 04 (Dat ve)"
    Write-Host "  .\mvnw test 1                      Chay toan bo test cua nhom 01 (Dang ky tai khoan)"
    Write-Host "  .\mvnw test 1 2                    Chay nhieu nhom (01 va 02)"
    Write-Host "  .\mvnw test 1-5                    Chay theo dai nhom (01 den 05)"
    Write-Host "  .\mvnw test 4.1                    Chay test thu 1 trong nhom 04"
    Write-Host "  .\mvnw test register               Chay theo ten package Java (register, booking, admin_refunds...)"
    Write-Host "  .\mvnw test RegisterCustomerSuccessTest   Chay 1 class test cu the"
    Write-Host "  .\mvnw test guest                  Chay nhom Guest (01 - 02)"
    Write-Host "  .\mvnw test customer               Chay nhom Customer (03 - 05)"
    Write-Host "  .\mvnw test staff                  Chay nhom Staff (06)"
    Write-Host "  .\mvnw test organizer              Chay nhom Organizer (07 - 10)"
    Write-Host "  .\mvnw test admin                  Chay nhom Admin (11 - 13)"
    Write-Host "  .\mvnw test smoke                  Chay CheckEnvironment + test dau tien cua moi nhom"
    Write-Host "  .\mvnw test env                    Chay CheckEnvironmentTest (kiem tra BE/FE/DB)"
    Write-Host "  .\mvnw test all                    Chay full suite (testng.xml)"
    Write-Host ""
    Write-Host "Tuy chon bo sung (khong can -D):" -ForegroundColor Yellow
    Write-Host "  headless       Chay ngam Chrome (khong mo cua so)"
    Write-Host "  fast           Tat delay giua cac buoc (step.delay=0)"
    Write-Host "  slow           Cham lai 2s moi buoc de quan sat (step.delay=2000)"
    Write-Host "  edge / chrome  Chon trinh duyet chay test"
    Write-Host "  docker / local Chon DB Docker (localhost:5433) hoac Local (localhost:5432) - mac dinh tu nhan dien"
    Write-Host "  no-rollback    Tat tu dong rollback database sau test"
    Write-Host "  ignore-fail    Khong bao BUILD FAILURE khi co test fail"
    Write-Host "  Vi du ket hop: .\mvnw test 4 headless fast" -ForegroundColor Green
    Write-Host ""
    Write-Host "Danh sach 13 nhom chuc nang cot loi (theo thu tu chay):" -ForegroundColor Yellow

    $totalTests = 0
    foreach ($code in $SuiteCatalog.Keys) {
        $entry = $SuiteCatalog[$code]
        $count = (Get-TestsInPackage $entry.Pkg).Count
        $totalTests += $count
        Write-Host ("  {0}  [{1,-9}] ({2,2} tests)  {3,-22} - {4}" -f $code, $entry.Role, $count, $entry.Pkg, $entry.Label)
    }
    Write-Host ""
    Write-Host ("Tong cong: {0} Test Cases trong {1} nhom chuc nang (+ CheckEnvironmentTest)." -f $totalTests, $SuiteCatalog.Count) -ForegroundColor Cyan
    Write-Host ""
}

function Add-SuitePattern {
    param(
        [string]$CodeStr,
        [System.Collections.Generic.List[string]]$Patterns
    )
    $padded = $CodeStr.PadLeft(2, '0')
    if (-not $SuiteCatalog.Contains($padded)) {
        Write-Host "[EventHub Test] Khong tim thay nhom so $padded. Go '.\mvnw test list' de xem danh sach." -ForegroundColor Red
        return "NOT_FOUND"
    }
    $pkg = $SuiteCatalog[$padded].Pkg
    $pattern = "com.eventhub.automation.tests.$pkg.*Test"
    if (-not $Patterns.Contains($pattern)) {
        $Patterns.Add($pattern)
    }
    return "OK"
}

function Add-SingleTestByIndex {
    param(
        [string]$CodeStr,
        [int]$Index,
        [System.Collections.Generic.List[string]]$Patterns
    )
    $padded = $CodeStr.PadLeft(2, '0')
    if (-not $SuiteCatalog.Contains($padded)) {
        Write-Host "[EventHub Test] Khong tim thay nhom so $padded. Go '.\mvnw test list' de xem danh sach." -ForegroundColor Red
        return "NOT_FOUND"
    }
    $pkg = $SuiteCatalog[$padded].Pkg
    $tests = Get-TestsInPackage $pkg
    if ($Index -lt 1 -or $Index -gt $tests.Count) {
        Write-Host "[EventHub Test] Nhom $padded ($pkg) chi co $($tests.Count) test case (khong co muc $Index). Go '.\mvnw test list $padded' de xem." -ForegroundColor Red
        return "NOT_FOUND"
    }
    $cls = [System.IO.Path]::GetFileNameWithoutExtension($tests[$Index - 1].Name)
    $pat = "com.eventhub.automation.tests.$pkg.$cls"
    if (-not $Patterns.Contains($pat)) {
        $Patterns.Add($pat)
    }
    return "OK"
}

# Handle "list <group>" early
for ($idx = 0; $idx -lt $RawArgs.Count; $idx++) {
    $a = $RawArgs[$idx].Trim()
    if ($a -ieq "list" -or $a -ieq "--list") {
        if ($idx + 1 -lt $RawArgs.Count) {
            $next = $RawArgs[$idx + 1].Trim()
            if ($next -match '^\d{1,2}$') {
                Show-PackageTests $next
                exit 0
            } elseif ($PkgToCode.ContainsKey($next.ToLower())) {
                Show-PackageTests $PkgToCode[$next.ToLower()]
                exit 0
            }
        }
        Show-Usage
        exit 0
    }
}

$MavenGoals = [System.Collections.Generic.List[string]]::new()
$MavenFlags = [System.Collections.Generic.List[string]]::new()
$TestPatterns = [System.Collections.Generic.List[string]]::new()
$HasExplicitDTest = $false
$HasExplicitDbUrl = $false
$ForceAll = $false

foreach ($raw in $RawArgs) {
    if ([string]::IsNullOrWhiteSpace($raw)) { continue }
    $arg = $raw.Trim()

    if ($arg -ieq "clean" -or $arg -ieq "test") {
        if (-not $MavenGoals.Contains($arg.ToLower())) {
            $MavenGoals.Add($arg.ToLower())
        }
        continue
    }

    if ($arg.StartsWith("-")) {
        switch ($arg.ToLower()) {
            "--help"        { Show-Usage; exit 0 }
            "-h"            { Show-Usage; exit 0 }
            "--headless"    { $MavenFlags.Add("-Dheadless=true"); $arg = $null; break }
            "-headless"     { $MavenFlags.Add("-Dheadless=true"); $arg = $null; break }
            "--ui"          { $MavenFlags.Add("-Dheadless=false"); $arg = $null; break }
            "--headed"      { $MavenFlags.Add("-Dheadless=false"); $arg = $null; break }
            "--fast"        { $MavenFlags.Add("-Dstep.delay=0"); $arg = $null; break }
            "--normal"      { $MavenFlags.Add("-Dstep.delay=500"); $arg = $null; break }
            "--slow"        { $MavenFlags.Add("-Dstep.delay=2000"); $arg = $null; break }
            "--no-rollback" { $MavenFlags.Add("-Ddb.rollback.enabled=false"); $arg = $null; break }
            "--ignore-fail" { $MavenFlags.Add("-Dtest.failure.ignore=true"); $arg = $null; break }
        }
        if ($null -eq $arg) { continue }
        if ($arg -like "-Dtest=*") { $HasExplicitDTest = $true }
        if ($arg -like "-Ddb.url=*") { $HasExplicitDbUrl = $true }
        $MavenFlags.Add($arg)
        continue
    }

    if ($arg -ieq "help" -or $arg -ieq "/?") {
        Show-Usage
        exit 0
    }

    $handled = $true
    switch ($arg.ToLower()) {
        "headless"    { $MavenFlags.Add("-Dheadless=true"); break }
        "ui"          { $MavenFlags.Add("-Dheadless=false"); break }
        "headed"      { $MavenFlags.Add("-Dheadless=false"); break }
        "fast"        { $MavenFlags.Add("-Dstep.delay=0"); break }
        "normal"      { $MavenFlags.Add("-Dstep.delay=500"); break }
        "slow"        { $MavenFlags.Add("-Dstep.delay=2000"); break }
        "chrome"      { $MavenFlags.Add("-Dbrowser=chrome"); break }
        "edge"        { $MavenFlags.Add("-Dbrowser=edge"); break }
        "docker"      { $MavenFlags.Add("-Ddb.url=jdbc:postgresql://localhost:5433/eventhub_db"); $HasExplicitDbUrl = $true; break }
        "local"       { $MavenFlags.Add("-Ddb.url=jdbc:postgresql://localhost:5432/eventhub_db"); $HasExplicitDbUrl = $true; break }
        "no-rollback" { $MavenFlags.Add("-Ddb.rollback.enabled=false"); break }
        "ignore-fail" { $MavenFlags.Add("-Dtest.failure.ignore=true"); break }
        "all"         { $ForceAll = $true; break }
        "env"         { if (-not $TestPatterns.Contains("CheckEnvironmentTest")) { $TestPatterns.Add("CheckEnvironmentTest") }; break }
        "check"       { if (-not $TestPatterns.Contains("CheckEnvironmentTest")) { $TestPatterns.Add("CheckEnvironmentTest") }; break }
        "smoke"       {
            if (-not $TestPatterns.Contains("CheckEnvironmentTest")) { $TestPatterns.Add("CheckEnvironmentTest") }
            foreach ($code in $SuiteCatalog.Keys) {
                [void](Add-SingleTestByIndex $code 1 $TestPatterns)
            }
            break
        }
        "guest"       { @(1..2)   | ForEach-Object { [void](Add-SuitePattern "$_" $TestPatterns) }; break }
        "customer"    { @(3..5)   | ForEach-Object { [void](Add-SuitePattern "$_" $TestPatterns) }; break }
        "staff"       { @(6)      | ForEach-Object { [void](Add-SuitePattern "$_" $TestPatterns) }; break }
        "organizer"   { @(7..10)  | ForEach-Object { [void](Add-SuitePattern "$_" $TestPatterns) }; break }
        "admin"       { @(11..13) | ForEach-Object { [void](Add-SuitePattern "$_" $TestPatterns) }; break }
        default       { $handled = $false }
    }
    if ($handled) { continue }

    $subTokens = $arg -split ','
    foreach ($sub in $subTokens) {
        $token = $sub.Trim()
        if ([string]::IsNullOrWhiteSpace($token)) { continue }

        if ($token -match '^(\d{1,2})-(\d{1,2})$') {
            $start = [int]$matches[1]
            $end = [int]$matches[2]
            if ($start -gt $end) { $tmp = $start; $start = $end; $end = $tmp }
            for ($i = $start; $i -le $end; $i++) {
                if ((Add-SuitePattern "$i" $TestPatterns) -eq "NOT_FOUND") { exit 1 }
            }
        }
        elseif ($token -match '^(\d{1,2})[\._](\d{1,2})$') {
            if ((Add-SingleTestByIndex $matches[1] ([int]$matches[2]) $TestPatterns) -eq "NOT_FOUND") { exit 1 }
        }
        elseif ($token -match '^(\d{1,2})$') {
            if ((Add-SuitePattern $matches[1] $TestPatterns) -eq "NOT_FOUND") { exit 1 }
        }
        elseif ($PkgToCode.ContainsKey($token.ToLower())) {
            [void](Add-SuitePattern $PkgToCode[$token.ToLower()] $TestPatterns)
        }
        elseif ($token -like '*Test' -or $token -like '*`**' -or $token -like 'com.eventhub.*') {
            if (-not $TestPatterns.Contains($token)) {
                $TestPatterns.Add($token)
            }
        }
        else {
            Write-Host "[EventHub Test] Khong hieu tham so: '$token'" -ForegroundColor Red
            Write-Host "Go '.\mvnw test list' de xem danh sach 13 nhom chuc nang cot loi va huong dan." -ForegroundColor Yellow
            exit 1
        }
    }
}

if ($MavenGoals.Count -eq 0) {
    $MavenGoals.Add("test")
}

$FinalArgs = [System.Collections.Generic.List[string]]::new()
foreach ($g in $MavenGoals) { $FinalArgs.Add($g) }

if (-not $HasExplicitDTest -and -not $ForceAll -and $TestPatterns.Count -gt 0) {
    $joined = $TestPatterns -join ","
    $FinalArgs.Add("-Dtest=$joined")
    Write-Host "[EventHub Test] Target: $joined" -ForegroundColor Cyan
} elseif (-not $HasExplicitDTest -and $TestPatterns.Count -eq 0) {
    Write-Host "[EventHub Test] Target: Full Test Suite (testng.xml)" -ForegroundColor Cyan
}

if (-not $HasExplicitDbUrl) {
    $dockerBackendUp = $false
    try {
        $running = docker ps --filter "name=^/eventhub-backend-1$" --filter "status=running" --format "{{.Names}}" 2>$null
        if ($running -eq "eventhub-backend-1") { $dockerBackendUp = $true }
    } catch {}
    $port5433Open = $null -ne (Get-NetTCPConnection -LocalPort 5433 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1)
    $port5432Open = $null -ne (Get-NetTCPConnection -LocalPort 5432 -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1)

    if ($dockerBackendUp -and $port5433Open) {
        $MavenFlags.Add("-Ddb.url=jdbc:postgresql://localhost:5433/eventhub_db")
        Write-Host "[EventHub Test] Database: Docker (localhost:5433)" -ForegroundColor DarkCyan
    } elseif ($port5432Open) {
        $MavenFlags.Add("-Ddb.url=jdbc:postgresql://localhost:5432/eventhub_db")
        Write-Host "[EventHub Test] Database: Local (localhost:5432)" -ForegroundColor DarkCyan
    } elseif ($port5433Open) {
        $MavenFlags.Add("-Ddb.url=jdbc:postgresql://localhost:5433/eventhub_db")
        Write-Host "[EventHub Test] Database: Docker (localhost:5433)" -ForegroundColor DarkCyan
    }
}

foreach ($f in $MavenFlags) { $FinalArgs.Add($f) }

if ($MavenFlags.Count -gt 0) {
    Write-Host "[EventHub Test] Options: $($MavenFlags -join ' ')" -ForegroundColor DarkCyan
}

$CmdLineParts = [System.Collections.Generic.List[string]]::new()
$CmdLineParts.Add("`"$MvnCmd`"")
foreach ($a in $FinalArgs) {
    if ($a -match '[,\s\*;]') {
        $CmdLineParts.Add("`"$a`"")
    } else {
        $CmdLineParts.Add($a)
    }
}

$FullCmdLine = $CmdLineParts -join " "
cmd.exe /c $FullCmdLine
exit $LASTEXITCODE
