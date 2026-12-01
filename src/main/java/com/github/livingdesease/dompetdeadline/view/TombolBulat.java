package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.service.FontImut;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Tombol dengan sudut pil yang digambar sendiri, tanpa glyph emoji. */
public class TombolBulat extends JButton {

    private Color dasar;
    private Color teks;
    private Color hover;

    public TombolBulat(String label) {
        this(label, PaletImut.aksen(), PaletImut.teksAtasAksen());
    }

    public TombolBulat(String label, Color dasar, Color teks) {
        super(label);
        this.dasar = dasar;
        this.teks = teks;
        this.hover = dasar.brighter();
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        setFont(FontImut.teksTebal(13f));
        setForeground(teks);
    }

    /** Ganti warna tombol, dipakai menu sidebar saat status aktif berubah. */
    public void setWarna(Color dasar, Color teks) {
        this.dasar = dasar;
        this.teks = teks;
        this.hover = dasar.brighter();
        setForeground(teks);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int lebar = getWidth() - 1;
        int tinggi = getHeight() - 1;
        if (lebar <= 0 || tinggi <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color warna = !isEnabled() ? PaletImut.garis()
                    : getModel().isPressed() ? dasar.darker()
                    : getModel().isRollover() ? hover : dasar;
            g2.setColor(warna);
            int radius = Math.min(18, tinggi / 2);
            g2.fillRoundRect(0, 0, lebar, tinggi, radius, radius);
            setForeground(!isEnabled() ? PaletImut.sekunder() : teks);
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
