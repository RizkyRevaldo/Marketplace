package main;

import config.KoneksiDB;
import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        // Tes koneksi database dulu di background
        KoneksiDB.getConnection();

        // Jalankan GUI utama
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}