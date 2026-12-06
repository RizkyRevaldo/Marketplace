package gui;

import gui.panel.CartPanel;
import gui.panel.DashboardPembeliPanel;
import gui.panel.DashboardPenjualPanel;
import gui.panel.KatalogPanel;
import gui.panel.KonfirmasiPanel;
import gui.panel.LoginPanel;
import gui.panel.RegisterPanel;
import gui.panel.UlasanPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import util.UserSession;

public class MainFrame extends JFrame {
    // IDENTIFIER / NAMA PANEL
    public static final String PANEL_WELCOME = "WELCOME";
    public static final String PANEL_LOGIN = "LOGIN";
    public static final String PANEL_REGISTER = "REGISTER";
    public static final String PANEL_DASHBOARD_PEMBELI = "DASHBOARD_PEMBELI";
    public static final String PANEL_KATALOG = "KATALOG";
    public static final String PANEL_KERANJANG = "KERANJANG";
    public static final String PANEL_DASHBOARD_PENJUAL = "DASHBOARD_PENJUAL";
    public static final String PANEL_KONFIRMASI = "KONFIRMASI";
    public static final String PANEL_ULASAN = "ULASAN";

    // KOMPONEN UTAMA
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final JLabel lblUserInfo;
    private final Map<String, JPanel> registeredPanels = new LinkedHashMap<>();

    // REFERENSI PANEL YANG BUTUH AUTO-REFRESH
    private final CartPanel cartPanel;

    public MainFrame() {
        setTitle("Sistem Marketplace Desktop - Pemrograman 1");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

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
        JPanel sidebarPanel = new JPanel(new GridLayout(8, 1, 5, 10));
        sidebarPanel.setBackground(new Color(44, 62, 80));
        sidebarPanel.setPreferredSize(new Dimension(220, 768));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        JButton btnAuth = createMenuButton("Login / Register");
        JButton btnKatalog = createMenuButton("Katalog Produk");
        JButton btnKeranjang = createMenuButton("Keranjang & Checkout");
        JButton btnPenjual = createMenuButton("Dashboard Penjual");
        JButton btnKonfirmasi = createMenuButton("Konfirmasi Pesanan");
        JButton btnUlasan = createMenuButton("Beri Ulasan");
        JButton btnLogout = createMenuButton("Logout");

        sidebarPanel.add(btnAuth);
        sidebarPanel.add(btnKatalog);
        sidebarPanel.add(btnKeranjang);
        sidebarPanel.add(btnPenjual);
        sidebarPanel.add(btnKonfirmasi);
        sidebarPanel.add(btnUlasan);
        sidebarPanel.add(new JLabel()); // Spacer
        sidebarPanel.add(btnLogout);

        add(sidebarPanel, BorderLayout.WEST);

        // --- INISIALISASI & REGISTRASI PANEL ---
        cartPanel = new CartPanel();

        registerPanel(PANEL_WELCOME, buatPlaceholder("Selamat Datang di Marketplace! Silakan Login."));
        registerPanel(PANEL_LOGIN, new LoginPanel(this));
        registerPanel(PANEL_REGISTER, new RegisterPanel(this));
        registerPanel(PANEL_DASHBOARD_PEMBELI, new DashboardPembeliPanel(this));
        registerPanel(PANEL_KATALOG, new KatalogPanel(this));
        registerPanel(PANEL_KERANJANG, cartPanel);
        registerPanel(PANEL_DASHBOARD_PENJUAL, new DashboardPenjualPanel(this));
        registerPanel(PANEL_KONFIRMASI, new KonfirmasiPanel());
        registerPanel(PANEL_ULASAN, new UlasanPanel());

        add(contentPanel, BorderLayout.CENTER);

        // --- EVENT NAVIGASI SIDEBAR DENGAN VALIDASI ROLE ---
        btnAuth.addActionListener(e -> showPanel(PANEL_LOGIN));

        btnKatalog.addActionListener(e -> {
            if (cekAksesRole("pembeli")) {
                showPanel(PANEL_KATALOG);
            }
        });

        btnKeranjang.addActionListener(e -> {
            if (cekAksesRole("pembeli")) {
                showPanel(PANEL_KERANJANG);
            }
        });

        btnPenjual.addActionListener(e -> {
            if (cekAksesRole("penjual")) {
                showPanel(PANEL_DASHBOARD_PENJUAL);
            }
        });

        btnKonfirmasi.addActionListener(e -> {
            if (cekAksesRole("pembeli")) {
                showPanel(PANEL_KONFIRMASI);
            }
        });

        btnUlasan.addActionListener(e -> {
            if (cekAksesRole("pembeli")) {
                showPanel(PANEL_ULASAN);
            }
        });

        btnLogout.addActionListener(e -> logout());

        showPanel(PANEL_WELCOME);
        updateHeaderUser();
    }

