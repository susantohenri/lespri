# Changelog — lespri

File ini mencatat semua perubahan setelah eksekusi [EXECUTION_PLAN.md](EXECUTION_PLAN.md). AI agent wajib memperbarui file ini untuk setiap perubahan.

## 24 Desember 2026

### Gelombang 0 Perbaikan UX Cepat dan Bug Kecil
- **G0-1** `TutorScreens.kt`: subtitle ketersediaan tutor tidak lagi menampilkan ID internal; baris hanya menampilkan hari dan jam.
- **G0-2** `MasterScreens.kt`: pesan **Template tidak boleh kosong** hanya tampil saat isi template kosong.
- **G0-3** `JadwalScreens.kt`: tombol **Ganti Tutor** di detail jadwal dihapus; hanya ada satu tombol **Ubah** menuju form Ubah Jadwal.
- **G0-4** `TutorScreens.kt`: seksi **Jadwal Mendatang** hanya menampilkan jadwal **Aktif**.
- **G0-5** `TutorScreens.kt`: hapus kompetensi dan ketersediaan memakai `ConfirmDialog`.
- **G0-6** `MasterScreens.kt`: **Kembalikan default** template WA memakai `ConfirmDialog`.
- **G0-7** `DashboardScreen.kt`: tombol **Nonaktifkan** jadwal hari ini dipindah ke baris bawah kartu (terpisah dari tombol presensi) dan memakai `ConfirmDialog`.
- **G0-8** `MasterScreens.kt`: tombol **Coba lagi** hanya tampil pada kartu kegagalan Bantuan; tombol **Lihat FAQ** melakukan pencarian lokal dengan pertanyaan yang diketik dan nonaktif bila pertanyaan kosong.
- Dokumen: README bagian 6.1, 6.3, 6.7, 6.13, 6.16, dan 10; FAQ + `app/src/main/assets/faq.md` (versi 2.11); TEST_CASES (DASH-06, TUT-25, TUT-26, JDW-27, JDW-28, WA-16, WA-17, CHAT-08, CHAT-14); CONTOH_PENGGUNAAN_KONTROL; wireframe; UX_FIX_PLAN papan status.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Tampilan di perangkat belum dilihat.

## 23 Desember 2026

### Dokumen Pain Point Target User untuk Konten Promosi
- Tambah `PAIN_POINTS.md`: 23 pain point pengelola les privat/bimbel rumahan yang diselesaikan lespri, dikelompokkan per operasional harian, jadwal/sesi, penagihan, honor/margin, serta data/backup. Tiap item memuat momen, pain point, solusi, bukti/aturan, angle konten, dan batas klaim, plus daftar batasan umum yang tidak boleh diklaim.
- README bagian 14 dan 15: tambah aturan pemeliharaan agar setiap perubahan aplikasi meninjau ulang `PAIN_POINTS.md` (tambah/ubah/hapus pain point atau klaim) pada commit yang sama, seperti `FAQ.md`.
- Tidak ada perubahan kode aplikasi; FAQ dan test case tidak berubah.

### Tab Bawah Tersorot di Layar Turunan
- Tab bawah sebelumnya hanya tersorot bila rute persis sama dengan tab. Di detail/form, tidak ada tab yang tersorot.
- Sekarang tab tetap tersorot sesuai bagiannya: **Murid** untuk `murid`, `murid_form`, `murid_detail`; **Tutor** untuk `tutor`, `tutor_form`, `tutor_detail`; **Jadwal** untuk `jadwal`, `jadwal_form`, `jadwal_detail`, `presensi_form`; **Keuangan** untuk `keuangan`, `tagihan_detail`. Halaman overflow tetap tidak menandai tab.
- File: `MainActivity.kt`. Dokumen: README bagian 10; FAQ + `app/src/main/assets/faq.md` (versi 2.10); TEST_CASES (FND-21).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat belum dilihat.

