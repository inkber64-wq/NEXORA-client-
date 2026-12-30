@echo off
setlocal
set "GRADLE_VERSION=9.7.1"
set "GRADLE_HOME=%USERPROFILE%\.gradle\nexora-bootstrap\gradle-%GRADLE_VERSION%"
set "GRADLE_BIN=%GRADLE_HOME%\bin\gradle.bat"
if exist "%GRADLE_BIN%" goto run
set "BOOT_DIR=%USERPROFILE%\.gradle\nexora-bootstrap"
set "ZIP=%BOOT_DIR%\gradle-%GRADLE_VERSION%-bin.zip"
if not exist "%BOOT_DIR%" mkdir "%BOOT_DIR%"
echo Downloading Gradle %GRADLE_VERSION%...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile '%ZIP%'"
if errorlevel 1 exit /b 1
echo Extracting Gradle...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; Expand-Archive -LiteralPath '%ZIP%' -DestinationPath '%BOOT_DIR%' -Force"
if errorlevel 1 exit /b 1
:run
call "%GRADLE_BIN%" %*
exit /b %ERRORLEVEL%
