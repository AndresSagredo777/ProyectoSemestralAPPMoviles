<#
.SYNOPSIS
    Diagnóstico de conectividad entre la app Android y los microservicios en Docker.

.DESCRIPTION
    Revisa, en orden, las cosas que suelen romperse de un día para otro:
      1. Docker y los contenedores levantados.
      2. Puertos publicados y en qué interfaz (netstat, funciona en cualquier Windows).
      3. IP actual del PC contra la que tiene configurada la app (local.properties).
      4. Respuesta HTTP de cada servicio (/salud) por localhost y por la IP de red.
      5. Si el teléfono conectado por USB alcanza esa IP.

    Al final imprime qué cambiar y dónde, según lo que haya fallado.

.EXAMPLE
    pwsh -File pruebas/diagnostico-red.ps1
#>
[CmdletBinding()]
param(
    [string]$Proyecto = "C:\Users\alons\AndroidStudioProjects\ProyectoSemestralAPPMoviles",
    [int[]]$Puertos = @(8081, 8082, 8083, 8084, 8085),
    [switch]$SinTelefono,
    [switch]$SinDocker
)

$ErrorActionPreference = 'Continue'
$problemas = New-Object System.Collections.ArrayList
$arreglos = New-Object System.Collections.ArrayList

function Linea {
    param([string]$Texto, [string]$Color = 'Gray')
    Write-Host $Texto -ForegroundColor $Color
}

function Aviso {
    param([string]$Texto, [string]$Arreglo)
    [void]$problemas.Add($Texto)
    if ($Arreglo) { [void]$arreglos.Add($Arreglo) }
    Linea ("  [!] " + $Texto) 'Yellow'
}

Linea '=== 1. Docker y contenedores ===' 'Cyan'
if ($SinDocker) {
    Linea '  (omitido con -SinDocker)'
}
else {
    $docker = Get-Command docker -ErrorAction SilentlyContinue
    if (-not $docker) {
        Aviso 'Docker no está en el PATH.' 'Abrir Docker Desktop y esperar a que el motor diga "running".'
    }
    else {
        # El motor de Docker puede quedarse colgado; se le da 12 segundos.
        $trabajo = Start-Job -ScriptBlock { docker ps --format '{{.Names}}|{{.Status}}' 2>&1 }
        $listo = Wait-Job $trabajo -Timeout 12

        if (-not $listo) {
            Stop-Job $trabajo -ErrorAction SilentlyContinue
            Remove-Job $trabajo -Force -ErrorAction SilentlyContinue
            Aviso 'Docker no respondió en 12 s (motor apagado o sin permisos).' 'Abrir Docker Desktop, esperar a que el motor esté "running" y reintentar.'
        }
        else {
            $ps = Receive-Job $trabajo
            Remove-Job $trabajo -Force -ErrorAction SilentlyContinue

            if ($ps -match 'permission denied|error during connect|Cannot connect') {
                Aviso 'Docker responde con error de conexión o permisos.' 'Abrir Docker Desktop y esperar el motor; si persiste, reiniciar Docker.'
            }
            else {
                $lineas = @($ps | Where-Object { $_ -match '\|' })
                if ($lineas.Count -eq 0) {
                    Aviso 'No hay contenedores corriendo.' 'cd backend; docker compose up -d'
                }
                foreach ($l in $lineas) {
                    $partes = $l.Split('|')
                    Linea ("  " + $partes[0].PadRight(12) + $partes[1])
                }
            }
        }
    }
}

Linea ''
Linea '=== 2. Puertos publicados ===' 'Cyan'
$netstat = netstat -ano | Select-String -Pattern 'LISTENING'
$abiertos = @()
foreach ($p in $Puertos) {
    $coincidencia = $netstat | Where-Object { $_.Line -match ('^\s*TCP\s+(\S+):' + $p + '\s') } | Select-Object -First 1

    if ($coincidencia) {
        $null = $coincidencia.Line -match ('^\s*TCP\s+(\S+):' + $p + '\s')
        $direccion = $Matches[1]
        Linea ("  " + $p + " escuchando en " + $direccion) 'Green'
        if ($direccion -ne '0.0.0.0' -and $direccion -ne '[::]' -and $direccion -ne '::') {
            Aviso ("El puerto " + $p + " solo escucha en " + $direccion + "; el teléfono no puede entrar.") 'Revisar el mapeo "8081:8080" en backend/docker-compose.yml y reiniciar: docker compose up -d'
        }
        $abiertos += $p
    }
    else {
        Aviso ("El puerto " + $p + " no está escuchando.") 'cd backend; docker compose up -d    (y revisar: docker compose logs --tail=50)'
    }
}

