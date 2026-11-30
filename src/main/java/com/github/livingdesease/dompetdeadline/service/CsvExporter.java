package com.github.livingdesease.dompetdeadline.service;

import com.github.livingdesease.dompetdeadline.model.Transaksi;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Ekspor seluruh transaksi ke CSV lewat dialog pilih lokasi simpan. */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static void export(Component parent, List<Transaksi> transaksi) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan transaksi ke CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new java.io.File("transaksi-dompet-deadline.csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();
        String nama = path.getFileName().toString();
        if (!nama.toLowerCase().endsWith(".csv")) {
            path = path.resolveSibling(nama + ".csv");
        }

        try {
            tulis(path, transaksi);
            JOptionPane.showMessageDialog(parent,
                    "Transaksi berhasil diekspor ke:\n" + path,
                    "Ekspor CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                    "Gagal menulis berkas CSV: " + e.getMessage(),
                    "Ekspor CSV", JOptionPane.ERROR_MESSAGE);
        }
    }

    static void tulis(Path path, List<Transaksi> transaksi) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("tanggal,kategori,jenis,jumlah,tugas,catatan");
            writer.newLine();
            for (Transaksi item : transaksi) {
                writer.write(String.join(",",
                        aman(item.getTanggal() == null ? "" : item.getTanggal().toString()),
                        aman(item.getKategoriNama()),
                        aman(item.getKategoriJenis()),
                        aman(String.valueOf(item.getJumlah())),
                        aman(item.getTugasJudul()),
                        aman(item.getCatatan())));
                writer.newLine();
            }
        }
    }

    private static String aman(String nilai) {
        String teks = nilai == null ? "" : nilai;
        if (teks.contains(",") || teks.contains("\"") || teks.contains("\n")) {
            return "\"" + teks.replace("\"", "\"\"") + "\"";
        }
        return teks;
    }
}
