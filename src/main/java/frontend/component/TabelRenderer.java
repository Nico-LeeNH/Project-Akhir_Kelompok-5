package frontend.component;

import frontend.theme.Tema;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.awt.Font;

/**
 * Renderer sel tabel: header bersih (teks abu tebal dengan garis bawah tipis), baris putih
 * yang menyala halus saat kursor lewat, dan teks diberi jarak lega.
 */
public class TabelRenderer extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    private final boolean header;
    private final int kolomKananMulai;

    /**
     * @param header          true jika dipakai untuk header tabel
     * @param kolomKananMulai pada header, kolom dengan indeks ini ke atas rata kanan
     */
    public TabelRenderer(boolean header, int kolomKananMulai) {
        this.header = header;
        this.kolomKananMulai = kolomKananMulai;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                   boolean focus, int row, int column) {
        super.getTableCellRendererComponent(table, value, selected, false, row, column);
        if (header) {
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)));
            setBackground(Tema.PUTIH);
            setForeground(Tema.TEKS_ABU);
            setFont(Tema.font(Font.BOLD, 12));
            setHorizontalAlignment(column >= kolomKananMulai ? SwingConstants.RIGHT : SwingConstants.LEFT);
        } else {
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
            if (selected) {
                setForeground(Tema.HIJAU_TUA);
            } else {
                Object h = table.getClientProperty("hoverRow");
                boolean disorot = h instanceof Integer && (Integer) h == row;
                setBackground(disorot ? Tema.campur(Tema.HIJAU_MUDA, Tema.PUTIH, 0.5f) : Tema.PUTIH);
                setForeground(Tema.TEKS);
            }
        }
        return this;
    }
}
