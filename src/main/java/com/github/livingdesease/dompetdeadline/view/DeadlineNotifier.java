package com.github.livingdesease.dompetdeadline.view;

import com.github.livingdesease.dompetdeadline.model.Tugas;
import com.github.livingdesease.dompetdeadline.service.AppContext;
import com.github.livingdesease.dompetdeadline.service.FontImut;
import com.github.livingdesease.dompetdeadline.service.PaletImut;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.AWTException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Pemeriksa tenggat berkala dengan notifikasi system tray (fallback dialog). */
public class DeadlineNotifier {

    private static final DateTimeFormatter FORMAT_TENGGAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AppContext context;
    private final Window owner;
    private final Set<Integer> sudahDiberitahu = new HashSet<>();

    private TrayIcon trayIcon;
    private Timer timer;

    public DeadlineNotifier(AppContext context, Window owner) {
        this.context = context;
        this.owner = owner;
    }

    public void start() {
        timer = new Timer(60000, e -> periksa());
        timer.setInitialDelay(3000);
        timer.setCoalesce(true);
        timer.start();
        owner.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                stop();
            }
        });
    }

    /** Hentikan timer dan hapus ikon tray saat jendela ditutup/dibuat ulang. */
    private void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        if (trayIcon != null && SystemTray.isSupported()) {
            SystemTray.getSystemTray().remove(trayIcon);
            trayIcon = null;
        }
    }

    private void periksa() {
        Holder<List<Tugas>> hasil = new Holder<>();
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                hasil.nilai = context.getDompetService().tugasMendesak(LocalDateTime.now());
                return null;
            }
        };
        UiUtils.jalankan(owner, worker, "memeriksa tenggat tugas", () -> {
            if (hasil.nilai == null) {
                return;
            }
            for (Tugas tugas : hasil.nilai) {
                if (sudahDiberitahu.contains(tugas.getId())) {
                    continue;
                }
                sudahDiberitahu.add(tugas.getId());
                String tenggat = tugas.getTenggat() == null
                        ? "-" : tugas.getTenggat().format(FORMAT_TENGGAT);
                kirimPesan("Tugas \"" + tugas.getJudul() + "\" memiliki tenggat " + tenggat + ".");
            }
        });
    }

    private void kirimPesan(String pesan) {
        if (SystemTray.isSupported()) {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                if (trayIcon == null) {
                    trayIcon = new TrayIcon(buatGambar(), "Dompet Deadline");
                    trayIcon.setImageAutoSize(true);
                    tray.add(trayIcon);
                }
                trayIcon.displayMessage("Tugas mendesak", pesan, TrayIcon.MessageType.WARNING);
                return;
            } catch (AWTException | RuntimeException e) {
                // Fallback ke dialog bila tray tidak bisa dipakai.
            }
        }
        JOptionPane.showMessageDialog(owner, pesan, "Tugas mendesak", JOptionPane.WARNING_MESSAGE);
    }

    private static BufferedImage buatGambar() {
        BufferedImage gambar = new BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = gambar.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(PaletImut.aksen());
            g.fillRoundRect(0, 0, 20, 20, 7, 7);
            g.setColor(PaletImut.teksAtasAksen());
            g.setFont(FontImut.judul(14f));
            g.drawString("!", 8, 15);
        } finally {
            g.dispose();
        }
        return gambar;
    }

    private static class Holder<T> {
        private T nilai;
    }
}
