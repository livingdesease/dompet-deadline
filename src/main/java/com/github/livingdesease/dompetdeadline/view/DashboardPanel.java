package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.DompetService;
import com.github.livingdesease.dompetdeadline.service.FontImut;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** Ringkasan keuangan, kalender, grafik, dan tenggat dengan kartu lembut. */
public class DashboardPanel extends JPanel implements Refreshable {

    private static final DateTimeFormatter FORMAT_TENGGAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AppContext context;
    private final JLabel sisaLabel = new JLabel("-", SwingConstants.CENTER);
    private final JLabel biayaLabel = new JLabel("-", SwingConstants.CENTER);
    private final JLabel mendesakLabel = new JLabel("-", SwingConstants.CENTER);
    private final CategoryBarChart grafik = new CategoryBarChart(Map.of());
    private final KalenderPanel kalender = new KalenderPanel();
    private final DefaultListModel<String> daftarTenggat = new DefaultListModel<>();
    private final JList<String> tenggatList = new JList<>(daftarTenggat);

    public DashboardPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout());
        setBackground(PaletImut.latar());
        grafik.setBackground(PaletImut.permukaan());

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
        sisiKiri.add(judulBagian("Pengeluaran per kategori", PaletImut.aksen()),
                BorderLayout.NORTH);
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
                ringkasan.pengeluaran = service.pengeluaranPerKategori(bulan);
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
            grafik.setData(ringkasan.pengeluaran);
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
        private Map<String, Long> pengeluaran = Map.of();
        private List<Tugas> tenggatTerdekat = List.of();
        private List<Tugas> semuaTugasAktif = List.of();
    }

    private static class Holder<T> {
        private T nilai;
    }
}
