# Changelog — lespri

File ini mencatat semua perubahan setelah eksekusi [EXECUTION_PLAN.md](EXECUTION_PLAN.md). AI agent wajib memperbarui file ini untuk setiap perubahan.

## 23 Desember 2026

### CRUD Jenjang
- Menu overflow **⋮ → Jenjang**: daftar, cari, tambah, ubah, hapus data jenjang (SD/SMP/SMA dan kustom).
- Validasi nama wajib dan unik case-insensitive; hapus ditolak bila dirujuk murid (termasuk soft-deleted) atau kompetensi tutor.
- Ubah nama jenjang tidak mengubah ID dan relasi.
- Semua dropdown/filter jenjang di Murid, Tutor, dan Kompetensi baca data secara dinamis (hardcode `"1"->"SD"` dan seterusnya dihapus).
- Export-import menyertakan `jenjang.csv`; legacy backup tanpa file ini tetap valid. Import memvalidasi referensi `jenjang_id` sebelum upsert dalam transaksi.
- `jenjang` ditambahkan ke `TABLES` dan `FILE_JENJANG` di CsvBackup. Reset Data mengosongkan jenjang lalu seeder mengisi ulang SD/SMP/SMA.
- File: `data/LespriDao.kt`, `data/LespriRepository.kt`, `ui/AppViewModel.kt`, `MainActivity.kt`, `ui/screens/MasterScreens.kt`, `ui/screens/TutorScreens.kt`, `data/CsvBackup.kt`.
- Dokumen: README (Peta Modul + section 6.5 Jenjang), FAQ (section 4.9), TEST_CASES (FND-04, JEN-01…JEN-10).
- Verifikasi: `compileDebugKotlin` berhasil, 23 unit test lulus. Dokumen pendukung (README, FAQ + `app/src/main/assets/faq.md`, TEST_CASES, EXECUTION_PLAN) sebagian masih perlu diperbarui.
- Rencana: [PLAN_CRUD_JENJANG.md](PLAN_CRUD_JENJANG.md).

### Visibilitas Aksi Cepat Dashboard
- **Aksi Cepat** hanya menampilkan tombol yang relevan dengan kondisi data, dengan urutan tetap: Buat Jadwal → Tambah Murid → Tambah Tutor → Catat Pembayaran → Bayar Honor Tutor → Export Backup.
- Syarat tampil: **Buat Jadwal** butuh minimal satu murid **Aktif**; **Catat Pembayaran** butuh tagihan **Belum Bayar/Sebagian**; **Bayar Honor Tutor** butuh presensi belum dibayar yang punya tutor; **Export Backup** butuh minimal satu data. **Tambah Murid** dan **Tambah Tutor** selalu tampil.
- Tombol baru **Tambah Tutor** di Aksi Cepat. Pengurutan ulang otomatis setelah data berubah, tanpa restart.
- Tombol **Catat Pembayaran** sekarang membuka **Keuangan → Tagihan Murid** dengan filter **Belum Lunas**, **Murid: Semua**, **Cari kosong** (sebelumnya memakai penanda `"bayar"` yang tidak ditangani layar tujuan).
- File: `ui/screens/DashboardScreen.kt`.
- Dokumen: README bagian 6.1 (tabel syarat tampil), TEST_CASES (DASH-01 diperbarui, DASH-25…DASH-32 ditambah), `PLAN_AKSI_CEPAT_DASHBOARD.md` dihapus setelah dieksekusi.
- Verifikasi: `compileDebugKotlin` berhasil. Uji aplikasi di perangkat belum dijalankan.

### Judul Dashboard
- Judul TopAppBar halaman dashboard (start destination NavGraph) diubah dari `"lespri"` menjadi `"Dashboard"`, sama dengan label navigasi bawah `BottomItem("dashboard", "Dashboard")`.
- File: `MainActivity.kt` baris 117 (`"dashboard" -> "Dashboard"`).
- Referensi: README bagian 10 Navigasi Aplikasi, EXECUTION_PLAN EP-50 Dashboard (DASH-01…DASH-24).

