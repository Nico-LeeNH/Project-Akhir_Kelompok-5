# Aplikasi Pemesanan Tiket Kebun Binatang

Aplikasi desktop berbasis **Java Swing** untuk memesan tiket masuk kebun binatang. Pengguna memilih kategori tiket, mengisi data pemesan, melihat total harga secara langsung, lalu menyimpan pesanan ke tabel riwayat.

Project ini dibuat untuk tugas **Aplikasi GUI Sederhana & Penerapan Konsep OOP**. Pilar OOP yang diterapkan: **Interface**, **Abstract Class**, dan **Polymorphism**, didukung **Inheritance** dan **Encapsulation**.

> **Anggota kelompok:** (isi nama dan NIM, maksimal 4 orang)
> 1. ...
> 2. ...

---

## 1. Fitur

| Fitur | Keterangan |
|---|---|
| Form pemesanan | Input nama pemesan, tanggal kunjungan, kategori tiket (dropdown), dan jumlah tiket (spinner) |
| Pratinjau harga langsung | Harga per orang, keterangan diskon, dan total berubah otomatis saat kategori atau jumlah diganti |
| 5 kategori tiket | Dewasa, Anak, Pelajar, Rombongan, Wisatawan Asing, masing-masing dengan aturan harga sendiri |
| Tabel riwayat pesanan | Menampilkan kode, nama, tanggal, kategori, jumlah, dan total tiap pesanan |
| Hapus pesanan | Pilih baris pada tabel, lalu hapus (dengan konfirmasi) |
| Ringkasan | Jumlah pesanan, total tiket terjual, dan total pendapatan |
| Validasi input | Nama kosong, format atau tanggal lewat, dan jumlah di luar batas ditolak dengan pesan yang jelas |

### Aturan harga

| Kategori | Harga dasar / orang | Aturan |
|---|---|---|
| Dewasa | Rp 50.000 | Tarif normal |
| Anak | Rp 25.000 | Tarif khusus anak |
| Pelajar | Rp 50.000 | Diskon 30% |
| Rombongan | Rp 45.000 | Diskon 15% jika membeli minimal 10 tiket |
| Wisatawan Asing | Rp 120.000 | Ditambah biaya layanan Rp 10.000 per transaksi |

---

## 2. Screenshot

Seluruh screenshot (18 berkas) ada di folder `screenshots/`. Cuplikan utama:

| Tampilan awal | Pratinjau diskon rombongan |
|---|---|
| ![Tampilan awal](screenshots/01-tampilan-awal.png) | ![Rombongan](screenshots/04-pratinjau-rombongan-diskon.png) |

| Dialog pesanan berhasil | Riwayat dan ringkasan |
|---|---|
| ![Sukses](screenshots/09b-sukses-dengan-jendela.png) | ![Riwayat](screenshots/11-riwayat-dan-ringkasan.png) |

Daftar lengkap: `01` tampilan awal, `02`-`05` pratinjau harga tiap kategori, `06`-`08` validasi input, `09` pesanan berhasil, `10` hapus tanpa memilih baris, `11`-`12` riwayat dan baris terpilih, `13`-`14` konfirmasi dan hasil hapus, `15`-`16` form sebelum dan sesudah Reset.

---

## 3. Struktur Proyek

```
TiketKebunBinatang/
├── src/
│   ├── Main.java                         Titik masuk aplikasi
│   ├── model/                            Data dan aturan harga (inti OOP)
│   │   ├── HargaTiket.java               INTERFACE
│   │   ├── Tiket.java                    ABSTRACT CLASS
│   │   ├── TiketDewasa.java              subclass
│   │   ├── TiketAnak.java                subclass
│   │   ├── TiketPelajar.java             subclass
│   │   ├── TiketRombongan.java           subclass
│   │   ├── TiketWisatawanAsing.java      subclass
│   │   └── Pesanan.java                  data satu transaksi
│   ├── controller/                       Logika bisnis
│   │   ├── PemesananController.java      validasi, simpan, hitung ringkasan
│   │   └── PemesananException.java       exception untuk input tidak valid
│   ├── view/                             Tampilan (Swing)
│   │   ├── MainFrame.java                Jendela aplikasi (pembungkus)
│   │   ├── MainPanel.java                Isi tampilan: form, tabel, ringkasan
│   │   ├── RoundedPanel.java             Panel "kartu" bersudut membulat
│   │   └── RoundButton.java              Tombol datar bersudut membulat
│   └── util/
│       └── FormatUtil.java               Format rupiah
├── test/UjiLogika.java                   Pengujian otomatis logika harga dan controller
├── screenshots/                          Tangkapan layar aplikasi
├── laporan/                              Laporan project (Word)
├── jalankan.sh / jalankan.bat            Skrip kompilasi + menjalankan
└── README.md
```

