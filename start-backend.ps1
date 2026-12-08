$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$envFile = Join-Path $root '.env'

if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        $line = $_.Trim()
        if ($line -and -not $line.StartsWith('#') -and $line.Contains('=')) {
            $idx = $line.IndexOf('=')
            $key = $line.Substring(0, $idx).Trim()
            $val = $line.Substring($idx + 1).Trim()
            [Environment]::SetEnvironmentVariable($key, $val, 'Process')
        }
    }
}

$java = 'C:\Users\VijayKumar\.jdks\corretto-17.0.20.1\bin\java.exe'
$jar = Join-Path $root 'backend\target\organisation-registration-1.0.0.jar'
& $java -jar $jar
