$ErrorActionPreference = 'Stop'
$target = Join-Path $PSScriptRoot 'gradle-wrapper.jar'
$download = Join-Path $PSScriptRoot ([Guid]::NewGuid().ToString() + '.tmp')
try {
    Invoke-WebRequest -UseBasicParsing 'https://raw.githubusercontent.com/gradle/gradle/v8.7.0/gradle/wrapper/gradle-wrapper.jar' -OutFile $download
    if ((Get-FileHash $download -Algorithm SHA256).Hash -ne 'cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8') { throw 'Fișierul Gradle descărcat nu corespunde versiunii 8.7.' }
    Move-Item -LiteralPath $download -Destination $target -Force
} finally { if (Test-Path -LiteralPath $download) { Remove-Item -LiteralPath $download } }