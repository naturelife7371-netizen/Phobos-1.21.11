<#
.SYNOPSIS
    Read-only verification of the Fabric 1.21.11 port of 3arthh4ck 1.8.5.

.DESCRIPTION
    Performs the following checks without modifying or building anything:
      1. SHA-256 of 3arthh4ck-1.8.5.zip must start with 4052BB0CD7F177D8.
      2. Counts .java entries in the ZIP and .java files in src\main\java.
      3. Scans ONLY the target src\main\java tree for legacy Forge/1.12.2 tokens.
      4. Prints per-token file/occurrence counts and up to 20 offending files.
      5. Confirms real module implementations and Bootstrap registrations exist.
      6. Prints a PASS / WARN / FAIL summary and sets an exit code.

    Compatible with Windows PowerShell 5.1 and newer. No Gradle invocation,
    no writes, no deletes: only Get-FileHash, Get-ChildItem, ReadAllText and
    ZipFile.OpenRead are used.

.EXAMPLE
    powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\verify_port.ps1
#>
[CmdletBinding()]
param(
    [string] $Root
)

Set-StrictMode -Version 2.0
$ErrorActionPreference = 'Stop'

# ----------------------------- configuration -----------------------------
$ExpectedHashPrefix = '4052BB0CD7F177D8' # SHA-256 prefix of the archived ZIP
$ZipFileName        = '3arthh4ck-1.8.5.zip'
$SrcRelative        = 'src\main\java'
$ModulesRelative    = 'src\main\java\me\earth\earthhack\impl\modules'
$BootstrapRelative  = 'src\main\java\me\earth\earthhack\fabric\Bootstrap.java'
$ShellMarker        = 'Ported shell'
$MaxFilesPerToken   = 20

# Exact, case-sensitive literal substrings (no regex). Dots and '@' are literal.
$LegacyTokens = @(
    'net.minecraftforge',
    'net.minecraft.client.Minecraft;',
    'net.minecraft.client.gui.inventory',
    'InventoryPlayer',
    'EntityLivingBase',
    'EntityPlayerSP',
    'AxisAlignedBB',
    'EnumFacing',
    'IBlockState',
    'ResourceLocation',
    'GlStateManager',
    'Tessellator.getInstance',
    'posX',
    'posY',
    'posZ',
    'motionX',
    'motionY',
    'motionZ',
    'rotationYaw',
    'rotationPitch',
    'isDead',
    '@SubscribeEvent'
)

$script:Failures = 0
$script:Warnings = 0

function Write-Check {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory = $true)]
        [ValidateSet('PASS', 'WARN', 'FAIL')]
        [string] $Status,
        [Parameter(Mandatory = $true)]
        [string] $Message
    )
    $color = 'Gray'
    switch ($Status) {
        'PASS' { $color = 'Green' }
        'WARN' { $color = 'Yellow'; $script:Warnings++ }
        'FAIL' { $color = 'Red';    $script:Failures++ }
    }
    Write-Host ('[{0}] {1}' -f $Status, $Message) -ForegroundColor $color
}

function Get-OccurrenceCount {
    [CmdletBinding()]
    param(
        [string] $Text,
        [string] $Token
    )
    if ([string]::IsNullOrEmpty($Text) -or [string]::IsNullOrEmpty($Token)) { return 0 }

    $tokenLength = $Token.Length
    $textLength  = $Text.Length
    if ($tokenLength -gt $textLength) { return 0 }

    $count = 0
    $start = 0
    while ($start -le ($textLength - $tokenLength)) {
        $index = $Text.IndexOf($Token, $start, [System.StringComparison]::Ordinal)
        if ($index -lt 0) { break }
        $count++
        $start = $index + [Math]::Max(1, $tokenLength) # advance past this hit
    }
    return $count
}

