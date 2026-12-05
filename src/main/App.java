package main;

import config.KoneksiDB;
import gui.MainFrame; // Import dari package gui
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        // 1. Inisialisasi Database SQLite
        KoneksiDB.initDatabase();

        // 2. Jalankan GUI
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}