### Hapus Tampilan Agenda/Mingguan/Daftar di Halaman Jadwal
- Chip pilihan tampilan **Agenda/Mingguan/Daftar** di halaman Jadwal dihapus. Halaman Jadwal kini menampilkan satu daftar semua jadwal (**Aktif** dan **Nonaktif**) urut hari lalu jam, dengan filter yang sama (Hari, Status, Tutor, Murid, Mapel). Tombol **Isi Presensi** pada baris tetap muncul untuk jadwal Aktif yang hari polanya sama dengan hari ini.
- `jadwalView` dihapus dari `AppViewModel.kt`; penyesuaian di `JadwalScreens.kt`, `DashboardScreen.kt`, `MuridScreens.kt`. Wireframe Jadwal disesuaikan.
- Dokumen: README bagian 6.1, 6.7, 7; FAQ + `app/src/main/assets/faq.md` (versi 2.9); TEST_CASES (JDW-01, JDW-41, DASH-23).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan belum dilihat di perangkat.

### Perbaiki Tombol di Detail Murid Terpotong
- Di detail Murid, tombol **Buat Jadwal**, **Buat Tagihan**, dan **Atur Tutor** yang sebelumnya sejajar tiga kolom dengan `maxLines = 1` sehingga hanya tampil "Buat" kini disusun satu per baris selebar layar dengan label utuh.
- File: `MuridScreens.kt`. FAQ tidak berubah (label tombol tidak berubah). TEST_CASES: perilaku tombol tidak berubah.
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat belum dilihat.

### Dokumen Contoh Penggunaan Tombol, Dropdown, dan Input
- Tambah `CONTOH_PENGGUNAAN_KONTROL.md`: contoh nyata pemakaian setiap tombol, dropdown, input, dan dialog per layar (Dashboard, Murid, Tutor, Jadwal, Presensi, Keuangan, Master, Bantuan, Pengaturan, Reset).
- Tautan ditambahkan di README bagian 15. Tidak ada perubahan kode untuk dokumen ini.

### Tombol Tambah Bulat di Kanan Bawah
- Tombol **Tambah** di kanan atas daftar Murid, daftar Tutor, dan layar Jadwal diganti menjadi tombol bulat **+** (floating action button) di kanan bawah layar. Komponen bersama baru `ScreenWithFab` di `ui/Common.kt`; dipakai `MuridScreens.kt`, `TutorScreens.kt`, `JadwalScreens.kt`.
- Tab **Tagihan Murid** di Keuangan mendapat tombol bulat **+** di kanan bawah yang membuka tab **Buat Tagihan** (`KeuanganScreens.kt`).
- `wireframe.html`: tombol **+** pada daftar Murid, Tutor, Jadwal, Tagihan Murid, dan Mata Pelajaran kini bisa diklik dan menuju layar form terkait; ditambah layar wireframe **Tutor - Tambah/Ubah**.
- Dokumen: README bagian 6.2, 6.3, 6.7, 6.10; FAQ + `app/src/main/assets/faq.md` (versi 2.8); TEST_CASES (FND-20).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat/wireframe di browser belum dilihat.

### Rencana Eksekusi Perbaikan UX
- Tambah `UX_FIX_PLAN.md`: 34 tugas dalam 6 gelombang (0–5) dari temuan `UX_REVIEW.md`, lengkap dengan file target, kriteria selesai, dokumen yang wajib ikut diubah, ketergantungan, dan papan status. Lima tugas ditandai butuh keputusan produk (status sesi Batal, tagihan massal, rekap bulanan, arsip/pulihkan, PIN).
- Tautan ditambahkan di README bagian 15. Tidak ada perubahan kode aplikasi; FAQ tidak diubah karena bukan perubahan perilaku aplikasi.
- Verifikasi: tidak ada build/uji; rencana berbasis telaah kode.

### Dokumen Review UX per Layar
- Tambah `UX_REVIEW.md`: review UX seluruh layar dari sudut pandang pengelola bimbel rumahan (15 tutor, 50 murid SD–mahasiswa/CPNS), berisi skor per layar, temuan bervolume prioritas, celah operasional, dan urutan perbaikan yang disarankan.
- Tidak ada perubahan kode aplikasi. Dokumen terkait: README bagian 15 (daftar dokumen). FAQ tidak diubah karena bukan perubahan perilaku aplikasi.
- Verifikasi: tidak ada build/uji; review berbasis telaah kode karena `JAVA_HOME` tidak disetel.

