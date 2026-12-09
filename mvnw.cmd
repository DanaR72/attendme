@echo off
setlocal
set MAVEN_VERSION=3.9.9
set DIST_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%
set MVN_CMD=%DIST_DIR%\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd
set URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip

if not exist "%MVN_CMD%" (
    echo Downloading Maven %MAVEN_VERSION% ^(first run only^)...
    if not exist "%DIST_DIR%" mkdir "%DIST_DIR%"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -UseBasicParsing -Uri '%URL%' -OutFile '%DIST_DIR%\maven.zip'; Expand-Archive -Force -Path '%DIST_DIR%\maven.zip' -DestinationPath '%DIST_DIR%'; Remove-Item '%DIST_DIR%\maven.zip'"
    if errorlevel 1 (
        echo Failed to download Maven. Install Maven manually or open the project in IntelliJ IDEA.
        exit /b 1
    )
)

cd /d "%~dp0"
call "%MVN_CMD%" %*
endlocal
