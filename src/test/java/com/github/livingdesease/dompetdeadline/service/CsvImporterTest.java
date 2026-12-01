package com.github.livingdesease.dompetdeadline.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvImporterTest {

    @Test
    void parseBarisMendukungKomaDanTandaKutipGanda() {
        String baris = "2026-01-01,\"Makan, siang\",pengeluaran,125000,,\"catatan \"\"penting\"\"\"";

        List<String> kolom = CsvImporter.parseBaris(baris);

        assertEquals(6, kolom.size());
        assertEquals("2026-01-01", kolom.get(0));
        assertEquals("Makan, siang", kolom.get(1));
        assertEquals("125000", kolom.get(3));
        assertEquals("", kolom.get(4));
        assertEquals("catatan \"penting\"", kolom.get(5));
    }
}
