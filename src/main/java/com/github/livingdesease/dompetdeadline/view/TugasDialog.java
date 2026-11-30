package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Tugas;

import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Dialog tambah/ubah tugas. */
public class TugasDialog extends JDialog {

    private static final DateTimeFormatter FORMAT_TENGGAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JFrame induk;
    private final Tugas existing;
    private final JTextField judulField = new JTextField(20);
    private final JTextField mataKuliahField = new JTextField(20);
    private final JTextField tenggatField = new JTextField(LocalDateTime.now().plusDays(1).format(FORMAT_TENGGAT), 20);
    private final JComboBox<Tugas.Prioritas> prioritasCombo =
            new JComboBox<>(Tugas.Prioritas.values());
    private final JCheckBox selesaiCheck = new JCheckBox("Selesai");

    private Tugas hasil;
    private boolean disimpan;

    public TugasDialog(JFrame parent, Tugas existing) {
        super(parent, existing == null ? "Tambah Tugas" : "Ubah Tugas", true);
        this.induk = parent;
        this.existing = existing;

        if (existing != null) {
            judulField.setText(existing.getJudul() == null ? "" : existing.getJudul());
            mataKuliahField.setText(existing.getMataKuliah() == null ? "" : existing.getMataKuliah());
            tenggatField.setText(existing.getTenggat() == null ? "" : existing.getTenggat().format(FORMAT_TENGGAT));
            if (existing.getPrioritas() != null) {
                prioritasCombo.setSelectedItem(existing.getPrioritas());
            }
            selesaiCheck.setSelected(existing.isSelesai());
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);
        c.anchor = GridBagConstraints.LINE_START;
        tambahBaris(form, c, "Judul", judulField, 0);
        tambahBaris(form, c, "Mata Kuliah", mataKuliahField, 1);
        tambahBaris(form, c, "Tenggat (yyyy-MM-dd HH:mm)", tenggatField, 2);
        tambahBaris(form, c, "Prioritas", prioritasCombo, 3);
        c.gridx = 1;
        c.gridy = 4;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(selesaiCheck, c);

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

    public Tugas getTugas() {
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
        String judul = judulField.getText().trim();
        if (judul.isEmpty()) {
            UiUtils.error(this, "Judul tugas wajib diisi.", "Validasi Tugas");
            return;
        }
        String mataKuliah = mataKuliahField.getText().trim();
        if (mataKuliah.isEmpty()) {
            UiUtils.error(this, "Mata kuliah wajib diisi.", "Validasi Tugas");
            return;
        }
        LocalDateTime tenggat;
        try {
            tenggat = LocalDateTime.parse(tenggatField.getText().trim(), FORMAT_TENGGAT);
        } catch (DateTimeParseException e) {
            UiUtils.error(this, "Tenggat wajib diisi dengan format yyyy-MM-dd HH:mm.", "Validasi Tugas");
            return;
        }

        hasil = new Tugas(
                existing == null ? 0 : existing.getId(),
                judul,
                mataKuliah,
                tenggat,
                (Tugas.Prioritas) prioritasCombo.getSelectedItem(),
                selesaiCheck.isSelected());
        disimpan = true;
        dispose();
    }
}