Program dipisah menjadi tiga lapisan agar rapi dan mudah dirawat:

- **model**: menyimpan data dan aturan harga. Tidak tahu apa pun tentang GUI.
- **controller**: menerima input dari GUI, memvalidasi, lalu memanggil model.
- **view**: hanya mengurus tampilan dan menangkap klik pengguna.

---

## 4. Penerapan Konsep OOP

### 4.1 Interface: `HargaTiket`

`HargaTiket` adalah kontrak yang menyatakan apa yang harus bisa dilakukan setiap tiket, tanpa menentukan caranya:

```java
public interface HargaTiket {
    String getNamaKategori();
    String getDeskripsi();
    int getHargaSatuan();
    int hitungHarga(int jumlah);
    String getKeteranganDiskon(int jumlah);
}
```

**Mengapa dipakai di sini?** Controller dan GUI hanya bergantung pada tipe `HargaTiket`, bukan pada kelas konkret. Jika nanti ada kategori baru (misalnya "Lansia"), cukup buat kelas baru yang mengimplementasikan interface ini, tanpa mengubah kode controller maupun GUI.

### 4.2 Abstract Class: `Tiket`

`Tiket` mengimplementasikan `HargaTiket` dan menjadi kerangka dasar semua kategori. Bagian yang sama untuk semua tiket ditulis sekali di sini (atribut, getter, validasi jumlah, `hargaDasar()`, `toString()`), sedangkan bagian yang berbeda dibiarkan abstrak:

```java
public abstract class Tiket implements HargaTiket {
    // ... atribut dan perilaku bersama ...

    @Override
    public abstract int hitungHarga(int jumlah);   // wajib ditulis tiap subclass
}
```

`Tiket` tidak bisa dibuat objeknya langsung (`new Tiket()` tidak valid) karena aturan harganya belum lengkap.

### 4.3 Inheritance: kelima subclass

Setiap kategori mewarisi `Tiket` dan hanya menulis hal yang khas miliknya:

```java
public class TiketRombongan extends Tiket {
    @Override
    public int hitungHarga(int jumlah) {
        int total = hargaDasar(jumlah);
        if (jumlah >= MINIMAL_ROMBONGAN) {
            total -= total * PERSEN_DISKON / 100;   // diskon 15%
        }
        return total;
    }
}
```

### 4.4 Polymorphism

Satu tipe referensi (`HargaTiket`) dapat menunjuk ke berbagai objek berbeda, dan pemanggilan method yang sama menghasilkan perilaku berbeda sesuai objeknya. Ada tiga tempat polymorphism terjadi:

1. **Daftar kategori** di `PemesananController` bertipe `List<HargaTiket>` yang berisi `TiketDewasa`, `TiketAnak`, `TiketPelajar`, `TiketRombongan`, dan `TiketWisatawanAsing`.
2. **Pratinjau harga** di `MainPanel.perbaruiPratinjau()`:
   ```java
   HargaTiket tiket = (HargaTiket) cmbKategori.getSelectedItem();
   lblTotal.setText(FormatUtil.rupiah(controller.hitungTotal(tiket, jumlah)));
   ```
   Kode ini sama untuk semua kategori, tetapi `hitungHarga()` menjalankan rumus yang berbeda tergantung objek yang dipilih. Tidak ada `if (kategori == "Pelajar")` di mana pun.
3. **Pembuatan pesanan** di `Pesanan`: `this.total = tiket.hitungHarga(jumlah);`

Contoh hasil pemanggilan yang sama pada jumlah berbeda:

| Pemanggilan | Hasil |
|---|---|
| `new TiketDewasa().hitungHarga(3)` | Rp 150.000 |
| `new TiketPelajar().hitungHarga(2)` | Rp 70.000 (diskon 30%) |
| `new TiketRombongan().hitungHarga(9)` | Rp 405.000 (belum diskon) |
| `new TiketRombongan().hitungHarga(10)` | Rp 382.500 (diskon 15%) |
| `new TiketWisatawanAsing().hitungHarga(3)` | Rp 370.000 (termasuk biaya layanan) |

