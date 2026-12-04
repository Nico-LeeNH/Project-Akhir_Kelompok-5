# Aplikasi Pemesanan Tiket Kebun Binatang

Aplikasi desktop berbasis **Java Swing** untuk memesan tiket masuk kebun binatang. Pengguna memilih kategori tiket, mengisi data pemesan, melihat total harga secara langsung, lalu menyimpan pesanan ke tabel riwayat. Aplikasi memiliki **tiga halaman** yang dipilih lewat menu di bagian atas: **Pemesanan**, **Katalog Satwa**, dan **Statistik** penjualan.

Project ini dibuat untuk tugas **Aplikasi GUI Sederhana & Penerapan Konsep OOP**. Pilar OOP yang diterapkan: **Interface** (`HargaTiket`), **Abstract Class** (`Tiket` dan `Satwa`), dan **Polymorphism**, didukung **Inheritance** dan **Encapsulation**.

> **Anggota kelompok:**
>
> 1. Nico Lee Nathanael Handoko - 254107060005
> 2. Rasya Pradipa Putra - 254107060005
> 3. Rizal Maulana Hakimullah - 254107060005
> 4. Sadam Putra Al Hani - 244107060130
> 5. Silmi Camilia Aaliya Baryd - 254107060115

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
| Navigasi tiga halaman | Menu di header berpindah antara Pemesanan, Katalog Satwa, dan Statistik (CardLayout) |
| Katalog satwa | 10 satwa dari 3 kelompok (Mamalia, Burung, Reptil). Bisa dicari berdasarkan nama, nama latin, atau habitat, difilter per kelompok, dan dilihat detailnya |
| Statistik penjualan | Pesanan, tiket, pendapatan, dan porsi tiap kategori dalam tabel dan grafik batang, plus kategori terlaris |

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

Tangkapan layar aplikasi saat dijalankan. Judul jendela menampilkan `Penyimpanan: Memori`, artinya aplikasi dijalankan tanpa MySQL dan data pesanan disimpan sementara di memori.

**1. Tampilan awal halaman Pemesanan**
Form masih kosong, kategori Dewasa, harga Rp 50.000 per orang.

![Tampilan awal](screenshots/01-tampilan-awal.png)

**2. Pratinjau harga kategori Pelajar**
2 tiket Pelajar mendapat diskon 30%, total Rp 70.000.

![Pratinjau Pelajar](screenshots/02-pratinjau-pelajar.png)

**3. Pratinjau harga kategori Rombongan**
10 tiket Rombongan mendapat diskon 15%, total Rp 382.500. Pemanggilan hitung harga sama dengan kategori lain, tetapi hasilnya berbeda (polymorphism).

![Pratinjau Rombongan](screenshots/03-pratinjau-rombongan-diskon.png)

**4. Validasi input**
Klik Pesan Tiket dengan nama kosong, muncul pesan "Nama pemesan wajib diisi."

![Error nama kosong](screenshots/04-error-nama-kosong.png)

**5. Riwayat pesanan dan ringkasan**
Tiga pesanan masuk ke tabel: 3 pesanan, 15 tiket, total pendapatan Rp 602.500.

![Riwayat dan ringkasan](screenshots/05-riwayat-dan-ringkasan.png)

**6. Konfirmasi hapus**
Dialog konfirmasi muncul sebelum pesanan KBH-001 dihapus.

![Konfirmasi hapus](screenshots/06-konfirmasi-hapus.png)

**7. Katalog Satwa**
Elang Jawa dipilih, ciri kelompok dan jadwal makan tampil sesuai kelompoknya (Burung).

![Katalog satwa](screenshots/07-katalog-detail.png)

**8. Statistik penjualan**
Pendapatan per kategori dalam tabel dan grafik, kategori terlaris Rombongan, total Rp 602.500.

![Statistik](screenshots/08-statistik-terisi.png)

---

## 3. Struktur Proyek

