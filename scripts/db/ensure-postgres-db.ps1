param(
  [Parameter(Mandatory = $true)]
  [string]$DatabaseName,
  [string]$DbHost = $(if ($env:DB_HOST) { $env:DB_HOST } else { '127.0.0.1' }),
  [int]$Port = $(if ($env:DB_PORT) { [int]$env:DB_PORT } else { 5432 }),
  [string]$AdminDatabase = 'postgres',
  [string]$AdminUsername = $(if ($env:DB_ADMIN_USERNAME) { $env:DB_ADMIN_USERNAME } elseif ($env:DB_USERNAME) { $env:DB_USERNAME } else { 'postgres' }),
  [string]$AdminPassword = $(if ($env:DB_ADMIN_PASSWORD) { $env:DB_ADMIN_PASSWORD } elseif ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { '' }),
  [string]$JavaHome = $env:JAVA_HOME,
  [string]$JdbcJarPath
)

$ErrorActionPreference = 'Stop'

if (-not $JavaHome) {
  throw '请先设置 JAVA_HOME，或通过 -JavaHome 传入 JDK 21 路径。'
}

if (-not (Test-Path (Join-Path $JavaHome 'bin\java.exe'))) {
  throw "未找到 Java 可执行文件：$JavaHome"
}

if (-not $AdminPassword) {
  throw '请提供 PostgreSQL 管理员密码，可通过 -AdminPassword 或环境变量 DB_ADMIN_PASSWORD / DB_PASSWORD 传入。'
}

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$env:JAVA_HOME = $JavaHome
$env:Path = "$JavaHome\bin;$env:Path"

if (-not $JdbcJarPath) {
  $localRepository = (& mvn.cmd -q help:evaluate "-Dexpression=settings.localRepository" -DforceStdout | Select-Object -Last 1).Trim()
  if (-not $localRepository) {
    throw '未能通过 Maven 定位本地仓库，无法查找 PostgreSQL JDBC 驱动。'
  }

  $jdbcJar = Get-ChildItem -Path (Join-Path $localRepository 'org\postgresql\postgresql') -Recurse -Filter 'postgresql-*.jar' |
    Sort-Object FullName -Descending |
    Select-Object -First 1

  if (-not $jdbcJar) {
    throw '未在本地 Maven 仓库中找到 PostgreSQL JDBC 驱动，请先执行一次 Maven 构建。'
  }

  $JdbcJarPath = $jdbcJar.FullName
}

$tmpDir = Join-Path $repoRoot '.tmp\db'
New-Item -ItemType Directory -Force -Path $tmpDir | Out-Null
$javaSourcePath = Join-Path $tmpDir 'EnsurePostgresDatabase.java'

@"
import java.sql.*;

public class EnsurePostgresDatabase {
  public static void main(String[] args) throws Exception {
    String host = System.getenv("ENSURE_DB_HOST");
    String port = System.getenv("ENSURE_DB_PORT");
    String adminDatabase = System.getenv("ENSURE_DB_ADMIN_DATABASE");
    String databaseName = System.getenv("ENSURE_DB_NAME");
    String adminUsername = System.getenv("ENSURE_DB_ADMIN_USERNAME");
    String adminPassword = System.getenv("ENSURE_DB_ADMIN_PASSWORD");

    String url = "jdbc:postgresql://" + host + ":" + port + "/" + adminDatabase;

    try (Connection connection = DriverManager.getConnection(url, adminUsername, adminPassword)) {
      boolean exists;
      try (PreparedStatement statement = connection.prepareStatement("select 1 from pg_database where datname = ?")) {
        statement.setString(1, databaseName);
        try (ResultSet resultSet = statement.executeQuery()) {
          exists = resultSet.next();
        }
      }

      if (!exists) {
        String escapedName = databaseName.replace("\"", "\"\"");
        try (Statement statement = connection.createStatement()) {
          statement.execute("create database \"" + escapedName + "\"");
        }
        System.out.println("CREATED");
      } else {
        System.out.println("EXISTS");
      }
    }
  }
}
"@ | Set-Content -Path $javaSourcePath -Encoding UTF8

$env:ENSURE_DB_HOST = $DbHost
$env:ENSURE_DB_PORT = "$Port"
$env:ENSURE_DB_ADMIN_DATABASE = $AdminDatabase
$env:ENSURE_DB_NAME = $DatabaseName
$env:ENSURE_DB_ADMIN_USERNAME = $AdminUsername
$env:ENSURE_DB_ADMIN_PASSWORD = $AdminPassword

try {
  $result = & (Join-Path $JavaHome 'bin\java.exe') --class-path $JdbcJarPath $javaSourcePath
  if ($LASTEXITCODE -ne 0) {
    throw '执行数据库检查脚本失败。'
  }

  $status = ($result | Select-Object -Last 1).Trim()
  if ($status -notin @('CREATED', 'EXISTS')) {
    throw "数据库检查结果异常：$status"
  }

  Write-Output $status
}
finally {
  Remove-Item Env:ENSURE_DB_HOST -ErrorAction SilentlyContinue
  Remove-Item Env:ENSURE_DB_PORT -ErrorAction SilentlyContinue
  Remove-Item Env:ENSURE_DB_ADMIN_DATABASE -ErrorAction SilentlyContinue
  Remove-Item Env:ENSURE_DB_NAME -ErrorAction SilentlyContinue
  Remove-Item Env:ENSURE_DB_ADMIN_USERNAME -ErrorAction SilentlyContinue
  Remove-Item Env:ENSURE_DB_ADMIN_PASSWORD -ErrorAction SilentlyContinue
}
