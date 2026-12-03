package backend.database;

import backend.model.HargaTiket;
import backend.model.Pesanan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Menyimpan pesanan di tabel {@code pesanan} pada MySQL lewat JDBC (selalu memakai PreparedStatement). */
public class PesananDatabaseRepository implements PesananRepository {

    private final KoneksiDB koneksi;

    public PesananDatabaseRepository(KoneksiDB koneksi) {
        this.koneksi = koneksi;
    }

    @Override
    public void simpan(Pesanan p) {
        String sql = "INSERT INTO pesanan (kode, nama_pemesan, tanggal_kunjungan, kategori, jumlah, total) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = koneksi.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNamaPemesan());
            ps.setDate(3, Date.valueOf(p.getTanggalKunjungan()));
            ps.setString(4, p.getTiket().getNamaKategori());
            ps.setInt(5, p.getJumlah());
            ps.setInt(6, p.getTotal());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menyimpan pesanan ke database.", e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        try (Connection c = koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pesanan WHERE kode = ?")) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal menghapus pesanan dari database.", e);
        }
    }

    @Override
    public List<Pesanan> semua(List<HargaTiket> daftarKategori) {
        List<Pesanan> hasil = new ArrayList<>();
        String sql = "SELECT kode, nama_pemesan, tanggal_kunjungan, kategori, jumlah FROM pesanan "
                + "ORDER BY dibuat_pada, kode";
        try (Connection c = koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                HargaTiket tiket = cariKategori(daftarKategori, rs.getString("kategori"));
                if (tiket == null) {
                    continue; // kategori tidak dikenal lagi: baris dilewati
                }
                hasil.add(new Pesanan(rs.getString("kode"), rs.getString("nama_pemesan"),
                        rs.getDate("tanggal_kunjungan").toLocalDate(), tiket, rs.getInt("jumlah")));
            }
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal membaca pesanan dari database.", e);
        }
        return hasil;
    }

    @Override
    public int nomorTerakhir() {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(kode, 5) AS UNSIGNED)), 0) FROM pesanan";
        try (Connection c = koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new PenyimpananException("Gagal membaca nomor pesanan terakhir.", e);
        }
    }

    @Override
    public String getNama() {
        return "MySQL";
    }

    private static HargaTiket cariKategori(List<HargaTiket> daftar, String nama) {
        for (HargaTiket t : daftar) {
            if (t.getNamaKategori().equals(nama)) {
                return t;
            }
        }
        return null;
    }
}
