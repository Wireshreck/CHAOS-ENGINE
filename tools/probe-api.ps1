#Prints public signatures for the classes listed in tools\probe_classes.txt
#Read-only. Output: research\api_signatures.txt
param(
    [string]$ClassesFile = "C:\Users\User\Documents\ChaosEngine\tools\probe_classes.txt",
    [string]$OutFile = "C:\Users\User\Documents\ChaosEngine\research\api_signatures.txt"
)
$ErrorActionPreference = "Continue"
$mcJar = "C:\Users\User\AppData\Roaming\.minecraft\versions\fabric-loader-0.19.5-26.3\fabric-loader-0.19.5-26.3.jar"
$libs = "C:\Users\User\Documents\ChaosEngine\libs"
$cp = ($mcJar, ((Get-ChildItem $libs -Filter "*.jar" | ForEach-Object { $_.FullName }) -join ';')) -join ';'
$classes = Get-Content $ClassesFile | Where-Object { $_ -and -not $_.StartsWith('#') }
$out = $OutFile
$sb = New-Object Text.StringBuilder
foreach ($c in $classes) {
    [void]$sb.AppendLine("===== $c =====")
    $res = & javap -classpath $cp -public $c 2>&1
    [void]$sb.AppendLine(($res | Out-String).Trim())
    [void]$sb.AppendLine()
}
[IO.File]::WriteAllText($out, $sb.ToString())
Write-Output "Wrote signatures for $($classes.Count) classes to $out"
