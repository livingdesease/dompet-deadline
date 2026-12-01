# Dompet Deadline

Aplikasi desktop untuk mengelola **keuangan** dan **tenggat tugas kuliah** dalam satu tempat. Setiap pengeluaran bisa dihubungkan ke tugas tertentu, sehingga biaya sebenarnya dari tiap tugas bisa dilihat dengan jelas.

![Tampilan utama](docs/tampilan-utama.png)

> Ilustrasi vektor versi ringkas ada di [`docs/tampilan-utama.svg`](docs/tampilan-utama.svg).

## Masalah yang diselesaikan

Mahasiswa sering kehabisan dua hal sekaligus di akhir bulan: uang dan waktu. Catatan keuangan dan daftar tugas biasanya berada di tempat berbeda, jadi biaya yang dipakai untuk mengerjakan sebuah tugas tidak terlihat. Dompet Deadline menggabungkan keduanya.

## Fitur

### Fitur wajib

- **Transaksi**: tambah, ubah, hapus pemasukan/pengeluaran; tabel bisa diurutkan; transaksi bisa dihubungkan ke tugas.
- **Tugas**: judul, mata kuliah, tenggat, prioritas, status selesai; tabel menampilkan total biaya per tugas.
- **Dashboard**: sisa uang bulan berjalan, 3 tenggat terdekat, total biaya tugas aktif, grafik batang pengeluaran per kategori, dan kalender bulanan dengan penanda tenggat.
- **Pengingat tenggat**: `Timer` mengecek tugas tiap menit; notifikasi `SystemTray` dengan fallback dialog; tidak muncul berulang untuk tugas yang sama.
- **Penyimpanan data**: SQLite lewat JDBC, file database disimpan di `~/.dompet-deadline/`.
- **Ekspor CSV**: ekspor seluruh transaksi lewat dialog pilih lokasi simpan.

### Fitur bonus yang dikerjakan

- Tema terang dan gelap memakai **FlatLaf**, pilihan tersimpan di `Preferences`.
- Impor CSV dari aplikasi ini; baris yang sudah ada otomatis dilewati.
- Tabel menggunakan `RowSorter` bawaan Swing untuk pengurutan dan filter cepat.

### Fitur bonus yang belum dikerjakan

- Anggaran bulanan per kategori dan build Gradle.

## Gaya tampilan

GUI memakai gaya **minimalist imut** dengan palet ungu dari screenshot referensi:

| Warna | Hex | Pemakaian |
| --- | --- | --- |
| Ungu hitam | `#100D1A` | Sidebar dan bayangan |
| Ungu malam | `#1B1628` | Teks utama |
| Ungu arang | `#272039` | Tombol sidebar nonaktif |
| Ungu | `#9B7EDE` | Aksen dan tombol utama |
| Ungu muda | `#C4B1F2` | Kartu aktif, garis lembut, penanda |
| Ungu tua | `#6F5A9E` | Aksen gelap dan fokus |
| Lavender | `#F4F0FA` | Latar dan permukaan kartu |
| Abu ungu | `#A69BB8` | Teks sekunder |

Strukturnya mengikuti dashboard referensi: **sidebar navigasi kiri**, **header sapaan dengan tanggal**, kartu statistik, grafik, kalender, dan daftar tenggat. Estetikanya mengikuti project **santuary**: kartu dengan sudut membulat besar dan bayangan lembut, bukan garis tebal. **Nunito** dipakai untuk judul dan angka, sedangkan **Nunito Sans** untuk teks antarmuka. Keduanya dibundling di `src/main/resources/fonts` bersama lisensi OFL, jadi tampilannya tetap sama tanpa perlu install font. Ikon digambar langsung dengan Java2D supaya tidak berubah menjadi kotak seperti glyph emoji yang tidak tersedia. Navigasi memakai `CardLayout`, bukan tab.

## Teknologi

