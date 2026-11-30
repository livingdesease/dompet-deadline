package com.github.livingdesease.dompetdeadline.repository;

import com.github.livingdesease.dompetdeadline.model.Transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Semua SQL untuk tabel transaksi hanya ada di kelas ini. */
public class TransaksiRepository {

    private static final String SELECT_DASAR = """
            SELECT tr.id, tr.tanggal, tr.jumlah, tr.kategori_id, tr.tugas_id, tr.catatan,
                   k.jenis AS kategori_jenis, k.nama AS kategori_nama,
                   tg.judul AS tugas_judul
            FROM transaksi tr
            JOIN kategori k ON k.id = tr.kategori_id
            LEFT JOIN tugas tg ON tg.id = tr.tugas_id
            """;

    public List<Transaksi> findAll() throws SQLException {
        String sql = SELECT_DASAR + " ORDER BY tr.tanggal DESC, tr.id DESC";
        return query(sql, statement -> { });
    }

    public List<Transaksi> findByBulan(YearMonth bulan) throws SQLException {
        String sql = SELECT_DASAR + " WHERE substr(tr.tanggal, 1, 7) = ? ORDER BY tr.tanggal DESC, tr.id DESC";
        return query(sql, statement -> statement.setString(1, bulan.toString()));
    }

    public Optional<Transaksi> findById(int id) throws SQLException {
        String sql = SELECT_DASAR + " WHERE tr.id = ?";
        List<Transaksi> hasil = query(sql, statement -> statement.setInt(1, id));
        return hasil.isEmpty() ? Optional.empty() : Optional.of(hasil.get(0));
    }

    public void save(Transaksi transaksi) throws SQLException {
        if (transaksi.getId() == 0) {
            String sql = "INSERT INTO transaksi(tanggal, jumlah, kategori_id, tugas_id, catatan) " +
                    "VALUES (?, ?, ?, ?, ?)";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                isiParameter(statement, transaksi, 1);
                statement.executeUpdate();
            }
        } else {
            String sql = "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, " +
                    "tugas_id = ?, catatan = ? WHERE id = ?";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                isiParameter(statement, transaksi, 1);
                statement.setInt(6, transaksi.getId());
                statement.executeUpdate();
            }
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private interface ParameterSetter {
        void atur(PreparedStatement statement) throws SQLException;
    }

    private List<Transaksi> query(String sql, ParameterSetter setter) throws SQLException {
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setter.atur(statement);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Object nilaiTugasId = result.getObject("tugas_id");
                    Integer tugasId = nilaiTugasId == null
                            ? null
                            : ((Number) nilaiTugasId).intValue();
                    Transaksi transaksi = new Transaksi(
                            result.getInt("id"),
                            LocalDate.parse(result.getString("tanggal")),
                            result.getLong("jumlah"),
                            result.getInt("kategori_id"),
                            tugasId,
                            result.getString("catatan"));
                    transaksi.setKategoriJenis(result.getString("kategori_jenis"));
                    transaksi.setKategoriNama(result.getString("kategori_nama"));
                    transaksi.setTugasJudul(result.getString("tugas_judul"));
                    hasil.add(transaksi);
                }
            }
        }
        return hasil;
    }

    private static void isiParameter(PreparedStatement statement, Transaksi transaksi, int awal)
            throws SQLException {
        statement.setString(awal, transaksi.getTanggal().toString());
        statement.setLong(awal + 1, transaksi.getJumlah());
        statement.setInt(awal + 2, transaksi.getKategoriId());
        if (transaksi.getTugasId() == null) {
            statement.setNull(awal + 3, Types.INTEGER);
        } else {
            statement.setInt(awal + 3, transaksi.getTugasId());
        }
        statement.setString(awal + 4, transaksi.getCatatan());
    }
}
