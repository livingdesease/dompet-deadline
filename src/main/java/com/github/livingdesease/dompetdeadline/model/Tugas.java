package com.github.livingdesease.dompetdeadline.model;

import java.time.LocalDateTime;

/**
 * Tugas kuliah yang memiliki tenggat dan bisa dihubungkan dengan pengeluaran.
 */
public class Tugas {

    public enum Prioritas {
        TINGGI("tinggi"),
        SEDANG("sedang"),
        RENDAH("rendah");

        private final String nilaiDb;

        Prioritas(String nilaiDb) {
            this.nilaiDb = nilaiDb;
        }

        public String getValue() {
            return nilaiDb;
        }

        public String getLabel() {
            return nilaiDb.substring(0, 1).toUpperCase() + nilaiDb.substring(1);
        }

        public static Prioritas fromDb(String nilai) {
            for (Prioritas prioritas : values()) {
                if (prioritas.nilaiDb.equalsIgnoreCase(nilai)) {
                    return prioritas;
                }
            }
            throw new IllegalArgumentException("Prioritas tidak dikenal: " + nilai);
        }
    }

    private int id;
    private String judul;
    private String mataKuliah;
    private LocalDateTime tenggat;
    private Prioritas prioritas;
    private boolean selesai;

    public Tugas() {
    }

    public Tugas(int id, String judul, String mataKuliah, LocalDateTime tenggat,
                 Prioritas prioritas, boolean selesai) {
        this.id = id;
        this.judul = judul;
        this.mataKuliah = mataKuliah;
        this.tenggat = tenggat;
        this.prioritas = prioritas;
        this.selesai = selesai;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getMataKuliah() {
        return mataKuliah;
    }

    public void setMataKuliah(String mataKuliah) {
        this.mataKuliah = mataKuliah;
    }

    public LocalDateTime getTenggat() {
        return tenggat;
    }

    public void setTenggat(LocalDateTime tenggat) {
        this.tenggat = tenggat;
    }

    public Prioritas getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(Prioritas prioritas) {
        this.prioritas = prioritas;
    }

    public boolean isSelesai() {
        return selesai;
    }

    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }

    @Override
    public String toString() {
        return judul;
    }
}
