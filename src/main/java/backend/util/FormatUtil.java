package backend.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 * Kumpulan fungsi bantu untuk memformat tampilan data.
 * Kelas ini hanya berisi method static sehingga tidak perlu (dan tidak boleh) di-instansiasi.
 */
public final class FormatUtil {

    private FormatUtil() {
        // Mencegah pembuatan objek dari utility class.
    }

    /**
     * Mengubah angka menjadi format rupiah, contoh: 1250000 menjadi "Rp 1.250.000".
     *
     * @param nilai nominal dalam rupiah
     * @return teks berformat rupiah
     */
    public static String rupiah(int nilai) {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols();
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        return "Rp " + new DecimalFormat("#,##0", simbol).format(nilai);
    }
}