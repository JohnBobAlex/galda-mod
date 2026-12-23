@echo off
setlocal
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle is not installed or is not on PATH.
  echo Install Gradle 8.x and JDK 17, then run this file again.
  pause
  exit /b 1
)
gradle --version
gradle clean build
if errorlevel 1 (
  echo Build failed. Copy the full error output when asking for help.
  pause
  exit /b 1
)
echo Build complete: build\libs\galda-1.4.0.jar
pause
