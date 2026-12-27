[CmdletBinding(SupportsShouldProcess = $true)]
param(
    [Parameter(Mandatory = $true)]
    [string]$InputFile1,

    [Parameter(Mandatory = $true)]
    [string]$InputFile2,

    [Parameter(Mandatory = $true)]
    [string]$OutputFile,

    [switch]$IgnoreCase,
    [switch]$Force,
    [switch]$IgnoreComments,
    [string]$LogFile
)

$ErrorActionPreference = 'Stop'
$stopwatch = [System.Diagnostics.Stopwatch]::StartNew()

function Write-LogEntry {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Message,

        [string]$Level = 'INFO'
    )

    if (-not [string]::IsNullOrWhiteSpace($LogFile)) {
        $timestamp = (Get-Date).ToString('yyyy-MM-dd HH:mm:ss.fff')
        $logLine = "[$timestamp] [$Level] $Message"
        $logDirectory = Split-Path -Path $LogFile -Parent

        if (-not [string]::IsNullOrWhiteSpace($logDirectory) -and -not (Test-Path -Path $logDirectory)) {
            New-Item -ItemType Directory -Path $logDirectory -Force | Out-Null
        }

        $logLine | Out-File -FilePath $LogFile -Append -Encoding UTF8
    }
}

function Get-FileEncoding {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Path
    )

    $bytes = [System.IO.File]::ReadAllBytes($Path)

    if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
        return [System.Text.UTF8Encoding]::new($false)
    }

    if ($bytes.Length -ge 2) {
        if (($bytes[0] -eq 0xFF -and $bytes[1] -eq 0xFE) -or ($bytes[0] -eq 0xFE -and $bytes[1] -eq 0xFF)) {
            return [System.Text.UnicodeEncoding]::new($false, $false)
        }
    }

    try {
        $utf8String = [System.Text.Encoding]::UTF8.GetString($bytes)
        $utf8String | Out-Null
        return [System.Text.UTF8Encoding]::new($false)
    }
    catch {
        return [System.Text.Encoding]::Default
    }
}

function Get-FileLines {
    param(
        [Parameter(Mandatory = $true)]
        [string]$Path
    )

    $encoding = Get-FileEncoding -Path $Path
    return [System.IO.File]::ReadAllLines($Path, $encoding)
}

function Normalize-Line {
    param(
        [Parameter(Mandatory = $true)]
        [AllowEmptyString()]
        [string]$Line,

        [switch]$ToLower
    )

    $normalized = $Line.Trim()

    if ($ToLower) {
        $normalized = $normalized.ToLowerInvariant()
    }

    return $normalized
}

function Get-InputStatistics {
    param(
        [string[]]$Lines,
        [switch]$IgnoreCase,
        [switch]$IgnoreComments
    )

    $seen = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::OrdinalIgnoreCase)
    if (-not $IgnoreCase) {
        $seen = [System.Collections.Generic.HashSet[string]]::new([System.StringComparer]::Ordinal)
    }

    $resultList = [System.Collections.Generic.List[string]]::new()
    $emptyLines = 0
    $processedLines = 0

    foreach ($rawLine in $Lines) {
        $trimmed = $rawLine.Trim()

        if ([string]::IsNullOrWhiteSpace($trimmed)) {
            $emptyLines++
            continue
        }

        if ($IgnoreComments) {
            $leading = $trimmed.TrimStart()
            if ($leading.StartsWith('#') -or $leading.StartsWith('//') -or $leading.StartsWith(';')) {
                continue
            }
        }

        $normalized = Normalize-Line -Line $trimmed -ToLower:$IgnoreCase
        $processedLines++

        if ($seen.Add($normalized)) {
            $resultList.Add($trimmed)
        }
    }

    return [pscustomobject]@{
        EmptyLines = $emptyLines
        ProcessedLines = $processedLines
        UniqueLines = $resultList.Count
        UniqueValues = $resultList
        DuplicatesRemoved = $processedLines - $resultList.Count
    }
}

