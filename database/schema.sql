-- Skema database Tiket Kebun Binatang (MySQL).
-- Aplikasi membuat database dan tabel ini otomatis saat pertama kali terhubung,
-- file ini disediakan untuk dokumentasi dan jika ingin membuatnya manual.

CREATE DATABASE IF NOT EXISTS kebun_binatang;
USE kebun_binatang;

CREATE TABLE IF NOT EXISTS pesanan (
    kode              VARCHAR(10) NOT NULL PRIMARY KEY,   -- KBH-001, KBH-002, ...
    nama_pemesan      VARCHAR(50) NOT NULL,
    tanggal_kunjungan DATE        NOT NULL,
    kategori          VARCHAR(40) NOT NULL,               -- nama kategori tiket
    jumlah            INT         NOT NULL,
    total             INT         NOT NULL,               -- dalam rupiah
    dibuat_pada       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);
