
package gui.panel;

import config.KoneksiDB;
import gui.MainFrame;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class RegisterPanel extends JPanel {

    private final MainFrame mainFrame;

    private JTextField txtNamaLengkap;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtKonfirmasiPassword;
    private JComboBox<String> cmbRole;

    public RegisterPanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(
            new BoxLayout(formPanel, BoxLayout.Y_AXIS)
        );

        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(220, 225, 230)
                ),
                BorderFactory.createEmptyBorder(25, 35, 25, 35)
            )
        );

        formPanel.setPreferredSize(new Dimension(440, 570));

        JLabel lblTitle = new JLabel("Buat Akun Baru");
        lblTitle.setFont(
            new Font("SansSerif", Font.BOLD, 24)
        );
        lblTitle.setForeground(new Color(33, 47, 61));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitle = new JLabel(
            "Daftar untuk mulai menggunakan Marketplace"
        );
        lblSubtitle.setFont(
            new Font("SansSerif", Font.PLAIN, 12)
        );
        lblSubtitle.setForeground(Color.GRAY);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        formPanel.add(lblTitle);
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(lblSubtitle);
        formPanel.add(Box.createVerticalStrut(20));

        txtNamaLengkap = new JTextField();
        addInputField(formPanel, "Nama Lengkap", txtNamaLengkap);

        txtUsername = new JTextField();
        addInputField(formPanel, "Username", txtUsername);

        txtPassword = new JPasswordField();
        addInputField(formPanel, "Password", txtPassword);

        txtKonfirmasiPassword = new JPasswordField();
        addInputField(
            formPanel,
            "Konfirmasi Password",
            txtKonfirmasiPassword
        );

        cmbRole = new JComboBox<>(
            new String[]{"Pembeli", "Penjual"}
        );
        addInputField(formPanel, "Daftar Sebagai", cmbRole);

        JButton btnDaftar = new JButton("BUAT AKUN");
        btnDaftar.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        btnDaftar.setForeground(Color.WHITE);
        btnDaftar.setBackground(new Color(33, 47, 61));
        btnDaftar.setFocusPainted(false);
        btnDaftar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnDaftar.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 40)
        );

        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(btnDaftar);

        JPanel backPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );
        backPanel.setBackground(Color.WHITE);

        JLabel lblLogin = new JLabel("Sudah punya akun? ");

        JButton btnLogin = new JButton("Login");
        btnLogin.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        btnLogin.setForeground(new Color(41, 128, 185));
        btnLogin.setBorderPainted(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setFocusPainted(false);

        backPanel.add(lblLogin);
        backPanel.add(btnLogin);

        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(backPanel);

        add(formPanel);

        btnDaftar.addActionListener(e -> prosesRegistrasi());

        btnLogin.addActionListener(e ->
            mainFrame.showPanel(MainFrame.PANEL_LOGIN)
        );
    }

    private void addInputField(
        JPanel panel,
        String labelText,
        JComponent input
    ) {

        JLabel label = new JLabel(labelText);
        label.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        input.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        input.setPreferredSize(new Dimension(350, 36));
        input.setMaximumSize(new Dimension(350, 36));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(input);
        panel.add(Box.createVerticalStrut(10));
    }

    private void prosesRegistrasi() {

        String nama = txtNamaLengkap.getText().trim();
        String username = txtUsername.getText().trim();

        String password = new String(
            txtPassword.getPassword()
        );

        String konfirmasiPassword = new String(
            txtKonfirmasiPassword.getPassword()
        );

        String role = (String) cmbRole.getSelectedItem();

        if (
            nama.isEmpty()
            || username.isEmpty()
            || password.isEmpty()
            || konfirmasiPassword.isEmpty()
            || role == null
        ) {

            JOptionPane.showMessageDialog(
                this,
                "Semua kolom wajib diisi!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!password.equals(konfirmasiPassword)) {

            JOptionPane.showMessageDialog(
                this,
                "Konfirmasi password tidak sesuai!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            txtKonfirmasiPassword.setText("");
            txtKonfirmasiPassword.requestFocusInWindow();

            return;
        }

        String sqlCheck =
            "SELECT 1 FROM users WHERE username = ?";

        String sqlInsert =
            "INSERT INTO users "
            + "(username, password, nama_lengkap, role) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection()) {

            try (
                PreparedStatement checkStmt =
                    conn.prepareStatement(sqlCheck)
            ) {

                checkStmt.setString(1, username);

                try (ResultSet rs = checkStmt.executeQuery()) {

                    if (rs.next()) {

                        JOptionPane.showMessageDialog(
                            this,
                            "Username sudah digunakan! "
                            + "Silakan gunakan username lain.",
                            "Registrasi Gagal",
                            JOptionPane.WARNING_MESSAGE
                        );

                        txtUsername.requestFocusInWindow();

                        return;
                    }
                }
            }

            try (
                PreparedStatement insertStmt =
                    conn.prepareStatement(sqlInsert)
            ) {

                insertStmt.setString(1, username);
                insertStmt.setString(2, password);
                insertStmt.setString(3, nama);
                insertStmt.setString(4, role.toLowerCase());

                int hasil = insertStmt.executeUpdate();

                if (hasil > 0) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Registrasi berhasil!\n"
                        + "Silakan login menggunakan akun baru Anda.",
                        "Registrasi Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    resetForm();

                    mainFrame.showPanel(MainFrame.PANEL_LOGIN);
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mendaftarkan akun: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void resetForm() {

        txtNamaLengkap.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtKonfirmasiPassword.setText("");

        cmbRole.setSelectedIndex(0);
    }
}
