package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.service.FontImut;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Grafik batang horizontal sederhana dengan palet imut, sumbu nilai,
 * dan batang membulat. Digambar sendiri tanpa pustaka grafik.
 */
public class CategoryBarChart extends JPanel {

    private static final int TINGGI_MINIMUM = 260;
    private static final int TINGGI_PER_KATEGORI = 24;

    private Map<String, Long> data = Map.of();

    public CategoryBarChart(Map<String, Long> data) {
        setData(data);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setFont(FontImut.teks(12f));
        setForeground(PaletImut.teks());
    }

    public void setData(Map<String, Long> data) {
        this.data = data == null ? new LinkedHashMap<>() : new LinkedHashMap<>(data);
        int tinggi = Math.max(TINGGI_MINIMUM, 70 + this.data.size() * TINGGI_PER_KATEGORI);
        Dimension ukuran = new Dimension(520, tinggi);
        if (!ukuran.equals(getPreferredSize())) {
            setPreferredSize(ukuran);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
            revalidate();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            FontMetrics metrik = g2.getFontMetrics();

            if (data.isEmpty()) {
                String pesan = "Belum ada pengeluaran pada bulan ini";
                int x = (getWidth() - metrik.stringWidth(pesan)) / 2;
                g2.setColor(PaletImut.sekunder());
                g2.drawString(pesan, Math.max(4, x), getHeight() / 2);
                return;
            }

            int lebar = getWidth();
            int tinggi = getHeight();
            if (lebar < 140 || tinggi < 100) {
                return;
            }

            long nilaiMaksimum = 1;
            for (long nilai : data.values()) {
                nilaiMaksimum = Math.max(nilaiMaksimum, nilai);
            }
            long skala = skalaMaksimum(nilaiMaksimum);

            int atas = 16;
            int bawah = 38;
            int kiri = 12;
            for (String nama : data.keySet()) {
                String teks = nama == null ? "Tanpa kategori" : nama;
                kiri = Math.max(kiri, metrik.stringWidth(teks) + 16);
            }
            kiri = Math.min(Math.max(kiri, 90), Math.max(90, lebar / 2 - 30));

            int lebarLabelNilai = metrik.stringWidth(UiUtils.rupiah(skala));
            int kanan = Math.min(Math.max(lebarLabelNilai + 14, 70), Math.max(70, lebar / 2 - 30));
            int lebarArea = lebar - kiri - kanan;
            int dasar = tinggi - bawah;
            int tinggiArea = dasar - atas;
            if (lebarArea < 40 || tinggiArea < 20) {
                return;
            }

            // Sumbu dan grid nilai.
            g2.setColor(PaletImut.garis());
            g2.drawLine(kiri, atas, kiri, dasar);
            g2.drawLine(kiri, dasar, kiri + lebarArea, dasar);

            long[] nilaiTick = {0, skala / 2, skala};
            Color latar = getBackground() == null ? PaletImut.permukaan() : getBackground();
            int dasarTeksSumbu = dasar + metrik.getAscent() + 10;
            for (long nilai : nilaiTick) {
                int x = kiri + (int) (nilai * lebarArea / skala);
                g2.setColor(PaletImut.garis());
                g2.drawLine(x, atas, x, dasar);
                g2.drawLine(x, dasar, x, dasar + 4);

                String label = UiUtils.rupiah(nilai);
                int lebarTeks = metrik.stringWidth(label);
                int xTeks = x - lebarTeks / 2;
                if (nilai == 0) {
                    xTeks = kiri - lebarTeks - 6;
                } else if (nilai == skala) {
                    xTeks = kiri + lebarArea - lebarTeks;
                }
                xTeks = Math.max(2, Math.min(xTeks, lebar - lebarTeks - 2));
                g2.setColor(latar);
                g2.fillRect(xTeks - 2, dasarTeksSumbu - metrik.getAscent(),
                        lebarTeks + 4, metrik.getHeight());
                g2.setColor(PaletImut.teks());
                g2.drawString(label, xTeks, dasarTeksSumbu);
            }
            g2.setColor(PaletImut.garis());

            int tinggiBaris = Math.min(36, Math.max(8, tinggiArea / data.size()));
            int tinggiBatang = Math.max(5, (int) (tinggiBaris * 0.5));
            int y = atas + Math.max(0, (tinggiArea - tinggiBaris * data.size()) / 2);
            int indeks = 0;

            for (Map.Entry<String, Long> entri : data.entrySet()) {
                String nama = entri.getKey() == null ? "Tanpa kategori" : entri.getKey();
                long nilai = entri.getValue() == null ? 0L : entri.getValue();
                String labelNilai = UiUtils.rupiah(nilai);

                int dasarTeks = y + tinggiBaris / 2 + metrik.getAscent() / 3;
                int posisiBatang = y + (tinggiBaris - tinggiBatang) / 2;

                g2.setColor(PaletImut.sekunder());
                g2.drawString(potong(metrik, nama, kiri - 14), 6, dasarTeks);

                g2.setColor(PaletImut.garis());
                g2.fillRoundRect(kiri, posisiBatang, lebarArea, tinggiBatang,
                        tinggiBatang, tinggiBatang);

                int panjang = nilai <= 0 ? 0 : (int) Math.min(lebarArea,
                        Math.max(2L, nilai * lebarArea / skala));
                if (panjang > 0) {
                    g2.setColor(PaletImut.warnaBatang(indeks));
                    g2.fillRoundRect(kiri, posisiBatang, panjang, tinggiBatang,
                            tinggiBatang, tinggiBatang);
                }

                int lebarLabel = metrik.stringWidth(labelNilai);
                int xLabel = kiri + panjang + 6;
                boolean labelDiDalam = false;
                if (xLabel + lebarLabel > lebar - 4) {
                    if (panjang > lebarLabel + 12) {
                        xLabel = kiri + panjang - lebarLabel - 6;
                        labelDiDalam = true;
                    } else {
                        xLabel = lebar - lebarLabel - 4;
                    }
                }
                g2.setColor(labelDiDalam ? PaletImut.teksAtasAksen() : getForeground());
                g2.drawString(labelNilai, xLabel, dasarTeks);

                indeks++;
                y += tinggiBaris;
            }
        } finally {
            g2.dispose();
        }
    }

