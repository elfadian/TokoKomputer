package tokokomputer;

import tokokomputer.view.LoginForm;

import javax.swing.*;

/**
 * Titik masuk (entry point) aplikasi Toko Komputer.
 */
public class Main {
    public static void main(String[] args) {
        // Gunakan tampilan bawaan sistem operasi (opsional, mempercantik UI)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // jika gagal, gunakan tampilan default Swing
        }

        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
