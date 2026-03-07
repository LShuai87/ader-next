$ErrorActionPreference = 'Stop'

Set-Location "$PSScriptRoot\..\..\apps\web"

if (-not (Test-Path 'node_modules')) {
  npm.cmd install
}

npm.cmd run dev
