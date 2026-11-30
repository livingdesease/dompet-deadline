package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Kategori;
import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.model.Transaksi;

import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Dialog tambah/ubah transaksi. */
public class TransaksiDialog extends JDialog {

    private final JFrame induk;
    private final Transaksi existing;
    private final JTextField tanggalField = new JTextField(LocalDate.now().toString(), 14);
    private final JComboBox<Kategori> kategoriCombo = new JComboBox<>();
    private final JTextField jumlahField = new JTextField(16);
    private final JComboBox<Tugas> tugasCombo = new JComboBox<>();
    private final JTextArea catatanArea = new JTextArea(3, 24);

    private Transaksi hasil;
    private boolean disimpan;

    public TransaksiDialog(JFrame parent, List<Kategori> kategori, List<Tugas> tugas, Transaksi existing) {
        super(parent, existing == null ? "Tambah Transaksi" : "Ubah Transaksi", true);
        this.induk = parent;
        this.existing = existing;

        isiComboKategori(kategori);
        isiComboTugas(tugas);
        isiFormDariExisting();

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);
        c.anchor = GridBagConstraints.LINE_START;
        tambahBaris(form, c, "Tanggal (yyyy-MM-dd)", tanggalField, 0);
        tambahBaris(form, c, "Kategori", kategoriCombo, 1);
        tambahBaris(form, c, "Jumlah (Rp)", jumlahField, 2);
        tambahBaris(form, c, "Tugas", tugasCombo, 3);
        catatanArea.setLineWrap(true);
        catatanArea.setWrapStyleWord(true);
        tambahBaris(form, c, "Catatan", new JScrollPane(catatanArea), 4);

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

        add(form, java.awt.BorderLayout.CENTER);
        add(tombol, java.awt.BorderLayout.SOUTH);
    }

    public boolean tampilkan() {
        pack();
        setLocationRelativeTo(induk);
        setVisible(true);
        return disimpan;
    }

    public Transaksi getTransaksi() {
        return hasil;
    }

    private void isiComboKategori(List<Kategori> daftar) {
        for (Kategori item : daftar == null ? List.<Kategori>of() : daftar) {
            kategoriCombo.addItem(item);
        }
        kategoriCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Kategori kategori && kategori.getJenis() != null) {
                    setText(kategori.getNama() + " (" + kategori.getJenis().getLabel() + ")");
                }
                return this;
            }
        });
    }

    private void isiComboTugas(List<Tugas> daftar) {
        DefaultComboBoxModel<Tugas> model = new DefaultComboBoxModel<>();
        model.addElement(null);
        for (Tugas item : daftar == null ? List.<Tugas>of() : daftar) {
            model.addElement(item);
        }
        tugasCombo.setModel(model);
        tugasCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value == null ? "(Tidak ada)" : ((Tugas) value).getJudul());
                return this;
            }
        });
    }

    private void isiFormDariExisting() {
        if (existing == null) {
            if (kategoriCombo.getItemCount() > 0) {
                kategoriCombo.setSelectedIndex(0);
            }
            return;
        }
        tanggalField.setText(existing.getTanggal() == null ? "" : existing.getTanggal().toString());
        jumlahField.setText(String.valueOf(existing.getJumlah()));
        catatanArea.setText(existing.getCatatan() == null ? "" : existing.getCatatan());

        for (int i = 0; i < kategoriCombo.getItemCount(); i++) {
            Kategori item = kategoriCombo.getItemAt(i);
            if (item != null && item.getId() == existing.getKategoriId()) {
                kategoriCombo.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < tugasCombo.getItemCount(); i++) {
            Tugas item = tugasCombo.getItemAt(i);
            if (item != null && existing.getTugasId() != null && item.getId() == existing.getTugasId()) {
                tugasCombo.setSelectedIndex(i);
                break;
            }
        }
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
        String teksTanggal = tanggalField.getText().trim();
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(teksTanggal);
        } catch (DateTimeParseException e) {
            UiUtils.error(this, "Tanggal wajib diisi dengan format yyyy-MM-dd.", "Validasi Transaksi");
            return;
        }

        Kategori kategoriTerpilih = kategoriCombo.getSelectedIndex() < 0
                ? null : kategoriCombo.getItemAt(kategoriCombo.getSelectedIndex());
        if (kategoriTerpilih == null) {
            UiUtils.error(this, "Kategori wajib dipilih.", "Validasi Transaksi");
            return;
        }

        String teksJumlah = jumlahField.getText().replace("Rp", "")
                .replace(".", "").replaceAll("[^0-9-]", "").trim();
        long jumlah;
        try {
            jumlah = Long.parseLong(teksJumlah);
        } catch (NumberFormatException e) {
            UiUtils.error(this, "Jumlah harus berupa angka rupiah bulat.", "Validasi Transaksi");
            return;
        }
        if (jumlah <= 0) {
            UiUtils.error(this, "Jumlah harus lebih besar dari 0.", "Validasi Transaksi");
            return;
        }

        Tugas tugasTerpilih = tugasCombo.getItemAt(tugasCombo.getSelectedIndex());
        hasil = new Transaksi(
                existing == null ? 0 : existing.getId(),
                tanggal,
                jumlah,
                kategoriTerpilih.getId(),
                tugasTerpilih == null ? null : tugasTerpilih.getId(),
                catatanArea.getText().trim());
        disimpan = true;
        dispose();
    }
}
