package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Kategori;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Model tabel untuk daftar kategori. */
public class KategoriTableModel extends AbstractTableModel {

    private static final String[] KOLOM = {"Nama", "Jenis"};

    private List<Kategori> data;

    public KategoriTableModel(List<Kategori> data) {
        this.data = data == null ? new ArrayList<>() : new ArrayList<>(data);
    }

    public void setData(List<Kategori> data) {
        this.data = data == null ? new ArrayList<>() : new ArrayList<>(data);
        fireTableDataChanged();
    }

    public Kategori get(int baris) {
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
        Kategori item = data.get(baris);
        return switch (kolom) {
            case 0 -> item.getNama();
            case 1 -> item.getJenis() == null ? "-" : item.getJenis().getLabel();
            default -> "";
        };
    }
}
