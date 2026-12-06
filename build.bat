@echo off
setlocal
where java >nul 2>nul
if errorlevel 1 (
  echo Java 25 JDK is required. Install it and add it to PATH.
  exit /b 1
)
java -version 2>&1 | findstr /C:"25" >nul
if errorlevel 1 (
  echo This project targets Minecraft 26.3 and needs JDK 25 to run Gradle.
  echo Current Java version:
  java -version
  exit /b 1
)
where gradle >nul 2>nul
if errorlevel 1 (
  echo A current Gradle 9.x release compatible with Fabric Loom 1.19-SNAPSHOT is required and was not found on PATH.
  exit /b 1
)
gradle clean build
if errorlevel 1 exit /b %errorlevel%
echo.
echo Build complete. Find the mod JAR in build\libs\
