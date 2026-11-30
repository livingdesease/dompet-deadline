package com.github.livingdesease.dompetdeadline.service;

import com.github.livingdesease.dompetdeadline.model.Kategori;
import com.github.livingdesease.dompetdeadline.model.RekapTugas;
import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.model.Transaksi;
import com.github.livingdesease.dompetdeadline.repository.TugasRepository;
import com.github.livingdesease.dompetdeadline.repository.TransaksiRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Logika bisnis Dompet Deadline. Method static dibuat murni agar mudah di-unit-test
 * tanpa membuka database; method instance mengambil data dari repository.
 */
public class DompetService {

    private final TransaksiRepository transaksiRepository;
    private final TugasRepository tugasRepository;

    public DompetService(TransaksiRepository transaksiRepository, TugasRepository tugasRepository) {
        this.transaksiRepository = transaksiRepository;
        this.tugasRepository = tugasRepository;
    }

    public long sisaUangBulan(YearMonth bulan) throws SQLException {
        return hitungSisaUang(bulan, transaksiRepository.findAll());
    }

    public long totalBiayaTugasAktif() throws SQLException {
        return hitungTotalBiayaTugasAktif(tugasRepository.findAll(), transaksiRepository.findAll());
    }

    public List<RekapTugas> rekapTugas() throws SQLException {
        return buatRekap(tugasRepository.findAll(), transaksiRepository.findAll());
    }

    public List<Tugas> tigaTenggatTerdekat() throws SQLException {
        List<Tugas> hasil = new ArrayList<>(tugasRepository.findPending());
        hasil.sort(Comparator.comparing(Tugas::getTenggat));
        return hasil.size() > 3 ? hasil.subList(0, 3) : hasil;
    }

    public List<Tugas> tugasMendesak(LocalDateTime now) throws SQLException {
        return tugasMendesak(tugasRepository.findPending(), now);
    }

    public Map<String, Long> pengeluaranPerKategori(YearMonth bulan) throws SQLException {
        return hitungPengeluaranPerKategori(bulan, transaksiRepository.findAll());
    }

    public List<Transaksi> semuaTransaksi() throws SQLException {
        return transaksiRepository.findAll();
    }

    /** Sisa uang = total pemasukan - total pengeluaran pada bulan yang dipilih. */
    public static long hitungSisaUang(YearMonth bulan, List<Transaksi> transaksi) {
        long total = 0;
        for (Transaksi item : transaksi) {
            if (item.getTanggal() == null || !bulan.equals(YearMonth.from(item.getTanggal()))) {
                continue;
            }
            if (adalahPemasukan(item)) {
                total += item.getJumlah();
            } else {
                total -= item.getJumlah();
            }
        }
        return total;
    }

    /** Total pengeluaran yang dihubungkan ke tugas yang belum selesai. */
    public static long hitungTotalBiayaTugasAktif(List<Tugas> tugas, List<Transaksi> transaksi) {
        Set<Integer> idAktif = new HashSet<>();
        for (Tugas item : tugas) {
            if (!item.isSelesai()) {
                idAktif.add(item.getId());
            }
        }
        long total = 0;
        for (Transaksi item : transaksi) {
            if (item.getTugasId() != null && idAktif.contains(item.getTugasId()) && !adalahPemasukan(item)) {
                total += item.getJumlah();
            }
        }
        return total;
    }

    /** Tugas belum selesai yang tenggatnya sudah lewat atau masih dalam 24 jam ke depan. */
    public static List<Tugas> tugasMendesak(List<Tugas> tugas, LocalDateTime now) {
        LocalDateTime batas = now.plusHours(24);
        List<Tugas> hasil = new ArrayList<>();
        for (Tugas item : tugas) {
            if (!item.isSelesai() && item.getTenggat() != null && !item.getTenggat().isAfter(batas)) {
                hasil.add(item);
            }
        }
        hasil.sort(Comparator.comparing(Tugas::getTenggat));
        return hasil;
    }

    /** Pengeluaran per kategori untuk grafik batang. */
    public static Map<String, Long> hitungPengeluaranPerKategori(YearMonth bulan, List<Transaksi> transaksi) {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Transaksi item : transaksi) {
            if (adalahPemasukan(item) || item.getTanggal() == null
                    || !bulan.equals(YearMonth.from(item.getTanggal()))) {
                continue;
            }
            String nama = item.getKategoriNama() == null ? "Tanpa kategori" : item.getKategoriNama();
            hasil.merge(nama, item.getJumlah(), Long::sum);
        }
        return hasil;
    }

    /** Gabungan tugas dengan total biaya yang sudah dipakai untuk tugas tersebut. */
    public static List<RekapTugas> buatRekap(List<Tugas> tugas, List<Transaksi> transaksi) {
        Map<Integer, Long> biayaPerTugas = new HashMap<>();
        for (Transaksi item : transaksi) {
            if (item.getTugasId() == null || adalahPemasukan(item)) {
                continue;
            }
            biayaPerTugas.merge(item.getTugasId(), item.getJumlah(), Long::sum);
        }
        List<RekapTugas> hasil = new ArrayList<>();
        for (Tugas item : tugas) {
            hasil.add(new RekapTugas(item, biayaPerTugas.getOrDefault(item.getId(), 0L)));
        }
        return hasil;
    }

    private static boolean adalahPemasukan(Transaksi transaksi) {
        return Kategori.Jenis.PEMASUKAN.getValue().equalsIgnoreCase(transaksi.getKategoriJenis());
    }
}
