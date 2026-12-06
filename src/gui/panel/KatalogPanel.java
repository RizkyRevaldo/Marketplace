package gui.panel;

import config.KoneksiDB;
import gui.MainFrame;
import util.UserSession;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class KatalogPanel extends JPanel {

    private final MainFrame mainFrame;
    private final DefaultTableModel tableModel;
    private final JTable tblProduk;
    private JTextField txtCari;

    public KatalogPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JLabel lblTitle = new JLabel("Katalog Produk");

        lblTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 24)
        );

        lblTitle.setForeground(new Color(33, 47, 61));

        JLabel lblSubtitle = new JLabel(
            "Temukan produk yang sesuai dengan kebutuhan Anda."
        );

        lblSubtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        lblSubtitle.setForeground(Color.GRAY);

        JPanel headerPanel = new JPanel(
            new BorderLayout(5, 5)
        );

        headerPanel.setBackground(new Color(245, 247, 250));
        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(
            new BorderLayout(10, 15)
        );

        contentPanel.setBackground(new Color(245, 247, 250));

        JPanel searchPanel = new JPanel(
            new BorderLayout(10, 0)
        );

        searchPanel.setBackground(new Color(245, 247, 250));

        JLabel lblCari = new JLabel("Cari Produk:");

        lblCari.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        txtCari = new JTextField();

        txtCari.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        txtCari.setPreferredSize(new Dimension(300, 38));

        searchPanel.add(lblCari, BorderLayout.WEST);
        searchPanel.add(txtCari, BorderLayout.CENTER);

        contentPanel.add(searchPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new Object[]{
                "ID Produk",
                "Nama Produk",
                "Harga",
                "Stok"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblProduk = new JTable(tableModel);

        tblProduk.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        tblProduk.setRowHeight(35);

        tblProduk.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        tblProduk.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tblProduk.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(tblProduk);

        scrollPane.setBorder(
            BorderFactory.createLineBorder(
                new Color(220, 225, 230)
            )
        );

        contentPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        bottomPanel.setBackground(new Color(245, 247, 250));

        JButton btnMasukkanKeranjang = new JButton(
            "Masukkan Keranjang"
        );

        btnMasukkanKeranjang.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        btnMasukkanKeranjang.setForeground(Color.WHITE);
        btnMasukkanKeranjang.setBackground(
            new Color(33, 47, 61)
        );

        btnMasukkanKeranjang.setFocusPainted(false);
        btnMasukkanKeranjang.setPreferredSize(
            new Dimension(190, 40)
        );

        bottomPanel.add(btnMasukkanKeranjang);

        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(contentPanel, BorderLayout.CENTER);

        txtCari.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent e) {
                    loadProducts(txtCari.getText().trim());
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    loadProducts(txtCari.getText().trim());
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    loadProducts(txtCari.getText().trim());
                }
            }
        );

        btnMasukkanKeranjang.addActionListener(
            (ActionEvent e) -> masukkanKeranjang()
        );

        loadProducts("");
    }

    public void loadProducts(String keyword) {

        tableModel.setRowCount(0);

        String sql =
            "SELECT id_product, nama_produk, harga, stok "
            + "FROM products "
            + "WHERE nama_produk LIKE ? "
            + "ORDER BY nama_produk";

        try (
            Connection conn = KoneksiDB.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setString(1, "%" + keyword + "%");

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    int idProduct = rs.getInt("id_product");
                    String namaProduk = rs.getString("nama_produk");
                    double harga = rs.getDouble("harga");
                    int stok = rs.getInt("stok");

                    tableModel.addRow(
                        new Object[]{
                            idProduct,
                            namaProduk,
                            formatHarga(harga),
                            stok
                        }
                    );
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data produk: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String formatHarga(double harga) {

        NumberFormat format = NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
        );

        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);

        return format.format(harga);
    }

    private void masukkanKeranjang() {

        if (
            !UserSession.isLoggedIn()
            || !"pembeli".equalsIgnoreCase(UserSession.getRole())
        ) {

            JOptionPane.showMessageDialog(
                this,
                "Silakan login sebagai pembeli terlebih dahulu!",
                "Akses Ditolak",
                JOptionPane.WARNING_MESSAGE
            );

            mainFrame.showPanel(MainFrame.PANEL_LOGIN);

            return;
        }

        int selectedRow = tblProduk.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih produk terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow = tblProduk.convertRowIndexToModel(selectedRow);

        int idProduct = (
            (Number) tableModel.getValueAt(modelRow, 0)
        ).intValue();

        int stok = (
            (Number) tableModel.getValueAt(modelRow, 3)
        ).intValue();

        if (stok <= 0) {

            JOptionPane.showMessageDialog(
                this,
                "Maaf, stok produk sedang habis!",
                "Stok Habis",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int idPembeli = UserSession.getIdUser();

        String sql =
            "INSERT INTO carts (id_pembeli, id_product, jumlah) "
            + "VALUES (?, ?, ?)";

        try (
            Connection conn = KoneksiDB.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setInt(1, idPembeli);
            pstmt.setInt(2, idProduct);
            pstmt.setInt(3, 1);

            int hasil = pstmt.executeUpdate();

            if (hasil > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Produk berhasil dimasukkan ke keranjang!",
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal memasukkan produk ke keranjang: "
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}