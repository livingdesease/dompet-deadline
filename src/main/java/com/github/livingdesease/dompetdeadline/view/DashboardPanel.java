package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.DompetService;
import com.github.livingdesease.dompetdeadline.service.FontImut;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Ringkasan keuangan, kalender, grafik, dan tenggat dengan kartu lembut. */
public class DashboardPanel extends JPanel implements Refreshable {

    private static final DateTimeFormatter FORMAT_TENGGAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter FORMAT_BULAN =
            DateTimeFormatter.ofPattern("MMM yyyy", new Locale("id", "ID"));

    private final AppContext context;
    private final JLabel sisaLabel = new JLabel("-", SwingConstants.CENTER);
    private final JLabel biayaLabel = new JLabel("-", SwingConstants.CENTER);
    private final JLabel mendesakLabel = new JLabel("-", SwingConstants.CENTER);
    private final CategoryBarChart grafik = new CategoryBarChart(Map.of());
    private final KalenderPanel kalender = new KalenderPanel();
    private final JComboBox<YearMonth> pilihBulan = new JComboBox<>();
    private final DefaultListModel<String> daftarTenggat = new DefaultListModel<>();
    private final JList<String> tenggatList = new JList<>(daftarTenggat);
    private long urutanGrafik;

    public DashboardPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout());
        setBackground(PaletImut.latar());
        grafik.setBackground(PaletImut.permukaan());
        siapkanPemilihBulan();

        JPanel konten = new JPanel(new BorderLayout(14, 14));
        konten.setBackground(PaletImut.latar());
        konten.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel kartu = new JPanel(new GridLayout(1, 3, 14, 14));
        kartu.setOpaque(false);
        kartu.add(kartuRingkasan("Sisa uang bulan ini", sisaLabel, PaletImut.aksen()));
        kartu.add(kartuRingkasan("Total biaya tugas aktif", biayaLabel, PaletImut.aksenTua()));
        kartu.add(kartuRingkasan("Tugas mendesak", mendesakLabel, PaletImut.aksenLunak()));
        konten.add(kartu, BorderLayout.NORTH);

        JPanel sisiKiri = new KartuPanel();
        sisiKiri.setLayout(new BorderLayout(8, 8));

        JPanel judulGrafik = new JPanel(new BorderLayout(8, 0));
        judulGrafik.setOpaque(false);
        judulGrafik.add(judulBagian("Pengeluaran per kategori", PaletImut.aksen()),
                BorderLayout.WEST);

        JPanel kontrolBulan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        kontrolBulan.setOpaque(false);
        JLabel labelBulan = new JLabel("Bulan:");
        labelBulan.setFont(FontImut.teks(11f));
        labelBulan.setForeground(PaletImut.sekunder());
        kontrolBulan.add(labelBulan);
        kontrolBulan.add(pilihBulan);
        judulGrafik.add(kontrolBulan, BorderLayout.EAST);

        sisiKiri.add(judulGrafik, BorderLayout.NORTH);
        sisiKiri.add(grafik, BorderLayout.CENTER);
        sisiKiri.add(kalender, BorderLayout.SOUTH);

        JPanel sisiKanan = new KartuPanel();
        sisiKanan.setLayout(new BorderLayout(8, 8));
        sisiKanan.add(judulBagian("Tenggat terdekat", PaletImut.aksenTua()), BorderLayout.NORTH);
        JScrollPane daftarScroll = new JScrollPane(tenggatList);
        daftarScroll.setBorder(BorderFactory.createEmptyBorder());
        daftarScroll.getViewport().setOpaque(false);
        sisiKanan.add(daftarScroll, BorderLayout.CENTER);
        JLabel catatan = new JLabel("Tugas dengan tenggat kurang dari 24 jam mendapat pengingat");
        catatan.setForeground(PaletImut.sekunder());
        catatan.setFont(FontImut.teks(11f));
        sisiKanan.add(catatan, BorderLayout.SOUTH);

        JPanel bawah = new JPanel(new GridLayout(1, 2, 14, 14));
        bawah.setOpaque(false);
        bawah.add(sisiKiri);
        bawah.add(sisiKanan);
        konten.add(bawah, BorderLayout.CENTER);

        JScrollPane halaman = new JScrollPane(konten);
        halaman.setBorder(null);
        halaman.getViewport().setBackground(PaletImut.latar());
        add(halaman, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        Holder<Ringkasan> hasil = new Holder<>();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                DompetService service = context.getDompetService();
                YearMonth bulan = YearMonth.now();
                Ringkasan ringkasan = new Ringkasan();
                ringkasan.sisa = service.sisaUangBulan(bulan);
                ringkasan.biayaTugasAktif = service.totalBiayaTugasAktif();
                ringkasan.jumlahMendesak = service.tugasMendesak(LocalDateTime.now()).size();
                ringkasan.tenggatTerdekat = service.tigaTenggatTerdekat();
                ringkasan.semuaTugasAktif = context.getTugasRepository().findPending();
                hasil.nilai = ringkasan;
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "memuat dashboard", () -> {
            Ringkasan ringkasan = hasil.nilai;
            sisaLabel.setText(UiUtils.rupiah(ringkasan.sisa));
            biayaLabel.setText(UiUtils.rupiah(ringkasan.biayaTugasAktif));
            mendesakLabel.setText(String.valueOf(ringkasan.jumlahMendesak));
            muatGrafik(bulanTerpilih());
            kalender.setData(ringkasan.semuaTugasAktif);
            daftarTenggat.clear();
            if (ringkasan.tenggatTerdekat.isEmpty()) {
                daftarTenggat.addElement("Belum ada tugas yang belum selesai.");
            } else {
                for (Tugas tugas : ringkasan.tenggatTerdekat) {
                    String tenggat = tugas.getTenggat() == null
                            ? "-" : tugas.getTenggat().format(FORMAT_TENGGAT);
                    daftarTenggat.addElement(tugas.getJudul() + " — " + tenggat);
                }
            }
        });
    }

    private void siapkanPemilihBulan() {
        for (int i = 11; i >= 0; i--) {
            pilihBulan.addItem(YearMonth.now().minusMonths(i));
        }
        pilihBulan.setSelectedItem(YearMonth.now());
        pilihBulan.setFont(FontImut.teks(11f));
        pilihBulan.setBackground(PaletImut.permukaan());
        pilihBulan.setForeground(PaletImut.teks());
        pilihBulan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof YearMonth bulan) {
                    setText(bulan.format(FORMAT_BULAN));
                }
                return this;
            }
        });
        pilihBulan.addActionListener(event -> muatGrafik(bulanTerpilih()));
    }

    private YearMonth bulanTerpilih() {
        YearMonth bulan = (YearMonth) pilihBulan.getSelectedItem();
        return bulan == null ? YearMonth.now() : bulan;
    }

    /** Memuat ulang grafik sesuai bulan yang dipilih tanpa mengubah kartu ringkasan. */
    private void muatGrafik(YearMonth bulan) {
        if (bulan == null) {
            return;
        }
        long urutan = ++urutanGrafik;
        Holder<Map<String, Long>> hasil = new Holder<>();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                hasil.nilai = context.getDompetService().pengeluaranPerKategori(bulan);
                return null;
            }
        };
        UiUtils.jalankan(this, worker, "memuat grafik", () -> {
            if (urutan == urutanGrafik) {
                grafik.setData(hasil.nilai);
            }
        });
    }

    private JPanel kartuRingkasan(String judul, JLabel nilai, Color aksen) {
        JPanel panel = new KartuPanel();
        panel.setLayout(new BorderLayout(8, 8));

        JLabel labelJudul = new JLabel(judul, SwingConstants.CENTER);
        labelJudul.setIcon(new TitikIcon(aksen, 9));
        labelJudul.setIconTextGap(9);
        labelJudul.setForeground(PaletImut.sekunder());
        labelJudul.setFont(FontImut.teksTebal(12f));

        nilai.setForeground(PaletImut.teks());
        nilai.setFont(FontImut.judul(21f));

        panel.add(labelJudul, BorderLayout.NORTH);
        panel.add(nilai, BorderLayout.CENTER);
        return panel;
    }

    private JLabel judulBagian(String teks, Color aksen) {
        JLabel label = PaletImut.judulBagian(teks);
        label.setIcon(new TitikIcon(aksen, 9));
        label.setIconTextGap(10);
        return label;
    }

    private static class Ringkasan {
        private long sisa;
        private long biayaTugasAktif;
        private int jumlahMendesak;
        private List<Tugas> tenggatTerdekat = List.of();
        private List<Tugas> semuaTugasAktif = List.of();
    }

    private static class Holder<T> {
        private T nilai;
    }
}
