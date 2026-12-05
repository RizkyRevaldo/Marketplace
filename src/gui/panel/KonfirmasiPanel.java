package gui.panel;

import config.KoneksiDB;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import util.UserSession;

public class KonfirmasiPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnTerima, btnKomplain, btnRefresh;

    public KonfirmasiPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Judul
        JLabel lblJudul = new JLabel("Pesanan Saya (Menunggu Diterima)");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblJudul, BorderLayout.NORTH);

        // 2. Tabel
        String[] kolom = {"ID Order", "ID Penjual", "Total Harga", "Alamat", "No Resi", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Panel Tombol
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRefresh = new JButton("Refresh Data");
        btnTerima = new JButton("Barang Diterima");
        btnKomplain = new JButton("Komplain / Batalkan");
        
        panelTombol.add(btnRefresh);
        panelTombol.add(btnKomplain);
        panelTombol.add(btnTerima);
        add(panelTombol, BorderLayout.SOUTH);

        // Aksi Tombol
        btnRefresh.addActionListener(e -> loadData());
        btnTerima.addActionListener(e -> ubahStatus("SELESAI"));
        btnKomplain.addActionListener(e -> ubahStatus("BATAL"));

        // Load data pertama kali dibuka
        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0); // Bersihin tabel
        String sql = "SELECT id_order, id_penjual, total_harga, alamat, no_resi, status_pesanan " +
                     "FROM orders WHERE id_pembeli = ? AND status_pesanan = 'DIKIRIM'";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, UserSession.getIdUser());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id_order"),
                    rs.getInt("id_penjual"),
                    rs.getDouble("total_harga"),
                    rs.getString("alamat"),
                    rs.getString("no_resi"),
                    rs.getString("status_pesanan")
                };
                tableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal load data: " + e.getMessage());
        }
    }

    private void ubahStatus(String statusBaru) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan di tabel dulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idOrder = (int) tableModel.getValueAt(selectedRow, 0);
        String sql = "UPDATE orders SET status_pesanan = ? WHERE id_order = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, statusBaru);
            ps.setInt(2, idOrder);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Status pesanan berhasil diubah menjadi: " + statusBaru);
            loadData(); // Refresh tabel
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal update status: " + e.getMessage());
        }
    }
}