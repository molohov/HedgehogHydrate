<#
.SYNOPSIS
  Bump the app version, commit, tag, and push to trigger the GitHub Release workflow.

.DESCRIPTION
  Updates versionName / versionCode in app/build.gradle.kts, commits on the current
  branch, creates an annotated tag vX.Y.Z, and pushes commit + tag. The Release
  GitHub Action builds the APK and attaches it to a GitHub Release.

.PARAMETER Version
  Semver version without a leading "v" (e.g. 0.0.2). Required unless -DryRun
  is used alone to print the current version.

.PARAMETER VersionCode
  Optional Android versionCode. Defaults to current versionCode + 1 when Version
  differs from the current versionName; otherwise leaves versionCode unchanged.

.PARAMETER Message
  Optional release commit / tag message body. Defaults to "Release vX.Y.Z".

.PARAMETER DryRun
  Show planned changes without modifying files or running git.

.PARAMETER SkipPush
  Commit and tag locally but do not push.

.EXAMPLE
  .\scripts\release.ps1 -Version 0.0.2

.EXAMPLE
  .\scripts\release.ps1 -Version 0.1.0 -VersionCode 5 -DryRun
#>
param(
    [string]$Version = "",
    [int]$VersionCode = -1,
    [string]$Message = "",
    [switch]$DryRun,
    [switch]$SkipPush
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$GradleFile = Join-Path $ProjectRoot "app\build.gradle.kts"

function Get-GradleVersions {
    param([string]$Path)

    $text = Get-Content -Raw -Path $Path
    if ($text -notmatch 'versionCode\s*=\s*(\d+)') {
        throw "Could not find versionCode in $Path"
    }
    $code = [int]$Matches[1]
    if ($text -notmatch 'versionName\s*=\s*"([^"]+)"') {
        throw "Could not find versionName in $Path"
    }
    $name = $Matches[1]
    return @{ Code = $code; Name = $name }
}

function Set-GradleVersions {
    param(
        [string]$Path,
        [int]$Code,
        [string]$Name
    )

    $text = Get-Content -Raw -Path $Path
    $updated = [regex]::Replace($text, 'versionCode\s*=\s*\d+', "versionCode = $Code")
    $updated = [regex]::Replace($updated, 'versionName\s*=\s*"[^"]+"', "versionName = `"$Name`"")
    if ($updated -eq $text) {
        throw "Failed to update versions in $Path (no changes applied)."
    }
    # Preserve existing newline style
    [System.IO.File]::WriteAllText($Path, $updated)
}

function Assert-Semver {
    param([string]$Value)
    if ($Value -notmatch '^\d+\.\d+\.\d+$') {
        throw "Version must look like X.Y.Z (got '$Value'). Do not include a leading 'v'."
    }
}

Push-Location $ProjectRoot
try {
    $current = Get-GradleVersions -Path $GradleFile

    if (-not $Version) {
        Write-Host "Current version: $($current.Name) (versionCode $($current.Code))"
        Write-Host "Usage: .\scripts\release.ps1 -Version X.Y.Z"
        return
    }

    Assert-Semver -Value $Version

    $newCode = $VersionCode
    if ($newCode -lt 0) {
        if ($Version -eq $current.Name) {
            $newCode = $current.Code
        } else {
            $newCode = $current.Code + 1
        }
    }

    $tag = "v$Version"
    if (-not $Message) {
        $Message = "Release $tag"
    }

    Write-Host "Current : $($current.Name) (versionCode $($current.Code))"
    Write-Host "Release : $Version (versionCode $newCode)"
    Write-Host "Tag     : $tag"

    if ($DryRun) {
        Write-Host "Dry run only — no files or git state changed."
        return
    }

    $status = git status --porcelain
    if ($status) {
        throw "Working tree is not clean. Commit or stash changes before releasing.`n$status"
    }

    $existingTag = git tag -l $tag
    if ($existingTag) {
        throw "Tag $tag already exists locally."
    }

    if ($Version -ne $current.Name -or $newCode -ne $current.Code) {
        Set-GradleVersions -Path $GradleFile -Code $newCode -Name $Version
        git add -- app/build.gradle.kts
        git commit -m $Message
        if ($LASTEXITCODE -ne 0) { throw "git commit failed (exit $LASTEXITCODE)." }
    } else {
        Write-Host "versionName/versionCode already match; skipping version bump commit."
    }

    git tag -a $tag -m $Message
    if ($LASTEXITCODE -ne 0) { throw "git tag failed (exit $LASTEXITCODE)." }

    if ($SkipPush) {
        Write-Host "Created local tag $tag (not pushed). Push with:"
        Write-Host "  git push origin HEAD"
        Write-Host "  git push origin $tag"
        return
    }

    Write-Host "Pushing branch and tag..."
    git push origin HEAD
    if ($LASTEXITCODE -ne 0) { throw "git push (branch) failed (exit $LASTEXITCODE)." }
    git push origin $tag
    if ($LASTEXITCODE -ne 0) { throw "git push (tag) failed (exit $LASTEXITCODE)." }

    $remote = git remote get-url origin
    $repoPath = $null
    if ($remote -match 'github\.com[:/](.+?)(?:\.git)?$') {
        $repoPath = $Matches[1]
    }

    Write-Host ""
    Write-Host "Tag $tag pushed. The Release workflow will build the APK and publish it."
    if ($repoPath) {
        Write-Host "Actions : https://github.com/$repoPath/actions"
        Write-Host "Release : https://github.com/$repoPath/releases/tag/$tag"
    }
} finally {
    Pop-Location
}
