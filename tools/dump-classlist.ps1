#Dumps the fully-qualified class names available in the installed Minecraft+Fabric jars.
#Read-only. Output: research\available_classes.txt
Add-Type -AssemblyName System.IO.Compression.FileSystem
$ErrorActionPreference = "Stop"
$mcJar = "C:\Users\User\AppData\Roaming\.minecraft\versions\fabric-loader-0.19.5-26.3\fabric-loader-0.19.5-26.3.jar"
$libs = "C:\Users\User\Documents\ChaosEngine\libs"
$out = "C:\Users\User\Documents\ChaosEngine\research\available_classes.txt"
$names = New-Object System.Collections.Generic.HashSet[string]
foreach ($jar in @($mcJar) + (Get-ChildItem $libs -Filter "*.jar" | ForEach-Object { $_.FullName })) {
    $z = [IO.Compression.ZipFile]::OpenRead($jar)
    foreach ($e in $z.Entries) {
        if ($e.FullName.EndsWith(".class") -and -not $e.FullName.Contains('$')) {
            [void]$names.Add(($e.FullName -replace '\.class$','' -replace '/','.'))
        }
    }
    $z.Dispose()
}
$sorted = $names | Sort-Object
[IO.File]::WriteAllLines($out, $sorted)
Write-Output "Wrote $($sorted.Count) class names to $out"
