package gui;

import java.awt.*; // Ubah import ke util
import javax.swing.*;
import util.UserSession;


public class MainFrame extends JFrame {
    private JPanel contentPanel;
    private JLabel lblUserInfo;
    

    public MainFrame() {
        setTitle("Sistem Marketplace Desktop - Pemrograman 1");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(33, 47, 61));
        headerPanel.setPreferredSize(new Dimension(1024, 50));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblTitle = new JLabel("MARKETPLACE DESKTOP");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));

        lblUserInfo = new JLabel("Status: Belum Login");
        lblUserInfo.setForeground(new Color(241, 196, 15));

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUserInfo, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- SIDEBAR MENU ---
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new GridLayout(8, 1, 5, 10));
        sidebarPanel.setBackground(new Color(44, 62, 80));
        sidebarPanel.setPreferredSize(new Dimension(220, 768));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JButton btnAuth = createMenuButton("1. Login / Register (A2)");
        JButton btnKatalog = createMenuButton("2. Katalog Produk (A2)");
        JButton btnKeranjang = createMenuButton("3. Keranjang & Checkout (A3)");
        JButton btnPenjual = createMenuButton("4. Dashboard Penjual (A4)");
        JButton btnPenyelesaian = createMenuButton("5. Pesanan & Ulasan (A5)");
        JButton btnLogout = createMenuButton("Logout");

        sidebarPanel.add(btnAuth);
        sidebarPanel.add(btnKatalog);
        sidebarPanel.add(btnKeranjang);
        sidebarPanel.add(btnPenjual);
        sidebarPanel.add(btnPenyelesaian);
        sidebarPanel.add(new JLabel()); 
        sidebarPanel.add(btnLogout);
        add(sidebarPanel, BorderLayout.WEST);

        // --- AREA KONTEN DINAMIS ---
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        tampilkanPanel(buatPlaceholder("Selamat Datang! Silakan Login."));
        add(contentPanel, BorderLayout.CENTER);

        // --- EVENT TOMBOL ---
        // Nanti tinggal diganti sama class panel asli (contoh: new KatalogPanel(this))
        btnAuth.addActionListener(e -> tampilkanPanel(buatPlaceholder("Area Form Login & Register - A2")));
        btnKatalog.addActionListener(e -> tampilkanPanel(buatPlaceholder("Area Katalog - A2")));
        btnKeranjang.addActionListener(e -> tampilkanPanel(buatPlaceholder("Area Keranjang - A3")));
        btnPenjual.addActionListener(e -> tampilkanPanel(buatPlaceholder("Area Penjual - A4")));
        btnPenyelesaian.addActionListener(e -> tampilkanPanel(buatPlaceholder("Area Pesanan & Ulasan - A5")));

        btnLogout.addActionListener(e -> {
            UserSession.clear();
            updateHeaderUser();
            tampilkanPanel(buatPlaceholder("Anda telah logout."));
        });
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return btn;
    }

    public void tampilkanPanel(JPanel panelBaru) {
        contentPanel.removeAll();
        contentPanel.add(panelBaru, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void updateHeaderUser() {
        if (!UserSession.isLoggedIn()) {
            lblUserInfo.setText("Status: Belum Login");
        } else {
            lblUserInfo.setText("User: " + UserSession.getNamaLengkap() + " (" + UserSession.getRole().toUpperCase() + ")");
        }
    }

    private JPanel buatPlaceholder(String pesan) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(pesan);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        lbl.setForeground(Color.GRAY);
        p.add(lbl);
        return p;
    }
}