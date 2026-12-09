-- Skema database untuk phpMyAdmin (opsional).
-- Aplikasi membuat database dan tabel ini otomatis saat pertama dijalankan,
-- jadi file ini hanya perlu diimpor jika ingin membuatnya manual.
CREATE DATABASE IF NOT EXISTS `kebun_binatang` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `kebun_binatang`;

CREATE TABLE IF NOT EXISTS `pesanan` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `kode` VARCHAR(20) NOT NULL UNIQUE,
  `nama_pemesan` VARCHAR(100) NOT NULL,
  `tanggal_kunjungan` DATE NOT NULL,
  `kategori` VARCHAR(30) NOT NULL,
  `jumlah` INT NOT NULL,
  `total` INT NOT NULL,
  `dibuat_pada` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
