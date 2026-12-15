<#
.SYNOPSIS
    Conecta el teléfono a los microservicios por USB (sin depender de la Wi-Fi).

.DESCRIPTION
    Crea los cinco túneles `adb reverse`, que hacen que el puerto 8081..8085 del
    teléfono (127.0.0.1) llegue al mismo puerto del PC. Sirve cuando la red Wi-Fi
    aísla a los equipos (por ejemplo, una red académica) o cuando el firewall
    bloquea las conexiones entrantes.

    La app debe estar compilada con apiHost=127.0.0.1 (local.properties).

    Los túneles se pierden al desconectar el cable o reiniciar adb: en ese caso
    hay que volver a ejecutar este script.

.EXAMPLE
    pwsh -File pruebas/conectar-usb.ps1
#>
[CmdletBinding()]
param(
    [int[]]$Puertos = @(8081, 8082, 8083, 8084, 8085)
)

$ErrorActionPreference = 'Stop'

$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
if (-not (Test-Path $adb)) {
    Write-Host 'No se encontró adb en el SDK de Android.' -ForegroundColor Red
    Write-Host 'Instala las "Android SDK Platform-Tools" desde Android Studio.' -ForegroundColor Yellow
    exit 1
}

Write-Host 'Teléfonos conectados:' -ForegroundColor Cyan
$dispositivos = @(& $adb devices | Where-Object { $_ -match '\sdevice$' })
if ($dispositivos.Count -eq 0) {
    & $adb devices
    Write-Host 'No hay teléfono conectado con depuración USB activa.' -ForegroundColor Red
    Write-Host 'Conecta el cable y acepta "Permitir depuración USB" en el teléfono.' -ForegroundColor Yellow
    exit 1
}
$dispositivos | ForEach-Object { Write-Host ('  ' + $_) }

Write-Host ''
Write-Host 'Creando túneles...' -ForegroundColor Cyan
foreach ($p in $Puertos) {
    & $adb reverse ("tcp:" + $p) ("tcp:" + $p) | Out-Null
    Write-Host ('  tcp:' + $p + ' -> PC:' + $p) 'Green'
}

Write-Host ''
Write-Host 'Túneles activos:' -ForegroundColor Cyan
& $adb reverse --list

Write-Host ''
Write-Host 'Listo. La app debe apuntar a 127.0.0.1 (local.properties: apiHost=127.0.0.1).' -ForegroundColor Green
Write-Host 'Si desconectas el cable o reinicias adb, vuelve a ejecutar este script.' -ForegroundColor Gray
