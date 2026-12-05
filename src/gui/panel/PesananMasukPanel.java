package gui.panel;

import config.KoneksiDB;
import gui.dialog.InputResiDialog;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import gui.MainFrame;
import util.UserSession;

public class PesananMasukPanel extends JPanel {
    private JTable tablePesanan;
    private DefaultTableModel tableModel;
    private Frame parentFrame;

    public PesananMasukPanel(MainFrame mainFrame) {
        this.parentFrame = (Frame) SwingUtilities.getWindowAncestor(mainFrame);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        // Header
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("Pesanan Masuk (Status: MENUNGGU)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JButton btnKembali = new JButton("Kembali");
        btnKembali.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnKembali.addActionListener(e -> mainFrame.tampilkanPanel(new DashboardPenjualPanel(mainFrame)));

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(btnKembali, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Tabel Pesanan
        String[] columns = {"ID Order", "ID Pembeli", "Alamat", "Total Harga", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablePesanan = new JTable(tableModel);
        tablePesanan.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablePesanan.setRowHeight(25);
        add(new JScrollPane(tablePesanan), BorderLayout.CENTER);

        // Tombol Aksi
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomPanel.setBackground(Color.WHITE);
        Font fontPlain = new Font("Segoe UI", Font.PLAIN, 14);

        JButton btnRefresh = new JButton("Refresh");
        JButton btnTolak = new JButton("Tolak");
        JButton btnKirim = new JButton("Kemas & Kirim");

        btnRefresh.setFont(fontPlain);
        btnTolak.setFont(fontPlain);
        btnKirim.setFont(fontPlain);

        btnRefresh.addActionListener(e -> loadDataPesanan());
        btnTolak.addActionListener(e -> tolakPesanan());
        btnKirim.addActionListener(e -> kemasDanKirim());

        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnTolak);
        bottomPanel.add(btnKirim);
        add(bottomPanel, BorderLayout.SOUTH);

        loadDataPesanan();
    }

    public void loadDataPesanan() {
        tableModel.setRowCount(0);
        String sql = "SELECT id_order, id_pembeli, alamat, total_harga, status_pesanan FROM orders WHERE id_penjual = ? AND status_pesanan = 'MENUNGGU'";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getIdUser());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_order"),
                    rs.getInt("id_pembeli"),
                    rs.getString("alamat"),
                    rs.getDouble("total_harga"),
                    rs.getString("status_pesanan")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pesanan masuk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tolakPesanan() {
        int row = tablePesanan.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang ingin ditolak!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idOrder = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Tolak pesanan #" + idOrder + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "UPDATE orders SET status_pesanan = 'BATAL' WHERE id_order = ? AND id_penjual = ?";
            try (Connection conn = KoneksiDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idOrder);
                ps.setInt(2, UserSession.getIdUser());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Pesanan berhasil ditolak (Status: BATAL).");
                loadDataPesanan();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal menolak pesanan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void kemasDanKirim() {
        int row = tablePesanan.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan yang akan dikirim!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idOrder = Integer.parseInt(tableModel.getValueAt(row, 0).toString());

        Window win = SwingUtilities.getWindowAncestor(this);
        Frame owner = (win instanceof Frame) ? (Frame) win : parentFrame;
        InputResiDialog dialog = new InputResiDialog(owner);
        dialog.setVisible(true);
        String resi = dialog.getNomorResi();

        if (resi != null && !resi.isEmpty()) {
            String sql = "UPDATE orders SET status_pesanan = 'DIKIRIM', no_resi = ? WHERE id_order = ? AND id_penjual = ?";
            try (Connection conn = KoneksiDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, resi);
                ps.setInt(2, idOrder);
                ps.setInt(3, UserSession.getIdUser());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Pesanan dikirim! No. Resi: " + resi);
                loadDataPesanan();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal memproses pengiriman: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}