function Get-RelativePath {
    [CmdletBinding()]
    param(
        [string] $FullName,
        [string] $BaseDirectory
    )
    $prefix = $BaseDirectory.TrimEnd('\') + '\'
    if ($FullName.StartsWith($prefix, [System.StringComparison]::OrdinalIgnoreCase)) {
        return $FullName.Substring($prefix.Length)
    }
    return $FullName
}

# ------------------------------- setup -----------------------------------
# $PSScriptRoot is not populated during param binding on Windows PowerShell
# 5.1, so resolve the project root from the script body instead.
if ([string]::IsNullOrWhiteSpace($Root)) {
    $scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
    if ([string]::IsNullOrWhiteSpace($scriptDir)) { $scriptDir = $PSScriptRoot }
    $Root = Split-Path -Parent $scriptDir
}
$rootPath    = [System.IO.Path]::GetFullPath($Root)
$zipPath     = Join-Path $rootPath $ZipFileName
$srcPath     = Join-Path $rootPath $SrcRelative
$modulesPath   = Join-Path $rootPath $ModulesRelative
$bootstrapPath = Join-Path $rootPath $BootstrapRelative

$targetJavaFiles = @()
$tokenStats = @()
foreach ($token in $LegacyTokens) {
    $tokenStats += [pscustomobject]@{
        Token       = $token
        Files       = @()
        Occurrences = 0
    }
}

Write-Host '=============================================================='
Write-Host ' Fabric 1.21.11 port verification (READ-ONLY)'
Write-Host '=============================================================='
Write-Host ('Root : {0}' -f $rootPath)
Write-Host ('Zip  : {0}' -f $ZipFileName)
Write-Host ''

try {
    # --------------------------- 1. archive hash --------------------------
    if (-not (Test-Path -LiteralPath $zipPath -PathType Leaf)) {
        Write-Check -Status FAIL -Message ('Archive not found: {0}' -f $ZipFileName)
    }
    else {
        try {
            $hash = (Get-FileHash -LiteralPath $zipPath -Algorithm SHA256).Hash
            Write-Host ('     SHA-256        : {0}' -f $hash)
            Write-Host ('     Expected prefix: {0}' -f $ExpectedHashPrefix)
            if ($hash.StartsWith($ExpectedHashPrefix, [System.StringComparison]::OrdinalIgnoreCase)) {
                Write-Check -Status PASS -Message ('Archive hash still starts with {0}' -f $ExpectedHashPrefix)
            }
            else {
                $actualPrefix = $hash.Substring(0, [Math]::Min($ExpectedHashPrefix.Length, $hash.Length))
                Write-Check -Status FAIL -Message ('Archive hash changed: expected {0}, got {1}' -f $ExpectedHashPrefix, $actualPrefix)
            }
        }
        catch {
            Write-Check -Status FAIL -Message ('Could not hash archive: {0}' -f $_.Exception.Message)
        }
    }

    # ---------------------- 2. archive vs target counts -------------------
    $archiveJavaCount = 0
    if (Test-Path -LiteralPath $zipPath -PathType Leaf) {
        try {
            Add-Type -AssemblyName System.IO.Compression.FileSystem -ErrorAction Stop
            $zip = [System.IO.Compression.ZipFile]::OpenRead($zipPath)
            try {
                $archiveJavaCount = @($zip.Entries | Where-Object {
                    $_.FullName.EndsWith('.java', [System.StringComparison]::OrdinalIgnoreCase)
                }).Count
            }
            finally {
                $zip.Dispose()
            }
            if ($archiveJavaCount -gt 0) {
                Write-Check -Status PASS -Message ('Archive enumerated: {0} .java entry/entries' -f $archiveJavaCount)
            }
            else {
                Write-Check -Status FAIL -Message 'Archive contains no .java entries'
            }
        }
        catch {
            Write-Check -Status FAIL -Message ('Could not read archive entries: {0}' -f $_.Exception.Message)
        }
    }

    if (-not (Test-Path -LiteralPath $srcPath -PathType Container)) {
        Write-Check -Status FAIL -Message ('Target source directory missing: {0}' -f $SrcRelative)
    }
    else {
        $targetJavaFiles = @(Get-ChildItem -LiteralPath $srcPath -File -Recurse -Filter '*.java' | Sort-Object -Property FullName)
        if ($targetJavaFiles.Count -gt 0) {
            Write-Check -Status PASS -Message ('Target source tree: {0} .java file(s)' -f $targetJavaFiles.Count)
        }
        else {
            Write-Check -Status FAIL -Message 'Target source tree contains no .java files'
        }
    }

    Write-Host ('     Archive .java entries : {0}' -f $archiveJavaCount)
    Write-Host ('     Target  .java files   : {0} (delta {1})' -f $targetJavaFiles.Count, ($targetJavaFiles.Count - $archiveJavaCount))

    # --------------------- 5. real module implementations -----------------
    if (-not (Test-Path -LiteralPath $modulesPath -PathType Container)) {
        Write-Check -Status FAIL -Message ('Module implementation directory missing: {0}' -f $ModulesRelative)
    }
    else {
        $implFiles = @(Get-ChildItem -LiteralPath $modulesPath -File -Recurse -Filter '*.java')
        $markedShells = 0
        foreach ($file in $implFiles) {
            try {
                if ([System.IO.File]::ReadAllText($file.FullName).Contains($ShellMarker)) {
                    $markedShells++
                }
            }
            catch {
                # Read errors are reported separately by the legacy-token scan.
            }
        }
        if ($implFiles.Count -eq 0) {
            Write-Check -Status FAIL -Message 'Module implementation directory contains no .java files'
        }
        elseif ($markedShells -gt 0) {
            Write-Check -Status FAIL -Message ('Found {0} stale shell file(s) still marked "{1}"' -f $markedShells, $ShellMarker)
        }
        else {
            Write-Check -Status PASS -Message ('Real module implementations: {0} .java file(s), 0 shells' -f $implFiles.Count)
        }
    }

    if (-not (Test-Path -LiteralPath $bootstrapPath -PathType Leaf)) {
        Write-Check -Status FAIL -Message ('Bootstrap source missing: {0}' -f $BootstrapRelative)
    }
    else {
        try {
            $bootstrapText = [System.IO.File]::ReadAllText($bootstrapPath)
            $registrations = @([regex]::Matches($bootstrapText, 'MODULES\.add\(')).Count
            $activeRegistrations = @([regex]::Matches($bootstrapText, '(?m)^\s*MODULES\.add\(')).Count
            if ($activeRegistrations -ge 165) {
                Write-Check -Status PASS -Message ('Bootstrap registrations: {0} total, {1} active' -f $registrations, $activeRegistrations)
            }
            else {
                Write-Check -Status FAIL -Message ('Bootstrap has only {0} active registrations (expected at least 165)' -f $activeRegistrations)
            }
        }
        catch {
            Write-Check -Status FAIL -Message ('Could not read Bootstrap source: {0}' -f $_.Exception.Message)
        }
    }

    # ---------------- 3/4. legacy token scan (target only) ---------------
    Write-Host ''
    Write-Host 'Scanning TARGET Java sources for legacy Forge/1.12.2 tokens (read-only)...'
    $readErrors = 0
    foreach ($file in $targetJavaFiles) {
        try {
            $content = [System.IO.File]::ReadAllText($file.FullName)
        }
        catch {
            $readErrors++
            continue
        }
        if ([string]::IsNullOrEmpty($content)) { continue }

        # Each file is read once and checked against all tokens.
        foreach ($stat in $tokenStats) {
            $count = Get-OccurrenceCount -Text $content -Token $stat.Token
            if ($count -gt 0) {
                $stat.Occurrences += $count
                $stat.Files += (Get-RelativePath -FullName $file.FullName -BaseDirectory $srcPath)
            }
        }
    }
    if ($readErrors -eq 0) {
        Write-Check -Status PASS -Message 'All target Java files were read successfully'
    }
    else {
        Write-Check -Status WARN -Message ('{0} target Java file(s) could not be read and were skipped' -f $readErrors)
    }
}
catch {
    Write-Check -Status FAIL -Message ('Unexpected error: {0}' -f $_.Exception.Message)
}

# ------------------------- per-token report ------------------------------
$totalOccurrences = 0
foreach ($stat in $tokenStats) {
    $totalOccurrences += $stat.Occurrences
}

Write-Host ''
Write-Host 'Legacy token results (case-sensitive literal matches, target files only):'
foreach ($stat in $tokenStats) {
    $fileCount = $stat.Files.Count
    if ($fileCount -eq 0) {
        Write-Host ('  [CLEAN] {0,-32} 0 file(s), 0 occurrence(s)' -f $stat.Token) -ForegroundColor Green
    }
    else {
        Write-Host ('  [HIT]   {0,-32} {1} file(s), {2} occurrence(s)' -f $stat.Token, $fileCount, $stat.Occurrences) -ForegroundColor Yellow
        $shown = @($stat.Files | Select-Object -First $MaxFilesPerToken)
        foreach ($relativePath in $shown) {
            Write-Host ('            - {0}' -f $relativePath) -ForegroundColor Yellow
        }
        if ($fileCount -gt $MaxFilesPerToken) {
            Write-Host ('            ... and {0} more file(s)' -f ($fileCount - $MaxFilesPerToken)) -ForegroundColor DarkYellow
        }
    }
}

if ($totalOccurrences -eq 0) {
    Write-Check -Status PASS -Message 'No legacy Forge/1.12.2 tokens found in target Java sources'
}
else {
    Write-Check -Status WARN -Message ('Legacy tokens remain: {0} occurrence(s) across {1} token type(s)' -f $totalOccurrences, @($tokenStats | Where-Object { $_.Files.Count -gt 0 }).Count)
}

# ------------------------------ summary ----------------------------------
Write-Host ''
Write-Host '=============================================================='
Write-Host ' SUMMARY'
Write-Host '=============================================================='
Write-Host ('Failed checks : {0}' -f $script:Failures)
Write-Host ('Warnings      : {0}' -f $script:Warnings)
if ($script:Failures -gt 0) {
    Write-Host 'RESULT: FAIL - see the [FAIL] lines above.' -ForegroundColor Red
    exit 1
}
if ($script:Warnings -gt 0) {
    Write-Host 'RESULT: WARN - see the [WARN] and [HIT] lines above.' -ForegroundColor Yellow
    exit 1
}
Write-Host 'RESULT: PASS - all checks clean.' -ForegroundColor Green
exit 0
