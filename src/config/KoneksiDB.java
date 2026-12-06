package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

public class KoneksiDB {
    private static final String URL = "jdbc:sqlite:marketplace.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // 1. Pembuatan 5 Tabel Utama
            stmt.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "id_user INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "username TEXT UNIQUE NOT NULL, "
                    + "password TEXT NOT NULL, "
                    + "nama_lengkap TEXT NOT NULL, "
                    + "role TEXT NOT NULL);");

            stmt.execute("CREATE TABLE IF NOT EXISTS products ("
                    + "id_product INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "id_penjual INTEGER NOT NULL, "
                    + "nama_produk TEXT NOT NULL, "
                    + "harga REAL NOT NULL, "
                    + "stok INTEGER NOT NULL, "
                    + "FOREIGN KEY(id_penjual) REFERENCES users(id_user) ON DELETE CASCADE);");

            stmt.execute("CREATE TABLE IF NOT EXISTS carts ("
                    + "id_cart INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "id_pembeli INTEGER NOT NULL, "
                    + "id_product INTEGER NOT NULL, "
                    + "jumlah INTEGER NOT NULL, "
                    + "FOREIGN KEY(id_pembeli) REFERENCES users(id_user) ON DELETE CASCADE, "
                    + "FOREIGN KEY(id_product) REFERENCES products(id_product) ON DELETE CASCADE);");

            stmt.execute("CREATE TABLE IF NOT EXISTS orders ("
                    + "id_order INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "id_pembeli INTEGER NOT NULL, "
                    + "id_penjual INTEGER NOT NULL, "
                    + "total_harga REAL NOT NULL, "
                    + "alamat TEXT NOT NULL, "
                    + "status_pesanan TEXT NOT NULL, "
                    + "no_resi TEXT, "
                    + "FOREIGN KEY(id_pembeli) REFERENCES users(id_user), "
                    + "FOREIGN KEY(id_penjual) REFERENCES users(id_user));");

            stmt.execute("CREATE TABLE IF NOT EXISTS reviews ("
                    + "id_review INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "id_order INTEGER NOT NULL, "
                    + "rating INTEGER NOT NULL, "
                    + "komentar TEXT, "
                    + "FOREIGN KEY(id_order) REFERENCES orders(id_order) ON DELETE CASCADE);");

            // 2. Pengisian Data Dummy Awal (Aman dengan try-with-resources)
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.executeUpdate("INSERT INTO users (username, password, nama_lengkap, role) VALUES "
                            + "('budi', '12345', 'Budi Santoso', 'pembeli'), "
                            + "('siti', '12345', 'Siti Aminah', 'pembeli'), "
                            + "('tokojaya', '12345', 'Toko Jaya', 'penjual');");

                    stmt.executeUpdate("INSERT INTO products (id_penjual, nama_produk, harga, stok) VALUES "
                            + "(3, 'Keyboard Mechanical', 500000, 10), "
                            + "(3, 'Mouse Gaming', 250000, 20), "
                            + "(3, 'Headset RGB', 350000, 15);");

                    System.out.println("Dummy data berhasil dimasukkan!");
                }
            }
            System.out.println("Database SQLite siap!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal Init DB: " + e.getMessage());
        }
    }
}