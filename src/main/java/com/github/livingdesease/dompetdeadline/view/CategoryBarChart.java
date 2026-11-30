package com.github.livingdesease.dompetdeadline.view;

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

/** Grafik batang horizontal sederhana untuk pengeluaran per kategori. */
public class CategoryBarChart extends JPanel {

    private static final Color WARNA_BATANG = new Color(54, 108, 184);

    private Map<String, Long> data = Map.of();

    public CategoryBarChart(Map<String, Long> data) {
        setData(data);
        setPreferredSize(new Dimension(520, 260));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    public void setData(Map<String, Long> data) {
        this.data = data == null ? new LinkedHashMap<>() : new LinkedHashMap<>(data);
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
                String pesan = "Belum ada pengeluaran bulan ini";
                int x = (getWidth() - metrik.stringWidth(pesan)) / 2;
                g2.setColor(getForeground());
                g2.drawString(pesan, Math.max(4, x), getHeight() / 2);
                return;
            }

            int atas = 12;
            int bawah = 12;
            int kiri = 150;
            int kanan = 100;
            int lebarArea = getWidth() - kiri - kanan;
            int tinggiArea = getHeight() - atas - bawah;
            if (lebarArea < 40 || tinggiArea < 12) {
                return;
            }

            long maksimum = 1;
            for (long nilai : data.values()) {
                maksimum = Math.max(maksimum, nilai);
            }

            int tinggiBaris = Math.max(14, tinggiArea / data.size());
            int tinggiBatang = Math.max(7, (int) (tinggiBaris * 0.55));
            int y = atas;
            for (Map.Entry<String, Long> entri : data.entrySet()) {
                if (y + tinggiBaris > getHeight() - bawah) {
                    break;
                }
                String nama = entri.getKey() == null ? "Tanpa kategori" : entri.getKey();
                long nilai = entri.getValue();
                String label = UiUtils.rupiah(nilai);
                long panjang = Math.min(lebarArea, Math.max(1, nilai * lebarArea / maksimum));
                int posisiBatang = y + (tinggiBaris - tinggiBatang) / 2;
                int dasarTeks = y + tinggiBaris / 2 + metrik.getAscent() / 3;

                g2.setColor(getForeground());
                g2.drawString(nama, 6, dasarTeks);
                g2.setColor(WARNA_BATANG);
                g2.fillRect(kiri, posisiBatang, (int) panjang, tinggiBatang);
                g2.setColor(getForeground());
                g2.drawString(label, kiri + (int) panjang + 6, dasarTeks);
                y += tinggiBaris;
            }
        } finally {
            g2.dispose();
        }
    }
}
