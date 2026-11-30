package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.repository.DatabaseConnection;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Pengaturan tema dan lokasi berkas database. */
public class PengaturanPanel extends JPanel implements Refreshable {

    private final AppContext context;
    private final JRadioButton sistemButton = new JRadioButton("Ikut pengaturan sistem");
    private final JRadioButton terangButton = new JRadioButton("Terang");
    private final JRadioButton gelapButton = new JRadioButton("Gelap");
    private final JLabel pathLabel = new JLabel();
    private boolean mengubahPilihan;

    public PengaturanPanel(AppContext context) {
        this.context = context;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel tema = new JPanel();
        tema.setLayout(new BoxLayout(tema, BoxLayout.Y_AXIS));
        tema.setBorder(BorderFactory.createTitledBorder("Tema tampilan"));
        ButtonGroup grupTema = new ButtonGroup();
        grupTema.add(sistemButton);
        grupTema.add(terangButton);
        grupTema.add(gelapButton);
        tema.add(sistemButton);
        tema.add(terangButton);
        tema.add(gelapButton);
        add(tema);

        add(jarak(14));

        Path database = DatabaseConnection.getDatabasePath();
        pathLabel.setText(database.toString());
        JPanel databasePanel = new JPanel(new BorderLayout(6, 6));
        databasePanel.setBorder(BorderFactory.createTitledBorder("Database"));
        databasePanel.add(new JLabel("Lokasi berkas database:"), BorderLayout.NORTH);
        databasePanel.add(pathLabel, BorderLayout.CENTER);
        JButton bukaFolderButton = new JButton("Buka Folder Database");
        bukaFolderButton.addActionListener(this::bukaFolder);
        databasePanel.add(bukaFolderButton, BorderLayout.SOUTH);
        add(databasePanel);

        java.awt.event.ActionListener pendengarTema = this::terapkanTema;
        sistemButton.addActionListener(pendengarTema);
        terangButton.addActionListener(pendengarTema);
        gelapButton.addActionListener(pendengarTema);

        refresh();
    }

    @Override
    public void refresh() {
        String tema = ThemeManager.temaSaatIni();
        mengubahPilihan = true;
        switch (tema) {
            case ThemeManager.TERANG -> terangButton.setSelected(true);
            case ThemeManager.GELAP -> gelapButton.setSelected(true);
            default -> sistemButton.setSelected(true);
        }
        mengubahPilihan = false;
    }

    private void terapkanTema(ActionEvent event) {
        if (mengubahPilihan) {
            return;
        }
        String tema = sistemButton.isSelected() ? ThemeManager.SISTEM
                : terangButton.isSelected() ? ThemeManager.TERANG : ThemeManager.GELAP;
        ThemeManager.simpanTema(tema);
        try {
            ThemeManager.terapkan(tema);
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                SwingUtilities.updateComponentTreeUI(window);
            }
        } catch (Exception e) {
            UiUtils.error(this, "Gagal menerapkan tema: " + e.getMessage(), "Pengaturan");
        }
    }

    private void bukaFolder(ActionEvent event) {
        Path folder = DatabaseConnection.getDatabasePath().getParent();
        if (folder == null || !Files.isDirectory(folder)) {
            UiUtils.error(this, "Folder database belum tersedia: " + folder, "Buka Folder Database");
            return;
        }
        if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            UiUtils.error(this, "Sistem tidak mendukung pembukaan folder secara otomatis.\n"
                    + "Silakan buka folder ini manual: " + folder, "Buka Folder Database");
            return;
        }
        try {
            Desktop.getDesktop().open(folder.toFile());
        } catch (IOException | SecurityException | UnsupportedOperationException e) {
            UiUtils.error(this, "Gagal membuka folder database: " + e.getMessage(),
                    "Buka Folder Database");
        }
    }

    private JPanel jarak(int tinggi) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(tinggi, 0, 0, 0));
        return panel;
    }
}
