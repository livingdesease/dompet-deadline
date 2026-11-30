package com.github.livingdesease.dompetdeadline;

import com.github.livingdesease.dompetdeadline.model.Transaksi;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.CsvExporter;
import com.github.livingdesease.dompetdeadline.view.DashboardPanel;
import com.github.livingdesease.dompetdeadline.view.DeadlineNotifier;
import com.github.livingdesease.dompetdeadline.view.KategoriPanel;
import com.github.livingdesease.dompetdeadline.view.PengaturanPanel;
import com.github.livingdesease.dompetdeadline.view.Refreshable;
import com.github.livingdesease.dompetdeadline.view.TugasPanel;
import com.github.livingdesease.dompetdeadline.view.TransaksiPanel;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Jendela utama yang menyatukan seluruh panel aplikasi. */
public class MainWindow extends JFrame {

    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AppContext context = new AppContext();
    private final JTabbedPane tabbedPane = new JTabbedPane();
    private final JLabel status = new JLabel("Siap");
    private final List<Refreshable> panels = new ArrayList<>();

    public MainWindow() {
        super("Dompet Deadline");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setLocationRelativeTo(null);

        setJMenuBar(buatMenuBar());

        DashboardPanel dashboard = new DashboardPanel(context);
        TransaksiPanel transaksi = new TransaksiPanel(context);
        TugasPanel tugas = new TugasPanel(context);
        KategoriPanel kategori = new KategoriPanel(context);
        PengaturanPanel pengaturan = new PengaturanPanel(context);

        panels.add(dashboard);
        panels.add(transaksi);
        panels.add(tugas);
        panels.add(kategori);
        panels.add(pengaturan);

        tabbedPane.addTab("Dashboard", dashboard);
        tabbedPane.addTab("Transaksi", transaksi);
        tabbedPane.addTab("Tugas", tugas);
        tabbedPane.addTab("Kategori", kategori);
        tabbedPane.addTab("Pengaturan", pengaturan);

        add(tabbedPane, BorderLayout.CENTER);

        JPanel panelStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        panelStatus.add(status);
        add(panelStatus, BorderLayout.SOUTH);

        new DeadlineNotifier(context, this).start();
    }

    /** Dipanggil setelah jendela tampil dan setelah perubahan data. */
    public void refreshAll() {
        status.setText("Memuat data...");
        for (Refreshable panel : panels) {
            panel.refresh();
        }
        status.setText("Data terakhir dimuat pukul " + LocalTime.now().format(FORMAT_JAM));
    }

    private JMenuBar buatMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menuBerkas = new JMenu("Berkas");
        menuBerkas.setMnemonic(KeyEvent.VK_B);

        JMenuItem itemEkspor = new JMenuItem("Ekspor CSV...");
        itemEkspor.setMnemonic(KeyEvent.VK_E);
        itemEkspor.addActionListener(e -> eksporCsv());

        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.setMnemonic(KeyEvent.VK_K);
        itemKeluar.addActionListener(e -> dispose());

        menuBerkas.add(itemEkspor);
        menuBerkas.addSeparator();
        menuBerkas.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        menuBantuan.setMnemonic(KeyEvent.VK_T);
        JMenuItem itemTentang = new JMenuItem("Tentang");
        itemTentang.setMnemonic(KeyEvent.VK_T);
        itemTentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Dompet Deadline 1.0.0\n\n" +
                        "Aplikasi desktop untuk mengelola keuangan dan tenggat tugas kuliah.\n" +
                        "Dibuat dengan Java Swing, JDBC, dan SQLite.",
                "Tentang Dompet Deadline", JOptionPane.INFORMATION_MESSAGE));
        menuBantuan.add(itemTentang);

        menuBar.add(menuBerkas);
        menuBar.add(menuBantuan);
        return menuBar;
    }

    private void eksporCsv() {
        new SwingWorker<List<Transaksi>, Void>() {
            @Override
            protected List<Transaksi> doInBackground() throws Exception {
                return context.getDompetService().semuaTransaksi();
            }

            @Override
            protected void done() {
                try {
                    CsvExporter.export(MainWindow.this, get());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainWindow.this,
                            "Gagal menyiapkan data ekspor: " + e.getMessage(),
                            "Ekspor CSV", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
