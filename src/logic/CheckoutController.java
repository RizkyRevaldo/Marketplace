package logic;

import config.KoneksiDB;
import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class CheckoutController {

    public static boolean prosesCheckout(
            Component parent,
            int idPembeli,
            String alamat,
            String metodePembayaran,
            boolean isPembayaranBerhasil) {
        String statusPesanan = isPembayaranBerhasil ? "MENUNGGU" : "BATAL";

        String sqlCekKeranjang = "SELECT c.id_product, c.jumlah, p.id_penjual, p.nama_produk, p.harga, p.stok "
                + "FROM carts c JOIN products p ON c.id_product = p.id_product "
                + "WHERE c.id_pembeli = ?";

        String sqlGroupPenjual = "SELECT p.id_penjual, SUM(p.harga * c.jumlah) AS total_harga "
                + "FROM carts c JOIN products p ON c.id_product = p.id_product "
                + "WHERE c.id_pembeli = ? GROUP BY p.id_penjual";

        String sqlInsertOrder = "INSERT INTO orders (id_pembeli, id_penjual, total_harga, alamat, status_pesanan, no_resi) "
                + "VALUES (?, ?, ?, ?, ?, NULL)";

        String sqlUpdateStok = "UPDATE products SET stok = stok - ? WHERE id_product = ?";
        String sqlHapusCart = "DELETE FROM carts WHERE id_pembeli = ?";

        try (Connection conn = KoneksiDB.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. Cek apakah keranjang kosong & cek ketersediaan stok
                boolean adaItem = false;
                try (PreparedStatement psCek = conn.prepareStatement(sqlCekKeranjang)) {
                    psCek.setInt(1, idPembeli);
                    try (ResultSet rs = psCek.executeQuery()) {
                        while (rs.next()) {
                            adaItem = true;
                            int jumlah = rs.getInt("jumlah");
                            int stok = rs.getInt("stok");
                            String namaProduk = rs.getString("nama_produk");

                            if (isPembayaranBerhasil && jumlah > stok) {
                                conn.rollback();
                                JOptionPane.showMessageDialog(
                                        parent,
                                        "Stok produk '" + namaProduk + "' tidak mencukupi! (Tersedia: " + stok + ")",
                                        "Stok Kurang",
                                        JOptionPane.WARNING_MESSAGE);
                                return false;
                            }
                        }
                    }
                }

                if (!adaItem) {
                    conn.rollback();
                    JOptionPane.showMessageDialog(
                            parent,
                            "Keranjang masih kosong! (ID Pembeli: " + idPembeli + ")",
                            "Peringatan",
                            JOptionPane.WARNING_MESSAGE);
                    return false;
                }

                // 2. Masukkan ke tabel orders (dikelompokkan per penjual)
                int jumlahOrderDibuat = 0;
                try (PreparedStatement psGroup = conn.prepareStatement(sqlGroupPenjual);
                        PreparedStatement psInsert = conn.prepareStatement(sqlInsertOrder)) {
                    psGroup.setInt(1, idPembeli);
                    try (ResultSet rsGroup = psGroup.executeQuery()) {
                        while (rsGroup.next()) {
                            int idPenjual = rsGroup.getInt("id_penjual");
                            double totalHarga = rsGroup.getDouble("total_harga");

                            psInsert.setInt(1, idPembeli);
                            psInsert.setInt(2, idPenjual);
                            psInsert.setDouble(3, totalHarga);
                            psInsert.setString(4, alamat + " [Metode: " + metodePembayaran + "]");
                            psInsert.setString(5, statusPesanan);
                            psInsert.executeUpdate();
                            jumlahOrderDibuat++;

                            System.out.println("[CHECKOUT] Order masuk -> id_pembeli=" + idPembeli
                                    + ", id_penjual=" + idPenjual
                                    + ", total=" + totalHarga
                                    + ", status=" + statusPesanan);
                        }
                    }
                }

                // 3. Jika pembayaran berhasil, kurangi stok produk
                if (isPembayaranBerhasil) {
                    try (PreparedStatement psCek = conn.prepareStatement(sqlCekKeranjang);
                            PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                        psCek.setInt(1, idPembeli);
                        try (ResultSet rs = psCek.executeQuery()) {
                            while (rs.next()) {
                                psStok.setInt(1, rs.getInt("jumlah"));
                                psStok.setInt(2, rs.getInt("id_product"));
                                psStok.executeUpdate();
                            }
                        }
                    }
                }

                // 4. Kosongkan keranjang pembeli
                try (PreparedStatement psHapus = conn.prepareStatement(sqlHapusCart)) {
                    psHapus.setInt(1, idPembeli);
                    psHapus.executeUpdate();
                }

                conn.commit();

                if (isPembayaranBerhasil) {
                    JOptionPane.showMessageDialog(
                            parent,
                            "Pembayaran Berhasil via " + metodePembayaran + "!\n"
                                    + "Pesanan dibuat: " + jumlahOrderDibuat + " | Status: MENUNGGU.",
                            "Transaksi Sukses",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(
                            parent,
                            "Pembayaran Gagal / Expired!\nPesanan otomatis dibatalkan (Status: BATAL).",
                            "Transaksi Gagal",
                            JOptionPane.ERROR_MESSAGE);
                }
                return true;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Error Database saat Checkout: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}