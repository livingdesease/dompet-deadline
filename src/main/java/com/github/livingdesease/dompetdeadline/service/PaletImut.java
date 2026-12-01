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

    private PaletImut() {
    }

    /** Terapkan palet dan font ke seluruh komponen Swing setelah LookAndFeel dipasang. */
    public static void terapkan(boolean gelap) {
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

        Color latar = gelap ? HITAM_UNGU : LAVENDER;
        Color teks = gelap ? LAVENDER : UNGU_MALAM;
        Color panel = gelap ? UNGU_ARANG : LAVENDER;
        Color pinggir = gelap ? UNGU_TUA : UNGU_MUDA;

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
        UIManager.put("Component.borderColor", GARIS_LUNAK);
        UIManager.put("Component.focusedBorderColor", UNGU);
        UIManager.put("Component.borderWidth", 1);
        UIManager.put("Button.borderWidth", 1);
        UIManager.put("Component.arc", 14);
        UIManager.put("Button.arc", 18);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("CheckBox.arc", 6);

        UIManager.put("Button.background", gelap ? UNGU_TUA : UNGU);
        UIManager.put("Button.foreground", gelap ? LAVENDER : UNGU_MALAM);
        UIManager.put("Button.hoverBackground", gelap ? UNGU : UNGU_MUDA);
        UIManager.put("Button.pressedBackground", gelap ? UNGU_TUA : UNGU_MUDA);
        UIManager.put("Button.focusedBackground", gelap ? UNGU_TUA : UNGU);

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
        UIManager.put("Table.selectionBackground", UNGU_MUDA);
        UIManager.put("Table.selectionForeground", UNGU_MALAM);
        UIManager.put("Table.headerBackground", UNGU);
        UIManager.put("Table.headerForeground", UNGU_MALAM);

        UIManager.put("List.background", panel);
        UIManager.put("List.foreground", teks);
        UIManager.put("List.selectionBackground", UNGU_MUDA);
        UIManager.put("List.selectionForeground", UNGU_MALAM);

        UIManager.put("TabbedPane.background", latar);
        UIManager.put("TabbedPane.foreground", teks);
        UIManager.put("TabbedPane.selectedBackground", UNGU_MUDA);
        UIManager.put("TabbedPane.selectedForeground", UNGU_MALAM);
        UIManager.put("TabbedPane.contentAreaColor", latar);
        UIManager.put("TabbedPane.underlineColor", UNGU_TUA);
        UIManager.put("TabbedPane.tabAreaBackground", latar);

        UIManager.put("OptionPane.background", latar);
        UIManager.put("OptionPane.messageForeground", teks);
        UIManager.put("ProgressBar.foreground", UNGU_TUA);
    }

    /** Border lembut untuk komponen yang tidak memakai {@code KartuPanel}. */
    public static javax.swing.border.Border kartu() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS_LUNAK, 1, true),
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
        label.setForeground(UNGU_MALAM);
        label.setFont(FontImut.judul(15f));
        return label;
    }

    /** Warna batang grafik yang saling melengkapi dari palet referensi. */
    public static Color warnaBatang(int indeks) {
        Color[] pilihan = {UNGU, UNGU_TUA, UNGU_MUDA, ABU_UNGU, UNGU_MALAM};
        return pilihan[Math.floorMod(indeks, pilihan.length)];
    }
}
