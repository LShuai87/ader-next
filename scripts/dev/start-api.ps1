param(
  [string]$Profile = 'dev',
  [string]$JavaHome = $env:JAVA_HOME,
  [switch]$SkipBuild
)

$ErrorActionPreference = 'Stop'

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$apiRoot = Join-Path $repoRoot 'apps\api'
$jarPath = Join-Path $apiRoot 'boot\target\ader-next-api-boot-0.1.0-SNAPSHOT.jar'

if (-not $JavaHome) {
  throw '请先设置 JAVA_HOME，或通过 -JavaHome 传入 JDK 21 路径。'
}

if (-not (Test-Path (Join-Path $JavaHome 'bin\java.exe'))) {
  throw "未找到 Java 可执行文件：$JavaHome"
}

$env:JAVA_HOME = $JavaHome
$env:Path = "$JavaHome\bin;$env:Path"

if (-not $SkipBuild) {
  & mvn.cmd -f (Join-Path $apiRoot 'pom.xml') -pl boot -am -DskipTests package
  if ($LASTEXITCODE -ne 0) {
    throw 'Maven 打包失败，无法启动后端。'
  }
}

if (-not (Test-Path $jarPath)) {
  throw "未找到可执行 Jar：$jarPath"
}

& (Join-Path $JavaHome 'bin\java.exe') -jar $jarPath "--spring.profiles.active=$Profile"
