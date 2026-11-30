[CmdletBinding()]
param([switch]$PackageOnly)

$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
$taskPom = Join-Path $repo '.admin-plus-verification-pom.xml'
if (Test-Path -LiteralPath $taskPom) { throw 'ADMIN-PLUS verification POM already exists.' }
$previousJavaHome = $env:JAVA_HOME
$previousJavaOptions = $env:JAVA_TOOL_OPTIONS
$exitCode = 0
Push-Location $repo
try {
    if (Test-Path 'C:/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot') {
        $env:JAVA_HOME = 'C:/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot'
    }
    $runtime = Join-Path $PSScriptRoot 'runtime'
    New-Item -ItemType Directory -Force $runtime | Out-Null
    $env:JAVA_TOOL_OPTIONS = '-Djava.io.tmpdir="' + $runtime + '"'
    [xml]$pom = Get-Content -Raw -Encoding UTF8 'pom.xml'
    $directory = $pom.CreateElement('directory', $pom.DocumentElement.NamespaceURI)
    $directory.InnerText = 'target/admin-plus-build'
    $pom.project.build.AppendChild($directory) | Out-Null
    $pom.Save($taskPom)
    # The POM stays at the repo root so relative source paths and test fixtures keep working.
    # A separate build directory avoids stale classes without cleaning other tasks' outputs.
    $mavenOptions = @('-o', '-f', $taskPom, '-Dmaven.repo.local=target/core01-m2')
    # Windows PowerShell otherwise treats the JVM's JAVA_TOOL_OPTIONS stderr banner as terminating.
    $ErrorActionPreference = 'Continue'
    $testExit = 0
    if (!$PackageOnly) {
        & mvn @mavenOptions test *> (Join-Path $PSScriptRoot 'maven-test-isolated.log')
        $testExit = $LASTEXITCODE
    }
    & mvn @mavenOptions '-DskipTests' package *> (Join-Path $PSScriptRoot 'maven-package-isolated.log')
    $packageExit = $LASTEXITCODE
    $ErrorActionPreference = 'Stop'
    $exitCode = [Math]::Max($testExit, $packageExit)
    Write-Output "test exit: $testExit; package exit: $packageExit"
} finally {
    if (Test-Path -LiteralPath $taskPom) { Remove-Item -LiteralPath $taskPom }
    $env:JAVA_HOME = $previousJavaHome
    $env:JAVA_TOOL_OPTIONS = $previousJavaOptions
    Pop-Location
}
exit $exitCode
