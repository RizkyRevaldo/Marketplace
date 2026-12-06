package gui.panel;

import config.KoneksiDB;
import gui.dialog.CheckoutDialog;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import util.UserSession;

public class CartPanel extends JPanel {
    private JTable tableCart;
    private DefaultTableModel tableModel;
    private JLabel lblTotalHarga;
    private double totalBelanja = 0;

    public CartPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);

        JLabel lblJudul = new JLabel("Keranjang Belanja Anda");
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(lblJudul, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh Keranjang");
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnRefresh.addActionListener(e -> loadCartData());
        topPanel.add(btnRefresh, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // Tabel Keranjang
        String[] kolom = {"ID Cart", "Nama Produk", "Harga Satuan", "Jumlah", "Subtotal"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableCart = new JTable(tableModel);
        tableCart.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tableCart.setRowHeight(28);
        tableCart.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        // Sembunyikan kolom ID Cart
        tableCart.getColumnModel().getColumn(0).setMinWidth(0);
        tableCart.getColumnModel().getColumn(0).setMaxWidth(0);
        tableCart.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(tableCart);
        add(scrollPane, BorderLayout.CENTER);

        // Panel Bawah (Total & Tombol Aksi)
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(245, 246, 250));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblTotalHarga = new JLabel("Total Harga: Rp 0");
        lblTotalHarga.setFont(new Font("Segoe UI", Font.BOLD, 18));
        bottomPanel.add(lblTotalHarga, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JButton btnHapus = new JButton("Hapus Item");
        btnHapus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnHapus.setBackground(new Color(231, 76, 60));
        btnHapus.setForeground(Color.WHITE);

        JButton btnCheckout = new JButton("Checkout");
        btnCheckout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCheckout.setBackground(new Color(39, 174, 96));
        btnCheckout.setForeground(Color.WHITE);

        btnHapus.addActionListener(e -> hapusItemTerpilih());
        btnCheckout.addActionListener(e -> bukaDialogCheckout());

        actionPanel.add(btnHapus);
        actionPanel.add(btnCheckout);
        bottomPanel.add(actionPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Muat data awal
        loadCartData();
    }

    public void loadCartData() {
        tableModel.setRowCount(0);
        totalBelanja = 0;

        int idPembeli = UserSession.getIdUser();
        if (idPembeli == -1) {
            lblTotalHarga.setText("Total Harga: Rp 0 (Silakan Login Terlebih Dahulu)");
            return;
        }

        String sql = "SELECT c.id_cart, p.nama_produk, p.harga, c.jumlah, (p.harga * c.jumlah) AS subtotal " +
                     "FROM carts c JOIN products p ON c.id_product = p.id_product " +
                     "WHERE c.id_pembeli = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPembeli);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idCart = rs.getInt("id_cart");
                    String namaProduk = rs.getString("nama_produk");
                    double harga = rs.getDouble("harga");
                    int jumlah = rs.getInt("jumlah");
                    double subtotal = rs.getDouble("subtotal");

                    totalBelanja += subtotal;

                    Object[] row = {
                        idCart,
                        namaProduk,
                        String.format("Rp %,.0f", harga),
                        jumlah,
                        String.format("Rp %,.0f", subtotal)
                    };
                    tableModel.addRow(row);
                }
            }
            lblTotalHarga.setText(String.format("Total Harga: Rp %,.0f", totalBelanja));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat keranjang: " + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusItemTerpilih() {
        int selectedRow = tableCart.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang ingin dihapus!",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idCart = (int) tableModel.getValueAt(selectedRow, 0);
        String namaProduk = (String) tableModel.getValueAt(selectedRow, 1);

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus '" + namaProduk + "' dari keranjang?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM carts WHERE id_cart = ?";
            try (Connection conn = KoneksiDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idCart);
                ps.executeUpdate();
                loadCartData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus item: " + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void bukaDialogCheckout() {
        if (!UserSession.isLoggedIn()) {
            JOptionPane.showMessageDialog(this, "Login terlebih dahulu!",
                    "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang Anda masih kosong.",
                    "Keranjang Kosong", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        CheckoutDialog dialog = new CheckoutDialog(parentFrame, UserSession.getIdUser(), totalBelanja, this::loadCartData);
        dialog.setVisible(true);
    }
}