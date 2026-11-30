package com.github.livingdesease.dompetdeadline.model;

/**
 * Gabungan tugas dengan total pengeluaran yang sudah dikeluarkan untuk tugas itu.
 */
public class RekapTugas {

    private final Tugas tugas;
    private final long totalBiaya;

    public RekapTugas(Tugas tugas, long totalBiaya) {
        this.tugas = tugas;
        this.totalBiaya = totalBiaya;
    }

    public Tugas getTugas() {
        return tugas;
    }

    public long getTotalBiaya() {
        return totalBiaya;
    }
}
