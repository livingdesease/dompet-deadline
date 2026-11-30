package com.github.livingdesease.dompetdeadline.model;

import java.time.LocalDate;

/**
 * Satu transaksi pemasukan atau pengeluaran.
 * {@code jumlah} disimpan sebagai rupiah bulat (bukan double).
 */
public class Transaksi {

    private int id;
    private LocalDate tanggal;
    private long jumlah;
    private int kategoriId;
    private Integer tugasId;
    private String catatan;

    /** Diisi repository dari tabel kategori, dipakai untuk perhitungan. */
    private String kategoriJenis;

    /** Diisi repository dari tabel tugas, dipakai untuk tampilan. */
    private String kategoriNama;
    private String tugasJudul;

    public Transaksi() {
    }

    public Transaksi(int id, LocalDate tanggal, long jumlah, int kategoriId,
                     Integer tugasId, String catatan) {
        this.id = id;
        this.tanggal = tanggal;
        this.jumlah = jumlah;
        this.kategoriId = kategoriId;
        this.tugasId = tugasId;
        this.catatan = catatan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public long getJumlah() {
        return jumlah;
    }

    public void setJumlah(long jumlah) {
        this.jumlah = jumlah;
    }

    public int getKategoriId() {
        return kategoriId;
    }

    public void setKategoriId(int kategoriId) {
        this.kategoriId = kategoriId;
    }

    public Integer getTugasId() {
        return tugasId;
    }

    public void setTugasId(Integer tugasId) {
        this.tugasId = tugasId;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public String getKategoriJenis() {
        return kategoriJenis;
    }

    public void setKategoriJenis(String kategoriJenis) {
        this.kategoriJenis = kategoriJenis;
    }

    public String getKategoriNama() {
        return kategoriNama;
    }

    public void setKategoriNama(String kategoriNama) {
        this.kategoriNama = kategoriNama;
    }

    public String getTugasJudul() {
        return tugasJudul;
    }

    public void setTugasJudul(String tugasJudul) {
        this.tugasJudul = tugasJudul;
    }
}