### Format Jenjang + Kelas dan Default Jam Pemilih Jam
- Format gabungan jenjang + kelas di seluruh aplikasi menjadi **"SD Kelas 4"** (sebelumnya "SD 4" / "SD, 4"). Fungsi bersama `jenjangKelasLabel` di `ui/Common.kt`: bagian kosong atau `-` dilewati; jika hanya kelas, tampil "Kelas 4".
- Dipakai di pilihan murid form Jadwal ("Nama (SD Kelas 4)"), baris Murid di detail jadwal, dan subtitle daftar Murid.
- Pemilih jam dibuka di **16:00** saat field masih kosong (sebelumnya 08:00).
- File: `ui/Common.kt`, `ui/screens/JadwalScreens.kt`, `ui/screens/MuridScreens.kt`. Dokumen: README bagian 6.7, FAQ 7.2 + `app/src/main/assets/faq.md` (versi 2.7).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat belum dilihat.

### Hapus Teks Pengantar di Form Jadwal
- Teks "Jadwal adalah pola rutin mingguan: hari + jam. Tidak ada input tanggal." dihapus dari form Tambah/Ubah Jadwal.
- File: `ui/screens/JadwalScreens.kt`. Dokumen: FAQ + `app/src/main/assets/faq.md` (versi 2.6; teks yang dihapus tidak dikutip di FAQ). CHANGELOG.
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat belum dilihat.

### Pemilih Jam di Form Jadwal, Ketersediaan Tutor, dan Presensi
- Input jam mulai dan jam selesai tidak lagi teks bebas. Ketiga form memakai `TimeField` baru di `ui/Common.kt`: field hanya bisa dibaca, tap membuka dialog pemilih jam Material3 24 jam (`TimeInput`).
- Di form Jadwal dan form ketersediaan tutor, memilih jam mulai saat jam selesai masih kosong mengisi jam selesai otomatis satu jam setelahnya (tidak dilakukan jika melewati tengah malam). Jam selesai tetap bisa diubah.
- Jika jam selesai tidak setelah jam mulai, field jam selesai menampilkan pesan **Harus setelah jam mulai**. Form ketersediaan tutor juga menolak simpan dengan snackbar untuk rentang jam tidak valid.
- File: `ui/Common.kt`, `ui/screens/JadwalScreens.kt`, `ui/screens/TutorScreens.kt`. Dokumen: README bagian 6.7, FAQ 5.3, 7.2, 8.3 + `app/src/main/assets/faq.md` (versi 2.5), TEST_CASES (JDW-04, JDW-26).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat belum dilihat.

### Label Tombol Tambah Mapel Cepat
- Tombol cepat tambah mata pelajaran di form Jadwal dan form Kompetensi Tutor diganti dari **+ Tambah mata pelajaran** menjadi **Mapel tidak ada di daftar? Tambah**. Label baru menjelaskan bahwa tombol dipakai saat mapel belum ada di daftar.
- File: `ui/screens/JadwalScreens.kt`, `ui/screens/TutorScreens.kt`. Dokumen: README bagian 3.3 dan 6.4, FAQ 5.2 & 6.3 + `app/src/main/assets/faq.md` (versi 2.4), TEST_CASES (TUT-10, MAP-08).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat belum dilihat.

