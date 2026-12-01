package com.github.livingdesease.dompetdeadline.service;

import com.github.livingdesease.dompetdeadline.model.Kategori;
import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.model.Transaksi;
import com.github.livingdesease.dompetdeadline.repository.KategoriRepository;
import com.github.livingdesease.dompetdeadline.repository.TugasRepository;
import com.github.livingdesease.dompetdeadline.repository.TransaksiRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Mengimpor transaksi dari berkas CSV hasil ekspor aplikasi ini.
 * Baris yang sudah ada (tanggal + kategori + jumlah + catatan sama) dilewati.
 */
public class CsvImporter {

    private final KategoriRepository kategoriRepository;
    private final TugasRepository tugasRepository;
    private final TransaksiRepository transaksiRepository;

    public CsvImporter(KategoriRepository kategoriRepository,
                       TugasRepository tugasRepository,
                       TransaksiRepository transaksiRepository) {
        this.kategoriRepository = kategoriRepository;
        this.tugasRepository = tugasRepository;
        this.transaksiRepository = transaksiRepository;
    }

    public int importFrom(Path path) throws IOException, SQLException {
        List<String> baris = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (baris.isEmpty()) {
            throw new IOException("Berkas CSV kosong.");
        }

        List<Kategori> kategori = kategoriRepository.findAll();
        List<Tugas> daftarTugas = tugasRepository.findAll();
        Set<String> sudahAda = new HashSet<>();
        for (Transaksi item : transaksiRepository.findAll()) {
            sudahAda.add(kunci(item.getTanggal(), item.getKategoriNama(),
                    item.getJumlah(), item.getTugasJudul(), item.getCatatan()));
        }

        int berhasil = 0;
        for (int i = 1; i < baris.size(); i++) {
            String isi = baris.get(i).trim();
            if (isi.isEmpty()) {
                continue;
            }
            List<String> kolom = parseBaris(isi);
            if (kolom.size() < 6) {
                throw new IOException("Baris " + (i + 1) + " tidak memiliki 6 kolom.");
            }

            LocalDate tanggal;
            long jumlah;
            try {
                tanggal = LocalDate.parse(kolom.get(0).trim());
                jumlah = Long.parseLong(kolom.get(3).trim());
            } catch (RuntimeException e) {
                throw new IOException("Baris " + (i + 1) + " memiliki tanggal atau jumlah tidak valid.", e);
            }
            if (jumlah <= 0) {
                throw new IOException("Baris " + (i + 1) + " memiliki jumlah yang harus lebih dari 0.");
            }

            String namaKategori = kolom.get(1).trim();
            if (namaKategori.isEmpty()) {
                throw new IOException("Baris " + (i + 1) + " belum memiliki kategori.");
            }
            Kategori kategoriItem = cariAtauBuatKategori(kategori, namaKategori, kolom.get(2));

            String judulTugas = kolom.get(4).trim();
            Integer tugasId = null;
            if (!judulTugas.isEmpty()) {
                Optional<Tugas> tugas = daftarTugas.stream()
                        .filter(t -> t.getJudul().equalsIgnoreCase(judulTugas))
                        .findFirst();
                if (tugas.isPresent()) {
                    tugasId = tugas.get().getId();
                }
            }

            String catatan = kolom.get(5).trim();
            String kunci = kunci(tanggal, namaKategori, jumlah,
                    judulTugas.isEmpty() ? null : judulTugas, catatan);
            if (!sudahAda.add(kunci)) {
                continue;
            }

            Transaksi transaksi = new Transaksi(0, tanggal, jumlah,
                    kategoriItem.getId(), tugasId, catatan.isEmpty() ? null : catatan);
            transaksiRepository.save(transaksi);
            berhasil++;
        }
        return berhasil;
    }

    private Kategori cariAtauBuatKategori(List<Kategori> kategori, String nama, String jenisTeks)
            throws SQLException {
        Optional<Kategori> ada = kategori.stream()
                .filter(k -> k.getNama().equalsIgnoreCase(nama))
                .findFirst();
        if (ada.isPresent()) {
            return ada.get();
        }

        Kategori.Jenis jenis;
        try {
            jenis = Kategori.Jenis.fromDb(jenisTeks.trim());
        } catch (IllegalArgumentException e) {
            jenis = Kategori.Jenis.PENGELUARAN;
        }
        Kategori baru = new Kategori(nama, jenis);
        kategoriRepository.save(baru);

        // SQLite mengisi id otomatis; ambil ulang agar foreign key transaksi valid.
        Kategori tersimpan = kategoriRepository.findAll().stream()
                .filter(k -> k.getNama().equalsIgnoreCase(nama))
                .findFirst()
                .orElseThrow(() -> new SQLException("Kategori baru gagal dibaca: " + nama));
        kategori.add(tersimpan);
        return tersimpan;
    }

    private static String kunci(LocalDate tanggal, String kategori, long jumlah,
                                String tugas, String catatan) {
        return tanggal + "|" + kategori + "|" + jumlah + "|" + tugas + "|" + catatan;
    }

    /** Parser CSV sederhana yang mendukung tanda kutip dan koma di dalam field. */
    static List<String> parseBaris(String baris) {
        List<String> hasil = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean dalamKutip = false;
        for (int i = 0; i < baris.length(); i++) {
            char c = baris.charAt(i);
            if (c == '"') {
                if (dalamKutip && i + 1 < baris.length() && baris.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    dalamKutip = !dalamKutip;
                }
            } else if (c == ',' && !dalamKutip) {
                hasil.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        hasil.add(field.toString());
        return hasil;
    }
}
