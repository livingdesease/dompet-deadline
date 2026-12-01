# Panduan pengerjaan dan commit

## Checklist sebelum commit

```powershell
.\mvnw.cmd clean test package
java -jar target\dompet-deadline-1.0.0.jar
```

Pastikan:

- Semua test JUnit lolos.
- Aplikasi bisa dibuka tanpa error.
- Tambah/ubah/hapus transaksi dan tugas berfungsi.
- Dashboard menampilkan angka dan grafik.
- Ekspor/impor CSV berfungsi.
- Tidak ada `setLayout(null)` dan tidak ada SQL di package `view`.
- File database pribadi tidak ikut ter-commit (sudah ada di `.gitignore`).

## Riwayat commit

Soal meminta minimal **10 commit yang tersebar selama pengerjaan**. Enam commit awal sudah dibuat:

```text
chore: init Maven project with wrapper
feat: add models and SQLite repositories
feat: add service layer, CSV export and theme manager
feat: add Swing UI, dialogs and deadline notifier
test: add unit tests for core calculations
docs: add README, license and UI mockup
```

Lanjutkan dengan commit kecil yang nyata, misalnya:

```text
feat: add CSV importer to transactions panel
test: cover CSV parsing and escaping
chore: normalize line endings
docs: add contributor guide
fix: handle empty category on delete
```

Contoh commit:

```powershell
git add .
git commit -m "feat: add CSV importer to transactions panel"
```

## Push ke GitHub

Repo GitHub masih kosong, jadi tambahkan remote saat siap:

```powershell
git remote add origin https://github.com/livingdesease/dompet-deadline.git
git branch -M main
git push -u origin main
```

Jangan lupa unggah JAR dari `target/dompet-deadline-1.0.0.jar` ke halaman **Releases**.
