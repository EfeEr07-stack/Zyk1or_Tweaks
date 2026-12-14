@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo === Zyk1or Tweaks Build ===
where java >nul 2>nul || (echo Java wurde nicht gefunden. Installiere JDK 21 und setze JAVA_HOME. & pause & exit /b 1)
where gradle >nul 2>nul || (echo Gradle wurde nicht gefunden. Installiere Gradle 9.2.0 und fuege den bin-Ordner zum PATH hinzu. & pause & exit /b 1)
java -version
gradle --version
gradle clean build
if errorlevel 1 (
  echo.
  echo BUILD FEHLGESCHLAGEN. Kopiere die rote Fehlermeldung und sende sie mir.
) else (
  echo.
  echo BUILD ERFOLGREICH. Die Mod-JAR liegt in build\libs.
)
pause
