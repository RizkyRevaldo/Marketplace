package gui.panel;

import java.awt.*;
import javax.swing.*;
import gui.MainFrame;
import util.UserSession;

public class DashboardPenjualPanel extends JPanel {

    public DashboardPenjualPanel(MainFrame mainFrame) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        // Header
        JLabel lblTitle = new JLabel("Dashboard Penjual", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTitle, BorderLayout.NORTH);

        // Panel Tombol Navigasi
        JPanel menuPanel = new JPanel(new GridLayout(3, 1, 15, 15));
        menuPanel.setBackground(Color.WHITE);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(80, 200, 80, 200));

        JButton btnProduk = new JButton("Produk");
        JButton btnPesanan = new JButton("Pesanan Masuk");
        JButton btnLogout = new JButton("Logout");

        Font btnFont = new Font("Segoe UI", Font.PLAIN, 14);
        btnProduk.setFont(btnFont);
        btnPesanan.setFont(btnFont);
        btnLogout.setFont(btnFont);

        // Navigasi menggunakan method tampilkanPanel() di MainFrame
        btnProduk.addActionListener(e -> mainFrame.tampilkanPanel(new ProdukPenjualPanel(mainFrame)));
        btnPesanan.addActionListener(e -> mainFrame.tampilkanPanel(new PesananMasukPanel(mainFrame)));
        btnLogout.addActionListener(e -> {
            UserSession.clear();
            mainFrame.updateHeaderUser();
            JOptionPane.showMessageDialog(this, "Anda telah logout.");
        });

        menuPanel.add(btnProduk);
        menuPanel.add(btnPesanan);
        menuPanel.add(btnLogout);

        add(menuPanel, BorderLayout.CENTER);
    }
}