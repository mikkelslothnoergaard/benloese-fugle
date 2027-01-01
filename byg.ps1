# Tester, bygger og signerer appen, og lægger den på skrivebordet som "Benløse fugle.apk".
#   powershell -ExecutionPolicy Bypass -File byg.ps1
#
# Byggeværktøjerne ligger i Android-tools i brugermappen. Hæv versionCode i app\build.gradle.kts,
# når en ny version skal installeres oven på den gamle.
#
# VIGTIGT: Gem mappen "Benloese fugle signering" i brugermappen. Uden nøglen kan appen ikke opdateres
# uden først at blive afinstalleret.

$ErrorActionPreference = 'Stop'
$vaerktoej = "$env:USERPROFILE\Android-tools"
$env:JAVA_HOME = "$vaerktoej\jdk"
$env:ANDROID_HOME = "$vaerktoej\sdk"
$env:ANDROID_USER_HOME = "$vaerktoej\android-home"
$env:GRADLE_USER_HOME = "$vaerktoej\gradle-home"

$signering = "$env:USERPROFILE\Benloese fugle signering"
if (-not (Test-Path $signering)) {
    New-Item -ItemType Directory $signering | Out-Null
    $bytes = New-Object byte[] 24
    [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $env:BENLOESE_KODE = [BitConverter]::ToString($bytes).Replace('-', '').ToLower()
    & "$env:JAVA_HOME\bin\keytool.exe" -genkeypair -keystore "$signering\benloese-fugle.p12" -storetype PKCS12 `
        -alias benloesefugle -keyalg RSA -keysize 3072 -validity 36500 -dname 'CN=Benloese fugle' -storepass:env BENLOESE_KODE
    if ($LASTEXITCODE -ne 0) { throw 'Nøglen kunne ikke laves' }
    [IO.File]::WriteAllText("$signering\signering.properties", "alias=benloesefugle`nadgangskode=$env:BENLOESE_KODE`n")
    Remove-Item Env:BENLOESE_KODE
}
if (-not (Test-Path "$signering\benloese-fugle.p12") -or -not (Test-Path "$signering\signering.properties")) {
    throw "Nøglen mangler i $signering. Find sikkerhedskopien frem i stedet for at lave en ny."
}

& "$vaerktoej\gradle\bin\gradle.bat" -p $PSScriptRoot --console=plain testDebugUnitTest lintRelease assembleRelease
if ($LASTEXITCODE -ne 0) { throw 'Bygningen fejlede' }

$maal = Join-Path ([Environment]::GetFolderPath('Desktop')) 'Benløse fugle.apk'
Copy-Item "$PSScriptRoot\app\build\outputs\apk\release\app-release.apk" $maal -Force
"Færdig: $maal"
