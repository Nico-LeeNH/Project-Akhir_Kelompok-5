package view;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/** Renderer sel tabel: baris belang halus, teks diberi jarak, dan header berwarna hijau muda. */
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
        setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        if (header) {
            setBackground(Tema.HIJAU_MUDA);
            setForeground(Tema.HIJAU_TUA);
            setFont(Tema.font(Font.BOLD, 13));
            setHorizontalAlignment(column >= kolomKananMulai ? SwingConstants.RIGHT : SwingConstants.LEFT);
        } else if (!selected) {
            setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xF8FAF6));
            setForeground(Color.BLACK);
        }
        return this;
    }
}
