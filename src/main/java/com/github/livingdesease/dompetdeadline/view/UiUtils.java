package com.github.livingdesease.dompetdeadline.view;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.awt.Component;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/** Helper tampilan: format uang, dialog situasional, dan eksekusi tugas latar belakang. */
public final class UiUtils {

    private static final Locale LOCALE_ID = new Locale("id", "ID");

    private UiUtils() {
    }

    /** Format rupiah bulat, misalnya {@code Rp 1.234.567}. */
    public static String rupiah(long nilai) {
        DecimalFormatSymbols simbol = DecimalFormatSymbols.getInstance(LOCALE_ID);
        DecimalFormat format = new DecimalFormat("#,##0", simbol);
        return "Rp " + format.format(nilai);
    }

    public static void info(Component parent, String pesan, String judul) {
        JOptionPane.showMessageDialog(parent, pesan, judul, JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String pesan, String judul) {
        JOptionPane.showMessageDialog(parent, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component parent, String pesan, String judul) {
        return JOptionPane.showConfirmDialog(parent, pesan, judul,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Menjalankan worker dan menampilkan pesan error bila pekerjaannya gagal.
     * Listener state DONE dipanggil SwingWorker pada EDT, setara dengan done().
     */
    public static void jalankan(Component parent, SwingWorker<Void, Void> worker, String deskripsi) {
        jalankan(parent, worker, deskripsi, null);
    }

    /**
     * Varian dengan aksi tambahan yang dijalankan di EDT setelah pekerjaan berhasil.
     */
    public static void jalankan(Component parent, SwingWorker<Void, Void> worker,
                                String deskripsi, Runnable setelahSelesai) {
        worker.addPropertyChangeListener(event -> {
            if (!SwingWorker.StateValue.DONE.equals(event.getNewValue())) {
                return;
            }
            try {
                worker.get();
                if (setelahSelesai != null) {
                    setelahSelesai.run();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                error(parent, "Proses " + deskripsi + " dibatalkan.", deskripsi);
            } catch (CancellationException e) {
                error(parent, "Proses " + deskripsi + " dibatalkan.", deskripsi);
            } catch (ExecutionException e) {
                Throwable sebab = e.getCause() == null ? e : e.getCause();
                String detail = sebab.getMessage() == null ? sebab.toString() : sebab.getMessage();
                error(parent, "Gagal " + deskripsi + ": " + detail, deskripsi);
            }
        });
        worker.execute();
    }
}
