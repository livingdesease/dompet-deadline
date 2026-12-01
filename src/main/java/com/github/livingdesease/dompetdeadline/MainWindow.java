package com.github.livingdesease.dompetdeadline;

import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.PaletImut;
import com.github.livingdesease.dompetdeadline.view.DashboardPanel;
import com.github.livingdesease.dompetdeadline.view.DeadlineNotifier;
import com.github.livingdesease.dompetdeadline.view.HeaderPanel;
import com.github.livingdesease.dompetdeadline.view.KategoriPanel;
import com.github.livingdesease.dompetdeadline.view.PengaturanPanel;
import com.github.livingdesease.dompetdeadline.view.Refreshable;
import com.github.livingdesease.dompetdeadline.view.SidebarPanel;
import com.github.livingdesease.dompetdeadline.view.TombolBulat;
import com.github.livingdesease.dompetdeadline.view.TugasPanel;
import com.github.livingdesease.dompetdeadline.view.TransaksiPanel;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Jendela utama dengan sidebar navigasi, header sapaan, dan kartu konten. */
public class MainWindow extends JFrame {

    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AppContext context = new AppContext();
    private final CardLayout kartuLayout = new CardLayout();
    private final JPanel areaKonten = new JPanel(kartuLayout);
    private final HeaderPanel header = new HeaderPanel();
    private final SidebarPanel sidebar;
    private final JLabel status = new JLabel("Siap");
    private final List<Refreshable> panels = new ArrayList<>();
    private String halamanAktif = "dashboard";

    public MainWindow() {
        super("Dompet Deadline");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PaletImut.latar());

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

        areaKonten.setBackground(PaletImut.latar());
        areaKonten.add(dashboard, "dashboard");
        areaKonten.add(transaksi, "transaksi");
        areaKonten.add(tugas, "tugas");
        areaKonten.add(kategori, "kategori");
        areaKonten.add(pengaturan, "pengaturan");

        sidebar = new SidebarPanel(kunci -> {
            tampilkan(kunci);
        }, this::dispose);

        JPanel utama = new JPanel(new BorderLayout());
        utama.setBackground(PaletImut.latar());
        utama.add(header, BorderLayout.NORTH);
        utama.add(areaKonten, BorderLayout.CENTER);

        JPanel panelStatus = new JPanel(new BorderLayout());
        panelStatus.setBackground(PaletImut.latar());
        panelStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 14, 8, 14));
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        kiri.setOpaque(false);
        kiri.add(status);
        TombolBulat tentang = new TombolBulat("Tentang aplikasi",
                PaletImut.permukaan(), PaletImut.teks());
        tentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Dompet Deadline 1.0.0\n\n"
                        + "Aplikasi desktop untuk mengelola keuangan dan tenggat tugas kuliah.\n"
                        + "Dibuat dengan Java Swing, JDBC, dan SQLite.",
                "Tentang Dompet Deadline", JOptionPane.INFORMATION_MESSAGE));
        panelStatus.add(kiri, BorderLayout.WEST);
        panelStatus.add(tentang, BorderLayout.EAST);

        add(sidebar, BorderLayout.WEST);
        add(utama, BorderLayout.CENTER);
        add(panelStatus, BorderLayout.SOUTH);

        new DeadlineNotifier(context, this).start();
    }

    /** Halaman yang sedang ditampilkan, dipakai saat jendela dibuat ulang. */
    public String halamanAktif() {
        return halamanAktif;
    }

    /** Tampilkan satu halaman dan sinkronkan status sidebar. */
    public void tampilkan(String kunci) {
        halamanAktif = kunci;
        kartuLayout.show(areaKonten, kunci);
        sidebar.pilih(kunci);
        status.setText("Halaman: " + kunci);
    }

    /** Dipanggil setelah jendela tampil dan setelah perubahan data. */
    public void refreshAll() {
        status.setText("Memuat data...");
        header.perbarui();
        for (Refreshable panel : panels) {
            panel.refresh();
        }
        status.setText("Data terakhir dimuat pukul " + LocalTime.now().format(FORMAT_JAM));
    }
}