### Ikon Launcher
- Ikon aplikasi diganti dengan set adaptive icon: `mipmap-*/ic_launcher.webp`, `ic_launcher_foreground.webp`, `ic_launcher_round.webp`, `mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_round.xml`, dan `drawable/ic_launcher_background.xml`.
- `AndroidManifest.xml`: `android:icon` diubah dari `@drawable/ic_launcher` ke `@mipmap/ic_launcher`, dan `android:roundIcon="@mipmap/ic_launcher_round"` ditambahkan.
- `drawable/ic_launcher.xml` lama tetap dipakai sebagai ikon kecil notifikasi (`reminders/NotificationHelper.kt`).
- Verifikasi: `assembleDebug` berhasil. Tampilan ikon di launcher belum dilihat.
- Nama aplikasi di app drawer diubah dari `lespri` menjadi `Lespri` (`res/values/strings.xml`, `app_name`).

### Dokumen
- Folder `QA/` (`CHECKLIST_MANUAL.md`, `DATASET.md`) dihapus. Acuan test case dan dataset uji sekarang hanya [TEST_CASES.md](TEST_CASES.md).
- `WORKLOG.md` dihapus; semua catatan perubahan masuk ke file ini.
- Referensi ke `QA/` dibersihkan di `README.md` (bagian Dokumen Terkait dan Catatan) dan `EXECUTION_PLAN.md` (EP-62).
- Folder `.github/` (`workflows/android.yml`) dihapus. Tidak ada CI GitHub Actions; test dan build dijalankan manual dengan `./gradlew testDebugUnitTest assembleDebug`.
- Referensi CI dibersihkan di `EXECUTION_PLAN.md` (EP-01 dan EP-03).

### CRUD Kelas
- **Kelas** menjadi data master. Entitas `Kelas(id, nama)` di tabel `kelas`; `Murid.kelas` tetap menyimpan nama kelas agar backup lama kompatibel.
- Seeder mengisi kelas `1`–`12` saat instal baru dan Reset Data. Nilai `murid.kelas` lama yang belum ada di master ditambahkan otomatis saat aplikasi dibuka.
- Menu overflow **⋮ → Kelas**: daftar, cari, tambah, ubah, hapus. Nama bebas (tidak harus angka), wajib dan unik case-insensitive. Ubah nama ikut mengubah `murid.kelas`. Hapus ditolak bila kelas dipakai murid (termasuk soft-deleted).
- Form Murid dan filter daftar Murid memakai dropdown kelas dari data master. Filter kelas bernilai awal `Semua`.
- Migrasi database 1→2 menambah tabel `kelas` (`AppDatabase.MIGRATION_1_2`).
- Export-import menyertakan `kelas.csv`. Import menolak `murid.kelas` yang tidak ada di `kelas.csv`. Backup lama tanpa `kelas.csv` tetap diterima; master diisi `1`–`12` ditambah nilai kelas lama murid.
- File: `data/Entities.kt`, `data/AppDatabase.kt`, `data/LespriDao.kt`, `data/LespriRepository.kt`, `data/CsvBackup.kt`, `ui/AppViewModel.kt`, `ui/screens/MasterScreens.kt`, `ui/screens/MuridScreens.kt`, `ui/screens/DashboardScreen.kt`, `MainActivity.kt`.
- Dokumen: README (Peta Modul, bagian 6.6 Kelas, Murid, Export-Import, Reset, Pedoman Input, overflow, model data), FAQ + `assets/faq.md` (4.10 Kelas), TEST_CASES (FND-16, KLS-01…KLS-12, MUR-02, MUR-16, EXP-03, SET-11), EXECUTION_PLAN (EP-12, EP-53).
- Verifikasi: `testDebugUnitTest` dan `assembleDebug` berhasil. Uji di perangkat belum dijalankan. `PLAN_CRUD_KELAS.md` dihapus setelah rencana dieksekusi.

### Filter Tanggal Keuangan
- Klik pada field tanggal (`DateField`) sekarang membuka dialog pilih tanggal. Sebelumnya tidak terjadi apa-apa karena klik tertelan oleh `OutlinedTextField`. Perbaikan di `ui/Common.kt` berlaku untuk semua field tanggal: Sejak/Hingga Buat Tagihan, Tanggal sesi awal/akhir Honor, dan tanggal pembayaran/koreksi.
- Tombol **Kosongkan** tetap berfungsi dan hanya tampil bila tanggal sudah terisi.
- Label filter **Sampai** diganti menjadi **Hingga** (`ui/screens/KeuanganScreens.kt`). Istilah di README, FAQ, `assets/faq.md`, TEST_CASES, dan `wireframe.html` disamakan.
- Verifikasi: `compileDebugKotlin` berhasil. Dialog tanggal belum dicoba di perangkat.

