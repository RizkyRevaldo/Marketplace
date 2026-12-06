package gui.dialog;

import javax.swing.*;
import java.awt.*;

public class InputResiDialog extends JDialog {
    private JTextField txtResi;
    private String nomorResi = null;

    public InputResiDialog(Frame parent) {
        super(parent, "Input Nomor Resi", true);
        setSize(400, 180);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel panelInput = new JPanel(new GridLayout(2, 1, 5, 5));
        panelInput.setBorder(BorderFactory.createEmptyBorder(15, 15, 5, 15));

        JLabel lbl = new JLabel("Masukkan Nomor Resi Pengiriman:");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtResi = new JTextField();
        txtResi.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panelInput.add(lbl);
        panelInput.add(txtResi);
        add(panelInput, BorderLayout.CENTER);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnBatal = new JButton("Batal");
        JButton btnSimpan = new JButton("Simpan & Kirim");
        btnBatal.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnSimpan.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnSimpan.addActionListener(e -> {
            String input = txtResi.getText().trim();
            if (input.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nomor resi tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            } else {
                nomorResi = input;
                dispose();
            }
        });

        btnBatal.addActionListener(e -> {
            nomorResi = null;
            dispose();
        });

        panelBtn.add(btnBatal);
        panelBtn.add(btnSimpan);
        add(panelBtn, BorderLayout.SOUTH);
    }

    public String getNomorResi() {
        return nomorResi;
    }
}