    // Validasi status login dan hak akses role sebelum membuka menu
    private boolean cekAksesRole(String requiredRole) {
        if (!UserSession.isLoggedIn()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Silakan login terlebih dahulu untuk mengakses menu ini!",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE);
            showPanel(PANEL_LOGIN);
            return false;
        }

        String currentRole = UserSession.getRole();
        if (currentRole == null || !currentRole.equalsIgnoreCase(requiredRole)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Menu ini hanya dapat diakses oleh akun dengan role: " + requiredRole.toUpperCase(),
                    "Role Tidak Sesuai",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return btn;
    }

    // Mendaftarkan atau memperbarui panel di CardLayout
    public void registerPanel(String panelName, JPanel panelBaru) {
        if (panelName == null || panelBaru == null) {
            throw new IllegalArgumentException("Nama panel dan komponen panel tidak boleh null.");
        }

        JPanel panelLama = registeredPanels.remove(panelName);
        if (panelLama != null) {
            contentPanel.remove(panelLama);
        }

        registeredPanels.put(panelName, panelBaru);
        contentPanel.add(panelBaru, panelName);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // Navigasi CardLayout + Auto-Refresh data panel tujuan
    public void showPanel(String panelName) {
        if (!registeredPanels.containsKey(panelName)) {
            System.err.println("Panel tidak ditemukan: " + panelName);
            return;
        }

        // Pastikan data selalu terbaru baik dipanggil dari Sidebar maupun
        // DashboardPembeliPanel
        switch (panelName) {
            case PANEL_DASHBOARD_PEMBELI:
                registerPanel(PANEL_DASHBOARD_PEMBELI, new DashboardPembeliPanel(this));
                break;
            case PANEL_KATALOG:
                registerPanel(PANEL_KATALOG, new KatalogPanel(this));
                break;
            case PANEL_KERANJANG:
                cartPanel.loadCartData();
                break;
            case PANEL_DASHBOARD_PENJUAL:
                registerPanel(PANEL_DASHBOARD_PENJUAL, new DashboardPenjualPanel(this));
                break;
            case PANEL_KONFIRMASI:
                registerPanel(PANEL_KONFIRMASI, new KonfirmasiPanel());
                break;
            case PANEL_ULASAN:
                registerPanel(PANEL_ULASAN, new UlasanPanel());
                break;
            default:
                break;
        }

        cardLayout.show(contentPanel, panelName);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // Method jembatan untuk kompatibilitas navigasi panel Anggota 4
    public void tampilkanPanel(JPanel panelBaru) {
        String dynamicKey = "DYNAMIC_" + panelBaru.getClass().getSimpleName();
        registerPanel(dynamicKey, panelBaru);
        cardLayout.show(contentPanel, dynamicKey);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void updateHeaderUser() {
        if (!UserSession.isLoggedIn()) {
            lblUserInfo.setText("Status: Belum Login");
        } else {
            String nama = UserSession.getNamaLengkap();
            String role = UserSession.getRole();

            if (nama == null) {
                nama = "Pengguna";
            }
            if (role == null) {
                role = "";
            } else {
                role = " (" + role.toUpperCase() + ")";
            }
            lblUserInfo.setText("User: " + nama + role);
        }
    }

    public void logout() {
        UserSession.clear();
        updateHeaderUser();
        showPanel(PANEL_WELCOME);
    }

    private JPanel buatPlaceholder(String pesan) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        JLabel label = new JLabel(pesan);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(Color.GRAY);
        panel.add(label);
        return panel;
    }
}