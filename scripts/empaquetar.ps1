param(
    [string]$Destino = (Join-Path (Split-Path -Parent (Split-Path -Parent $PSScriptRoot)) 'ExamenNumeroCuenta3rp.zip')
)

$ErrorActionPreference = 'Stop'

$Destino = [System.IO.Path]::GetFullPath($Destino)
$raiz = Split-Path -Parent $PSScriptRoot
if (-not (Test-Path (Join-Path $raiz 'settings.gradle'))) {
    throw "No se encontró settings.gradle en $raiz"
}

$temporal = Join-Path $env:TEMP ('empaquetar-' + [guid]::NewGuid().ToString('N'))
$proyecto = Join-Path $temporal 'ExamenNumeroCuenta3rp'
New-Item -ItemType Directory -Path $proyecto -Force | Out-Null

$argumentos = @($raiz, $proyecto, '/E', '/NFL', '/NDL', '/NJH', '/NJS', '/NP')

# Carpetas que no deben viajar en la entrega.
$carpetasExcluidas = @(
    '.git',
    '.gradle',
    '.idea',
    'build',
    'app\build',
    'app\.cxx',
    '.externalNativeBuild'
)
foreach ($carpeta in $carpetasExcluidas) {
    $argumentos += '/XD'
    $argumentos += (Join-Path $raiz $carpeta)
}

# Archivos sensibles o generados.
$archivosExcluidos = @(
    'local.properties',
    'google-services.json',
    '*.jks',
    '*.keystore',
    'serviceAccountKey.json',
    '*-firebase-adminsdk-*.json',
    '*.apk',
    '*.aab',
    '*.zip'
)
foreach ($archivo in $archivosExcluidos) {
    $argumentos += '/XF'
    $argumentos += $archivo
}

& robocopy @argumentos | Out-Null
$codigo = $LASTEXITCODE
if ($codigo -ge 8) {
    Remove-Item -Recurse -Force $temporal -ErrorAction SilentlyContinue
    throw "robocopy falló con el código $codigo"
}

if (Test-Path $Destino) {
    Remove-Item -Force $Destino
}
$carpetaDestino = Split-Path -Parent $Destino
if ($carpetaDestino -and -not (Test-Path $carpetaDestino)) {
    New-Item -ItemType Directory -Force -Path $carpetaDestino | Out-Null
}

# tar.exe (bsdtar) genera un ZIP estándar con separadores "/". Compress-Archive
# de Windows PowerShell usa "\" en las rutas, lo que puede fallar al extraer en
# macOS/Linux, así que se usa tar cuando está disponible.
$tar = Get-Command tar.exe -ErrorAction SilentlyContinue
if ($tar) {
    Push-Location $temporal
    try {
        & $tar.Source -a -c -f $Destino 'ExamenNumeroCuenta3rp'
        if ($LASTEXITCODE -ne 0) {
            throw "tar.exe falló con el código $LASTEXITCODE"
        }
    } finally {
        Pop-Location
    }
} else {
    Compress-Archive -Path $proyecto -DestinationPath $Destino -CompressionLevel Optimal
}

Remove-Item -Recurse -Force $temporal

Write-Output "ZIP generado: $Destino"
