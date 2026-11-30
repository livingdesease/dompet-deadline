package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Transaksi;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Model tabel untuk daftar transaksi. */
public class TransaksiTableModel extends AbstractTableModel {

    private static final String[] KOLOM = {"Tanggal", "Kategori", "Jenis", "Jumlah", "Tugas", "Catatan"};

    private List<Transaksi> data;

    public TransaksiTableModel(List<Transaksi> data) {
        this.data = data == null ? new ArrayList<>() : new ArrayList<>(data);
    }

    public void setData(List<Transaksi> data) {
        this.data = data == null ? new ArrayList<>() : new ArrayList<>(data);
        fireTableDataChanged();
    }

    public Transaksi get(int baris) {
        return data.get(baris);
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return KOLOM[kolom];
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Transaksi item = data.get(baris);
        return switch (kolom) {
            case 0 -> item.getTanggal() == null ? "" : item.getTanggal().toString();
            case 1 -> item.getKategoriNama() == null ? "-" : item.getKategoriNama();
            case 2 -> item.getKategoriJenis() == null ? "-" : item.getKategoriJenis();
            case 3 -> UiUtils.rupiah(item.getJumlah());
            case 4 -> item.getTugasJudul() == null ? "-" : item.getTugasJudul();
            case 5 -> item.getCatatan() == null ? "" : item.getCatatan();
            default -> "";
        };
    }
}
