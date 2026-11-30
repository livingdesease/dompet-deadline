package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.DompetService;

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
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/** Ringkasan keuangan, grafik pengeluaran, dan tenggat terdekat. */
public class DashboardPanel extends JPanel implements Refreshable {

    private static final DateTimeFormatter FORMAT_TENGGAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AppContext context;
    private final JLabel sisaLabel = new JLabel("-", SwingConstants.CENTER);
    private final JLabel biayaLabel = new JLabel("-", SwingConstants.CENTER);
    private final JLabel mendesakLabel = new JLabel("-", SwingConstants.CENTER);
    private final CategoryBarChart grafik = new CategoryBarChart(Map.of());
    private final DefaultListModel<String> daftarTenggat = new DefaultListModel<>();
    private final JList<String> tenggatList = new JList<>(daftarTenggat);

    public DashboardPanel(AppContext context) {
        this.context = context;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel kartu = new JPanel(new GridLayout(1, 3, 10, 10));
        kartu.add(kartuRingkasan("Sisa uang bulan ini", sisaLabel));
        kartu.add(kartuRingkasan("Total biaya tugas aktif", biayaLabel));
        kartu.add(kartuRingkasan("Jumlah tugas mendesak", mendesakLabel));
        add(kartu, BorderLayout.NORTH);

        JPanel sisiKiri = new JPanel(new BorderLayout());
        sisiKiri.setBorder(BorderFactory.createTitledBorder("Pengeluaran per kategori (bulan ini)"));
        sisiKiri.add(grafik, BorderLayout.CENTER);

        JPanel sisiKanan = new JPanel(new BorderLayout(6, 6));
        sisiKanan.setBorder(BorderFactory.createTitledBorder("Tenggat terdekat"));
        sisiKanan.add(new JLabel("Tiga tugas dengan tenggat paling dekat:"), BorderLayout.NORTH);
        sisiKanan.add(new JScrollPane(tenggatList), BorderLayout.CENTER);

        JPanel tengah = new JPanel(new GridLayout(1, 2, 10, 10));
        tengah.add(sisiKiri);
        tengah.add(sisiKanan);
        add(tengah, BorderLayout.CENTER);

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

    private JPanel kartuRingkasan(String judul, JLabel nilai) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 210, 210)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        JLabel labelJudul = new JLabel(judul, SwingConstants.CENTER);
        labelJudul.setFont(labelJudul.getFont().deriveFont(Font.BOLD, 12f));
        nilai.setFont(nilai.getFont().deriveFont(Font.BOLD, 18f));
        panel.add(labelJudul, BorderLayout.NORTH);
        panel.add(nilai, BorderLayout.CENTER);
        return panel;
    }

    private static class Ringkasan {
        private long sisa;
        private long biayaTugasAktif;
        private int jumlahMendesak;
        private Map<String, Long> pengeluaran = Map.of();
        private List<Tugas> tenggatTerdekat = List.of();
    }

    private static class Holder<T> {
        private T nilai;
    }
}
