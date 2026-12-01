# Dompet Deadline

Aplikasi desktop untuk mengelola **keuangan** dan **tenggat tugas kuliah** dalam satu tempat. Setiap pengeluaran bisa dihubungkan ke tugas tertentu, sehingga biaya sebenarnya dari tiap tugas bisa dilihat dengan jelas.

## Tampilan Aplikasi

| Dashboard | Transaksi |
|:---:|:---:|
| <img src="images/dashboard.png" width="420"> | <img src="images/transaksi.png" width="420"> |

| Tugas | Kategori |
|:---:|:---:|
| <img src="images/tugas.png" width="420"> | <img src="images/kategori.png" width="420"> |

<p align="center"><img src="images/pengaturan.png" width="420"></p>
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

Strukturnya mengikuti dashboard referensi: **sidebar navigasi kiri**, **header sapaan dengan tanggal**, kartu statistik, grafik, kalender, dan daftar tenggat. **Nunito** dipakai untuk judul dan angka, sedangkan **Nunito Sans** untuk teks antarmuka. Ikon digambar langsung dengan Java2D supaya tidak berubah menjadi kotak seperti glyph emoji yang tidak tersedia. Navigasi memakai `CardLayout`, bukan tab.

Mode gelap memakai palet yang sama tetapi dipetakan ulang: latar `#100D1A`, sidebar `#272039`, kartu `#1B1628`, teks `#F4F0FA`, dan aksen ungu tetap dipertahankan. Saat tema diganti dari **Pengaturan**, jendela dibuat ulang supaya warna komponen custom ikut berubah—bukan hanya `LookAndFeel`-nya.

![Tampilan mode gelap](docs/tampilan-gelap.png)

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

## Cara Menjalankan

### Persyaratan

- JDK 17 atau lebih baru.
- Git (jika mengunduh project melalui repository).
- Koneksi internet untuk mengunduh Maven Wrapper dan dependency saat pertama kali build.

### 1. Jika Maven Belum Terinstal

Project ini sudah menyertakan **Maven Wrapper**, sehingga kamu tidak perlu menginstal Maven secara manual.

**Langkah 1 — Atur JAVA_HOME**

Pastikan variabel lingkungan `JAVA_HOME` menunjuk ke folder instalasi JDK.

Contoh untuk Windows:

```powershell
setx JAVA_HOME "C:\Program Files\Java\jdk-17"
```

Sesuaikan path tersebut dengan lokasi JDK di komputermu. Tutup dan buka kembali terminal setelah menjalankan perintah `setx`.

Verifikasi instalasi Java:

```powershell
java -version
javac -version
```

**Langkah 2 — Clone repository**

```powershell
git clone https://github.com/livingdesease/dompet-deadline.git
cd dompet-deadline
```

**Langkah 3 — Build project**

Jalankan perintah berikut dari folder project:

```powershell
.\mvnw.cmd clean test package
```

Pada penggunaan pertama, Maven Wrapper akan mengunduh Maven 3.9.9 ke direktori `~/.m2/wrapper`. Maven juga akan mengunduh dependency yang diperlukan project.

Jika proses berhasil, akan muncul pesan `BUILD SUCCESS`.

**Langkah 4 — Jalankan aplikasi**

```powershell
java -jar target/dompet-deadline-1.0.0.jar
```

### 2. Jika Maven Sudah Terinstal

Clone repository dan masuk ke folder project:

```powershell
git clone https://github.com/livingdesease/dompet-deadline.git
cd dompet-deadline
```

Jalankan pengujian:

```powershell
mvn clean test
```

Build aplikasi:

```powershell
mvn package
```

Jalankan aplikasi:

```powershell
java -jar target/dompet-deadline-1.0.0.jar
```

### 3. Menjalankan dari JAR Rilis

Jika sudah tersedia file JAR pada halaman **Releases**, unduh file tersebut dan jalankan:

```powershell
java -jar dompet-deadline-1.0.0.jar
```

### Lokasi Database

File database akan dibuat secara otomatis di:

- **Windows:** `C:\Users\<user>\.dompet-deadline\dompet-deadline.db`
- **macOS/Linux:** `~/.dompet-deadline/dompet-deadline.db`

## Pengujian

Project ini menyediakan unit test untuk memeriksa fungsi-fungsi utama aplikasi.

Untuk menjalankan seluruh unit test menggunakan Maven Wrapper:

```powershell
.\mvnw.cmd test
```

Jika Maven sudah terinstal, gunakan:

```powershell
mvn test
```

Unit test mencakup:

- Perhitungan sisa uang.
- Total biaya tugas aktif.
- Deteksi tugas mendesak.
- Rekap biaya per tugas.
- Pengelompokan pengeluaran berdasarkan kategori.