try {
    Write-LogEntry -Message "Starting merge operation" -Level 'INFO'
    Write-Verbose "Validating input file paths."

    if (-not (Test-Path -Path $InputFile1 -PathType Leaf)) {
        throw "InputFile1 does not exist: $InputFile1"
    }

    if (-not (Test-Path -Path $InputFile2 -PathType Leaf)) {
        throw "InputFile2 does not exist: $InputFile2"
    }

    $resolvedInput1 = (Resolve-Path -Path $InputFile1).Path
    $resolvedInput2 = (Resolve-Path -Path $InputFile2).Path

    if ($resolvedInput1 -eq $resolvedInput2) {
        throw "InputFile1 and InputFile2 must point to different files."
    }

    $resolvedOutput = [System.IO.Path]::GetFullPath($OutputFile)
    if ($resolvedOutput -eq $resolvedInput1 -or $resolvedOutput -eq $resolvedInput2) {
        throw "OutputFile must be different from InputFile1 and InputFile2."
    }

    $outputDirectory = Split-Path -Path $resolvedOutput -Parent
    if ($outputDirectory -and -not (Test-Path -Path $outputDirectory)) {
        Write-Verbose "Creating output directory: $outputDirectory"
        New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null
    }

    if ((Test-Path -Path $resolvedOutput) -and -not $Force) {
        throw "OutputFile already exists: $resolvedOutput. Use -Force to overwrite it."
    }

    Write-LogEntry -Message "Reading source files: $resolvedInput1 and $resolvedInput2" -Level 'INFO'
    $file1Lines = Get-FileLines -Path $resolvedInput1
    $file2Lines = Get-FileLines -Path $resolvedInput2

    Write-Verbose "Processing file 1 and file 2 content."
    $combinedLines = @($file1Lines + $file2Lines)

    $stats = Get-InputStatistics -Lines $combinedLines -IgnoreCase:$IgnoreCase -IgnoreComments:$IgnoreComments
    $resultList = $stats.UniqueValues

    if ($PSCmdlet.ShouldProcess($resolvedOutput, 'Write merged unique text file')) {
        if ($Force -and (Test-Path -Path $resolvedOutput)) {
            Remove-Item -Path $resolvedOutput -Force -ErrorAction Stop
        }

        if (-not $WhatIfPreference) {
            [System.IO.File]::WriteAllLines($resolvedOutput, $resultList, [System.Text.UTF8Encoding]::new($false))
        }
    }

    $durationMs = [Math]::Round($stopwatch.Elapsed.TotalMilliseconds, 0)
    $summary = [pscustomobject]@{
        InputFile1 = $resolvedInput1
        InputFile2 = $resolvedInput2
        OutputFile = $resolvedOutput
        InputLines1 = $file1Lines.Count
        InputLines2 = $file2Lines.Count
        UniqueLines = $resultList.Count
        DuplicatesRemoved = $stats.DuplicatesRemoved
        DurationMs = $durationMs
        Success = $true
    }

    Write-Host "Lines in file 1: $($file1Lines.Count)"
    Write-Host "Lines in file 2: $($file2Lines.Count)"
    Write-Host "Empty lines: $($stats.EmptyLines)"
    Write-Host "Removed duplicates: $($stats.DuplicatesRemoved)"
    Write-Host "Final unique lines: $($resultList.Count)"
    Write-Host "Execution time: $durationMs ms"
    Write-Host "Output file: $resolvedOutput"

    Write-LogEntry -Message "Merge completed successfully. Final unique lines: $($resultList.Count)" -Level 'INFO'
    Write-Output $summary
    exit 0
}
catch {
    $durationMs = [Math]::Round($stopwatch.Elapsed.TotalMilliseconds, 0)
    $message = $_.Exception.Message
    Write-LogEntry -Message "ERROR: $message" -Level 'ERROR'
    Write-Error -Message $message
    Write-Host "Merge failed: $message"
    exit 1
}
finally {
    $stopwatch.Stop()
}
