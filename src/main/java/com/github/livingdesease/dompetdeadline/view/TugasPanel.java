package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.RekapTugas;
import com.github.livingdesease.dompetdeadline.model.Tugas;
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
import java.util.List;

/** Panel CRUD tugas dengan aksi tandai selesai. */
public class TugasPanel extends JPanel implements Refreshable {

    private final AppContext context;
    private final TugasTableModel model = new TugasTableModel(List.of());
    private final JTable tabel = new JTable(model);
    private final JPanel kartu = new JPanel(new CardLayout());
    private final TombolBulat ubahButton = new TombolBulat("Ubah");
    private final TombolBulat hapusButton = new TombolBulat("Hapus",
            PaletImut.permukaan(), PaletImut.teks());
    private final TombolBulat selesaiButton = new TombolBulat("Tandai selesai",
            PaletImut.aksenLunak(), PaletImut.teksAtasAksen());

    public TugasPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        TombolBulat tambahButton = new TombolBulat("Tambah",
                PaletImut.aksen(), PaletImut.teksAtasAksen());
        tambahButton.addActionListener(e -> bukaDialog(null));
        ubahButton.addActionListener(e -> {
            RekapTugas item = pilihan();
            if (item != null) {
                bukaDialog(item.getTugas());
            }
        });
        hapusButton.addActionListener(e -> hapus());
        selesaiButton.addActionListener(e -> tandaiSelesai());

        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        toolbar.setOpaque(false);
        toolbar.add(tambahButton);
        toolbar.add(ubahButton);
        toolbar.add(hapusButton);
        toolbar.addSeparator();
        toolbar.add(selesaiButton);
        add(toolbar, BorderLayout.NORTH);

        tabel.setAutoCreateRowSorter(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean adaPilihan = tabel.getSelectedRow() >= 0;
                ubahButton.setEnabled(adaPilihan);
                hapusButton.setEnabled(adaPilihan);
                selesaiButton.setEnabled(adaPilihan);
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
                bukaDialog(model.get(tabel.convertRowIndexToModel(baris)).getTugas());
            }
        });

        kartu.add(new JScrollPane(tabel), "tabel");
        kartu.add(new JLabel("Belum ada tugas. Klik Tambah untuk membuat tugas baru.",
                SwingConstants.CENTER), "kosong");
        add(kartu, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        Holder<List<RekapTugas>> hasil = new Holder<>();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                hasil.nilai = context.getDompetService().rekapTugas();
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "memuat tugas", () -> {
            model.setData(hasil.nilai);
            perbaruiKartu();
        });
    }

    private void bukaDialog(Tugas existing) {
        TugasDialog dialog = new TugasDialog(frameInduk(), existing);
        if (!dialog.tampilkan() || dialog.getTugas() == null) {
            return;
        }
        Tugas tersimpan = dialog.getTugas();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                context.getTugasRepository().save(tersimpan);
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "menyimpan tugas", this::refresh);
    }

    private RekapTugas pilihan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            UiUtils.info(this, "Pilih tugas terlebih dahulu.", "Tugas");
            return null;
        }
        return model.get(tabel.convertRowIndexToModel(baris));
    }

    private void hapus() {
        RekapTugas item = pilihan();
        if (item == null) {
            return;
        }
        if (!UiUtils.konfirmasi(this,
                "Hapus tugas \"" + item.getTugas().getJudul() + "\"?", "Hapus Tugas")) {
            return;
        }
        int id = item.getTugas().getId();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                context.getTugasRepository().delete(id);
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "menghapus tugas", this::refresh);
    }

    private void tandaiSelesai() {
        RekapTugas item = pilihan();
        if (item == null) {
            return;
        }
        int id = item.getTugas().getId();
        boolean selesai = !item.getTugas().isSelesai();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                context.getTugasRepository().tandaiSelesai(id, selesai);
                return null;
            }
        };
        UiUtils.jalankan(this, worker,
                selesai ? "menandai tugas selesai" : "membatalkan status selesai", this::refresh);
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