```
Project-Akhir_Kelompok-5/
├── .github/workflows/build.yml           Cek kompilasi + pengujian otomatis (GitHub Actions)
├── .vscode/settings.json                 Pengaturan VS Code (source path, folder bin, lib)
├── bin/                                  Hasil kompilasi (dibuat otomatis)
├── config/database.properties            Pengaturan koneksi MySQL (host, user, password)
├── database/schema.sql                   Skema tabel MySQL (dokumentasi / pembuatan manual)
├── lib/                                  Driver JDBC MySQL (mysql-connector-j-*.jar)
├── src/
│   ├── main/java/
│   │   ├── backend/                      Semua yang ada "di belakang layar" (tanpa GUI)
│   │   │   ├── database/                 Penyimpanan data
│   │   │   │   ├── KoneksiDB.java                  koneksi MySQL + membuat database/tabel otomatis
│   │   │   │   ├── PesananRepository.java          INTERFACE penyimpanan pesanan
│   │   │   │   ├── PesananDatabaseRepository.java  implementasi MySQL (JDBC, PreparedStatement)
│   │   │   │   ├── PesananMemoriRepository.java    implementasi memori (cadangan tanpa database)
│   │   │   │   └── PenyimpananException.java       galat baca/tulis penyimpanan
│   │   │   ├── model/                    Data dan aturan (inti OOP)
│   │   │   │   ├── HargaTiket.java       INTERFACE
│   │   │   │   ├── Tiket.java            ABSTRACT CLASS (tiket)
│   │   │   │   ├── TiketDewasa / TiketAnak / TiketPelajar / TiketRombongan / TiketWisatawanAsing   subclass
│   │   │   │   ├── Pesanan.java          data satu transaksi
│   │   │   │   ├── RingkasanKategori.java  data statistik satu kategori
│   │   │   │   ├── Satwa.java            ABSTRACT CLASS (satwa)
│   │   │   │   └── Mamalia / Burung / Reptil   subclass Satwa
│   │   │   ├── controller/               Logika bisnis
│   │   │   │   ├── PemesananController.java  validasi, simpan lewat repository, ringkasan, statistik
│   │   │   │   ├── PemesananException.java   exception untuk input tidak valid
│   │   │   │   └── KatalogController.java    daftar satwa, pencarian, filter
│   │   │   └── util/
│   │   │       └── FormatUtil.java       Format rupiah
│   │   └── frontend/                     Tampilan (Swing)
│   │       ├── Main.java                 Titik masuk: sambung database, lalu buka jendela
│   │       ├── MainFrame.java            Jendela aplikasi (pembungkus)
│   │       ├── MainPanel.java            Header, menu navigasi, dan CardLayout
│   │       ├── page/                     Halaman
│   │       │   ├── PanelPemesanan.java   Halaman 1: form, tabel riwayat
│   │       │   ├── PanelKatalog.java     Halaman 2: katalog satwa
│   │       │   └── PanelStatistik.java   Halaman 3: statistik penjualan
│   │       ├── component/                Komponen tampilan yang dipakai ulang
│   │       │   ├── RoundButton / RoundedPanel / InputField
│   │       │   ├── GrafikBatang.java     Grafik batang (Graphics2D)
│   │       │   ├── TabelRenderer.java    Gaya sel tabel
│   │       │   ├── DialogModern.java     Dialog pesan dan konfirmasi
│   │       │   └── KomponenModern.java   Combo box, spinner, scrollbar bergaya modern
│   │       └── theme/
│   │           └── Tema.java             Warna, font, kartu bersama
│   └── test/java/UjiLogika.java          Pengujian otomatis logika
├── screenshots/                          Tangkapan layar aplikasi
├── laporan/                              Laporan project (Word)
├── jalankan.sh / jalankan.bat            Skrip kompilasi + menjalankan
└── README.md
```

Alur data: `frontend (page)` → `backend/controller` → `backend/database (repository)` → MySQL.
Controller hanya mengenal interface `PesananRepository`, jadi penyimpanan bisa diganti tanpa mengubah logika.

- **backend/model**: menyimpan data dan aturan harga. Tidak tahu apa pun tentang GUI maupun database.
- **backend/controller**: menerima input dari GUI, memvalidasi, lalu memanggil model dan repository.
- **backend/database**: membaca dan menulis pesanan ke MySQL lewat JDBC.
- **frontend**: hanya mengurus tampilan dan menangkap klik pengguna.

