@echo off
rem Mengompilasi semua source (backend + frontend) ke folder bin lalu menjalankan aplikasi.
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d bin @sources.txt
if errorlevel 1 (
    echo Kompilasi gagal.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt
java -cp "bin;lib/*" frontend.Main