- Java JDK 17
- Swing
- JDBC + SQLite (`org.xerial:sqlite-jdbc`)
- FlatLaf
- JUnit 5
- Maven (shade plugin untuk JAR executable)

## Struktur proyek

```text
src/main/java/com/github/livingdesease/dompetdeadline/
├── Main.java                 # titik masuk
├── MainWindow.java           # frame utama + sidebar + CardLayout
├── model/                    # Kategori, Tugas, Transaksi, RekapTugas
├── repository/               # satu-satunya tempat SQL + koneksi SQLite
├── service/                  # DompetService, AppContext, CsvExporter, CsvImporter, ThemeManager, PaletImut
└── view/                     # panel, dialog, table model, grafik, notifier

src/test/java/.../service/    # unit test logika perhitungan
```

Aturan arsitektur yang dipakai:

- SQL hanya ada di package `repository`.
- Semua query dengan input pengguna memakai `PreparedStatement`.
- Akses database dari UI dijalankan lewat `SwingWorker`.
- Uang disimpan sebagai `long` rupiah, bukan `double`.
- Tidak ada `setLayout(null)`; seluruh UI memakai layout manager.

## Skema database

| Tabel | Kolom |
| --- | --- |
| `kategori` | `id`, `nama`, `jenis` (`pemasukan`/`pengeluaran`) |
| `tugas` | `id`, `judul`, `mata_kuliah`, `tenggat`, `prioritas`, `selesai` |
| `transaksi` | `id`, `tanggal`, `jumlah`, `kategori_id`, `tugas_id` (boleh NULL), `catatan` |

Hubungan `transaksi.tugas_id → tugas.id` wajib dipertahankan.

## Cara menjalankan

### Kalau belum install Maven

Project ini sudah menyertakan **Maven Wrapper**, jadi Maven tidak perlu diinstall. Yang dibutuhkan hanya JDK 17 atau lebih baru.

1. Pastikan `JAVA_HOME` menunjuk ke folder JDK, misalnya:

   ```powershell
   setx JAVA_HOME "C:\Program Files\Java\jdk-17"
   ```

   Sesuaikan dengan path JDK di komputermu. Tutup dan buka lagi terminal setelah `setx`.

2. Jalankan dari folder project:

   ```powershell
   .\mvnw.cmd clean test package
   ```

   Saat pertama kali dijalankan, wrapper akan mengunduh Maven 3.9.9 ke `~/.m2/wrapper`. Butuh koneksi internet hanya saat itu saja.

3. Jalankan aplikasi:

   ```powershell
   java -jar target\dompet-deadline-1.0.0.jar
   ```

### Kalau Maven sudah terinstall

```bash
git clone https://github.com/livingdesease/dompet-deadline.git
cd dompet-deadline
mvn clean test
mvn package
java -jar target/dompet-deadline-1.0.0.jar
```

### Dari JAR rilis

Unduh JAR dari halaman **Releases**, lalu jalankan:

```bash
java -jar dompet-deadline-1.0.0.jar
```

File database akan dibuat otomatis di:

- Windows: `C:\Users\<user>\.dompet-deadline\dompet-deadline.db`
- macOS/Linux: `~/.dompet-deadline/dompet-deadline.db`

## Pengujian

```bash
mvn test
```

Unit test mencakup perhitungan sisa uang, total biaya tugas aktif, deteksi tugas mendesak, rekap biaya per tugas, dan pengelompokan pengeluaran per kategori.

## Bahan yang dikumpulkan

- Tautan repositori GitHub: https://github.com/livingdesease/dompet-deadline
- Tautan halaman Releases: _diisi setelah JAR diunggah_
- Fitur bonus: tema FlatLaf dan pengurutan tabel

## Catatan pengumpulan

- Repositori bersifat publik dan dikerjakan mandiri.
- Jangan mengunggah berkas database pribadi; sudah ada di `.gitignore`.
- Riwayat commit minimal 10 commit yang tersebar selama pengerjaan.
- JAR executable diunggah di halaman Releases, bukan hanya di repo.
