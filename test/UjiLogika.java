import controller.KatalogController;
import controller.PemesananController;
import controller.PemesananException;
import model.HargaTiket;
import model.Pesanan;
import model.RingkasanKategori;
import model.Satwa;
import model.TiketAnak;
import model.TiketDewasa;
import model.TiketPelajar;
import model.TiketRombongan;
import model.TiketWisatawanAsing;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pengujian sederhana tanpa library tambahan.
 * Jalankan: java -cp out:testout UjiLogika (lihat README bagian Pengujian).
 */
public class UjiLogika {

    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) throws Exception {
        // Polymorphism: satu tipe referensi, hasil berbeda per objek
        sama("Dewasa x3", 150_000, new TiketDewasa().hitungHarga(3));
        sama("Anak x2", 50_000, new TiketAnak().hitungHarga(2));
        sama("Pelajar x2 (diskon 30%)", 70_000, new TiketPelajar().hitungHarga(2));
        sama("Rombongan x9 (belum diskon)", 405_000, new TiketRombongan().hitungHarga(9));
        sama("Rombongan x10 (diskon 15%)", 382_500, new TiketRombongan().hitungHarga(10));
        sama("Wisatawan Asing x3 (+biaya layanan)", 370_000, new TiketWisatawanAsing().hitungHarga(3));

        HargaTiket[] semua = {new TiketDewasa(), new TiketAnak(), new TiketPelajar(),
                new TiketRombongan(), new TiketWisatawanAsing()};
        for (HargaTiket t : semua) {
            gagalJika("Jumlah 0 ditolak: " + t.getNamaKategori(), () -> t.hitungHarga(0), IllegalArgumentException.class);
        }

        PemesananController c = new PemesananController();
        sama("Jumlah kategori", 5, c.getDaftarKategori().size());
        String besok = PemesananController.formatTanggal(LocalDate.now().plusDays(1));
        HargaTiket dewasa = c.getDaftarKategori().get(0);

        gagalPesan("Nama kosong", () -> c.buatPesanan("  ", besok, dewasa, 1));
        gagalPesan("Nama terlalu panjang", () -> c.buatPesanan("x".repeat(51), besok, dewasa, 1));
        gagalPesan("Tanggal kosong", () -> c.buatPesanan("Budi", "", dewasa, 1));
        gagalPesan("Format tanggal salah", () -> c.buatPesanan("Budi", "2026/12/25", dewasa, 1));
        gagalPesan("Tanggal tidak ada (31-02)", () -> c.buatPesanan("Budi", "31-02-2027", dewasa, 1));
        gagalPesan("Tanggal sudah lewat", () -> c.buatPesanan("Budi", "01-01-2020", dewasa, 1));
        gagalPesan("Kategori null", () -> c.buatPesanan("Budi", besok, null, 1));
        gagalPesan("Jumlah 0", () -> c.buatPesanan("Budi", besok, dewasa, 0));
        gagalPesan("Jumlah 101", () -> c.buatPesanan("Budi", besok, dewasa, 101));
        sama("Belum ada pesanan tersimpan", 0, c.getDaftarPesanan().size());

        Pesanan p1 = c.buatPesanan("Budi", besok, dewasa, 2);
        Pesanan p2 = c.buatPesanan("Siti", besok, c.getDaftarKategori().get(2), 3);
        sama("Kode pesanan pertama", "KBH-001", p1.getKode());
        sama("Kode pesanan kedua", "KBH-002", p2.getKode());
        sama("Total p1", 100_000, p1.getTotal());
        sama("Total p2", 105_000, p2.getTotal());
        sama("Total tiket", 5, c.getTotalTiket());
        sama("Total pendapatan", 205_000, c.getTotalPendapatan());
        // Statistik penjualan per kategori
        List<RingkasanKategori> ringkasan = c.getRingkasanPerKategori();
        sama("Statistik: jumlah baris = jumlah kategori", 5, ringkasan.size());
        sama("Statistik Dewasa: pesanan", 1, ringkasan.get(0).getJumlahPesanan());
        sama("Statistik Dewasa: tiket", 2, ringkasan.get(0).getJumlahTiket());
        sama("Statistik Dewasa: pendapatan", 100_000, ringkasan.get(0).getPendapatan());
        sama("Statistik Pelajar: pendapatan", 105_000, ringkasan.get(2).getPendapatan());
        sama("Statistik Rombongan belum terjual", 0, ringkasan.get(3).getJumlahTiket());
        sama("Kategori terlaris (tiket terbanyak)", "Pelajar", c.getKategoriTerlaris().getNamaKategori());
        sama("Kategori terlaris saat belum ada penjualan", null, new PemesananController().getKategoriTerlaris());

        gagalJika("Daftar tidak bisa diubah dari luar",
                () -> c.getDaftarPesanan().clear(), UnsupportedOperationException.class);

        sama("Hapus kode ada", true, c.hapusPesanan("KBH-001"));
        sama("Hapus kode tidak ada", false, c.hapusPesanan("KBH-999"));
        sama("Pendapatan setelah hapus", 105_000, c.getTotalPendapatan());
        sama("Statistik Dewasa kembali nol setelah hapus", 0, c.getRingkasanPerKategori().get(0).getPendapatan());

        // Katalog satwa dan polymorphism pada Satwa
        KatalogController k = new KatalogController();
        sama("Katalog: jumlah satwa", 10, k.getDaftar().size());
        sama("Katalog: pilihan kelompok", "[Semua, Mamalia, Burung, Reptil]", k.getDaftarKelompok().toString());
        sama("Cari nama 'gajah'", 1, k.cari("gajah", KatalogController.SEMUA).size());
        sama("Cari tidak peka huruf besar 'KOMODO'", 1, k.cari("KOMODO", null).size());
        sama("Cari nama latin 'panthera'", 1, k.cari("panthera", null).size());
        sama("Filter kelompok Burung", 3, k.cari("", "Burung").size());
        sama("Cari 'hutan' semua kelompok", 9, k.cari("hutan", KatalogController.SEMUA).size());
        sama("Cari 'hutan' kelompok Reptil", 2, k.cari("hutan", "Reptil").size());
        sama("Cari tanpa hasil", 0, k.cari("xyz", null).size());
        Set<String> jadwal = new HashSet<>();
        Set<String> kelompok = new HashSet<>();
        for (Satwa s : k.getDaftar()) {
            jadwal.add(s.getJadwalMakan());
            kelompok.add(s.getKelompok());
        }
        sama("Polymorphism Satwa: 3 kelompok", 3, kelompok.size());
        sama("Polymorphism Satwa: 3 jadwal makan berbeda", 3, jadwal.size());
        gagalJika("Daftar satwa tidak bisa diubah dari luar", () -> k.getDaftar().clear(), UnsupportedOperationException.class);

        System.out.println("\nHasil: " + lulus + " lulus, " + gagal + " gagal, total " + (lulus + gagal));
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void sama(String nama, Object harapan, Object hasil) {
        if (java.util.Objects.equals(harapan, hasil)) {
            lulus++;
            System.out.println("[LULUS] " + nama);
        } else {
            gagal++;
            System.out.println("[GAGAL] " + nama + " -> harapan " + harapan + ", hasil " + hasil);
        }
    }

    private static void gagalJika(String nama, Runnable aksi, Class<? extends Throwable> jenis) {
        try {
            aksi.run();
            gagal++;
            System.out.println("[GAGAL] " + nama + " -> tidak ada exception");
        } catch (Throwable t) {
            if (jenis.isInstance(t)) {
                lulus++;
                System.out.println("[LULUS] " + nama);
            } else {
                gagal++;
                System.out.println("[GAGAL] " + nama + " -> exception " + t);
            }
        }
    }

    private interface Pesan {
        void jalan() throws PemesananException;
    }

    private static void gagalPesan(String nama, Pesan aksi) {
        try {
            aksi.jalan();
            gagal++;
            System.out.println("[GAGAL] Validasi " + nama + " -> seharusnya ditolak");
        } catch (PemesananException e) {
            lulus++;
            System.out.println("[LULUS] Validasi " + nama + " ditolak: " + e.getMessage());
        }
    }
}