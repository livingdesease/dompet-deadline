package com.github.livingdesease.dompetdeadline.service;

import com.github.livingdesease.dompetdeadline.model.Kategori;
import com.github.livingdesease.dompetdeadline.model.RekapTugas;
import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.model.Transaksi;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit test untuk logika perhitungan murni di DompetService. */
class DompetServiceTest {

    @Test
    void sisaUangHanyaMenghitungBulanTerpilih() {
        List<Transaksi> transaksi = List.of(
                transaksi(1, "2026-01-05", 5_000_000, "pemasukan", "Gaji", null),
                transaksi(2, "2026-01-10", 1_500_000, "pengeluaran", "Kuliah", null),
                transaksi(3, "2026-01-12", 500_000, "pengeluaran", "Makan", null),
                transaksi(4, "2026-02-01", 9_999_999, "pemasukan", "Gaji", null));

        assertEquals(3_000_000L, DompetService.hitungSisaUang(YearMonth.of(2026, 1), transaksi));
        assertEquals(9_999_999L, DompetService.hitungSisaUang(YearMonth.of(2026, 2), transaksi));
    }

    @Test
    void totalBiayaHanyaUntukTugasAktif() {
        List<Tugas> tugas = List.of(
                tugas(1, "Tugas contoh", false),
                tugas(2, "Skripsi", true));

        List<Transaksi> transaksi = List.of(
                transaksi(1, "2026-01-05", 200_000, "pengeluaran", "Kuliah", 1),
                transaksi(2, "2026-01-06", 300_000, "pengeluaran", "Kuliah", 2),
                transaksi(3, "2026-01-07", 100_000, "pemasukan", "Uang Saku", 1));

        assertEquals(200_000L, DompetService.hitungTotalBiayaTugasAktif(tugas, transaksi));
    }

    @Test
    void tugasMendesakTermasukYangTerlewatDanTidakDuplikatSelesai() {
        LocalDateTime sekarang = LocalDateTime.of(2026, 1, 1, 10, 0);
        List<Tugas> tugas = List.of(
                tugas(1, "Deadline 12 jam", false, sekarang.plusHours(12)),
                tugas(2, "Deadline 25 jam", false, sekarang.plusHours(25)),
                tugas(3, "Sudah selesai", true, sekarang.plusHours(1)),
                tugas(4, "Terlewat", false, sekarang.minusHours(2)));

        List<Tugas> hasil = DompetService.tugasMendesak(tugas, sekarang);

        assertEquals(2, hasil.size());
        assertEquals(4, hasil.get(0).getId());
        assertEquals(1, hasil.get(1).getId());
    }

    @Test
    void rekapTugasMenjumlahkanBiayaPerTugas() {
        List<Tugas> tugas = List.of(tugas(1, "Laporan", false), tugas(2, "Presentasi", false));
        List<Transaksi> transaksi = List.of(
                transaksi(1, "2026-01-05", 75_000, "pengeluaran", "Kuliah", 1),
                transaksi(2, "2026-01-06", 25_000, "pengeluaran", "Kuliah", 1),
                transaksi(3, "2026-01-07", 40_000, "pengeluaran", "Kuliah", 2));

        List<RekapTugas> hasil = DompetService.buatRekap(tugas, transaksi);

        assertEquals(100_000L, hasil.get(0).getTotalBiaya());
        assertEquals(40_000L, hasil.get(1).getTotalBiaya());
    }

    @Test
    void pengeluaranPerKategoriDikelompokkanPerBulan() {
        List<Transaksi> transaksi = List.of(
                transaksi(1, "2026-01-05", 75_000, "pengeluaran", "Makan", null),
                transaksi(2, "2026-01-06", 25_000, "pengeluaran", "Makan", null),
                transaksi(3, "2026-01-07", 40_000, "pengeluaran", "Transport", null),
                transaksi(4, "2026-01-08", 100_000, "pemasukan", "Gaji", null),
                transaksi(5, "2026-02-01", 999_000, "pengeluaran", "Makan", null));

        Map<String, Long> hasil = DompetService.hitungPengeluaranPerKategori(
                YearMonth.of(2026, 1), transaksi);

        assertEquals(100_000L, hasil.get("Makan"));
        assertEquals(40_000L, hasil.get("Transport"));
        assertTrue(!hasil.containsKey("Gaji"));
    }

    private static Transaksi transaksi(int id, String tanggal, long jumlah,
                                       String jenis, String namaKategori, Integer tugasId) {
        Transaksi item = new Transaksi(id, LocalDate.parse(tanggal), jumlah, 1, tugasId, "catatan");
        item.setKategoriJenis(jenis);
        item.setKategoriNama(namaKategori);
        return item;
    }

    private static Tugas tugas(int id, String judul, boolean selesai) {
        return tugas(id, judul, selesai, LocalDateTime.of(2026, 1, 20, 23, 59));
    }

    private static Tugas tugas(int id, String judul, boolean selesai, LocalDateTime tenggat) {
        return new Tugas(id, judul, "PBO", tenggat, Tugas.Prioritas.SEDANG, selesai);
    }
}
