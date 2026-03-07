$ErrorActionPreference = 'Stop'

Set-Location "$PSScriptRoot\..\..\apps\api"

mvn.cmd spring-boot:run
