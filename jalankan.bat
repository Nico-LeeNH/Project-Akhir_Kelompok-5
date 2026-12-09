@echo off
rem Kompilasi dan jalankan Aplikasi Pemesanan Tiket Kebun Binatang.
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo javac tidak ditemukan. Pasang JDK 17 atau lebih baru, bukan hanya JRE.
    pause
    exit /b 1
)

if not exist bin mkdir bin
dir /s /b src\main\java\*.java > sources.txt
echo Mengompilasi...
javac -encoding UTF-8 -d bin @sources.txt
if errorlevel 1 (
    echo Kompilasi gagal.
    del sources.txt
    pause
    exit /b 1
)
del sources.txt

echo Menjalankan aplikasi...
java -cp "bin;lib\*" frontend.Main
