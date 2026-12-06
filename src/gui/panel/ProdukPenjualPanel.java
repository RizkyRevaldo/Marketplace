package gui.panel;

import config.KoneksiDB;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import gui.MainFrame;
import util.UserSession;

public class ProdukPenjualPanel extends JPanel {
    private JTable tableProduk;
    private DefaultTableModel tableModel;
    private JTextField txtNamaProduk, txtHarga, txtStok;
    private int selectedProductId = -1;

    public ProdukPenjualPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        // Header & Tombol Kembali
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("Kelola Produk Penjual");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JButton btnKembali = new JButton("Kembali");
        btnKembali.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnKembali.addActionListener(e -> mainFrame.tampilkanPanel(new DashboardPenjualPanel(mainFrame)));

        topPanel.add(lblTitle, BorderLayout.WEST);
        topPanel.add(btnKembali, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Tabel Produk
        String[] columns = {"ID Produk", "Nama Produk", "Harga", "Stok"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableProduk = new JTable(tableModel);
        tableProduk.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tableProduk.setRowHeight(25);
        add(new JScrollPane(tableProduk), BorderLayout.CENTER);

        // Form Input CRUD
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(Color.WHITE);
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        Font fontPlain = new Font("Segoe UI", Font.PLAIN, 14);

        txtNamaProduk = new JTextField();
        txtHarga = new JTextField();
        txtStok = new JTextField();
        txtNamaProduk.setFont(fontPlain);
        txtHarga.setFont(fontPlain);
        txtStok.setFont(fontPlain);

        JLabel lblNama = new JLabel("Nama Produk:");
        JLabel lblHarga = new JLabel("Harga (Rp):");
        JLabel lblStok = new JLabel("Stok:");
        lblNama.setFont(fontPlain);
        lblHarga.setFont(fontPlain);
        lblStok.setFont(fontPlain);

        formPanel.add(lblNama);
        formPanel.add(txtNamaProduk);
        formPanel.add(lblHarga);
        formPanel.add(txtHarga);
        formPanel.add(lblStok);
        formPanel.add(txtStok);

        // Tombol Aksi CRUD
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        JButton btnRefresh = new JButton("Refresh");
        JButton btnTambah = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnHapus = new JButton("Hapus");
        JButton btnClear = new JButton("Reset Form");

        btnRefresh.setFont(fontPlain);
        btnTambah.setFont(fontPlain);
        btnEdit.setFont(fontPlain);
        btnHapus.setFont(fontPlain);
        btnClear.setFont(fontPlain);

        btnPanel.add(btnRefresh);
        btnPanel.add(btnTambah);
        btnPanel.add(btnEdit);
        btnPanel.add(btnHapus);
        btnPanel.add(btnClear);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(btnPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        // Event Listeners
        tableProduk.getSelectionModel().addListSelectionListener(e -> {
            int row = tableProduk.getSelectedRow();
            if (row != -1) {
                selectedProductId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                txtNamaProduk.setText(tableModel.getValueAt(row, 1).toString());
                txtHarga.setText(tableModel.getValueAt(row, 2).toString());
                txtStok.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        btnRefresh.addActionListener(e -> loadDataProduk());
        btnTambah.addActionListener(e -> tambahProduk());
        btnEdit.addActionListener(e -> editProduk());
        btnHapus.addActionListener(e -> hapusProduk());
        btnClear.addActionListener(e -> resetForm());

        loadDataProduk();
    }

    private String formatRupiah(double harga) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        nf.setMinimumFractionDigits(0);
        nf.setGroupingUsed(true);
        return "Rp " + nf.format(Math.round(harga));
    }

    private double parseHarga(String input) throws NumberFormatException {
        String bersih = input.replaceAll("[^0-9]", "");
        if (bersih.isEmpty()) {
            throw new NumberFormatException("Harga tidak valid");
        }
        return Double.parseDouble(bersih);
    }

    public void loadDataProduk() {
        tableModel.setRowCount(0);
        String sql = "SELECT id_product, nama_produk, harga, stok FROM products WHERE id_penjual = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getIdUser());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_product"),
                    rs.getString("nama_produk"),
                    formatRupiah(rs.getDouble("harga")),
                    rs.getInt("stok")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data produk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahProduk() {
        if (txtNamaProduk.getText().trim().isEmpty() || txtHarga.getText().trim().isEmpty() || txtStok.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO products (id_penjual, nama_produk, harga, stok) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, UserSession.getIdUser());
            ps.setString(2, txtNamaProduk.getText().trim());
            ps.setDouble(3, parseHarga(txtHarga.getText().trim()));
            ps.setInt(4, Integer.parseInt(txtStok.getText().trim()));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Produk berhasil ditambahkan!");
            resetForm();
            loadDataProduk();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menambah produk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editProduk() {
        if (selectedProductId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "UPDATE products SET nama_produk = ?, harga = ?, stok = ? WHERE id_product = ? AND id_penjual = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txtNamaProduk.getText().trim());
            ps.setDouble(2, parseHarga(txtHarga.getText().trim()));
            ps.setInt(3, Integer.parseInt(txtStok.getText().trim()));
            ps.setInt(4, selectedProductId);
            ps.setInt(5, UserSession.getIdUser());
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Produk berhasil diperbarui!");
            resetForm();
            loadDataProduk();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengedit produk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusProduk() {
        if (selectedProductId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus produk ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM products WHERE id_product = ? AND id_penjual = ?";
            try (Connection conn = KoneksiDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, selectedProductId);
                ps.setInt(2, UserSession.getIdUser());
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Produk berhasil dihapus!");
                resetForm();
                loadDataProduk();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus produk: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedProductId = -1;
        txtNamaProduk.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        tableProduk.clearSelection();
    }
}