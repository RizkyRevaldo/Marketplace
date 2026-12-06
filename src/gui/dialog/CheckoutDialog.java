package gui.dialog;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import logic.CheckoutController;

public class CheckoutDialog extends JDialog {
    private final int idPembeli;
    private final double totalBelanja;
    private final Runnable onSuccessCallback;

    private final JTextArea txtAlamat;
    private final JComboBox<String> cmbMetode;

    public CheckoutDialog(Frame parent, int idPembeli, double totalBelanja, Runnable onSuccessCallback) {
        super(parent, "Checkout & Pembayaran", true);
        this.idPembeli = idPembeli;
        this.totalBelanja = totalBelanja;
        this.onSuccessCallback = onSuccessCallback;

        setSize(450, 380);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Header
        JLabel lblJudul = new JLabel("Konfirmasi Checkout", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblJudul.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(lblJudul, BorderLayout.NORTH);

        // Form Tengah
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);

        // Total Tagihan
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblTotalText = new JLabel("Total Tagihan:");
        lblTotalText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(lblTotalText, gbc);

        gbc.gridx = 1;
        JLabel lblTotalNilai = new JLabel(String.format("Rp %,.0f", totalBelanja));
        lblTotalNilai.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalNilai.setForeground(new Color(39, 174, 96));
        formPanel.add(lblTotalNilai, gbc);

        // Metode Pembayaran
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel lblMetode = new JLabel("Metode Bayar:");
        lblMetode.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(lblMetode, gbc);

        gbc.gridx = 1;
        String[] metodeList = { "Transfer Bank (VA)", "E-Wallet (QRIS/GoPay/OVO)", "COD (Bayar di Tempat)" };
        cmbMetode = new JComboBox<>(metodeList);
        cmbMetode.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(cmbMetode, gbc);

        // Alamat Pengiriman
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel lblAlamat = new JLabel("Alamat Kirim:");
        lblAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(lblAlamat, gbc);

        gbc.gridx = 1;
        txtAlamat = new JTextArea(4, 20);
        txtAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        JScrollPane scrollAlamat = new JScrollPane(txtAlamat);
        formPanel.add(scrollAlamat, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Panel Tombol Bawah
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        JButton btnBatal = new JButton("Batal");
        btnBatal.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton btnBayar = new JButton("Bayar Sekarang");
        btnBayar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBayar.setBackground(new Color(41, 128, 185));
        btnBayar.setForeground(Color.WHITE);

        btnBatal.addActionListener(e -> dispose());

        btnBayar.addActionListener(e -> {
            String alamat = txtAlamat.getText().trim();
            if (alamat.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Alamat pengiriman wajib diisi!",
                        "Validasi",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String metode = (String) cmbMetode.getSelectedItem();

            Object[] opsi = { "Simulasi Bayar BERHASIL", "Simulasi Bayar GAGAL" };
            int pilihan = JOptionPane.showOptionDialog(
                    this,
                    "Pilih hasil verifikasi pembayaran untuk demo sistem:",
                    "Simulasi Payment Gateway",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opsi,
                    opsi[0]);

            if (pilihan == JOptionPane.CLOSED_OPTION) {
                return;
            }

            boolean isBerhasil = (pilihan == 0);
            boolean selesai = CheckoutController.prosesCheckout(
                    this,
                    idPembeli,
                    alamat,
                    metode,
                    isBerhasil);

            if (selesai) {
                if (onSuccessCallback != null) {
                    onSuccessCallback.run();
                }
                dispose();
            }
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnBayar);
        add(btnPanel, BorderLayout.SOUTH);
    }
}