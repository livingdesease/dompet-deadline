package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Kartu dengan sudut benar-benar membulat dan bayangan lembut, bergaya Santuary. */
public class KartuPanel extends JPanel {

    private final Color isi;
    private final Color garis;
    private final int radius;

    public KartuPanel() {
        this(PaletImut.permukaan());
    }

    public KartuPanel(Color isi) {
        this(isi, PaletImut.garis(), 22);
    }

    public KartuPanel(Color isi, Color garis, int radius) {
        this.isi = isi;
        this.garis = garis;
        this.radius = radius;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int lebar = getWidth() - 2;
            int tinggi = getHeight() - 2;
            if (lebar <= 0 || tinggi <= 0) {
                return;
            }
            g2.setColor(PaletImut.bayang());
            g2.fillRoundRect(2, 5, lebar - 2, tinggi - 2, radius, radius);
            g2.setColor(isi);
            g2.fillRoundRect(0, 0, lebar, tinggi, radius, radius);
            if (garis != null) {
                g2.setColor(garis);
                g2.drawRoundRect(0, 0, lebar, tinggi, radius, radius);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