### Opsi Dropdown Filter
- Semua dropdown filter tidak lagi mengulang label field di opsinya. Contoh: field `"Jenjang"` berisi `"Semua"`, `"SD"`, `"SMP"` (bukan `"Jenjang: SD"`).
- Filter di daftar **Murid**: jenjang. Filter di daftar **Jadwal**: hari, status, tutor, murid, mapel (`"Belum ada tutor"` tanpa awalan). Filter di daftar **Tutor**: mapel, jenjang.
- Label field filter Tutor dirapikan dari `"Filter mapel"`/`"Filter jenjang"` menjadi `"Mapel"`/`"Jenjang"`.
- File: `ui/screens/MuridScreens.kt`, `ui/screens/JadwalScreens.kt`, `ui/screens/TutorScreens.kt`.
- Verifikasi: `compileDebugKotlin` berhasil. Tampilan dropdown belum dilihat.

## 1.0.0 — 22 Desember 2026 (MVP)

Rilis implementasi MVP sesuai `EXECUTION_PLAN.md`, `README.md`, dan `TEST_CASES.md`.

### Ada sekarang
- Fondasi: Kotlin + Jetpack Compose + Room/SQLite + MVVM + WorkManager + DataStore + SAF + NotificationManager; minSdk 29, targetSdk/compileSdk 35.
- Skema Room lengkap: jenjang, murid (`SIS-0001`), tutor (`TUT-0001`), kompetensi, ketersediaan, mata pelajaran, jadwal (pola mingguan), presensi (unik `jadwal_id` + `tanggal`, snapshot), tagihan (`INV-YYYY-0001`), detail tagihan (unik `presensi_id`), pembayaran tagihan, pembayaran honor, detail pembayaran honor (unik `presensi_id`), koreksi honor, pengaturan.
- Migrasi database dengan backup programatis sebelum migrasi dan restore otomatis bila gagal; versi skema di Pengaturan.
- Generator ID transaksional yang persisten setelah restart; counter direset hanya oleh Reset Data.
- Master data: murid (cascade Nonaktif ke jadwal, status lewat aksi eksplisit), tutor (kompetensi, ketersediaan, nonaktif = deassign semua jadwal), mata pelajaran (larangan hapus bila dirujuk).
- Jadwal: pola rutin mingguan, deteksi konflik + override alasan, ketersediaan tutor wajib, pengingat WorkManager `rem30`/`remEnd` deterministik dengan aksi notifikasi, pencocokan tutor dan Assign di detail tutor.
- Presensi: hanya setelah sesi berakhir dan jadwal Aktif, koreksi/hapus selama belum dirujuk, terkunci setelah dirujuk.
- Keuangan: Buat Tagihan dari Presensi, pembayaran cicilan/kurang/lebih bayar final, pembayaran koreksi; honor per sesi termasuk honor Rp0, tanggal bayar bebas, lebih bayar final, koreksi honor tanpa mengubah status sesi.
- Dashboard: Aksi Cepat paling atas, Jadwal Hari Ini dengan nama tutor, lima angka tindak lanjut dengan filter awal, peringatan ber-CTA, empty state otomatis.
- Export-import CSV (ZIP + `metadata.csv` versi/jumlah/checksum, soft-deleted ikut diekspor, sanitasi formula, transaksi rollback, mode Gabung/Restore dengan backup otomatis), Reset Data, Pengaturan (versi, privacy policy, reset).
- WhatsApp: lima template yang dapat diubah, placeholder, pratinjau, kembalikan default, tautan `wa.me` (tanpa auto-send).
- FAQ offline dan Bantuan (opsional, butuh internet) dengan cache 24 jam + aset bawaan, fallback pencarian FAQ lokal, validasi output, read-only, tanpa riwayat.
- Unit test JVM untuk aturan kritis (format, ID, jadwal, konflik, pengingat, pencocokan tutor, tagihan, honor, CSV, FAQ).

### Belum diverifikasi / belum selesai
- EP-62: uji manual perangkat (WorkManager reboot/Doze, `wa.me` terpasang/tidak, SAF/storage penuh, migrasi nyata gagal-restore, perangkat low-end 2 GB RAM).
- EP-63: regression penuh P0/P1/E2E dan sign-off QA/PO.
- EP-64: build release bertanda tangan dan instal di perangkat low-end.
- Klien Bantuan memakai endpoint gateway Kilo gratis anonim `https://ai-gateway.kilo.ai/api/v1/chat/completions` dengan model `kilo-auto/free`; tidak ada fallback duck.ai. Offline atau kegagalan menampilkan Pusat Bantuan lokal di layar Bantuan.