Linea ''
Linea '=== 3. IP del PC contra la configurada en la app ===' 'Cyan'
# Se buscan adaptadores reales (con puerta de enlace) y se descartan los virtuales,
# que es lo que suele confundir: VirtualBox (192.168.56.x), WSL, Hyper-V, VMware.
$candidatos = @()
$configs = Get-NetIPConfiguration -ErrorAction SilentlyContinue |
    Where-Object { $_.IPv4DefaultGateway -and $_.NetAdapter.Status -eq 'Up' }
foreach ($c in $configs) {
    if ($c.InterfaceAlias -match 'VirtualBox|VMware|vEthernet|WSL|Loopback|Hyper-V') { continue }
    foreach ($dir in $c.IPv4Address) {
        $candidatos += [pscustomobject]@{ Ip = $dir.IPAddress; Alias = $c.InterfaceAlias }
    }
}

if ($candidatos.Count -eq 0) {
    # Reserva: leer ipconfig y descartar rangos de adaptadores virtuales.
    $lineas = ipconfig | Select-String -Pattern 'IPv4'
    foreach ($l in $lineas) {
        $m = [regex]::Match($l.Line, '(\d{1,3}(?:\.\d{1,3}){3})')
        if (-not $m.Success) { continue }
        $ip = $m.Groups[1].Value
        if ($ip -match '^(127\.|169\.254\.|192\.168\.56\.|172\.(1[6-9]|2\d|3[01])\.)') { continue }
        $candidatos += [pscustomobject]@{ Ip = $ip; Alias = 'desconocido' }
    }
}

$preferido = $candidatos | Where-Object { $_.Alias -match 'Wi-?Fi|Wireless|Inal' } | Select-Object -First 1
if (-not $preferido) { $preferido = $candidatos | Where-Object { $_.Alias -match 'Ethernet' } | Select-Object -First 1 }
if (-not $preferido) { $preferido = $candidatos | Select-Object -First 1 }

$ipWifi = if ($preferido) { $preferido.Ip } else { $null }
if ($ipWifi) {
    Linea ("  IP del PC en la red local: " + $ipWifi + "  (" + $preferido.Alias + ")")
}
else {
    Aviso 'No se pudo determinar la IP del PC en la red local.' 'Ejecutar ipconfig y usar la IPv4 del adaptador Wi-Fi.'
}

$localProps = Join-Path $Proyecto 'local.properties'
$apiHost = $null
if (Test-Path $localProps) {
    $encontrado = Select-String -Path $localProps -Pattern '^apiHost=(.+)$'
    if ($encontrado) { $apiHost = $encontrado.Matches[0].Groups[1].Value.Trim() }
}
Linea ("  apiHost configurado: " + $(if ($apiHost) { $apiHost } else { '(ninguno: la app usa 10.0.2.2, solo válido en emulador)' }))

$modoUsb = ($apiHost -eq '127.0.0.1' -or $apiHost -eq 'localhost')

if (-not $apiHost) {
    if ($ipWifi) {
        Aviso 'La app está compilada para el emulador (10.0.2.2).' ('Agregar apiHost=' + $ipWifi + ' en ' + $localProps + ' y reconstruir el APK.')
    }
}
elseif ($modoUsb) {
    Linea '  Modo USB (adb reverse): la app usa 127.0.0.1 y el túnel del cable.' 'Green'
    Linea '  No se compara con la IP del PC: esta forma funciona en cualquier red.' 'Gray'
}
elseif (-not $ipWifi) {
    Linea '  No se puede comparar (IP desconocida).' 'Yellow'
}
elseif ($apiHost -ne $ipWifi) {
    Aviso ('La IP cambió: la app apunta a ' + $apiHost + ' y el PC ahora es ' + $ipWifi + '.') ('Cambiar apiHost=' + $ipWifi + ' en ' + $localProps + ', luego Build > Build APK y reinstalar.')
}
else {
    Linea '  La IP coincide con la configurada.' 'Green'
}

