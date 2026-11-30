package com.github.livingdesease.dompetdeadline.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Satu-satunya tempat yang tahu di mana file SQLite berada dan bagaimana
 * skema awal dibuat. File database sengaja disimpan di folder pengguna,
 * bukan di dalam folder project.
 */
public final class DatabaseConnection {

    private static final Path DB_DIR = Paths.get(System.getProperty("user.home"), ".dompet-deadline");
    private static final Path DB_FILE = DB_DIR.resolve("dompet-deadline.db");

    static {
        // Pendaftaran eksplisit menjaga DriverManager tetap menemukan driver
        // pada JDK yang lebih baru dengan perilaku service loading berbeda.
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DatabaseConnection() {
    }

    public static Path getDatabasePath() {
        return DB_FILE;
    }

    public static synchronized void initialize() throws SQLException {
        try {
            Files.createDirectories(DB_DIR);
        } catch (IOException e) {
            throw new SQLException("Gagal membuat folder database: " + DB_DIR, e);
        }

        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS kategori (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nama TEXT NOT NULL UNIQUE,
                        jenis TEXT NOT NULL CHECK (jenis IN ('pemasukan', 'pengeluaran'))
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS tugas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        judul TEXT NOT NULL,
                        mata_kuliah TEXT NOT NULL,
                        tenggat TEXT NOT NULL,
                        prioritas TEXT NOT NULL CHECK (prioritas IN ('tinggi', 'sedang', 'rendah')),
                        selesai INTEGER NOT NULL DEFAULT 0
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS transaksi (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        tanggal TEXT NOT NULL,
                        jumlah INTEGER NOT NULL,
                        kategori_id INTEGER NOT NULL REFERENCES kategori(id),
                        tugas_id INTEGER REFERENCES tugas(id),
                        catatan TEXT
                    )
                    """);

            statement.execute("CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal ON transaksi(tanggal)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_transaksi_tugas ON transaksi(tugas_id)");
            statement.execute("CREATE INDEX IF NOT EXISTS idx_tugas_tenggat ON tugas(tenggat)");

            statement.execute("INSERT OR IGNORE INTO kategori(nama, jenis) VALUES ('Gaji', 'pemasukan')");
            statement.execute("INSERT OR IGNORE INTO kategori(nama, jenis) VALUES ('Uang Saku', 'pemasukan')");
            statement.execute("INSERT OR IGNORE INTO kategori(nama, jenis) VALUES ('Makan', 'pengeluaran')");
            statement.execute("INSERT OR IGNORE INTO kategori(nama, jenis) VALUES ('Transport', 'pengeluaran')");
            statement.execute("INSERT OR IGNORE INTO kategori(nama, jenis) VALUES ('Kuliah', 'pengeluaran')");
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + DB_FILE);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }
}
