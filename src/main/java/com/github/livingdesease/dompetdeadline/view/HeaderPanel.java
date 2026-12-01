package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.service.FontImut;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Header sapaan dan tanggal, bergaya tenang seperti Santuary. */
public class HeaderPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", new Locale("id", "ID"));

    private final JLabel sapaan = new JLabel();
    private final JLabel tanggal = new JLabel();

    public HeaderPanel() {
        setLayout(new BorderLayout(12, 6));
        setBackground(PaletImut.latar());
        setBorder(BorderFactory.createEmptyBorder(20, 22, 14, 22));

        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setOpaque(false);

        sapaan.setForeground(PaletImut.teks());
        sapaan.setFont(FontImut.judul(22f));
        sapaan.setAlignmentX(LEFT_ALIGNMENT);

        tanggal.setForeground(PaletImut.sekunder());
        tanggal.setFont(FontImut.teks(12f));
        tanggal.setAlignmentX(LEFT_ALIGNMENT);

        teks.add(sapaan);
        teks.add(Box.createVerticalStrut(4));
        teks.add(tanggal);

        JPanel chip = new KartuPanel(PaletImut.aksenLunak(), PaletImut.garis(), 18);
        chip.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel isiChip = new JLabel("Catat dulu, deadline kemudian");
        isiChip.setIcon(new TitikIcon(PaletImut.aksenTua(), 8));
        isiChip.setIconTextGap(10);
        isiChip.setForeground(PaletImut.teksAtasAksen());
        isiChip.setFont(FontImut.teksTebal(12f));
        chip.add(isiChip);

        add(teks, BorderLayout.WEST);
        add(chip, BorderLayout.EAST);
        perbarui();
    }

    /** Perbarui sapaan sesuai waktu saat data di-refresh. */
    public void perbarui() {
        int jam = LocalTime.now().getHour();
        String pembuka = jam < 11 ? "Selamat pagi" : jam < 15 ? "Selamat siang"
                : jam < 18 ? "Selamat sore" : "Selamat malam";
        sapaan.setText(pembuka + ", semangat hari ini!");
        tanggal.setText(LocalDate.now().format(FORMAT_TANGGAL));
    }
}
