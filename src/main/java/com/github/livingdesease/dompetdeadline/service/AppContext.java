package com.github.livingdesease.dompetdeadline.service;

import com.github.livingdesease.dompetdeadline.repository.KategoriRepository;
import com.github.livingdesease.dompetdeadline.repository.TugasRepository;
import com.github.livingdesease.dompetdeadline.repository.TransaksiRepository;

/** Tempat bersama untuk repository dan service yang dipakai seluruh panel. */
public class AppContext {

    private final KategoriRepository kategoriRepository;
    private final TugasRepository tugasRepository;
    private final TransaksiRepository transaksiRepository;
    private final DompetService dompetService;

    public AppContext() {
        this.kategoriRepository = new KategoriRepository();
        this.tugasRepository = new TugasRepository();
        this.transaksiRepository = new TransaksiRepository();
        this.dompetService = new DompetService(transaksiRepository, tugasRepository);
    }

    public KategoriRepository getKategoriRepository() {
        return kategoriRepository;
    }

    public TugasRepository getTugasRepository() {
        return tugasRepository;
    }

    public TransaksiRepository getTransaksiRepository() {
        return transaksiRepository;
    }

    public DompetService getDompetService() {
        return dompetService;
    }
}
