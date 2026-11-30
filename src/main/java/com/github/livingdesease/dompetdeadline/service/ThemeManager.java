package com.github.livingdesease.dompetdeadline.service;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.UIManager;
import java.util.prefs.Preferences;

/** Mengelola tema terang/gelap dengan FlatLaf dan menyimpan pilihan pengguna. */
public final class ThemeManager {

    public static final String SISTEM = "sistem";
    public static final String TERANG = "terang";
    public static final String GELAP = "gelap";

    private static final Preferences PREFERENCES =
            Preferences.userNodeForPackage(ThemeManager.class);
    private static final String KUNCI_TEMA = "tema";

    private ThemeManager() {
    }

    public static String temaSaatIni() {
        return PREFERENCES.get(KUNCI_TEMA, SISTEM);
    }

    public static void simpanTema(String tema) {
        PREFERENCES.put(KUNCI_TEMA, tema);
    }

    public static void terapkanTersimpan() {
        try {
            terapkan(temaSaatIni());
        } catch (Exception e) {
            // Fallback ke look and feel bawaan bila tema gagal diterapkan.
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Biarkan Swing memakai look and feel default.
            }
        }
    }

    public static void terapkan(String tema) throws Exception {
        switch (tema) {
            case TERANG -> UIManager.setLookAndFeel(new FlatLightLaf());
            case GELAP -> UIManager.setLookAndFeel(new FlatDarkLaf());
            default -> UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
    }
}
