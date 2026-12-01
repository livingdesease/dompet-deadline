package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Kategori;
import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.model.Transaksi;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.CsvExporter;
import com.github.livingdesease.dompetdeadline.service.PaletImut;
import com.github.livingdesease.dompetdeadline.service.CsvImporter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToolBar;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import java.util.List;

/** Panel CRUD transaksi dengan ekspor CSV dan empty state. */
public class TransaksiPanel extends JPanel implements Refreshable {

    private final AppContext context;
    private final TransaksiTableModel model = new TransaksiTableModel(List.of());
    private final JTable tabel = new JTable(model);
    private final JPanel kartu = new JPanel(new CardLayout());
    private final TombolBulat ubahButton = new TombolBulat("Ubah");
    private final TombolBulat hapusButton = new TombolBulat("Hapus",
            PaletImut.permukaan(), PaletImut.teks());

    public TransaksiPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        TombolBulat tambahButton = new TombolBulat("Tambah",
                PaletImut.aksen(), PaletImut.teksAtasAksen());
        TombolBulat imporButton = new TombolBulat("Impor CSV",
                PaletImut.permukaan(), PaletImut.teks());
        TombolBulat eksporButton = new TombolBulat("Ekspor CSV",
                PaletImut.permukaan(), PaletImut.teks());
        tambahButton.addActionListener(e -> bukaDialog(null));
        imporButton.addActionListener(e -> impor());
        ubahButton.addActionListener(e -> {
            Transaksi item = pilihan();
            if (item != null) {
                bukaDialog(item);
            }
        });
        hapusButton.addActionListener(e -> hapus());
        eksporButton.addActionListener(e -> ekspor());

        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        toolbar.setOpaque(false);
        toolbar.add(tambahButton);
        toolbar.add(ubahButton);
        toolbar.add(hapusButton);
        toolbar.addSeparator();
        toolbar.add(imporButton);
        toolbar.add(eksporButton);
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
        kartu.add(new JLabel("Belum ada transaksi. Klik Tambah untuk mulai mencatat.",
                javax.swing.SwingConstants.CENTER), "kosong");
        add(kartu, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        Holder<List<Transaksi>> hasil = new Holder<>();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                hasil.nilai = context.getTransaksiRepository().findAll();
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "memuat transaksi", () -> {
            model.setData(hasil.nilai);
            perbaruiKartu();
        });
    }

    private void bukaDialog(Transaksi existing) {
        DataForm data = new DataForm();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                data.kategori = context.getKategoriRepository().findAll();
                data.tugas = context.getTugasRepository().findAll();
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "memuat data form transaksi", () -> {
            TransaksiDialog dialog = new TransaksiDialog(
                    frameInduk(), data.kategori, data.tugas, existing);
            if (!dialog.tampilkan() || dialog.getTransaksi() == null) {
                return;
            }
            Transaksi tersimpan = dialog.getTransaksi();
            SwingWorker<Void, Void> penyimpan = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    context.getTransaksiRepository().save(tersimpan);
                    return null;
                }
            };
            UiUtils.jalankan(TransaksiPanel.this, penyimpan, "menyimpan transaksi",
                    TransaksiPanel.this::refresh);
        });
    }

    private Transaksi pilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            UiUtils.info(this, "Pilih transaksi terlebih dahulu.", "Transaksi");
            return null;
        }
        return model.get(tabel.convertRowIndexToModel(baris));
    }

    private void hapus() {
        Transaksi item = pilihan();
        if (item == null) {
            return;
        }
        if (!UiUtils.konfirmasi(this,
                "Hapus transaksi " + (item.getKategoriNama() == null ? "" : item.getKategoriNama())
                        + " sebesar " + UiUtils.rupiah(item.getJumlah()) + "?",
                "Hapus Transaksi")) {
            return;
        }
        int id = item.getId();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                context.getTransaksiRepository().delete(id);
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "menghapus transaksi", this::refresh);
    }

    private void ekspor() {
        Holder<List<Transaksi>> hasil = new Holder<>();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                hasil.nilai = context.getDompetService().semuaTransaksi();
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "menyiapkan ekspor CSV",
                () -> CsvExporter.export(TransaksiPanel.this, hasil.nilai));
    }

    private void impor() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih berkas CSV untuk diimpor");
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        Holder<Integer> hasil = new Holder<>();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                CsvImporter importer = new CsvImporter(
                        context.getKategoriRepository(),
                        context.getTugasRepository(),
                        context.getTransaksiRepository());
                hasil.nilai = importer.importFrom(path);
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "mengimpor CSV", () -> {
            refresh();
            UiUtils.info(this,
                    hasil.nilai + " transaksi berhasil diimpor. Baris yang sudah ada dilewati.",
                    "Impor CSV");
        });
    }

    private void perbaruiKartu() {
        CardLayout cards = (CardLayout) kartu.getLayout();
        cards.show(kartu, model.getRowCount() == 0 ? "kosong" : "tabel");
    }

    private JFrame frameInduk() {
        Window window = SwingUtilities.getWindowAncestor(this);
        return window instanceof JFrame frame ? frame : null;
    }

    private static class DataForm {
        private List<Kategori> kategori = List.of();
        private List<Tugas> tugas = List.of();
    }

    private static class Holder<T> {
        private T nilai;
    }
}
