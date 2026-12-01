package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.service.FontImut;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Sidebar navigasi kiri bergaya Santuary: tenang, bulat, tanpa emoji. */
public class SidebarPanel extends JPanel {

    private static final String[] KUNCI = {
            "dashboard", "transaksi", "tugas", "kategori", "pengaturan"
    };
    private static final String[] MENU = {
            "Dashboard", "Transaksi", "Tugas", "Kategori", "Pengaturan"
    };
    private final Map<String, TombolBulat> tombolMenu = new LinkedHashMap<>();
    private final Consumer<String> padaNavigasi;

    public SidebarPanel(Consumer<String> padaNavigasi, Runnable padaKeluar) {
        this.padaNavigasi = padaNavigasi;

        setLayout(new BorderLayout(8, 8));
        setBackground(PaletImut.sidebar());
        setPreferredSize(new Dimension(214, 0));
        setBorder(BorderFactory.createEmptyBorder(22, 12, 16, 12));

        JPanel logo = new JPanel();
        logo.setLayout(new BoxLayout(logo, BoxLayout.Y_AXIS));
        logo.setOpaque(false);
        JLabel nama = new JLabel("dompet deadline");
        nama.setForeground(PaletImut.teks());
        nama.setFont(FontImut.judul(19f));
        JLabel tagline = new JLabel("uang & tenggat, satu tempat");
        tagline.setForeground(PaletImut.aksen());
        tagline.setFont(FontImut.teks(10f));
        logo.add(nama);
        logo.add(Box.createVerticalStrut(4));
        logo.add(tagline);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        menu.add(Box.createVerticalStrut(22));
        for (int i = 0; i < KUNCI.length; i++) {
            String kunci = KUNCI[i];
            TombolBulat tombol = new TombolBulat(MENU[i],
                    PaletImut.sidebarNonaktif(), PaletImut.teks());
            tombol.setIcon(new TitikIcon(warnaMenu(i)));
            tombol.setIconTextGap(12);
            tombol.setHorizontalAlignment(JLabel.LEFT);
            tombol.setAlignmentX(JLabel.LEFT_ALIGNMENT);
            tombol.addActionListener(e -> {
                pilih(kunci);
                padaNavigasi.accept(kunci);
            });
            tombolMenu.put(kunci, tombol);
            menu.add(tombol);
            menu.add(Box.createVerticalStrut(8));
        }

        JPanel bawah = new JPanel();
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        bawah.setOpaque(false);
        JLabel jejak = new JLabel("dibuat dengan kepedulian");
        jejak.setForeground(PaletImut.sekunder());
        jejak.setFont(FontImut.teks(10f));
        TombolBulat keluar = new TombolBulat("Keluar",
                PaletImut.aksenTua(), PaletImut.teksAtasAksen());
        keluar.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        keluar.addActionListener(e -> padaKeluar.run());
        bawah.add(jejak);
        bawah.add(Box.createVerticalStrut(8));
        bawah.add(keluar);

        add(logo, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        pilih("dashboard");
    }

    /** Tandai satu menu sebagai aktif. */
    public void pilih(String kunci) {
        tombolMenu.forEach((k, tombol) -> {
            boolean aktif = k.equals(kunci);
            tombol.setWarna(aktif ? PaletImut.aksenLunak() : PaletImut.sidebarNonaktif(),
                    aktif ? PaletImut.teksAtasAksen() : PaletImut.teks());
        });
    }

    private static java.awt.Color warnaMenu(int indeks) {
        java.awt.Color[] pilihan = {
                PaletImut.aksenLunak(), PaletImut.aksen(), PaletImut.aksenTua(),
                PaletImut.aksenLunak(), PaletImut.sekunder()
        };
        return pilihan[indeks];
    }
}
