package com.github.livingdesease.dompetdeadline.service;

import javax.swing.plaf.FontUIResource;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.InputStream;

/**
 * Font Nunito dan Nunito Sans yang dibundling bersama aplikasi.
 *
 * <p>File statis Regular/Bold dibuat dari font variable Google Fonts supaya
 * Java Swing mendapat outline tebal yang benar, bukan hasil synthesize.
 * Lisensi OFL ikut disertakan di {@code src/main/resources/fonts}.</p>
 */
public final class FontImut {

    private static final String DASAR = "/fonts/";

    private static Font nunito = new Font("Nunito", Font.PLAIN, 13);
    private static Font nunitoBold = nunito;
    private static Font nunitoSans = new Font("Nunito Sans", Font.PLAIN, 13);
    private static Font nunitoSansBold = nunitoSans;
    private static boolean dimuat;

    private FontImut() {
    }

    /** Muat keempat font sekali, lalu daftarkan ke GraphicsEnvironment. */
    public static synchronized void muat() {
        if (dimuat) {
            return;
        }
        nunito = baca("Nunito-Regular.ttf", "Nunito");
        nunitoBold = baca("Nunito-Bold.ttf", "Nunito");
        nunitoSans = baca("NunitoSans-Regular.ttf", "Nunito Sans");
        nunitoSansBold = baca("NunitoSans-Bold.ttf", "Nunito Sans");

        GraphicsEnvironment lingkungan = GraphicsEnvironment.getLocalGraphicsEnvironment();
        lingkungan.registerFont(nunito);
        lingkungan.registerFont(nunitoBold);
        lingkungan.registerFont(nunitoSans);
        lingkungan.registerFont(nunitoSansBold);
        dimuat = true;
    }

    private static Font baca(String nama, String cadangan) {
        try (InputStream masuk = FontImut.class.getResourceAsStream(DASAR + nama)) {
            if (masuk == null) {
                return new Font(cadangan, Font.PLAIN, 13);
            }
            return Font.createFont(Font.TRUETYPE_FONT, masuk).deriveFont(13f);
        } catch (Exception ignored) {
            return new Font(cadangan, Font.PLAIN, 13);
        }
    }

    /** Nunito Bold untuk judul, angka besar, dan identitas aplikasi. */
    public static Font judul(float ukuran) {
        muat();
        return nunitoBold.deriveFont(ukuran);
    }

    public static FontUIResource judulUi(float ukuran) {
        return new FontUIResource(judul(ukuran));
    }

    /** Nunito Sans Regular untuk teks antarmuka sehari-hari. */
    public static Font teks(float ukuran) {
        muat();
        return nunitoSans.deriveFont(ukuran);
    }

    public static FontUIResource teksUi(float ukuran) {
        return new FontUIResource(teks(ukuran));
    }

    /** Nunito Sans Bold untuk label yang perlu ditekankan. */
    public static Font teksTebal(float ukuran) {
        muat();
        return nunitoSansBold.deriveFont(ukuran);
    }

    public static FontUIResource teksTebalUi(float ukuran) {
        return new FontUIResource(teksTebal(ukuran));
    }
}
