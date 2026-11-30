package com.github.livingdesease.dompetdeadline.repository;

import com.github.livingdesease.dompetdeadline.model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Semua SQL untuk tabel kategori hanya ada di kelas ini. */
public class KategoriRepository {

    public List<Kategori> findAll() throws SQLException {
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis, nama";
        List<Kategori> hasil = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                hasil.add(new Kategori(
                        result.getInt("id"),
                        result.getString("nama"),
                        Kategori.Jenis.fromDb(result.getString("jenis"))));
            }
        }
        return hasil;
    }

    public Optional<Kategori> findById(int id) throws SQLException {
        String sql = "SELECT id, nama, jenis FROM kategori WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(new Kategori(
                            result.getInt("id"),
                            result.getString("nama"),
                            Kategori.Jenis.fromDb(result.getString("jenis"))));
                }
            }
        }
        return Optional.empty();
    }

    public void save(Kategori kategori) throws SQLException {
        if (kategori.getId() == 0) {
            String sql = "INSERT INTO kategori(nama, jenis) VALUES (?, ?)";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, kategori.getNama().trim());
                statement.setString(2, kategori.getJenis().getValue());
                statement.executeUpdate();
            }
        } else {
            String sql = "UPDATE kategori SET nama = ?, jenis = ? WHERE id = ?";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, kategori.getNama().trim());
                statement.setString(2, kategori.getJenis().getValue());
                statement.setInt(3, kategori.getId());
                statement.executeUpdate();
            }
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM kategori WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
