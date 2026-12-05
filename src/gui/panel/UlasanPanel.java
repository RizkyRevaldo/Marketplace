package gui.panel;

import config.KoneksiDB;
import util.UserSession;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UlasanPanel extends JPanel {
    private JComboBox<String> cbPesanan;
    private JComboBox<Integer> cbRating;
    private JTextArea txtKomentar;
    private JButton btnKirim;

    public UlasanPanel() {
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Judul
        JLabel lblJudul = new JLabel("Beri Ulasan & Rating");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(lblJudul, gbc);

        // Pilih Pesanan
        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        add(new JLabel("Pilih Pesanan:"), gbc);
        gbc.gridx = 1;
        cbPesanan = new JComboBox<>();
        add(cbPesanan, gbc);

        // Pilih Rating
        gbc.gridy = 2; gbc.gridx = 0;
        add(new JLabel("Rating (Bintang):"), gbc);
        gbc.gridx = 1;
        Integer[] bintang = {5, 4, 3, 2, 1};
        cbRating = new JComboBox<>(bintang);
        add(cbRating, gbc);

        // Komentar
        gbc.gridy = 3; gbc.gridx = 0;
        add(new JLabel("Komentar:"), gbc);
        gbc.gridx = 1;
        txtKomentar = new JTextArea(5, 20);
        txtKomentar.setLineWrap(true);
        add(new JScrollPane(txtKomentar), gbc);

        // Tombol Kirim
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        btnKirim = new JButton("Kirim Ulasan");
        add(btnKirim, gbc);

        // Aksi
        btnKirim.addActionListener(e -> simpanUlasan());
        
        loadPesananSelesai();
    }

    private void loadPesananSelesai() {
        cbPesanan.removeAllItems();
        cbPesanan.addItem("-- Pilih ID Pesanan --");
        
        String sql = "SELECT id_order FROM orders WHERE id_pembeli = ? AND status_pesanan = 'SELESAI'";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, UserSession.getIdUser());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                cbPesanan.addItem("Order ID: " + rs.getInt("id_order"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load pesanan: " + e.getMessage());
        }
    }

    private void simpanUlasan() {
        if (cbPesanan.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan dulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ambil ID dari string "Order ID: 5" -> jadikan angka 5
        String selectedItem = cbPesanan.getSelectedItem().toString();
        int idOrder = Integer.parseInt(selectedItem.replaceAll("[^0-9]", ""));
        
        int rating = (int) cbRating.getSelectedItem();
        String komentar = txtKomentar.getText();

        String sql = "INSERT INTO reviews (id_order, rating, komentar) VALUES (?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, idOrder);
            ps.setInt(2, rating);
            ps.setString(3, komentar);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Ulasan berhasil dikirim!");
            txtKomentar.setText(""); // Reset form
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal kirim ulasan: " + e.getMessage());
        }
    }
}