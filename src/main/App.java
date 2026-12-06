package main;

import config.KoneksiDB;
import gui.MainFrame;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        // 1. Inisialisasi Database & Tabel SQLite
        KoneksiDB.initDatabase();

        // 2. Jalankan GUI Utama
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}