    /** Membulatkan skala ke nilai sumbu yang mudah dibaca: 1, 2, 2.5, 5, atau 10. */
    static long skalaMaksimum(long nilai) {
        if (nilai <= 0) {
            return 1;
        }
        long pangkat = 1;
        while (pangkat <= Long.MAX_VALUE / 10 && pangkat * 10 <= nilai) {
            pangkat *= 10;
        }
        long faktor = Math.max(1, pangkat / 10);
        long normalX10 = nilai / faktor;
        long pembulatanX10;
        if (normalX10 <= 10) {
            pembulatanX10 = 10;
        } else if (normalX10 <= 20) {
            pembulatanX10 = 20;
        } else if (normalX10 <= 25) {
            pembulatanX10 = 25;
        } else if (normalX10 <= 50) {
            pembulatanX10 = 50;
        } else {
            pembulatanX10 = 100;
        }
        return pembulatanX10 * faktor;
    }

    private static String potong(FontMetrics metrik, String teks, int lebarMaksimum) {
        if (teks == null || teks.isEmpty()) {
            return "";
        }
        if (lebarMaksimum <= 0 || metrik.stringWidth(teks) <= lebarMaksimum) {
            return teks;
        }
        String elipsis = "…";
        int batas = Math.max(0, lebarMaksimum - metrik.stringWidth(elipsis));
        StringBuilder hasil = new StringBuilder();
        for (char c : teks.toCharArray()) {
            if (metrik.stringWidth(hasil.toString() + c) > batas) {
                break;
            }
            hasil.append(c);
        }
        return hasil.append(elipsis).toString();
    }
}
