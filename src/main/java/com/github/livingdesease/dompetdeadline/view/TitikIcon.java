package com.github.livingdesease.dompetdeadline.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/** Ikon titik kecil yang digambar langsung, jadi tidak bergantung pada font emoji. */
public class TitikIcon implements Icon {

    private final Color warna;
    private final int ukuran;

    public TitikIcon(Color warna) {
        this(warna, 10);
    }

    public TitikIcon(Color warna, int ukuran) {
        this.warna = warna;
        this.ukuran = ukuran;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x, y, ukuran, ukuran);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() {
        return ukuran;
    }

    @Override
    public int getIconHeight() {
        return ukuran;
    }
}