### Navigasi Tab Dashboard dan Aksi Cepat
- Bug yang diperbaiki: buka Dashboard → tekan tombol Aksi Cepat (mis. Tambah Murid atau Catat Pembayaran) → pilih tab bawah lain → pilih tab **Dashboard** sebelumnya menampilkan halaman dari Aksi Cepat, bukan Dashboard.
- Penyebab: `popUpTo(start) { saveState = true }` dan `restoreState = true` juga dipakai untuk tab Dashboard (start destination), sehingga halaman di atas Dashboard ikut tersimpan dan dipulihkan oleh tab Dashboard.
- Perbaikan: klik tab **Dashboard** memakai `popUpTo(start) { saveState = false }` dan `launchSingleTop = true`; tab lain tidak berubah. Halaman dari Aksi Cepat tetap bisa dibuka lewat tab tujuan atau tombol back.
- File: `MainActivity.kt`. Dokumen: README bagian 10, FAQ 2.6 + `app/src/main/assets/faq.md` (versi 2.3), TEST_CASES (FND-19).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Uji di perangkat belum dijalankan.

### Import CSV: `deleted_at` Kosong Menjadi `NULL`
- Perbaikan pada kode yang sudah ada di working tree: nilai `deleted_at` kosong saat import sekarang disimpan sebagai `NULL` (record aktif), bukan string kosong `""`. Sebelumnya record aktif hasil import bisa dianggap soft-deleted dan hilang dari UI.
- Nilai `deleted_at` yang tidak kosong tetap divalidasi harus tanggal valid; nilai kosong tidak lagi dianggap error. Berlaku untuk murid, tutor, kompetensi_tutor, ketersediaan_tutor, dan jadwal.
- File: `data/CsvBackup.kt` (`parseDeletedAt`). Dokumen: README bagian 6.12 (validasi import), FAQ 12.3 + `app/src/main/assets/faq.md`, TEST_CASES (IMP-21), `onboarding/PROMPT.md` langkah 2.
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel).

### Onboarding Klien dari Spreadsheet (Dokumen dan Tooling)
- Tambah `onboarding/PROMPT.md`: panduan agen AI untuk membuat ZIP backup dari spreadsheet klien, termasuk pengecekan blocker import sebelum ZIP final.
- README bagian 6.12 mendapat bagian **Onboarding klien dari spreadsheet** (alur manual via agen AI, bukan fitur aplikasi); fitur Import Excel (AI) di dalam aplikasi tetap ditunda.
- `.gitignore` mengabaikan `onboarding/input/*` dan `onboarding/output/*` (kecuali `.gitkeep`) agar data pribadi klien tidak ter-commit.
- `dummy-full.zip` ditambahkan di root repo sebagai contoh arsip backup lengkap untuk uji import.
- Tidak ada perubahan perilaku aplikasi. FAQ tidak diubah karena ini bukan fitur aplikasi.

### Navigasi Menu Overflow dan Tab Bawah
- Menu overflow **⋮** sekarang menavigasi dengan `popUpTo(start) { saveState = false }` dan `launchSingleTop = true`. Halaman overflow tidak lagi ikut tersimpan di state tab bawah.
- Bug yang diperbaiki: buka Keuangan → ⋮ → pilih menu (mis. Pengaturan) → Murid → Keuangan sebelumnya menampilkan halaman overflow, bukan Keuangan.
- Tombol back dari halaman overflow kembali ke Dashboard. Item overflow yang ditekan dua kali tidak lagi menumpuk duplikat di back stack.
- File: `MainActivity.kt`. Dokumen: README bagian 10, FAQ 2.6 + `app/src/main/assets/faq.md`, TEST_CASES (FND-17).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Uji di perangkat belum dijalankan.

### Tombol Hapus pada Filter Teks Bebas
- `AppTextField` mendapat parameter opsional `clearable`. Jika aktif dan kolom berisi teks, tombol **✕** tampil dan langsung mengosongkan kolom.
- Filter yang memakai: pencarian nama/telepon (Murid, Tutor), cari nomor invoice/nama murid (Tagihan Murid), cari mata pelajaran, cari jenjang, cari kelas, dan cari di FAQ.
- File: `ui/Common.kt`, `ui/screens/MuridScreens.kt`, `ui/screens/TutorScreens.kt`, `ui/screens/KeuanganScreens.kt`, `ui/screens/MasterScreens.kt`. Dokumen: README bagian 10, FAQ 2.5 + `app/src/main/assets/faq.md`, TEST_CASES (FND-18).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat belum dilihat.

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