### 4.5 Encapsulation

- Atribut pada `Tiket` dan `Pesanan` bersifat `private final` dan diakses lewat getter.
- `Pesanan` immutable: tidak bisa diubah setelah dibuat.
- `PemesananController` mengembalikan daftar yang dibungkus `Collections.unmodifiableList`, sehingga data tidak bisa diubah dari luar tanpa lewat method controller.

### Diagram kelas

```
                 <<interface>>
                  HargaTiket
                      ▲
                      │ implements
               <<abstract>> Tiket
                      ▲
                      │ extends
   ┌───────────┬──────┴─────┬──────────────┬──────────────────┐
TiketDewasa  TiketAnak  TiketPelajar  TiketRombongan  TiketWisatawanAsing

Pesanan ──memegang──▶ HargaTiket          PemesananController ──mengelola──▶ Pesanan
MainFrame ──berisi──▶ MainPanel ──memakai──▶ PemesananController
```

---

## 5. Alur Program

1. **Mulai**: `Main` membuat `PemesananController`, lalu membuka `MainFrame` (berisi `MainPanel`) di Event Dispatch Thread.
2. **Tampilan awal**: dropdown diisi dari `controller.getDaftarKategori()`. Tanggal kunjungan diisi otomatis dengan besok, dan pratinjau harga langsung tampil.
3. **Pengguna mengubah kategori atau jumlah**: `MainPanel.perbaruiPratinjau()` memanggil `tiket.hitungHarga(jumlah)`, lalu label harga, keterangan diskon, dan total diperbarui.
4. **Pengguna menekan "Pesan Tiket"**:
   1. `MainPanel` mengirim nama, tanggal, kategori, dan jumlah ke `controller.buatPesanan(...)`.
   2. Controller memvalidasi input. Jika ada yang salah, `PemesananException` dilempar dan GUI menampilkan pesan error.
   3. Jika valid, controller membuat objek `Pesanan` dengan kode otomatis (`KBH-001`, `KBH-002`, ...) dan menyimpannya.
   4. GUI menambahkan baris ke tabel, memperbarui ringkasan, menampilkan dialog sukses, lalu mengosongkan form.
5. **Pengguna menekan "Hapus Pesanan"**: baris terpilih dikonfirmasi, dihapus lewat `controller.hapusPesanan(kode)`, lalu tabel dan ringkasan diperbarui.
6. **Tombol "Reset"** mengembalikan form ke kondisi awal. **Tombol "Hitung"** memperbarui pratinjau secara manual.

### Aturan validasi

| Input | Aturan |
|---|---|
| Nama pemesan | Wajib diisi, maksimal 50 karakter |
| Tanggal kunjungan | Format `dd-MM-yyyy`, tanggal harus ada di kalender, tidak boleh sebelum hari ini |
| Jumlah tiket | 1 sampai 100 |

---

## 6. Cara Menjalankan

**Kebutuhan:** JDK 11 atau lebih baru (diuji dengan JDK 21). Tidak memerlukan library tambahan.

### Opsi A: skrip bawaan

- Linux / macOS: `./jalankan.sh`
- Windows: klik dua kali `jalankan.bat`

### Opsi B: manual lewat terminal

```bash
# dari folder proyek (TiketKebunBinatang)
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")     # Linux / macOS
java -cp out Main
```

Windows (Command Prompt):

```bat
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out Main
```

### Opsi C: lewat IDE (IntelliJ IDEA / Eclipse / NetBeans)

Buat proyek Java baru, jadikan folder `src` sebagai source folder, lalu jalankan `Main.java`.

---

## 7. Pengujian

Logika harga dan controller diuji dengan **32 pengecekan otomatis** di `test/UjiLogika.java` (tanpa library tambahan): perhitungan tiap kategori termasuk batas diskon rombongan di 9 dan 10 tiket, penolakan jumlah 0, semua aturan validasi, pembuatan kode pesanan, penghapusan, dan perhitungan ringkasan. Seluruhnya lulus.

```bash
mkdir -p out testout
javac -encoding UTF-8 -d out $(find src -name "*.java")
javac -encoding UTF-8 -cp out -d testout test/UjiLogika.java
java -cp out:testout UjiLogika          # Windows: gunakan ; sebagai ganti :
```

Tampilan GUI diperiksa lewat skenario pada laporan (pratinjau tiap kategori, validasi, pesan, hapus, reset).
