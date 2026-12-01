package com.github.livingdesease.dompetdeadline.service;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Font;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Menjaga palet dan font bundling tetap sesuai referensi. */
class TampilanTest {

    @Test
    void paletMengikutiReferensi() {
        assertEquals(new Color(0x10, 0x0D, 0x1A), PaletImut.HITAM_UNGU);
        assertEquals(new Color(0x9B, 0x7E, 0xDE), PaletImut.UNGU);
        assertEquals(new Color(0xC4, 0xB1, 0xF2), PaletImut.UNGU_MUDA);
        assertEquals(new Color(0xF4, 0xF0, 0xFA), PaletImut.LAVENDER);
    }

    @Test
    void paletMengikutiModeGelap() {
        try {
            PaletImut.terapkan(false);
            assertEquals(PaletImut.LAVENDER, PaletImut.latar());
            assertEquals(PaletImut.UNGU_MALAM, PaletImut.teks());

            PaletImut.terapkan(true);
            assertEquals(PaletImut.HITAM_UNGU, PaletImut.latar());
            assertEquals(PaletImut.UNGU_ARANG, PaletImut.sidebar());
            assertEquals(PaletImut.LAVENDER, PaletImut.teks());
        } finally {
            PaletImut.terapkan(false);
        }
    }

    @Test
    void fontNunitoDanNunitoSansTersedia() {
        Font judul = FontImut.judul(18f);
        Font teks = FontImut.teks(13f);
        Font tebal = FontImut.teksTebal(13f);

        assertTrue(judul.getFontName().startsWith("Nunito"));
        assertTrue(judul.getFontName().contains("Bold"));
        assertTrue(teks.getFamily().startsWith("Nunito Sans"));
        assertTrue(tebal.getFontName().contains("Bold"));
    }
}
