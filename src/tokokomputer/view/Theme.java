package tokokomputer.view;

import javax.swing.*;
import java.awt.*;

/**
 * Kumpulan konstanta warna/font + helper pembuat komponen,
 * supaya tampilan seluruh aplikasi konsisten (tema gelap profesional).
 */
public final class Theme {

    private Theme() {
    }

    // ---- Palet warna ----
    public static final Color BG_DARK      = new Color(24, 26, 38);   // background jendela
    public static final Color PANEL_DARK   = new Color(33, 36, 51);   // panel/card gelap
    public static final Color PANEL_DARKER = new Color(27, 29, 43);   // panel sedikit lebih gelap (header)
    public static final Color ACCENT       = new Color(59, 130, 246); // biru utama
    public static final Color ACCENT_HOVER = new Color(37, 99, 235);  // biru hover
    public static final Color SUCCESS      = new Color(34, 197, 94);
    public static final Color SUCCESS_HOVER= new Color(22, 163, 74);
    public static final Color DANGER       = new Color(239, 68, 68);
    public static final Color DANGER_HOVER = new Color(220, 38, 38);
    public static final Color NEUTRAL      = new Color(75, 81, 102);
    public static final Color NEUTRAL_HOVER= new Color(92, 99, 122);
    public static final Color TEXT_LIGHT   = new Color(229, 231, 235);
    public static final Color TEXT_MUTED   = new Color(156, 163, 175);
    public static final Color FIELD_BG     = Color.WHITE;
    public static final Color FIELD_TEXT   = new Color(17, 24, 39);

    // ---- Font ----
    public static final Font FONT_BRAND  = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_TITLE  = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_LABEL  = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_FIELD  = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BUTTON = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TABLE_HEADER = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TABLE_CELL   = new Font("SansSerif", Font.PLAIN, 13);

    /** Membuat tombol gepeng (flat) dengan efek hover sederhana. */
    public static JButton button(String text, Color bg, Color bgHover) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(bgHover);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    /** Label berwarna terang untuk dipakai di atas panel gelap. */
    public static JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_LIGHT);
        return lbl;
    }

    /** Text field dengan styling standar (background putih, sudut rapi). */
    public static JTextField textField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(FONT_FIELD);
        tf.setBackground(FIELD_BG);
        tf.setForeground(FIELD_TEXT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NEUTRAL, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        return tf;
    }

    /** Panel gelap dengan judul (mirip "card" pada referensi). */
    public static JPanel titledDarkPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(PANEL_DARK);
        javax.swing.border.TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT, 1), title);
        border.setTitleFont(FONT_TITLE);
        border.setTitleColor(ACCENT);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 8, 8, 8), border));
        return panel;
    }
}
