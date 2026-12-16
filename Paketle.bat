@echo off
cd /d "%~dp0"
set "JDK=C:\Program Files\Java\jdk-27.0.1.1\bin"
if not exist "build\classes" mkdir "build\classes"
if not exist "dist" mkdir "dist"
if not exist "docs" mkdir "docs"

if exist "%JDK%\javac.exe" (
    "%JDK%\javac.exe" --release 8 -encoding UTF-8 -d "build\classes" src\proje\*.java
    "%JDK%\jar.exe" cfe "dist\AbyssDefender.jar" proje.GalaxyDefender -C "build\classes" .
) else (
    javac --release 8 -encoding UTF-8 -d "build\classes" src\proje\*.java
    jar cfe "dist\AbyssDefender.jar" proje.GalaxyDefender -C "build\classes" .
)

copy /Y "dist\AbyssDefender.jar" "docs\AbyssDefender.jar" >nul
echo Hazir! dist\AbyssDefender.jar ve docs\AbyssDefender.jar guncellendi.
pause
