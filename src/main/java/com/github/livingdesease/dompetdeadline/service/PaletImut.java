package com.github.livingdesease.dompetdeadline.service;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.UIManager;
import java.awt.Color;

/**
 * Palet ungu dari screenshot referensi:
 * #100D1A, #1B1628, #272039, #9B7EDE, #C4B1F2,
 * #6F5A9E, #F4F0FA, dan #A69BB8.
 */
public final class PaletImut {

    public static final Color HITAM_UNGU = new Color(0x10, 0x0D, 0x1A); // #100D1A
    public static final Color UNGU_MALAM = new Color(0x1B, 0x16, 0x28); // #1B1628
    public static final Color UNGU_ARANG = new Color(0x27, 0x20, 0x39); // #272039
    public static final Color UNGU = new Color(0x9B, 0x7E, 0xDE);       // #9B7EDE
    public static final Color UNGU_MUDA = new Color(0xC4, 0xB1, 0xF2);  // #C4B1F2
    public static final Color UNGU_TUA = new Color(0x6F, 0x5A, 0x9E);   // #6F5A9E
    public static final Color LAVENDER = new Color(0xF4, 0xF0, 0xFA);   // #F4F0FA
    public static final Color ABU_UNGU = new Color(0xA6, 0x9B, 0xB8);   // #A69BB8

    /* Nama lama dipertahankan supaya komponen yang sudah ada tidak perlu diubah satu per satu. */
    public static final Color KRIM = LAVENDER;
    public static final Color NAVY = UNGU_MALAM;
    public static final Color ZAITUN = UNGU_TUA;
    public static final Color HIJAU_MUDA = UNGU_MUDA;
    public static final Color BIRU_DEBU = UNGU;
    public static final Color PUTIH_HANGAT = LAVENDER;
    public static final Color KARTU = LAVENDER;
    public static final Color GARIS_LUNAK = UNGU_MUDA;
    public static final Color BAYANG = new Color(0x10, 0x0D, 0x1A, 22);
    public static final Color LACAK = UNGU_MUDA;
    public static final Color HIJAU_MUDA_LANJUT = UNGU_MUDA;
    public static final Color BIRU_MUDA_LANJUT = UNGU;
    public static final Color TEKS_SEKUNDER = ABU_UNGU;

    private static boolean modeGelap;

    private PaletImut() {
    }

    /** Warna semantik yang ikut berubah antara tema terang dan gelap. */
    public static boolean gelap() {
        return modeGelap;
    }

    public static Color latar() {
        return modeGelap ? HITAM_UNGU : LAVENDER;
    }

    public static Color permukaan() {
        return modeGelap ? UNGU_MALAM : LAVENDER;
    }

    public static Color sidebar() {
        return modeGelap ? UNGU_ARANG : HITAM_UNGU;
    }

    public static Color sidebarNonaktif() {
        return modeGelap ? UNGU_MALAM : UNGU_ARANG;
    }

    public static Color teks() {
        return modeGelap ? LAVENDER : UNGU_MALAM;
    }

    public static Color sekunder() {
        return ABU_UNGU;
    }

    public static Color garis() {
        return modeGelap ? UNGU_TUA : UNGU_MUDA;
    }

    public static Color aksen() {
        return UNGU;
    }

    public static Color aksenLunak() {
        return modeGelap ? UNGU_TUA : UNGU_MUDA;
    }

    public static Color aksenTua() {
        return modeGelap ? UNGU : UNGU_TUA;
    }

    public static Color teksAtasAksen() {
        return modeGelap ? HITAM_UNGU : UNGU_MALAM;
    }

    public static Color bayang() {
        return modeGelap ? new Color(0, 0, 0, 70) : BAYANG;
    }

