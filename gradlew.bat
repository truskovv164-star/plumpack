@echo off
setlocal
set "GRADLE_VERSION=9.2.0"
set "GRADLE_HOME=%USERPROFILE%\.gradle\plumpack\gradle-%GRADLE_VERSION%"
set "GRADLE_EXE=%GRADLE_HOME%\bin\gradle.bat"
if exist "%GRADLE_EXE%" goto run

echo [PlumPack] Gradle %GRADLE_VERSION% not found. Downloading...
where powershell.exe >nul 2>nul
if errorlevel 1 (
  echo ERROR: Windows PowerShell is required to download Gradle.
  exit /b 1
)

powershell.exe -NoProfile -ExecutionPolicy Bypass -Command ^
 "$ErrorActionPreference='Stop';" ^
 "$v='%GRADLE_VERSION%';" ^
 "$base=Join-Path $env:USERPROFILE '.gradle\plumpack';" ^
 "$zip=Join-Path $base ('gradle-'+$v+'.zip');" ^
 "$temp=Join-Path $base 'extract-temp';" ^
 "$dest=Join-Path $base ('gradle-'+$v);" ^
 "New-Item -ItemType Directory -Force -Path $base | Out-Null;" ^
 "if (Test-Path $temp) { Remove-Item -Recurse -Force $temp };" ^
 "New-Item -ItemType Directory -Force -Path $temp | Out-Null;" ^
 "Invoke-WebRequest -Uri ('https://services.gradle.org/distributions/gradle-'+$v+'-bin.zip') -OutFile $zip;" ^
 "Expand-Archive -LiteralPath $zip -DestinationPath $temp -Force;" ^
 "$extracted=Join-Path $temp ('gradle-'+$v);" ^
 "if (-not (Test-Path (Join-Path $extracted 'bin\gradle.bat'))) { throw 'Gradle archive did not contain the expected launcher.' };" ^
 "if (Test-Path $dest) { Remove-Item -Recurse -Force $dest };" ^
 "Move-Item -LiteralPath $extracted -Destination $dest;" ^
 "Remove-Item $zip -Force;" ^
 "Remove-Item $temp -Recurse -Force"
if errorlevel 1 (
  echo ERROR: Could not download or install Gradle.
  echo Check your internet connection and try again.
  exit /b 1
)
if not exist "%GRADLE_EXE%" (
  echo ERROR: Gradle launcher was not found after extraction.
  exit /b 1
)

:run
call "%GRADLE_EXE%" %*
exit /b %ERRORLEVEL%
