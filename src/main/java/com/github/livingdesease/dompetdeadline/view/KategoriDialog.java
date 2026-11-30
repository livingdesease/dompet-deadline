package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Kategori;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;

/** Dialog tambah/ubah kategori. */
public class KategoriDialog extends JDialog {

    private final JFrame induk;
    private final Kategori existing;
    private final JTextField namaField = new JTextField(20);
    private final JComboBox<Kategori.Jenis> jenisCombo = new JComboBox<>(Kategori.Jenis.values());

    private Kategori hasil;
    private boolean disimpan;

    public KategoriDialog(JFrame parent, Kategori existing) {
        super(parent, existing == null ? "Tambah Kategori" : "Ubah Kategori", true);
        this.induk = parent;
        this.existing = existing;

        if (existing != null) {
            namaField.setText(existing.getNama() == null ? "" : existing.getNama());
            if (existing.getJenis() != null) {
                jenisCombo.setSelectedItem(existing.getJenis());
            }
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.anchor = GridBagConstraints.LINE_START;
        tambahBaris(form, c, "Nama", namaField, 0);
        tambahBaris(form, c, "Jenis", jenisCombo, 1);

        JButton simpanButton = new JButton("Simpan");
        JButton batalButton = new JButton("Batal");
        simpanButton.addActionListener(this::simpan);
        batalButton.addActionListener(e -> {
            disimpan = false;
            dispose();
        });
        getRootPane().setDefaultButton(simpanButton);

        JPanel tombol = new JPanel();
        tombol.add(simpanButton);
        tombol.add(batalButton);

        add(form, BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
    }

    public boolean tampilkan() {
        pack();
        setLocationRelativeTo(induk);
        setVisible(true);
        return disimpan;
    }

    public Kategori getKategori() {
        return hasil;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints c, String label, JComponent field, int baris) {
        c.gridx = 0;
        c.gridy = baris;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, c);
    }

    private void simpan(ActionEvent event) {
        String nama = namaField.getText().trim();
        if (nama.isEmpty()) {
            UiUtils.error(this, "Nama kategori wajib diisi.", "Validasi Kategori");
            return;
        }
        hasil = new Kategori(
                existing == null ? 0 : existing.getId(),
                nama,
                (Kategori.Jenis) jenisCombo.getSelectedItem());
        disimpan = true;
        dispose();
    }
}
