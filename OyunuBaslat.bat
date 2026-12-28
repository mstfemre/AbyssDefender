@echo off
cd /d "%~dp0"
set "JDK=C:\Program Files\Java\jdk-27.0.1.1\bin"
if exist "%JDK%\javac.exe" (
    if not exist "build\classes" mkdir "build\classes"
    "%JDK%\javac.exe" -encoding UTF-8 -d "build\classes" src\proje\*.java || goto hata
    start "" "%JDK%\javaw.exe" -cp "build\classes" proje.AbyssDefender
) else (
    if not exist "build\classes" mkdir "build\classes"
    javac -encoding UTF-8 -d "build\classes" src\proje\*.java || goto hata
    start "" javaw -cp "build\classes" proje.AbyssDefender
)
exit /b 0

:hata
echo HATA: derleme basarisiz, oyun baslatilmadi.
pause
exit /b 1
