package main;

import config.KoneksiDB;
import javax.swing.SwingUtilities;

public class MainApp {
    public static void main(String[] args) {
        // 1. Inisialisasi Database SQLite (Bikin file & tabel otomatis)
        KoneksiDB.initDatabase();

        // 2. Jalankan GUI
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}