param([string]$Phase='default',[string]$Tests='',[string]$Schema='',[switch]$Isolated,[switch]$Package,[string]$Extra='')
$ErrorActionPreference='Stop'
$repo=(& git rev-parse --show-toplevel).Trim()
if((Resolve-Path .).Path -ne (Resolve-Path $repo).Path){throw 'Run from repository root'}
# Reuse the reviewed QA runner; change artifact destination only, never source/test assertions.
$source=[IO.File]::ReadAllText((Join-Path $repo 'docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/run.ps1'))
$source=$source.Replace('BEAUTYSHOP-FINAL-ACCEPTANCE-01','BEAUTYSHOP-PR53-MERGE')
$arguments=@{Phase=$Phase;Tests=$Tests;Isolated=$Isolated;Package=$Package;Extra=$Extra}
if($Schema){$arguments.Schema=$Schema}
& ([ScriptBlock]::Create($source)) @arguments
