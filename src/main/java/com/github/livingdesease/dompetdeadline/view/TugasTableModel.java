package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.RekapTugas;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Model tabel untuk rekap tugas dan total biayanya. */
public class TugasTableModel extends AbstractTableModel {

    private static final String[] KOLOM = {
            "Judul", "Mata Kuliah", "Tenggat", "Prioritas", "Selesai", "Total Biaya"
    };

    private List<RekapTugas> data;

    public TugasTableModel(List<RekapTugas> data) {
        this.data = data == null ? new ArrayList<>() : new ArrayList<>(data);
    }

    public void setData(List<RekapTugas> data) {
        this.data = data == null ? new ArrayList<>() : new ArrayList<>(data);
        fireTableDataChanged();
    }

    public RekapTugas get(int baris) {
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
        RekapTugas rekap = data.get(baris);
        return switch (kolom) {
            case 0 -> rekap.getTugas().getJudul();
            case 1 -> rekap.getTugas().getMataKuliah();
            case 2 -> rekap.getTugas().getTenggat() == null ? "-" : rekap.getTugas().getTenggat().toString();
            case 3 -> rekap.getTugas().getPrioritas() == null ? "-" : rekap.getTugas().getPrioritas().getLabel();
            case 4 -> rekap.getTugas().isSelesai() ? "Ya" : "Tidak";
            case 5 -> UiUtils.rupiah(rekap.getTotalBiaya());
            default -> "";
        };
    }
}
