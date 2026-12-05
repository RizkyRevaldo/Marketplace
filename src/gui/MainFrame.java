package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import util.UserSession;
import gui.panel.LoginPanel;
import gui.panel.RegisterPanel;
import gui.panel.DashboardPembeliPanel;
import gui.panel.KatalogPanel;

public class MainFrame extends JFrame {
    // IDENTIFIER / NAMA PANEL
    public static final String PANEL_WELCOME = "WELCOME";
    public static final String PANEL_LOGIN = "LOGIN";
    public static final String PANEL_REGISTER = "REGISTER";
    public static final String PANEL_DASHBOARD_PEMBELI = "DASHBOARD_PEMBELI";
    public static final String PANEL_KATALOG = "KATALOG";
    public static final String PANEL_KERANJANG = "KERANJANG";
    public static final String PANEL_DASHBOARD_PENJUAL = "DASHBOARD_PENJUAL";
    public static final String PANEL_PESANAN_ULASAN = "PESANAN_ULASAN";

    // KOMPONEN UTAMA

    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final JLabel lblUserInfo;

    private final Map<String, JPanel> registeredPanels = new LinkedHashMap<>();

    // CONSTRUCTOR MAINFRAME

    public MainFrame() {

        setTitle("Sistem Marketplace Desktop - Pemrograman 1");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);

        // HEADER

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(33, 47, 61));
        headerPanel.setPreferredSize(new Dimension(1024, 50));

        headerPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        JLabel lblTitle = new JLabel("MARKETPLACE DESKTOP");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));

        lblUserInfo = new JLabel("Status: Belum Login");
        lblUserInfo.setForeground(new Color(241, 196, 15));

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUserInfo, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // SIDEBAR MENU

        JPanel sidebarPanel = new JPanel(
            new GridLayout(7, 1, 5, 10)
        );

        sidebarPanel.setBackground(new Color(44, 62, 80));
        sidebarPanel.setPreferredSize(new Dimension(220, 768));

        sidebarPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 15, 20, 15)
        );

        JButton btnAuth =
            createMenuButton("Login / Register");

        JButton btnKatalog =
            createMenuButton("Katalog Produk");

        JButton btnKeranjang =
            createMenuButton("Keranjang & Checkout");

        JButton btnPenjual =
            createMenuButton("Dashboard Penjual");

        JButton btnPenyelesaian =
            createMenuButton("Pesanan & Ulasan");

        JButton btnLogout =
            createMenuButton("Logout");

        sidebarPanel.add(btnAuth);
        sidebarPanel.add(btnKatalog);
        sidebarPanel.add(btnKeranjang);
        sidebarPanel.add(btnPenjual);
        sidebarPanel.add(btnPenyelesaian);
        sidebarPanel.add(new JLabel());
        sidebarPanel.add(btnLogout);

        add(sidebarPanel, BorderLayout.WEST);

        // DAFTAR PANEL / HALAMAN

        registerPanel(
            PANEL_WELCOME,
            buatPlaceholder("Selamat Datang di Marketplace!")
        );

        registerPanel(
            PANEL_LOGIN,
            new LoginPanel(this)
        );

        registerPanel(
            PANEL_REGISTER,
            new RegisterPanel(this)
        );

        registerPanel(
            PANEL_DASHBOARD_PEMBELI,
            new DashboardPembeliPanel(this)
        );

        registerPanel(
            PANEL_KATALOG,
            new KatalogPanel(this)
        );

        registerPanel(
            PANEL_KERANJANG,
            buatPlaceholder("Area Keranjang & Checkout - A3")
        );

        registerPanel(
            PANEL_DASHBOARD_PENJUAL,
            buatPlaceholder("Area Dashboard Penjual - A4")
        );

        registerPanel(
            PANEL_PESANAN_ULASAN,
            buatPlaceholder("Area Pesanan & Ulasan - A5")
        );

        add(contentPanel, BorderLayout.CENTER);

        // EVENT / AKSI TOMBOL

        btnAuth.addActionListener(e ->
            showPanel(PANEL_LOGIN)
        );
        btnKatalog.addActionListener(e ->
            showPanel(PANEL_KATALOG)
        );
        btnKeranjang.addActionListener(e ->
            showPanel(PANEL_KERANJANG)
        );
        btnPenjual.addActionListener(e ->
            showPanel(PANEL_DASHBOARD_PENJUAL)
        );
        btnPenyelesaian.addActionListener(e ->
            showPanel(PANEL_PESANAN_ULASAN)
        );

        btnLogout.addActionListener(e -> logout());
        showPanel(PANEL_WELCOME);
        updateHeaderUser();
    }

    // TOMBOL SIDEBAR
    private JButton createMenuButton(String text) {

        JButton btn = new JButton(text);

        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));

        return btn;
    }

    // MENDAFTARKAN / MENGGANTI PANEL

    public void registerPanel(String panelName, JPanel panelBaru) {

        if (panelName == null || panelBaru == null) {
            throw new IllegalArgumentException(
                "Nama panel dan komponen panel tidak boleh null."
            );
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

    // NAVIGASI CARDLAYOUT

    public void showPanel(String panelName) {

        if (!registeredPanels.containsKey(panelName)) {

            System.err.println(
                "Panel tidak ditemukan: " + panelName
            );

            return;
        }

        cardLayout.show(contentPanel, panelName);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // MEMPERBARUI INFORMASI PENGGUNA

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

    public void logout(){
        UserSession.clear();
        updateHeaderUser();
        showPanel(PANEL_WELCOME);
    }

    private JPanel buatPlaceholder(String pesan) {

        JPanel panel = new JPanel(new java.awt.GridBagLayout());

        panel.setBackground(Color.WHITE);

        JLabel label = new JLabel(pesan);

        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(Color.GRAY);
        panel.add(label);
        return panel;
    }
}
