@echo off
rem Mengompilasi semua source lalu menjalankan aplikasi.
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    echo Kompilasi gagal.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt
java -cp out Main
