param([string]$OutputJar = "build/chaos-engine.jar")
$root = "C:\Users\User\Documents\ChaosEngine"
$staging = Join-Path $root "build/staging"
$classes = Join-Path $root "build/classes"
$out = Join-Path $root $OutputJar

Remove-Item $out -Force -ErrorAction SilentlyContinue
$zipArgs = @("-cM0", "Jar", $out)

# fabric.mod.json at root
$fm = Join-Path $staging "fabric.mod.json"
if (-not (Test-Path $fm)) { throw "fabric.mod.json not found at $fm" }
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open($out, "Create")
function AddFile($zip, $entryPath, $fullPath) {
    $bytes = [IO.File]::ReadAllBytes($fullPath)
    $entry = $zip.CreateEntry($entryPath, [System.IO.Compression.CompressionLevel]::NoCompression)
    $s = $entry.Open()
    $s.Write($bytes, 0, $bytes.Length)
    $s.Close()
}
AddFile $zip "fabric.mod.json" $fm
AddFile $zip "data/challenge_presets.json" (Join-Path $staging "data/challenge_presets.json")

# mod icon (if present in staging)
$icon = Join-Path $staging "chaos-engine.png"
if (Test-Path $icon) {
    AddFile $zip "chaos-engine.png" $icon
}

# classes
$classFiles = Get-ChildItem $classes -Recurse -Filter "*.class" | Sort-Object FullName
foreach ($cf in $classFiles) {
    $rel = $cf.FullName.Substring($classes.Length + 1).Replace('\', '/')
    AddFile $zip $rel $cf.FullName
}
$zip.Dispose()
Write-Output "Packaged $out with $($classFiles.Count) classes + 2 resources"