Linea ''
Linea '=== 4. Respuesta HTTP de los servicios ===' 'Cyan'
foreach ($p in $abiertos) {
    $okLocal = $false
    try {
        $r = Invoke-WebRequest -Uri ("http://localhost:" + $p + "/salud") -UseBasicParsing -TimeoutSec 4
        $okLocal = ($r.StatusCode -eq 200)
    }
    catch { $okLocal = $false }

    $okLan = $false
    if ($ipWifi) {
        try {
            $r2 = Invoke-WebRequest -Uri ("http://" + $ipWifi + ":" + $p + "/salud") -UseBasicParsing -TimeoutSec 4
            $okLan = ($r2.StatusCode -eq 200)
        }
        catch { $okLan = $false }
    }

    if ($okLocal -and $okLan) { Linea ("  " + $p + " OK (localhost y " + $ipWifi + ")") 'Green' }
    elseif ($okLocal) {
        Aviso ("El puerto " + $p + " responde en localhost pero no en " + $ipWifi + ".") 'Firewall de Windows: permitir Java/Docker en redes privadas o crear regla de entrada TCP ' + $p + '.'
    }
    else {
        Aviso ("El puerto " + $p + " no responde /salud.") 'docker compose logs --tail=50 <servicio>   (el servicio no arrancó o la base no está lista)'
    }
}

Linea ''
Linea '=== 5. Teléfono conectado por USB ===' 'Cyan'
if ($SinTelefono) {
    Linea '  (omitido con -SinTelefono)'
}
else {
    $adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
    if (-not (Test-Path $adb)) {
        Linea '  adb no está en la ruta habitual del SDK; se omite esta parte.'
    }
    else {
        $dispositivos = @(& $adb devices | Where-Object { $_ -match '\sdevice$' })
        if ($dispositivos.Count -eq 0) {
            Aviso 'No hay teléfono conectado por USB con depuración activa.' 'Conectar el teléfono y aceptar "Permitir depuración USB".'
        }
        else {
            Linea ("  dispositivos conectados: " + $dispositivos.Count)

            if ($modoUsb) {
                # Modo USB: lo que importa es que estén los cinco túneles.
                $tuneles = @(& $adb reverse --list 2>&1)
                $faltan = @()
                foreach ($p in $Puertos) {
                    if (-not ($tuneles -match ("tcp:" + $p))) { $faltan += $p }
                }
                if ($faltan.Count -eq 0) {
                    Linea '  los cinco túneles adb reverse están activos' 'Green'
                }
                else {
                    Aviso ('Faltan túneles USB para: ' + ($faltan -join ', ')) 'pwsh -File pruebas/conectar-usb.ps1'
                }
            }
            elseif ($ipWifi) {
                # ping con timeout corto: si responde, el teléfono llega al PC por la red local.
                $ping = & $adb shell ("ping -c 1 -W 2 " + $ipWifi) 2>&1
                $texto = ($ping -join "`n")
                if ($texto -match '1 (packets )?received|1 received|ttl=') {
                    Linea ("  el teléfono alcanza " + $ipWifi) 'Green'
                }
                else {
                    Aviso 'El teléfono no alcanza el PC.' 'Comprobar misma Wi-Fi (sin datos móviles ni VPN) y firewall permitiendo Java en red privada.'
                }
            }
        }
    }
}

Linea ''
Linea '================ RESUMEN ================' 'Cyan'
if ($problemas.Count -eq 0) {
    Linea 'Todo en orden: Docker arriba, IP correcta y el teléfono alcanza los servicios.' 'Green'
}
else {
    Linea ("Problemas detectados: " + $problemas.Count) 'Yellow'
    $i = 1
    foreach ($a in $arreglos) {
        Linea ("  " + $i + ". " + $a) 'White'
        $i++
    }
    Linea ''
    Linea 'Si nada de esto aplica y la IP seguirá cambiando, el plan B es desplegar en AWS' 'Gray'
    Linea '(docs/DESPLIEGUE-AWS.md) y fijar en local.properties: apiHost=api.tu-dominio.cl' 'Gray'
}

if ($problemas.Count -gt 0) { exit 1 }
exit 0
