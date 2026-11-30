package com.github.livingdesease.dompetdeadline;

import com.github.livingdesease.dompetdeadline.repository.DatabaseConnection;
import com.github.livingdesease.dompetdeadline.service.ThemeManager;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

/** Titik masuk aplikasi Dompet Deadline. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try {
            DatabaseConnection.initialize();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Gagal menyiapkan database:\n" + e.getMessage(),
                    "Dompet Deadline", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ThemeManager.terapkanTersimpan();

        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
            SwingUtilities.invokeLater(window::refreshAll);
        });
    }
}
