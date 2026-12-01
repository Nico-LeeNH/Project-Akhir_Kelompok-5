#!/bin/bash
# Mengompilasi semua source lalu menjalankan aplikasi.
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
