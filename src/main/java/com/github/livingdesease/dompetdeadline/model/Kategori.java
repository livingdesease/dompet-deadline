package com.github.livingdesease.dompetdeadline.model;

/**
 * Kategori transaksi, misalnya "Makan" atau "Bayar SPP".
 */
public class Kategori {

    public enum Jenis {
        PEMASUKAN("pemasukan"),
        PENGELUARAN("pengeluaran");

        private final String nilaiDb;

        Jenis(String nilaiDb) {
            this.nilaiDb = nilaiDb;
        }

        public String getValue() {
            return nilaiDb;
        }

        public String getLabel() {
            return nilaiDb.substring(0, 1).toUpperCase() + nilaiDb.substring(1);
        }

        public static Jenis fromDb(String nilai) {
            for (Jenis jenis : values()) {
                if (jenis.nilaiDb.equalsIgnoreCase(nilai)) {
                    return jenis;
                }
            }
            throw new IllegalArgumentException("Jenis kategori tidak dikenal: " + nilai);
        }
    }

    private int id;
    private String nama;
    private Jenis jenis;

    public Kategori() {
    }

    public Kategori(int id, String nama, Jenis jenis) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
    }

    public Kategori(String nama, Jenis jenis) {
        this(0, nama, jenis);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public Jenis getJenis() {
        return jenis;
    }

    public void setJenis(Jenis jenis) {
        this.jenis = jenis;
    }

    @Override
    public String toString() {
        return nama;
    }
}
