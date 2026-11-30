package com.github.livingdesease.dompetdeadline.repository;

import com.github.livingdesease.dompetdeadline.model.Tugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Semua SQL untuk tabel tugas hanya ada di kelas ini. */
public class TugasRepository {

    static final DateTimeFormatter FORMAT_TENGGAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public List<Tugas> findAll() throws SQLException {
        String sql = "SELECT id, judul, mata_kuliah, tenggat, prioritas, selesai " +
                "FROM tugas ORDER BY selesai ASC, tenggat ASC";
        List<Tugas> hasil = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                hasil.add(map(result));
            }
        }
        return hasil;
    }

    public List<Tugas> findPending() throws SQLException {
        String sql = "SELECT id, judul, mata_kuliah, tenggat, prioritas, selesai " +
                "FROM tugas WHERE selesai = 0 ORDER BY tenggat ASC";
        List<Tugas> hasil = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                hasil.add(map(result));
            }
        }
        return hasil;
    }

    public Optional<Tugas> findById(int id) throws SQLException {
        String sql = "SELECT id, judul, mata_kuliah, tenggat, prioritas, selesai FROM tugas WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(map(result));
                }
            }
        }
        return Optional.empty();
    }

    public void save(Tugas tugas) throws SQLException {
        if (tugas.getId() == 0) {
            String sql = "INSERT INTO tugas(judul, mata_kuliah, tenggat, prioritas, selesai) " +
                    "VALUES (?, ?, ?, ?, ?)";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                isiParameter(statement, tugas, 1);
                statement.setInt(5, tugas.isSelesai() ? 1 : 0);
                statement.executeUpdate();
            }
        } else {
            String sql = "UPDATE tugas SET judul = ?, mata_kuliah = ?, tenggat = ?, " +
                    "prioritas = ?, selesai = ? WHERE id = ?";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                isiParameter(statement, tugas, 1);
                statement.setInt(5, tugas.isSelesai() ? 1 : 0);
                statement.setInt(6, tugas.getId());
                statement.executeUpdate();
            }
        }
    }

    public void tandaiSelesai(int id, boolean selesai) throws SQLException {
        String sql = "UPDATE tugas SET selesai = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, selesai ? 1 : 0);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM tugas WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private static void isiParameter(PreparedStatement statement, Tugas tugas, int awal) throws SQLException {
        statement.setString(awal, tugas.getJudul().trim());
        statement.setString(awal + 1, tugas.getMataKuliah().trim());
        statement.setString(awal + 2, tugas.getTenggat().format(FORMAT_TENGGAT));
        statement.setString(awal + 3, tugas.getPrioritas().getValue());
    }

    private static Tugas map(ResultSet result) throws SQLException {
        return new Tugas(
                result.getInt("id"),
                result.getString("judul"),
                result.getString("mata_kuliah"),
                LocalDateTime.parse(result.getString("tenggat"), FORMAT_TENGGAT),
                Tugas.Prioritas.fromDb(result.getString("prioritas")),
                result.getInt("selesai") == 1);
    }
}
