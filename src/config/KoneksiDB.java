package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class KoneksiDB {
    private static Connection koneksi;

    public static Connection getConnection() {
        if (koneksi == null) {
            try {
                String url = "jdbc:mysql://localhost:3306/marketplace";
                String user = "dev_market";
                String pass = "12345";

                koneksi = DriverManager.getConnection(url, user, pass);
                System.out.println("Koneksi ke marketplace berhasil!");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Gagal Koneksi Database: " + e.getMessage());
            }
        }
        return koneksi;
    }
}