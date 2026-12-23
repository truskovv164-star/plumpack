@echo off
setlocal
cd /d "%~dp0"
echo ==========================================
echo             Plum Client Builder
echo       Minecraft 1.21.11 - Fabric
echo ==========================================
where java.exe >nul 2>nul
if errorlevel 1 (
  echo ERROR: Java was not found. Install a Java 21 JDK.
  pause
  exit /b 1
)
where gradle.exe >nul 2>nul
if errorlevel 1 (
  echo ERROR: Gradle was not found on PATH.
  echo Install Gradle 9.2.1, or use GitHub Actions for an automatic build.
  pause
  exit /b 1
)
gradle clean build --no-daemon
if errorlevel 1 (
  echo BUILD FAILED. Read the error messages above.
  pause
  exit /b 1
)
echo BUILD SUCCESSFUL! JAR files are in build\libs\
explorer "%~dp0build\libs"
pause
