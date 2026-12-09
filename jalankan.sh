#!/bin/sh
# Kompilasi dan jalankan Aplikasi Pemesanan Tiket Kebun Binatang.
cd "$(dirname "$0")" || exit 1

if ! command -v javac >/dev/null 2>&1; then
    echo "javac tidak ditemukan. Pasang JDK 17 atau lebih baru (bukan hanya JRE)."
    exit 1
fi

mkdir -p bin
echo "Mengompilasi..."
javac -encoding UTF-8 -d bin $(find src/main/java -name "*.java") || { echo "Kompilasi gagal."; exit 1; }

echo "Menjalankan aplikasi..."
java -cp "bin:lib/*" frontend.Main
