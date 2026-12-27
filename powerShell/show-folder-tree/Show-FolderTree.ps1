function Show-FolderTree {
    param (
        [Parameter(Mandatory = $true)]
        [string]$Path,

        [string]$Prefix = ""
    )

    $directories = @(Get-ChildItem -LiteralPath $Path -Directory | Sort-Object Name)

    for ($i = 0; $i -lt $directories.Count; $i++) {
        $directory = $directories[$i]
        $isLast = ($i -eq $directories.Count - 1)

        if ($isLast) {
            $branch = "└── "
            $nextPrefix = "$Prefix    "
        }
        else {
            $branch = "├── "
            $nextPrefix = "$Prefix│   "
        }

        Write-Output "$Prefix$branch$($directory.Name)"

        Show-FolderTree `
            -Path $directory.FullName `
            -Prefix $nextPrefix
    }
}

$currentPath = (Get-Location).Path

Write-Output $currentPath
Show-FolderTree -Path $currentPath