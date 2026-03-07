$ErrorActionPreference = 'Stop'

Set-Location "$PSScriptRoot\..\..\infra\docker"
docker compose -f docker-compose.dev.yml up -d