### Database MySQL

1. Pasang MySQL dan jalankan servernya.
2. Letakkan `mysql-connector-j-8.2.0.jar` (atau versi lain) di folder `lib/`.
3. Sesuaikan `config/database.properties` (host, port, user, password).
4. Jalankan aplikasi. Database `kebun_binatang` dan tabel `pesanan` dibuat otomatis (skemanya ada di `database/schema.sql`).

Pesanan yang sudah dibuat akan dimuat kembali saat aplikasi dibuka lagi, dan kode pesanan melanjutkan nomor terakhir.
Jika MySQL belum menyala atau driver belum ada, aplikasi tetap berjalan dengan penyimpanan sementara di memori
dan menampilkan peringatan. Judul jendela menunjukkan penyimpanan yang sedang dipakai.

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
2. **Pratinjau harga** di `PanelPemesanan.perbaruiPratinjau()`:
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

### 4.6 Abstract Class `Satwa` dan Polymorphism pada Katalog Satwa

`Satwa` adalah abstract class kedua. Data yang sama untuk semua satwa (nama, nama latin, asal, habitat, makanan, status konservasi) ditulis sekali, sedangkan tiga hal yang berbeda tiap kelompok dibiarkan abstrak:

```java
public abstract class Satwa {
    public abstract String getKelompok();
    public abstract String getCiriKelompok();
    public abstract String getJadwalMakan();
}
```

`Mamalia`, `Burung`, dan `Reptil` mewarisi `Satwa` dan mengisi ketiga method itu. `KatalogController` menyimpan semua satwa sebagai `List<Satwa>`. Pada `PanelKatalog.tampilkanDetail()`, kode yang sama menampilkan detail semua satwa, tetapi ciri kelompok dan jadwal makannya berbeda sesuai objek yang dipilih (polymorphism):

```java
Satwa s = tampil.get(baris);
lblCiri.setText(html(s.getCiriKelompok()));
lblJadwal.setText(html(s.getJadwalMakan()));
```

| Satwa | `getKelompok()` | `getJadwalMakan()` |
|---|---|---|
| Gajah Sumatera (`Mamalia`) | Mamalia | 2 kali sehari (pagi dan sore). |
| Elang Jawa (`Burung`) | Burung | 1 kali sehari (pagi hari). |
| Komodo (`Reptil`) | Reptil | Beberapa kali dalam seminggu. |

> Data satwa dan jadwal makan hanyalah contoh untuk keperluan tugas.

### 4.7 Statistik penjualan

`PemesananController.getRingkasanPerKategori()` menghitung pesanan, tiket, dan pendapatan tiap kategori dan mengembalikan daftar `RingkasanKategori` (immutable). `PanelStatistik` menampilkannya dalam tabel, sedangkan `GrafikBatang` menggambar grafik batang sendiri dengan `Graphics2D`. Data dibaca ulang setiap kali halaman dibuka.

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
MainFrame ──berisi──▶ MainPanel ──berisi──▶ PanelPemesanan ──memakai──▶ PemesananController
```

### Diagram kelas (katalog satwa)

```
                <<abstract>> Satwa  ◀──mengelola── KatalogController
                      ▲
                      │ extends
        ┌─────────────┼─────────────┐
     Mamalia        Burung        Reptil
