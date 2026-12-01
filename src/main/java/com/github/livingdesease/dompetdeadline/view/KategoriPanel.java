package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Kategori;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToolBar;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

/** Panel CRUD kategori. */
public class KategoriPanel extends JPanel implements Refreshable {

    private final AppContext context;
    private final KategoriTableModel model = new KategoriTableModel(List.of());
    private final JTable tabel = new JTable(model);
    private final JPanel kartu = new JPanel(new CardLayout());
    private final TombolBulat ubahButton = new TombolBulat("Ubah");
    private final TombolBulat hapusButton = new TombolBulat("Hapus",
            PaletImut.permukaan(), PaletImut.teks());

    public KategoriPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        TombolBulat tambahButton = new TombolBulat("Tambah",
                PaletImut.aksen(), PaletImut.teksAtasAksen());
        tambahButton.addActionListener(e -> bukaDialog(null));
        ubahButton.addActionListener(e -> {
            Kategori item = pilihan();
            if (item != null) {
                bukaDialog(item);
            }
        });
        hapusButton.addActionListener(e -> hapus());

        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        toolbar.setOpaque(false);
        toolbar.add(tambahButton);
        toolbar.add(ubahButton);
        toolbar.add(hapusButton);
        add(toolbar, BorderLayout.NORTH);

        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean adaPilihan = tabel.getSelectedRow() >= 0;
                ubahButton.setEnabled(adaPilihan);
                hapusButton.setEnabled(adaPilihan);
            }
        });
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) {
                    return;
                }
                int baris = tabel.rowAtPoint(e.getPoint());
                if (baris < 0) {
                    return;
                }
                tabel.setRowSelectionInterval(baris, baris);
                bukaDialog(model.get(tabel.convertRowIndexToModel(baris)));
            }
        });

        kartu.add(new JScrollPane(tabel), "tabel");
        kartu.add(new JLabel("Belum ada kategori. Klik Tambah untuk membuat kategori baru.",
                SwingConstants.CENTER), "kosong");
        add(kartu, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        Holder<List<Kategori>> hasil = new Holder<>();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                hasil.nilai = context.getKategoriRepository().findAll();
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "memuat kategori", () -> {
            model.setData(hasil.nilai);
            perbaruiKartu();
        });
    }

    private void bukaDialog(Kategori existing) {
        KategoriDialog dialog = new KategoriDialog(frameInduk(), existing);
        if (!dialog.tampilkan() || dialog.getKategori() == null) {
            return;
        }
        Kategori tersimpan = dialog.getKategori();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                context.getKategoriRepository().save(tersimpan);
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "menyimpan kategori", this::refresh);
    }

    private Kategori pilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            UiUtils.info(this, "Pilih kategori terlebih dahulu.", "Kategori");
            return null;
        }
        return model.get(tabel.convertRowIndexToModel(baris));
    }

    private void hapus() {
        Kategori item = pilihan();
        if (item == null) {
            return;
        }
        if (!UiUtils.konfirmasi(this,
                "Hapus kategori \"" + item.getNama() + "\"?", "Hapus Kategori")) {
            return;
        }
        int id = item.getId();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    context.getKategoriRepository().delete(id);
                } catch (SQLException e) {
                    String pesan = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
                    if (pesan.contains("foreign key") || pesan.contains("constraint")) {
                        throw new SQLException(
                                "Kategori \"" + item.getNama()
                                        + "\" masih digunakan oleh transaksi, sehingga tidak bisa dihapus.", e);
                    }
                    throw e;
                }
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "menghapus kategori", this::refresh);
    }

    private void perbaruiKartu() {
        CardLayout cards = (CardLayout) kartu.getLayout();
        cards.show(kartu, model.getRowCount() == 0 ? "kosong" : "tabel");
    }

    private JFrame frameInduk() {
        Window window = SwingUtilities.getWindowAncestor(this);
        return window instanceof JFrame frame ? frame : null;
    }

    private static class Holder<T> {
        private T nilai;
    }
}
