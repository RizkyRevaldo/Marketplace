
package gui.panel;

import gui.MainFrame;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import config.KoneksiDB;
import util.UserSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginPanel extends JPanel {

    private final MainFrame mainFrame;

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        JPanel formPanel = new JPanel(new GridBagLayout());

        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(220, 225, 230)
                ),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
            )
        );

        formPanel.setPreferredSize(new Dimension(420, 440));

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // JUDUL FORM

        JLabel lblTitle = new JLabel("Selamat Datang!");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 25));
        lblTitle.setForeground(new Color(33, 47, 61));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 0;
        formPanel.add(lblTitle, gbc);

        JLabel lblSubtitle = new JLabel(
            "Silakan login ke akun Marketplace Anda"
        );

        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitle.setForeground(Color.GRAY);
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 25, 0);
        formPanel.add(lblSubtitle, gbc);

// INPUT USERNAME
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("SansSerif", Font.BOLD, 13));

        gbc.gridy = 2;
        gbc.insets = new Insets(8, 0, 5, 0);
        formPanel.add(lblUsername, gbc);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtUsername.setPreferredSize(new Dimension(300, 38));

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 15, 0);
        formPanel.add(txtUsername, gbc);

// INPUT PASSWORD

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("SansSerif", Font.BOLD, 13));

        gbc.gridy = 4;
        gbc.insets = new Insets(5, 0, 5, 0);
        formPanel.add(lblPassword, gbc);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtPassword.setPreferredSize(new Dimension(300, 38));

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(txtPassword, gbc);

        // TOMBOL LOGIN

        JButton btnLogin = new JButton("MASUK");

        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(new Color(33, 47, 61));
        btnLogin.setFocusPainted(false);
        btnLogin.setPreferredSize(new Dimension(300, 42));

        gbc.gridy = 6;
        gbc.insets = new Insets(5, 0, 15, 0);
        formPanel.add(btnLogin, gbc);

        // TOMBOL REGISTER

        JPanel registerPanel = new JPanel();

        registerPanel.setBackground(Color.WHITE);

        JLabel lblRegister = new JLabel("Belum punya akun? ");
        lblRegister.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JButton btnRegister = new JButton("Daftar");
        btnRegister.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnRegister.setForeground(new Color(41, 128, 185));
        btnRegister.setBorderPainted(false);
        btnRegister.setContentAreaFilled(false);
        btnRegister.setFocusPainted(false);

        registerPanel.add(lblRegister);
        registerPanel.add(btnRegister);

        gbc.gridy = 7;
        gbc.insets = new Insets(5, 0, 0, 0);
        formPanel.add(registerPanel, gbc);

        // Menampilkan form di tengah halaman
        add(formPanel);

        // EVENT TOMBOL

        btnLogin.addActionListener(e -> prosesLogin());

        btnRegister.addActionListener(e -> {
            mainFrame.showPanel(MainFrame.PANEL_REGISTER);
        });
    }

    // VALIDASI FORM SEMENTARA

    
    private void prosesLogin() {

    // 1. Mengambil input pengguna
    String username = txtUsername.getText().trim();
    String password = new String(txtPassword.getPassword());

    // 2. Validasi input kosong
    if (username.isEmpty() || password.isEmpty()) {

        JOptionPane.showMessageDialog(
            this,
            "Username dan password wajib diisi!",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );

        return;
    }

    // 3. Query untuk memeriksa akun di database
    String sql = "SELECT id_user, nama_lengkap, role "
               + "FROM users "
               + "WHERE username = ? AND password = ?";

    try (
        Connection conn = KoneksiDB.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)
    ) {

        // Memasukkan username dan password ke query
        pstmt.setString(1, username);
        pstmt.setString(2, password);

        try (ResultSet rs = pstmt.executeQuery()) {

            // 4. Memeriksa apakah akun ditemukan
            if (rs.next()) {

                int idUser = rs.getInt("id_user");

                String nama = rs.getString("nama_lengkap");

                String role = rs.getString("role");

                // 5. Menyimpan informasi pengguna
                UserSession.set(idUser, nama, role);

                // Memperbarui informasi pengguna di header
                mainFrame.updateHeaderUser();

                // 6. Mengarahkan pengguna berdasarkan role
                if ("pembeli".equalsIgnoreCase(role)) {

                    mainFrame.showPanel(
                        MainFrame.PANEL_DASHBOARD_PEMBELI
                    );

                } else if ("penjual".equalsIgnoreCase(role)) {

                    mainFrame.showPanel(
                        MainFrame.PANEL_DASHBOARD_PENJUAL
                    );

                } else {

                    UserSession.clear();
                    mainFrame.updateHeaderUser();

                    JOptionPane.showMessageDialog(
                        this,
                        "Role pengguna tidak dikenali!",
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                // 7. Memberikan notifikasi berhasil
                JOptionPane.showMessageDialog(
                    this,
                    "Selamat datang, " + nama + "!",
                    "Login Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );

                txtPassword.setText("");

            } else {

                // Jika username atau password salah
                JOptionPane.showMessageDialog(
                    this,
                    "Username atau password salah!",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE
                );

                txtPassword.setText("");
            }
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Terjadi kesalahan database: " + e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
}

