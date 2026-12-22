param([switch]$SkipTests)
$ErrorActionPreference = "Stop"
$root = "C:\Users\User\Documents\ChaosEngine"
$mcJar = "C:\Users\User\AppData\Roaming\.minecraft\versions\fabric-loader-0.19.5-26.3\fabric-loader-0.19.5-26.3.jar"
$libRoot = "C:\Users\User\AppData\Roaming\.minecraft\libraries"
$gameLibs = @(Get-ChildItem $libRoot -Recurse -Filter "*.jar" | ForEach-Object { $_.FullName })
$modLibs = @(Get-ChildItem (Join-Path $root "libs") -Filter "*.jar" | ForEach-Object { $_.FullName })
$cpParts = @($mcJar) + $gameLibs + $modLibs
$cp = [string]::Join(';', $cpParts)
$classes = Join-Path $root "build\classes"
New-Item -ItemType Directory -Force -Path $classes | Out-Null

function Invoke-Javac([string[]]$sources, [string]$cpValue, [string]$outDir, [string]$tag) {
    $argsFile = Join-Path $root "build\javac-$tag.args"
    $lines = @("-encoding", "UTF-8", "--release", "25", "-cp", $cpValue.Replace('\','/'),
               "-d", $outDir.Replace('\','/'))
    $lines += @($sources | ForEach-Object { $_.Replace('\','/') })
    [IO.File]::WriteAllLines($argsFile, $lines)
    & javac "@$argsFile"
    if ($LASTEXITCODE -ne 0) { throw "$tag compilation failed" }
}

Write-Output "== Compiling main sources =="
$sources = @(Get-ChildItem (Join-Path $root "src\main\java") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
if ($sources.Count -eq 0) { Write-Output "No main sources"; exit 0 }
Invoke-Javac $sources $cp $classes "main"
Write-Output "Main compilation OK: $($sources.Count) files"

if (-not $SkipTests) {
    $testJar = Join-Path $root "libs\junit-platform-console-standalone.jar"
    if (Test-Path $testJar) {
        Write-Output "== Compiling tests =="
        $testSources = @(Get-ChildItem (Join-Path $root "src\test\java") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName })
        if ($testSources.Count -gt 0) {
            $testClasses = Join-Path $root "build\test-classes"
            New-Item -ItemType Directory -Force -Path $testClasses | Out-Null
            $testCp = $cp + ";" + $classes + ";" + $testJar
            Invoke-Javac $testSources $testCp $testClasses "tests"
            Write-Output "== Running tests =="
            $testOutFile = Join-Path $root "build\test-run.log"
            $testErrFile = Join-Path $root "build\test-run-err.log"
            $classPath = "$classes;$testClasses;$cp"
            $p = Start-Process -FilePath java -ArgumentList @("-jar", $testJar, "execute", "--class-path", $classPath, "--scan-class-path", "--details=summary") -RedirectStandardOutput $testOutFile -RedirectStandardError $testErrFile -NoNewWindow -Wait -PassThru
            $testOut = Get-Content $testOutFile -Raw
            $testErr = Get-Content $testErrFile -Raw
            $testLogFull = "$testOut`n$testErr"
            if ($p.ExitCode -ne 0) { Write-Output "Test runner exited with code $($p.ExitCode); checking output..." }
            if ($testLogFull -match "([1-9]\d*) tests failed") { $m = $Matches[0]; throw "Tests failed ($m)" }
            if ($testLogFull -notmatch "tests successful") { throw "Could not confirm test success in output" }
        }
    } else {
        Write-Output "Test runner not present; skipping tests"
    }
}