    /** Terapkan palet dan font ke seluruh komponen Swing setelah LookAndFeel dipasang. */
    public static void terapkan(boolean gelap) {
        modeGelap = gelap;
        FontImut.muat();

        UIManager.put("defaultFont", FontImut.teksUi(13f));
        UIManager.put("Label.font", FontImut.teksUi(13f));
        UIManager.put("Button.font", FontImut.teksTebalUi(13f));
        UIManager.put("ToggleButton.font", FontImut.teksTebalUi(13f));
        UIManager.put("CheckBox.font", FontImut.teksUi(13f));
        UIManager.put("RadioButton.font", FontImut.teksUi(13f));
        UIManager.put("TextField.font", FontImut.teksUi(13f));
        UIManager.put("FormattedTextField.font", FontImut.teksUi(13f));
        UIManager.put("PasswordField.font", FontImut.teksUi(13f));
        UIManager.put("Spinner.font", FontImut.teksUi(13f));
        UIManager.put("ComboBox.font", FontImut.teksUi(13f));
        UIManager.put("List.font", FontImut.teksUi(13f));
        UIManager.put("Table.font", FontImut.teksUi(13f));
        UIManager.put("TableHeader.font", FontImut.teksTebalUi(12f));
        UIManager.put("ToolTip.font", FontImut.teksUi(12f));
        UIManager.put("OptionPane.font", FontImut.teksUi(13f));
        UIManager.put("Menu.font", FontImut.teksUi(13f));
        UIManager.put("MenuItem.font", FontImut.teksUi(13f));
        UIManager.put("TitledBorder.font", FontImut.judulUi(13f));

        Color latar = latar();
        Color teks = teks();
        Color panel = permukaan();
        Color pinggir = garis();

        UIManager.put("Panel.background", latar);
        UIManager.put("Label.foreground", teks);
        UIManager.put("ToolBar.background", latar);
        UIManager.put("ScrollPane.background", latar);
        UIManager.put("Viewport.background", latar);
        UIManager.put("MenuBar.background", latar);
        UIManager.put("Menu.background", latar);
        UIManager.put("Menu.foreground", teks);
        UIManager.put("MenuItem.background", latar);
        UIManager.put("MenuItem.foreground", teks);
        UIManager.put("TitledBorder.titleColor", teks);
        UIManager.put("Component.borderColor", garis());
        UIManager.put("Component.focusedBorderColor", aksen());
        UIManager.put("Component.borderWidth", 1);
        UIManager.put("Button.borderWidth", 1);
        UIManager.put("Component.arc", 14);
        UIManager.put("Button.arc", 18);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("CheckBox.arc", 6);

        UIManager.put("Button.background", aksen());
        UIManager.put("Button.foreground", teksAtasAksen());
        UIManager.put("Button.hoverBackground", aksenLunak());
        UIManager.put("Button.pressedBackground", aksenTua());
        UIManager.put("Button.focusedBackground", aksen());

        UIManager.put("TextField.background", panel);
        UIManager.put("TextField.foreground", teks);
        UIManager.put("FormattedTextField.background", panel);
        UIManager.put("FormattedTextField.foreground", teks);
        UIManager.put("PasswordField.background", panel);
        UIManager.put("PasswordField.foreground", teks);
        UIManager.put("Spinner.background", panel);
        UIManager.put("Spinner.foreground", teks);
        UIManager.put("ComboBox.background", panel);
        UIManager.put("ComboBox.foreground", teks);
        UIManager.put("CheckBox.background", latar);
        UIManager.put("CheckBox.foreground", teks);
        UIManager.put("RadioButton.background", latar);
        UIManager.put("RadioButton.foreground", teks);

        UIManager.put("Table.background", panel);
        UIManager.put("Table.foreground", teks);
        UIManager.put("Table.gridColor", pinggir);
        UIManager.put("Table.selectionBackground", aksenLunak());
        UIManager.put("Table.selectionForeground", teksAtasAksen());
        UIManager.put("Table.headerBackground", aksen());
        UIManager.put("Table.headerForeground", teksAtasAksen());

        UIManager.put("List.background", panel);
        UIManager.put("List.foreground", teks);
        UIManager.put("List.selectionBackground", aksenLunak());
        UIManager.put("List.selectionForeground", teksAtasAksen());

        UIManager.put("TabbedPane.background", latar);
        UIManager.put("TabbedPane.foreground", teks);
        UIManager.put("TabbedPane.selectedBackground", aksenLunak());
        UIManager.put("TabbedPane.selectedForeground", teksAtasAksen());
        UIManager.put("TabbedPane.contentAreaColor", latar);
        UIManager.put("TabbedPane.underlineColor", aksenTua());
        UIManager.put("TabbedPane.tabAreaBackground", latar);

        UIManager.put("OptionPane.background", latar);
        UIManager.put("OptionPane.messageForeground", teks);
        UIManager.put("ProgressBar.foreground", aksenTua());
    }

    /** Border lembut untuk komponen yang tidak memakai {@code KartuPanel}. */
    public static javax.swing.border.Border kartu() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(garis(), 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16));
    }

    /** Varian border lembut dengan warna garis tertentu. */
    public static javax.swing.border.Border kartu(Color warna) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(warna, 1, true),
                BorderFactory.createEmptyBorder(16, 16, 16, 16));
    }

    /** Label judul bagian yang tebal tetapi tetap kecil. */
    public static JLabel judulBagian(String teks) {
        JLabel label = new JLabel(teks);
        label.setForeground(teks());
        label.setFont(FontImut.judul(15f));
        return label;
    }

    /** Warna batang grafik yang saling melengkapi dari palet referensi. */
    public static Color warnaBatang(int indeks) {
        Color[] pilihan = modeGelap
                ? new Color[]{UNGU, UNGU_MUDA, UNGU_TUA, ABU_UNGU, LAVENDER}
                : new Color[]{UNGU, UNGU_TUA, UNGU_MUDA, ABU_UNGU, UNGU_MALAM};
        return pilihan[Math.floorMod(indeks, pilihan.length)];
    }
}
