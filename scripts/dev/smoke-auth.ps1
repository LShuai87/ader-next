param(
  [string]$JavaHome = $env:JAVA_HOME,
  [string]$Profile = 'dev',
  [string]$ApiHost = '127.0.0.1',
  [int]$ServerPort = 18080,
  [string]$DbHost = $(if ($env:DB_HOST) { $env:DB_HOST } else { '127.0.0.1' }),
  [int]$DbPort = $(if ($env:DB_PORT) { [int]$env:DB_PORT } else { 5432 }),
  [string]$DbName = $(if ($env:DB_NAME) { $env:DB_NAME } else { 'ader_next_smoke' }),
  [string]$DbUsername = $(if ($env:DB_USERNAME) { $env:DB_USERNAME } else { 'postgres' }),
  [string]$DbPassword = $(if ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { '' }),
  [string]$AdminUsername = $(if ($env:DB_ADMIN_USERNAME) { $env:DB_ADMIN_USERNAME } elseif ($env:DB_USERNAME) { $env:DB_USERNAME } else { 'postgres' }),
  [string]$AdminPassword = $(if ($env:DB_ADMIN_PASSWORD) { $env:DB_ADMIN_PASSWORD } elseif ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { '' }),
  [string]$JwtSecret = $(if ($env:APP_SECURITY_JWT_SECRET) { $env:APP_SECURITY_JWT_SECRET } else { 'LocalSmokeJwtSecretKeyForAderNext123456' }),
  [switch]$EnsureDatabase,
  [switch]$SkipBuild
)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'

if (-not $JavaHome) {
  throw '请先设置 JAVA_HOME，或通过 -JavaHome 传入 JDK 21 路径。'
}

if (-not (Test-Path (Join-Path $JavaHome 'bin\java.exe'))) {
  throw "未找到 Java 可执行文件：$JavaHome"
}

if (-not $DbPassword) {
  throw '请提供 DB_PASSWORD，或通过 -DbPassword 传入数据库密码。'
}

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$apiRoot = Join-Path $repoRoot 'apps\api'
$jarPath = Join-Path $apiRoot 'boot\target\ader-next-api-boot-0.1.0-SNAPSHOT.jar'
$logDir = Join-Path $repoRoot '.tmp\smoke-auth'
$resultPath = Join-Path $logDir ("smoke-auth-" + $DbName + ".json")
$stdout = Join-Path $logDir ("api-" + $DbName + ".out.log")
$stderr = Join-Path $logDir ("api-" + $DbName + ".err.log")
$baseUrl = "http://${ApiHost}:$ServerPort"

New-Item -ItemType Directory -Force -Path $logDir | Out-Null
if (Test-Path $stdout) { Remove-Item $stdout -Force }
if (Test-Path $stderr) { Remove-Item $stderr -Force }
if (Test-Path $resultPath) { Remove-Item $resultPath -Force }

$env:JAVA_HOME = $JavaHome
$env:Path = "$JavaHome\bin;$env:Path"

if ($EnsureDatabase) {
  & (Join-Path $repoRoot 'scripts\db\ensure-postgres-db.ps1') `
    -DatabaseName $DbName `
    -DbHost $DbHost `
    -Port $DbPort `
    -AdminUsername $AdminUsername `
    -AdminPassword $AdminPassword `
    -JavaHome $JavaHome | Out-Null
}

if (-not $SkipBuild) {
  & mvn.cmd -f (Join-Path $apiRoot 'pom.xml') -pl boot -am -DskipTests package
  if ($LASTEXITCODE -ne 0) {
    throw 'Maven 打包失败，无法继续执行冒烟验证。'
  }
}

if (-not (Test-Path $jarPath)) {
  throw "未找到可执行 Jar：$jarPath"
}

$env:DB_HOST = $DbHost
$env:DB_PORT = "$DbPort"
$env:DB_NAME = $DbName
$env:DB_USERNAME = $DbUsername
$env:DB_PASSWORD = $DbPassword
$env:APP_SECURITY_JWT_SECRET = $JwtSecret
$env:SERVER_PORT = "$ServerPort"

$accounts = @(
  @{ username = 'admin'; password = 'admin123' },
  @{ username = 'sales'; password = 'sales123' },
  @{ username = 'warehouse'; password = 'warehouse123' }
)

$process = $null

try {
  $process = Start-Process -FilePath (Join-Path $JavaHome 'bin\java.exe') `
    -ArgumentList @('-jar', $jarPath, "--spring.profiles.active=$Profile") `
    -WorkingDirectory (Join-Path $apiRoot 'boot') `
    -RedirectStandardOutput $stdout `
    -RedirectStandardError $stderr `
    -PassThru

  $healthy = $false
  for ($i = 0; $i -lt 45; $i++) {
    Start-Sleep -Seconds 2
    try {
      $healthResponse = Invoke-RestMethod -Uri "$baseUrl/actuator/health" -Method Get -TimeoutSec 3
      if ($healthResponse.status -eq 'UP') {
        $healthy = $true
        break
      }
    } catch {
    }
  }

  if (-not $healthy) {
    $stdoutTail = if (Test-Path $stdout) { (Get-Content $stdout -Tail 200) -join "`n" } else { '' }
    $stderrTail = if (Test-Path $stderr) { (Get-Content $stderr -Tail 200) -join "`n" } else { '' }
    throw "API 未在预期时间内启动成功。STDOUT:`n$stdoutTail`nSTDERR:`n$stderrTail"
  }

  $results = @()
  foreach ($account in $accounts) {
    $loginBody = @{
      orgCode = 'ADER'
      username = $account.username
      password = $account.password
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/v1/auth/login" -Method Post -ContentType 'application/json' -Body $loginBody -TimeoutSec 10
    $token = $loginResponse.data.accessToken
    if ([string]::IsNullOrWhiteSpace($token)) {
      throw "账号 $($account.username) 登录成功响应中缺少 accessToken。"
    }

    $menuResponse = Invoke-RestMethod -Uri "$baseUrl/api/v1/auth/menus" -Method Get -Headers @{ Authorization = "Bearer $token" } -TimeoutSec 10
    $menus = @($menuResponse.data.menus)

    $results += [ordered]@{
      username = $account.username
      loginOk = $true
      menuOk = $true
      defaultRoute = $menuResponse.data.defaultRoute
      topLevelMenuKeys = @($menus | ForEach-Object { $_.menuKey })
      pagePermissionCodes = @($menuResponse.data.grants.pagePermCodes)
      actionPermissionCodes = @($menuResponse.data.grants.actionPermCodes)
    }
  }

  $result = [ordered]@{
    dbName = $DbName
    baseUrl = $baseUrl
    health = 'UP'
    logs = [ordered]@{
      stdout = $stdout
      stderr = $stderr
    }
    results = $results
  }

  $result | ConvertTo-Json -Depth 8 | Set-Content -Path $resultPath -Encoding UTF8
  $result | ConvertTo-Json -Depth 8
}
finally {
  if ($process -and -not $process.HasExited) {
    Stop-Process -Id $process.Id -Force
  }
}
