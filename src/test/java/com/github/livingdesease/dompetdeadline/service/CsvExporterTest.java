package com.github.livingdesease.dompetdeadline.service;

import com.github.livingdesease.dompetdeadline.model.Transaksi;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvExporterTest {

    @TempDir
    Path folder;

    @Test
    void tulisMenghasilkanHeaderDanMengamankanKomaSertaTandaKutip() throws IOException {
        Path berkas = folder.resolve("transaksi.csv");
        Transaksi item = new Transaksi(1, LocalDate.of(2026, 1, 5), 125_000,
                1, null, "catatan \"penting\"");
        item.setKategoriNama("Makan, siang");
        item.setKategoriJenis("pengeluaran");

        CsvExporter.tulis(berkas, List.of(item));

        String isi = Files.readString(berkas);
        assertTrue(isi.startsWith("tanggal,kategori,jenis,jumlah,tugas,catatan"));
        assertTrue(isi.contains("\"Makan, siang\""));
        assertTrue(isi.contains("\"catatan \"\"penting\"\"\""));
    }
}