```

---

## 5. Alur Program

1. **Mulai**: `Main` membuat `PemesananController`, lalu membuka `MainFrame` (berisi `MainPanel`) di Event Dispatch Thread.
2. **Tampilan awal**: dropdown diisi dari `controller.getDaftarKategori()`. Tanggal kunjungan diisi otomatis dengan besok, dan pratinjau harga langsung tampil.
3. **Pengguna mengubah kategori atau jumlah**: `PanelPemesanan.perbaruiPratinjau()` memanggil `tiket.hitungHarga(jumlah)`, lalu label harga, keterangan diskon, dan total diperbarui.
4. **Pengguna menekan "Pesan Tiket"**:
   1. `PanelPemesanan` mengirim nama, tanggal, kategori, dan jumlah ke `controller.buatPesanan(...)`.
   2. Controller memvalidasi input. Jika ada yang salah, `PemesananException` dilempar dan GUI menampilkan pesan error.
   3. Jika valid, controller membuat objek `Pesanan` dengan kode otomatis (`KBH-001`, `KBH-002`, ...) dan menyimpannya.
   4. GUI menambahkan baris ke tabel, memperbarui ringkasan, menampilkan dialog sukses, lalu mengosongkan form.
5. **Pengguna menekan "Hapus Pesanan"**: baris terpilih dikonfirmasi, dihapus lewat `controller.hapusPesanan(kode)`, lalu tabel dan ringkasan diperbarui.
6. **Tombol "Reset"** mengembalikan form ke kondisi awal. **Tombol "Hitung"** memperbarui pratinjau secara manual.

7. **Berpindah halaman**: tombol menu di header (`MainPanel`) menampilkan halaman yang dipilih lewat `CardLayout`. Halaman Statistik membaca ulang data dari controller setiap kali dibuka.
8. **Katalog Satwa**: mengetik di kolom cari atau mengganti filter kelompok memanggil `KatalogController.cari(...)`, tabel diisi ulang, lalu detail baris terpilih ditampilkan.

### Aturan validasi

| Input | Aturan |
|---|---|
| Nama pemesan | Wajib diisi, maksimal 50 karakter |
| Tanggal kunjungan | Format `dd-MM-yyyy`, tanggal harus ada di kalender, tidak boleh sebelum hari ini |
| Jumlah tiket | 1 sampai 100 |

---

## 6. Cara Menjalankan

**Kebutuhan:** JDK 11 atau lebih baru (diuji dengan JDK 21). Library tambahan tidak wajib. Untuk menyimpan data ke MySQL, letakkan driver JDBC (`mysql-connector-j-*.jar`) di folder `lib/`. Tanpa driver, aplikasi tetap berjalan dengan penyimpanan sementara di memori (data hilang saat aplikasi ditutup).

### Opsi A: skrip bawaan

- Linux / macOS: `./jalankan.sh`
- Windows: klik dua kali `jalankan.bat`

### Opsi B: manual lewat terminal

```bash
# dari folder proyek (Project-Akhir_Kelompok-5)
mkdir bin
javac -encoding UTF-8 -cp "lib/*" -d bin $(find src/main/java -name "*.java")     # Linux / macOS
java -cp "bin:lib/*" frontend.Main
```

Windows (Command Prompt):

```bat
mkdir bin
dir /s /b src\main\java\*.java > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d bin @sources.txt
java -cp "bin;lib/*" frontend.Main
```

### Opsi C: lewat IDE (IntelliJ IDEA / Eclipse / NetBeans)

Buat proyek Java baru, jadikan `src/main/java` sebagai source folder (dan `src/test/java` sebagai test folder), lalu jalankan `frontend.Main`.

---

## 7. Pengujian

Logika program diuji dengan **60 pengecekan otomatis** di `src/test/java/UjiLogika.java` (tanpa library tambahan): perhitungan tiap kategori termasuk batas diskon rombongan di 9 dan 10 tiket, semua aturan validasi, pembuatan kode pesanan, penghapusan, ringkasan, statistik per kategori, kategori terlaris, pencarian dan filter katalog satwa, polymorphism pada `Satwa`, serta lapisan penyimpanan (data lama dimuat dan nomor kode dilanjutkan). Seluruhnya lulus.

```bash
mkdir -p bin testbin
javac -encoding UTF-8 -d bin $(find src/main/java -name "*.java")
javac -encoding UTF-8 -cp bin -d testbin src/test/java/UjiLogika.java
java -cp bin:testbin UjiLogika          # Windows: gunakan ; sebagai ganti :
```

Tampilan GUI diperiksa lewat skenario pada laporan (pratinjau tiap kategori, validasi, pesan, hapus, reset, katalog satwa, dan statistik).
