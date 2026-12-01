# Data contoh Dompet Deadline

Data di bawah ini adalah **data anonim buatan** untuk mendemonstrasikan fitur impor CSV dan tampilan aplikasi. Data pribadi tidak disimpan di repositori ini; database asli berada di folder pengguna (`~/.dompet-deadline/`) pada komputer masing-masing dan tidak pernah di-commit.

## Tugas

| # | Tugas | Mata kuliah | Tenggat | Prioritas |
|---:|---|---|---|---|
| 1 | Laporan praktikum A | MK A | 2026-12-03 23:59 | Tinggi |
| 2 | Presentasi proyek B | MK B | 2026-12-05 23:59 | Tinggi |
| 3 | Kuis materi C | MK C | 2026-12-02 23:59 | Sedang |
| 4 | Ujian akhir D | MK D | 2026-12-09 23:59 | Tinggi |
| 5 | Prototype aplikasi E | MK E | 2026-12-01 23:59 | Tinggi |
| 6 | Kuis bab 1-8 F | MK F | 2026-12-06 23:59 | Sedang |
| 7 | Tugas praktikum G | MK G | 2026-12-04 23:59 | Tinggi |
| 8 | Makalah H | MK H | 2026-12-08 23:59 | Sedang |

Jam tenggat memakai **23:59**. Prioritas bersifat contoh dan bisa diubah bebas lewat menu **Tugas**.

## Transaksi

| Tanggal | Kategori | Jenis | Jumlah | Catatan |
|---|---|---|---:|---|
| 2026-11-19 | Uang jajan | Pemasukan | Rp 200.000 | Contoh uang jajan (Tunai) |
| 2026-11-19 | Lainnya | Pengeluaran | Rp 120.000 | Contoh transfer (Tunai) |
| 2026-11-19 | Makanan | Pengeluaran | Rp 8.000 | Contoh makanan (Tunai) |
| 2026-11-19 | Makanan | Pengeluaran | Rp 12.000 | Contoh minuman (Tunai) |
| 2026-11-18 | Makanan | Pengeluaran | Rp 25.000 | Contoh makanan (Tunai) |
| 2026-11-17 | Uang jajan | Pemasukan | Rp 50.000 | Contoh uang jajan (Tunai) |
| 2026-11-17 | Makanan | Pengeluaran | Rp 6.000 | Contoh makanan (Tunai) |
| 2026-11-17 | Makanan | Pengeluaran | Rp 10.000 | Contoh minuman (Tunai) |
| 2026-11-17 | Makanan | Pengeluaran | Rp 4.000 | Contoh makanan (Tunai) |
| 2026-11-17 | Transport | Pengeluaran | Rp 15.000 | Contoh transport (Tunai) |
| 2026-11-14 | Makanan | Pengeluaran | Rp 5.000 | Contoh makanan (Tunai) |
| 2026-11-14 | Makanan | Pengeluaran | Rp 7.000 | Contoh makanan (Tunai) |
| 2026-11-13 | Makanan | Pengeluaran | Rp 12.000 | Contoh makanan (Tunai) |
| 2026-11-13 | Makanan | Pengeluaran | Rp 6.000 | Contoh makanan (Tunai) |
| 2026-11-12 | Makanan | Pengeluaran | Rp 9.000 | Contoh makanan (Tunai) |
| 2026-11-12 | Lainnya | Pengeluaran | Rp 2.000 | Contoh lain (Tunai) |
| 2026-11-11 | Uang jajan | Pemasukan | Rp 30.000 | Contoh uang jajan (Tunai) |
| 2026-11-11 | Transport | Pengeluaran | Rp 3.000 | Contoh transport (Tunai) |

Rekap contoh: **pemasukan Rp 280.000**, **pengeluaran Rp 244.000**, **sisa Rp 36.000**. Semua transaksi memakai metode **Tunai** dan belum dihubungkan ke tugas.

Versi CSV siap impor ada di [`transaksi.csv`](transaksi.csv) dengan format:
`tanggal,kategori,jenis,jumlah,tugas,catatan`.
