package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.MainWindow;
import com.github.livingdesease.dompetdeadline.repository.DatabaseConnection;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.PaletImut;
import com.github.livingdesease.dompetdeadline.service.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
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

/** Pengaturan tema dan lokasi berkas database dengan kartu lembut. */
public class PengaturanPanel extends JPanel implements Refreshable {

    private final AppContext context;
    private final JRadioButton sistemButton = new JRadioButton("Ikut sistem");
    private final JRadioButton terangButton = new JRadioButton("Terang");
    private final JRadioButton gelapButton = new JRadioButton("Gelap");
    private final JLabel pathLabel = new JLabel();
    private boolean mengubahPilihan;

    public PengaturanPanel(AppContext context) {
        this.context = context;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(PaletImut.latar());
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel tema = new KartuPanel();
        tema.setLayout(new BoxLayout(tema, BoxLayout.Y_AXIS));
        tema.add(PaletImut.judulBagian("Tema tampilan"));
        tema.add(Box.createVerticalStrut(10));
        ButtonGroup grupTema = new ButtonGroup();
        grupTema.add(sistemButton);
        grupTema.add(terangButton);
        grupTema.add(gelapButton);
        tema.add(sistemButton);
        tema.add(terangButton);
        tema.add(gelapButton);
        add(tema);

        add(Box.createVerticalStrut(14));

        Path database = DatabaseConnection.getDatabasePath();
        pathLabel.setText(database.toString());
        JPanel databasePanel = new KartuPanel();
        databasePanel.setLayout(new BorderLayout(8, 8));
        databasePanel.add(PaletImut.judulBagian("Database"), BorderLayout.NORTH);
        JPanel isi = new JPanel(new BorderLayout(8, 8));
        isi.setOpaque(false);
        isi.add(new JLabel("Lokasi berkas database:"), BorderLayout.NORTH);
        isi.add(pathLabel, BorderLayout.CENTER);
        JButton bukaFolderButton = new TombolBulat("Buka folder database");
        bukaFolderButton.addActionListener(this::bukaFolder);
        JPanel aksi = new JPanel();
        aksi.setOpaque(false);
        aksi.add(bukaFolderButton);
        isi.add(aksi, BorderLayout.SOUTH);
        databasePanel.add(isi, BorderLayout.CENTER);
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
            if (window instanceof MainWindow) {
                // Warna komponen custom diambil saat konstruksi, jadi jendela dibuat ulang
                // supaya seluruh palet ikut berganti, bukan hanya LookAndFeel-nya.
                String halaman = ((MainWindow) window).halamanAktif();
                window.dispose();
                MainWindow baru = new MainWindow();
                baru.tampilkan(halaman);
                baru.setVisible(true);
                SwingUtilities.invokeLater(baru::refreshAll);
            } else if (window != null) {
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
}
