
package gui.panel;

import gui.MainFrame;
import util.UserSession;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardPembeliPanel extends JPanel {

    private final MainFrame mainFrame;

    public DashboardPembeliPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout(20, 25));
        setBackground(new Color(245, 247, 250));

        setBorder(
            BorderFactory.createEmptyBorder(40, 45, 40, 45)
        );

        JLabel lblTitle = new JLabel("Dashboard Pembeli");

        lblTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 24)
        );

        lblTitle.setForeground(new Color(33, 47, 61));

        String nama = UserSession.getNamaLengkap();

        if (nama == null) {
            nama = "Pembeli";
        }

        JLabel lblWelcome = new JLabel(
            "Selamat datang, " + nama + "! Senang melihat Anda kembali."
        );

        lblWelcome.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        lblWelcome.setForeground(new Color(100, 110, 120));

        JPanel headerPanel = new JPanel(
            new BorderLayout(5, 10)
        );

        headerPanel.setBackground(
            new Color(245, 247, 250)
        );

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblWelcome, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(
            new GridLayout(2, 2, 18, 18)
        );

        menuPanel.setBackground(
            new Color(245, 247, 250)
        );

        JButton btnKatalog = createMenuButton(
            "<html><center><b>KATALOG PRODUK</b>"
            + "<br><br>Temukan produk yang Anda inginkan"
            + "</center></html>"
        );

        JButton btnKeranjang = createMenuButton(
            "<html><center><b>KERANJANG</b>"
            + "<br><br>Lihat produk dalam keranjang Anda"
            + "</center></html>"
        );

        JButton btnPesanan = createMenuButton(
            "<html><center><b>PESANAN SAYA</b>"
            + "<br><br>Periksa status pesanan Anda"
            + "</center></html>"
        );

        JButton btnLogout = createMenuButton(
            "<html><center><b>LOGOUT</b>"
            + "<br><br>Keluar dari akun Marketplace"
            + "</center></html>"
        );

        menuPanel.add(btnKatalog);
        menuPanel.add(btnKeranjang);
        menuPanel.add(btnPesanan);
        menuPanel.add(btnLogout);

        add(menuPanel, BorderLayout.CENTER);

        btnKatalog.addActionListener(e ->
            mainFrame.showPanel(MainFrame.PANEL_KATALOG)
        );

        btnKeranjang.addActionListener(e ->
            mainFrame.showPanel(MainFrame.PANEL_KERANJANG)
        );

        btnPesanan.addActionListener(e ->
            mainFrame.showPanel(MainFrame.PANEL_PESANAN_ULASAN)
        );

        btnLogout.addActionListener(e ->
            mainFrame.logout()
        );
    }

    private JButton createMenuButton(String text) {

        JButton btn = new JButton(text);

        btn.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        btn.setForeground(new Color(33, 47, 61));
        btn.setBackground(Color.WHITE);

        btn.setFocusPainted(false);

        btn.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(220, 225, 230)
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
            )
        );

        btn.setPreferredSize(new Dimension(280, 150));

        return btn;
    }
}
