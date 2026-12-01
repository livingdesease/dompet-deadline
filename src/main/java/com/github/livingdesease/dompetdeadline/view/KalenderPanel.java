package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.service.FontImut;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Kalender bulan berjalan dengan penanda tenggat, tanpa glyph emoji. */
public class KalenderPanel extends JPanel {

    private static final String[] HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
    private static final DateTimeFormatter FORMAT_JUDUL =
            DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("id", "ID"));

    private final JLabel judul = PaletImut.judulBagian("Kalender");
    private final JPanel grid = new JPanel(new GridLayout(0, 7, 4, 4));
    private List<Tugas> daftarTugas = List.of();

    public KalenderPanel() {
        setLayout(new BorderLayout(6, 6));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        grid.setOpaque(false);
        add(judul, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        render();
    }

    public KalenderPanel(List<Tugas> daftarTugas) {
        this();
        setData(daftarTugas);
    }

    /** Ganti daftar tugas dan gambar ulang penanda tenggatnya. */
    public void setData(List<Tugas> daftarTugas) {
        this.daftarTugas = daftarTugas == null ? List.of() : daftarTugas;
        render();
    }

    private void render() {
        judul.setText("Kalender " + YearMonth.now().format(FORMAT_JUDUL));
        grid.removeAll();

        for (String namaHari : HARI) {
            JLabel label = new JLabel(namaHari, JLabel.CENTER);
            label.setForeground(PaletImut.sekunder());
            label.setFont(FontImut.teksTebal(10f));
            grid.add(label);
        }

        YearMonth bulan = YearMonth.now();
        LocalDate hariIni = LocalDate.now();
        Set<LocalDate> tenggat = new HashSet<>();
        for (Tugas tugas : daftarTugas) {
            if (tugas.getTenggat() != null) {
                tenggat.add(tugas.getTenggat().toLocalDate());
            }
        }

        int offset = bulan.atDay(1).getDayOfWeek().getValue() - 1;
        for (int i = 0; i < offset; i++) {
            grid.add(new JLabel(""));
        }

        for (int hari = 1; hari <= bulan.lengthOfMonth(); hari++) {
            LocalDate tanggal = bulan.atDay(hari);
            boolean hariIniSekarang = tanggal.equals(hariIni);
            boolean adaTenggat = tenggat.contains(tanggal);
            JLabel label = new JLabel(String.valueOf(hari), JLabel.CENTER);
            label.setOpaque(true);
            label.setBackground(hariIniSekarang ? PaletImut.aksen()
                    : adaTenggat ? PaletImut.aksenLunak() : PaletImut.permukaan());
            label.setForeground(hariIniSekarang || adaTenggat
                    ? PaletImut.teksAtasAksen() : PaletImut.teks());
            label.setBorder(BorderFactory.createLineBorder(PaletImut.garis(), 1, true));
            label.setFont(hariIniSekarang || adaTenggat
                    ? FontImut.teksTebal(11f) : FontImut.teks(11f));
            grid.add(label);
        }

        grid.revalidate();
        grid.repaint();
    }
}
