#!/bin/bash
# Mengompilasi semua source (backend + frontend) ke folder bin lalu menjalankan aplikasi.
# Driver MySQL (lib/*.jar) ikut dipakai jika ada.
set -e
cd "$(dirname "$0")"
rm -rf bin
mkdir bin
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src/main/java -name "*.java")
java -cp "bin:lib/*" frontend.Main
