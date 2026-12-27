[CmdletBinding()]
param(
    [string]$File1,
    [string]$File2,
    [string]$ResultFile
)

$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($File1)) {
    $File1 = 'D:\project\liga\solr\solr8\server\solr\editions\conf\stopwords.txt'
}

if ([string]::IsNullOrWhiteSpace($File2)) {
    $File2 = 'D:\project\liga\solr\solr8\server\solr\collection1\conf\stopwords.txt'
}

if ([string]::IsNullOrWhiteSpace($ResultFile)) {
    $ResultFile = 'D:\project\liga\output\merged-stopwords.txt'
}

$mergeScript = Join-Path -Path $PSScriptRoot -ChildPath 'Merge-UniqueTextFiles.ps1'

if (-not (Test-Path -Path $mergeScript -PathType Leaf)) {
    throw "Merge script not found: $mergeScript"
}

Write-Host "Running merge for:"
Write-Host "  File1: $File1"
Write-Host "  File2: $File2"
Write-Host "  Result: $ResultFile"

& $mergeScript -InputFile1 $File1 -InputFile2 $File2 -OutputFile $ResultFile -IgnoreCase -Force -Verbose

if ($LASTEXITCODE -eq 0) {
    Write-Host "Merge completed successfully"
    exit 0
}

Write-Host "Merge failed"
exit 1
