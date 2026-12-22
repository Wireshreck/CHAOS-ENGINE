#Extracts the nested Fabric API module jars from the installed fabric-api artifact into .\libs
#Read-only with respect to the Minecraft installation.
Add-Type -AssemblyName System.IO.Compression.FileSystem

$ErrorActionPreference = "Stop"
$modsDir = "C:\Users\User\AppData\Roaming\.minecraft\modpacks\ed5f19fc-1fe7-30d3-9b17-59bdf3a42c6f\mods"
$apiJar  = Join-Path $modsDir "fabric-api-0.161.0+26.3.jar"
$out     = "C:\Users\User\Documents\ChaosEngine\libs"

New-Item -ItemType Directory -Force -Path $out | Out-Null

$z = [IO.Compression.ZipFile]::OpenRead($apiJar)
$count = 0
foreach ($entry in $z.Entries) {
    if ($entry.FullName -like "META-INF/jars/*.jar") {
        $name = [IO.Path]::GetFileName($entry.FullName)
        $dest = Join-Path $out $name
        $src = $entry.Open()
        $dst = [IO.File]::Create($dest)
        $src.CopyTo($dst)
        $dst.Close()
        $src.Close()
        $count++
    }
}
$z.Dispose()
Write-Output "Extracted $count Fabric API module jars to $out"
