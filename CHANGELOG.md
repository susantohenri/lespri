# Changelog — lespri

File ini mencatat semua perubahan aplikasi dan dokumentasi. AI agent wajib memperbarui file ini untuk setiap perubahan.

## 28 Desember 2026

### Pembaruan Riset Pasar & Model Bisnis, Konsolidasi Rencana, dan Rencana P2 Sprint Berikutnya
- **Riset & keputusan:** perbarui `RISET_PASAR_MODEL_BISNIS.md` sesuai kondisi kode per 28 Desember 2026 (database v6; Pengecualian per tanggal, Ketidakhadiran Izin/Sakit/Alpa, dan cuti murid sudah ada) serta jawaban pemilik: K-01 keduanya (privat & klasikal), K-02 MIG-B (`Sesi` + `KehadiranMurid` + `KehadiranTutor`), K-03 preset saja, K-04 R4 setelah R2, K-05 paket prabayar setelah fondasi Sesi, K-06 honor per sesi flat saja, K-07 cuti mengikuti perilaku kode saat ini.
- **Keputusan produk baru yang dicatat:** batas pemberitahuan Izin configurable default 0 (tanpa batas); Alpa tidak dapat diganti cukup lewat info UI tanpa config; kasus honor khusus hanya tutor hadir + 0 murid = dibayar penuh, sisanya koreksi +/- + catatan; P3 dihapus; perluasan pengingat WhatsApp (event lebih banyak & bahasa lebih sopan) masuk usulan P2; daftar keputusan terbuka sebelum execution plan ditambahkan.
- **Konsolidasi dokumen:** hapus `PLANNING_LOGIN_TUTOR_SISWA.md`, `PLANNING_PREPAID.md`, dan `PLAN_LES_KLASIKAL1.md`; info penting ketiganya diringkas ke `RISET_PASAR_MODEL_BISNIS.md`; tambah `PLAN_P2_NEXT_SPRINT.md` untuk prioritas P2 sprint berikutnya.
- **Dokumentasi:** `README.md` bagian 15 menambah tautan `RISET_PASAR_MODEL_BISNIS.md` dan `PLAN_P2_NEXT_SPRINT.md`. Tidak ada perubahan kode aplikasi.

### Eksekusi Rencana Simpan Isian Form Saat Pindah Menu (`PLAN_SIMPAN_ISIAN_FORM.md` selesai)
- **Draft form di memori (`FormDraft.kt`, `AppViewModel.formDrafts`):** `FormDraftStore` + `rememberFormDraft`; nilai form baru disalin ke draft saat pengguna berpindah lewat **menu bawah** atau **menu titik tiga** (`MainActivity.kt` memanggil `commit()`), dan dihapus setelah simpan/hapus berhasil atau Batal yang berlaku. Tidak ada dialog/banner baru; Import/Export tidak disentuh.
- **Form tercakup:** `MuridFormScreen`, `TutorFormScreen`, `JadwalFormScreen`, `PresensiFormScreen` (per jadwal/tanggal/sesi), `PengecualianFormScreen`, `LiburRentangScreen`, `WaTemplatesScreen`, tab **Buat Tagihan**, **Honor Tutor** (termasuk dialog bayar), dialog **Catat Pembayaran** di `TagihanDetailScreen`, serta dialog di `MuridDetailScreen` dan `TutorDetailScreen` (cuti, kompetensi, ketersediaan, koreksi honor).
- **Asisten Lespri (`AppViewModel`, `HelpScreen`):** pesan, teks pertanyaan, status loading, dan konfirmasi data pribadi dipindah ke `AppViewModel`; jawaban terakhir tetap ada saat keluar/masuk halaman atau pindah menu, dan hanya direset lewat alur pertanyaan baru.
- **Tes & Verifikasi:** tambah `FormDraftStoreTest.kt`; `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug` lulus. Uji manual 360 dp matriks M1–M12 belum dijalankan.
- **Dokumentasi:** README bagian 15 hapus tautan `PLAN_SIMPAN_ISIAN_FORM.md`; hapus `PLAN_SIMPAN_ISIAN_FORM.md`.

### Perbaikan UI Keuangan dan Murid
- **Keuangan → Lihat Tagihan (`KeuanganScreens.kt`):** label **"Sisa"** pada baris tagihan diganti **"Kurang"** dan disorot merah bila > 0; **"Kurang Rp0"** tidak ditampilkan lagi; tombol **Kirim WA** memakai `OutlinedButton`; filter ketiga tab Keuangan kini memakai tombol **Filter (n)** yang bisa dibuka/tutup seperti menu Murid, Tutor, dan Jadwal.
- **Murid (`MuridScreens.kt`):** baris daftar murid tidak lagi menampilkan teks **Tunggakan**.

## 27 Desember 2026

### Eksekusi Accordion Halaman Detail (Prioritas 1) dan Sorotan Merah Status Penting
- **Accordion Halaman Detail (`PLAN_ACCORDION_HALAMAN.md` selesai):**
  - `Common.kt` & `DetailRingkasan.kt`: tambah `AccordionState`, `rememberAccordionState(key)`, dan helper ringkasan header murni di domain.
  - `MuridScreens.kt` (`MuridDetailScreen`), `TutorScreens.kt` (`TutorDetailScreen`), `JadwalScreens.kt` (`JadwalDetailScreen`), `KeuanganScreens.kt` (`TagihanDetailScreen`): seluruh bagian detail memakai `AccordionCard` eksklusif (bagian pertama terbuka default, ringkasan tampil di header saat tertutup) dan tombol aksi utama tetap berada di luar accordion.
- **Sorotan Merah Status Penting (`PLAN_WARNA_STATUS_PENTING.md` selesai):**
  - `AttendanceLogic.kt`: tambah `isTidakHadir(status)` untuk menandai `Izin`, `Sakit`, dan `Alpa` berbasis data.
  - `Common.kt`: tambah `segmentedErrorText(...)`, `titleColor` pada `SectionCard`, `valueColor` pada `LabelValue`, `titleAnnotated`/`subtitleAnnotated` pada `RowItem`, serta `topOptionAnnotated` pada `TutorPickerDialog`.
  - `DashboardScreen.kt`, `JadwalScreens.kt`, `MuridScreens.kt`, `KeuanganScreens.kt`, `PengecualianScreen.kt`: teks **Belum ada tutor** (`tutorId == null`) disorot `MaterialTheme.colorScheme.error` pada baris jadwal, presensi, detail, Buat Tagihan, judul kelompok & ringkasan Honor Tutor, Pengaturan Sesi (termasuk `Ikut jadwal (Belum ada tutor)`), dan Libur Beberapa Tanggal; status **Izin/Sakit/Alpa** disorot merah pada badge Dashboard, judul baris Jadwal/Sesi Pengganti, Riwayat Kehadiran (Detail Jadwal & Detail Murid), dan angka > 0 pada Ringkasan Kehadiran Detail Murid.
- **Tes & Verifikasi:** tambah unit test `ringkasanAccordionDetail` dan `isTidakHadirStatus` di `CoreLogicTest.kt`; `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:assembleDebug` lulus (`BUILD SUCCESSFUL`). Uji manual emulator 360 dp (matriks D-M1..7 dan V-B1..V-E2) belum dijalankan pada sesi ini.
- **Dokumentasi:** perbarui `README.md` (6.1, 6.2, 6.3, 6.7, 6.10, 6.11, dan hapus tautan rencana di bagian 15), `FAQ.md` + `app/src/main/assets/faq.md` (versi 2.30, identik byte-for-byte), `KASUS_NYATA.md`, serta hapus `PLAN_ACCORDION_HALAMAN.md` dan `PLAN_WARNA_STATUS_PENTING.md`.

### Rencana Simpan Isian Form dan Jawaban Asisten Saat Pindah Menu
- Perbarui `PLAN_SIMPAN_ISIAN_FORM.md` sesuai batasan: isian form dipertahankan hanya ketika berpindah melalui menu bawah atau titik tiga kanan atas; tidak menambah dialog/banner/prompt; jawaban terakhir Asisten Lespri tetap ada saat keluar/masuk halaman dan hanya diganti/dihilangkan ketika pertanyaan baru dikirim; Import/Export sepenuhnya dikecualikan.
- Rencana kini memuat inventaris form yang tercakup, state Asisten, solusi in-memory yang dipicu navigasi menu, execution plan A–D, dan matriks verifikasi manual 360 dp.
- README bagian 15: perbarui deskripsi tautan `PLAN_SIMPAN_ISIAN_FORM.md`.
- Tidak ada perubahan kode aplikasi; rencana belum dieksekusi.

### Dashboard Jadwal Hari Ini: Hapus Nonaktifkan dan Tautkan Kartu ke Detail Jadwal
- **Kode:** `DashboardScreen.kt` menghapus tombol **Nonaktifkan** (beserta state/dialog konfirmasi terkait) pada kartu **Jadwal Hari Ini**, dan menambahkan `onClick` pada `RowItem` untuk membuka `jadwal_detail/{id}` tanpa mengganggu tombol **Catat Kehadiran**.
- **Dokumentasi:** `README.md` bagian 6.1, `FAQ.md` (naik ke versi 2.29, 27 Desember 2026), dan `app/src/main/assets/faq.md` diperbarui dan diselaraskan identik byte-for-byte.

### Rencana Sorotan Merah Tutor Kosong dan Kehadiran Izin/Sakit/Alpa
- Tambah `PLAN_WARNA_STATUS_PENTING.md`: daftar lokasi teks **Belum ada tutor** pada baris jadwal/presensi di Dashboard, Jadwal, Murid, Keuangan, dan Pengaturan Sesi (15 titik A1) serta status **Izin/Sakit/Alpa** di daftar kehadiran (6 titik B1); aturan warna `colorScheme.error` hanya pada teks status, lokasi yang tidak perlu diwarnai, keputusan produk, execution plan gelombang A–F, matriks verifikasi manual 360 dp, dan definisi selesai.
- README bagian 15: tambah tautan `PLAN_WARNA_STATUS_PENTING.md`.
- Tidak ada perubahan kode aplikasi; FAQ dan screenshot tidak berubah karena bukan perubahan perilaku aplikasi. Rencana belum dieksekusi.

### Rencana Accordion Halaman Detail
- Tambah `PLAN_ACCORDION_HALAMAN.md`: daftar halaman yang perlu memakai accordion seperti Dashboard (prioritas 1: Detail Murid, Detail Tutor, Detail Jadwal, Detail Tagihan; kandidat opsional dan halaman yang dinilai tidak perlu), ringkasan header per bagian, keputusan produk yang perlu disetujui, execution plan gelombang A–G, matriks verifikasi manual 360 dp, dan definisi selesai.
- README bagian 15: tambah tautan `PLAN_ACCORDION_HALAMAN.md`.
- Tidak ada perubahan kode aplikasi; FAQ dan screenshot tidak berubah karena bukan perubahan perilaku aplikasi. Rencana belum dieksekusi.

### Eksekusi Audit Pesan UI dan Pedoman Pesan
- **Kode UI:** menerapkan saran [AUDIT_PESAN_UI_TARGET_USER.md](AUDIT_PESAN_UI_TARGET_USER.md) — mengganti jargon (record, relasi, dirujuk, diarsipkan, snapshot, database, transaksi, checksum, ID, batch, piutang, terutang, jejak audit, selisih bayar positif, Assign, Export/Import, placeholder, default) dengan bahasa pengelola les; pesan error tidak lagi membocorkan "kesalahan database"; dialog hapus/presensi/koreksi dijelaskan dengan bahasa sehari-hari; label menu menjadi **Backup & Pulihkan Data**, **Backup Data**, **Pulihkan dari Backup**, **Perlu Dikerjakan**, **Honor tutor belum dibayar**, **Tetapkan tutor**, **Kembalikan ke bawaan**, **Kode yang bisa dipakai**, dan **Kebijakan Privasi**.
- **UI backup:** detail teknis ZIP/CSV/checksum dipindah ke bagian **Info file backup**; laporan gagal pulihkan dibatasi maksimal 3 masalah utama; judul form menjadi **Tambah/Ubah Murid**, **Tambah/Ubah Tutor**, **Tambah/Ubah Jadwal**.
- **Pesan Asisten dan template:** label **Honor belum dibayar**, **Murid perlu dikerjakan**, pesan offline yang lebih singkat, dan template pengingat akhir sesi yang lebih jelas; tes `HelpLogicTest.kt` disesuaikan.
- **Dokumentasi:** README bagian 17 **Pedoman Pesan UI** ditambahkan (aturan penulisan, padanan istilah wajib, label baku); FAQ + `app/src/main/assets/faq.md` naik ke versi 2.26 dan identik; README, PAIN_POINTS (v1.5), KASUS_NYATA, panduan pitching, `wireframe.html`, dan README tiap pain point diselaraskan dengan label baru.
- **Screenshot:** 22 bukti visual yang memuat teks berubah diambil ulang pada emulator 1080x1920 (PP-01, PP-02-02, PP-04, PP-05-03, PP-06-02, PP-11-02, PP-12, PP-14-01, PP-18-02, PP-19, PP-21, PP-22-02, PP-23-01); inventaris di DOKUMENTASI_SCREENSHOT dan screenshots/README diperbarui.
- **Verifikasi:** `./gradlew testDebugUnitTest assembleDebug` lulus (BUILD SUCCESSFUL, 1 menit 2 detik; hanya peringatan ikon deprecated di MainActivity.kt); `FAQ.md` identik dengan aset aplikasi. Uji manual seluruh alur di perangkat tidak dijalankan.

### Penghapusan TEST_CASES.md dan Konsolidasi Mitigasi ke KASUS_NYATA.md
- Menghapus `TEST_CASES.md` beserta referensi aktifnya di `README.md`, `PLANNING_PREPAID.md`, dan `PLAN_EKSEKUSI_GAP06.md`.
- Memindahkan matriks risiko, mitigasi, dan wayout operasional (`R-01`–`R-34` dan playbook) ke `KASUS_NYATA.md` bagian 8.
- Dokumentasi saja; tidak ada perubahan kode aplikasi.

### Pembaruan Halaman Bantuan (Asisten Lespri)
- **Kode:** `Faq.kt` atur prompt #7 tidak menyebut aplikasi menambahkan footer; `validateAnswer` tetap membuang baris "Sumber: ...". `AndroidManifest.xml` menambahkan `windowSoftInputMode="adjustResize"` pada `MainActivity`; `MainActivity.kt` menyembunyikan bottom navigation pada rute `help`/`faq`; `Common.kt` (`AppTextField`) menambahkan parameter `maxLines`, `keyboardOptions`, `keyboardActions`; `MasterScreens.kt` (`HelpScreen`/`ChatBubble`) diterapkan: 1 greeting awal (online/offline) tanpa penjelasan kemampuan baca data, placeholder "Tulis pertanyaan atau kendala…", tombol `Buka FAQ` diganti `OutlinedButton` (jelas clickable), hapus tombol `Buka FAQ` di bawah `Kirim`, hapus footer `Sumber: ...` pada jawaban, tombol `Coba lagi` diganti `FilledTonalButton`, area input menjadi `Row` sejajar input + `Kirim` dengan `ImeAction.Send` dan `maxLines = 4`, keyboard disembunyikan setelah kirim, serta tombol **`Ajukan pertanyaan lain`** (`resetChat`) yang muncul setelah jawaban untuk mereset ke greeting awal.
- **Dokumentasi:** README 6.16, FAQ.md bagian 15, dan aset `app/src/main/assets/faq.md` diselaraskan dengan copy/alur baru; versi dokumen FAQ naik ke 2.27 (27 Desember 2026); `FAQ.md` dan aset identik byte-for-byte.

### Penghapusan EXECUTION_PLAN.md dan UIUX_REVIEW.md
- Menghapus `EXECUTION_PLAN.md` dan `UIUX_REVIEW.md` beserta referensi aktif ke kedua dokumen tersebut di `README.md`, `PLANNING_PREPAID.md`, dan header `CHANGELOG.md`.
- Memindahkan ringkasan status rilis/QA, backlog perbaikan UX yang belum dikerjakan, dan item yang menunggu keputusan produk ke bagian **Catatan** di `README.md`.
- Dokumentasi saja; tidak ada perubahan kode aplikasi.

## 27 Desember 2026

### Dashboard Jadwal Hari Ini: Hapus Nonaktifkan dan Tautkan Kartu ke Detail Jadwal
- **Kode:** `DashboardScreen.kt` menghapus tombol **Nonaktifkan** (beserta state/dialog konfirmasi terkait) pada kartu **Jadwal Hari Ini**, dan menambahkan `onClick` pada `RowItem` untuk membuka `jadwal_detail/{id}` tanpa mengganggu tombol **Catat Kehadiran**.
- **Dokumentasi:** `README.md` bagian 6.1, `FAQ.md` (naik ke versi 2.29, 27 Desember 2026), dan `app/src/main/assets/faq.md` diperbarui dan diselaraskan identik byte-for-byte.

### Label Backup ZIP pada UI dan Dokumentasi
- **UI:** `DashboardScreen.kt` menyebut file backup ZIP pada empty state dan tombolnya; `MasterScreens.kt` memakai judul **Export Backup (ZIP)** / **Import Backup (ZIP)** serta label ZIP pada Reset Data. Notifikasi ekspor sukses dan pesan gagal membuat arsip juga menyebut ZIP.
- **Dokumentasi:** FAQ dan aset aplikasi dinaikkan ke versi 2.25; README, TEST_CASES, KASUS_NYATA, PAIN_POINTS, panduan pitching, panduan screenshot PP-21, inventaris screenshot, dan `wireframe.html` kini menjelaskan arsip ZIP berisi CSV per entitas.
- **Verifikasi:** `./gradlew testDebugUnitTest assembleDebug --rerun-tasks` lulus (BUILD SUCCESSFUL, 1 menit 9 detik). Pada emulator 360 dp, empty state dan kartu Export/Import tidak memotong label ZIP; `(ZIP)` pada tombol Dashboard membungkus ke baris kedua. `FAQ.md` identik dengan aset aplikasi, screenshot PP-21-01/02 terverifikasi 1080×1920, dan `git diff --check` bersih. Peringatan compile hanya menyangkut ikon deprecated yang sudah ada di `MainActivity.kt`.

## 27 Desember 2026

### Dashboard Jadwal Hari Ini: Hapus Nonaktifkan dan Tautkan Kartu ke Detail Jadwal
- **Kode:** `DashboardScreen.kt` menghapus tombol **Nonaktifkan** (beserta state/dialog konfirmasi terkait) pada kartu **Jadwal Hari Ini**, dan menambahkan `onClick` pada `RowItem` untuk membuka `jadwal_detail/{id}` tanpa mengganggu tombol **Catat Kehadiran**.
- **Dokumentasi:** `README.md` bagian 6.1, `FAQ.md` (naik ke versi 2.29, 27 Desember 2026), dan `app/src/main/assets/faq.md` diperbarui dan diselaraskan identik byte-for-byte.

### GAP-06 dan GAP-10 Dieksekusi — Kehadiran Izin/Sakit/Alpa dan Cuti Sementara Murid
- **Skema dan migrasi:** `AppDatabase.VERSION = 6` dengan `MIGRATION_5_6` yang menjaga data lama: tabel `ketidakhadiran` (prefix ID `KHD`, status `Izin`/`Sakit`/`Alpa`, unik `(jadwalId, tanggal, sesiKey)` mengikuti GAP-05, FK ke `jadwal`/`murid`), kolom `Murid.cutiMulai`, `Murid.cutiKembali`, dan `Jadwal.nonaktifKarenaCuti` (default 0). Migrasi didaftarkan di `AppDatabase.build`; `fallbackToDestructiveMigration` tetap ada untuk jalur lama.
- **Domain:** `AttendanceLogic.kt` (validasi status, ringkasan Hadir/Izin/Sakit/Alpa, lookup per kemunculan dan `sesiKey`, `sudahDicatat`) dan `CutiLogic.kt` (status murid Aktif/Cuti/Nonaktif, validasi tanggal mulai/ubah, `cutiSudahBerakhir`, label cuti).
- **Repository, DAO, ViewModel:** `saveKetidakhadiran`/`deleteKetidakhadiran`, eksklusivitas Presensi ↔ Ketidakhadiran dan pengecualian GAP-05 di repository serta import, `deleteJadwal`/`deleteMurid` mengarsipkan bila ada ketidakhadiran, `mulaiCutiMurid`/`ubahTanggalKembaliCuti`/`aktifkanKembaliMurid` (transaksi atomik, hitung jadwal terdampak), `setMuridStatus` menolak Cuti langsung dan membersihkan cuti saat Nonaktif, `setJadwalStatus`/`checkJadwal` memblokir saat Cuti, hapus murid membatalkan notifikasi cuti, `resetAll` menghapus ketidakhadiran. StateFlow `ketidakhadiran` dan aksi VM dengan snackbar sukses.
- **Pengingat:** kontrak `ReminderGateway` ditambah `scheduleCutiReturn`/`cancelCutiReturn`/`reconcileCuti`; `WorkManagerReminderGateway` memakai unique work `cutiReturn:<muridId>` pukul 08.00 tanggal kembali (tidak menjadwalkan waktu lampau) dan membatalkan notifikasi saat cuti selesai/nonaktif/hapus/reset; `CutiReturnWorker` menampilkan notifikasi **Cuti berakhir** tanpa mengubah database; `BootReceiver` dan `AppViewModel` merekonsiliasi cuti saat start/import.
- **UI:** form `presensi_form` berjudul **Kehadiran** dengan pilihan status Hadir/Izin/Sakit/Alpa, mode edit/hapus ketidakhadiran, InfoNote **Tidak ditagih dan tidak dihitung honor.**; Dashboard/daftar Jadwal memakai **Catat Kehadiran**/**Sudah diisi**/**Sudah dicatat**, badge **Terlewat** dan ringkasan belum presensi mengecualikan ketidakhadiran; Detail Jadwal menampilkan CTA **Catat Kehadiran [tanggal]**, riwayat kehadiran gabungan, dan info cuti; Detail Murid menampilkan **Ringkasan Kehadiran** dan **Riwayat Kehadiran**, aksi **Cuti Sementara** (dialog tanggal kembali), **Aktifkan Kembali**, **Ubah Tanggal Kembali**, **Nonaktifkan**; filter Murid **Semua/Aktif/Cuti/Nonaktif**; Dashboard menampilkan kartu **Cuti Berakhir** sebelum Peringatan.
- **CSV:** tabel baru `ketidakhadiran.csv` di akhir `TABLES`, kolom `cuti_mulai`, `cuti_kembali` di `murid.csv`, dan `nonaktif_karena_cuti` di `jadwal.csv`, metadata skema 6. Import menerima backup skema 5 tanpa `ketidakhadiran.csv`/kolom baru, memvalidasi status ketidakhadiran, eksklusivitas dengan Presensi/pengecualian, status murid Cuti beserta tanggal, dan flag `nonaktif_karena_cuti`; restore menghapus ketidakhadiran sebelum jadwal; laporan menyertakan jumlah `ketidakhadiran`.
- **Asisten:** `HelpDataReader` memisahkan fakta **Murid cuti** dan **Murid nonaktif**; `HelpQueryPlanner` mengenali kata `cuti` untuk topik perhatian murid. Tidak ada aksi/klaim pencatatan baru; `HelpReadOnlyDao` tetap hanya `SELECT`; audit tidak menemukan angka "belum presensi" di Asisten yang perlu diubah.
- **Tes dan verifikasi:** tambah `AttendanceLogicTest.kt` (5 test), `CutiLogicTest.kt` (5 test), dan 1 test planner cuti di `HelpLogicTest.kt`. Hasil: `./gradlew :app:compileDebugKotlin`, `:app:testDebugUnitTest` (82 test, 0 gagal), `:app:compileDebugAndroidTestKotlin`, dan `:app:assembleDebug` lulus; `diff -q FAQ.md app/src/main/assets/faq.md` identik. **Belum diverifikasi:** uji manual perangkat/emulator (matriks bagian 8 rencana GAP-06/GAP-10), uji migrasi `5 → 6` nyata di perangkat, uji WorkManager/notifikasi cuti nyata, ekspor/impor ZIP nyata, dan tampilan UI/wireframe di browser. Screenshot bukti untuk state baru belum diambil.
- **Dokumen:** README (6.1, 6.2, 6.7, 6.8, 6.12, 8.2, 8.3, 9, 13, 15), FAQ + `app/src/main/assets/faq.md` (versi 2.26, identik; 3.4, 3.9, 4.1–4.5, 8.2, 8.6, 12.1–12.3, 12.6, 13.3, 16, 17, 18), TEST_CASES (PRE-29…PRE-32, DASH-37/38, MUR-23…MUR-30, JDW-66, EXP-12/13, IMP-23/24, DEL-15, R-36/R-37), KASUS_NYATA (kasus 10–12), `wireframe.html` (section state baru), `onboarding/PROMPT.md` (tabel/validasi CSV dan skema 6), `PAIN_POINTS.md` (versi 1.5, catatan tinjauan).
- **Penutupan rencana:** `PLAN_EKSEKUSI_GAP06.md` dan `PLAN_EKSEKUSI_GAP10.md` dihapus setelah dieksekusi sesuai konvensi repo; tautannya di README bagian 15 dihapus. Penyesuaian terhadap baseline: versi skema naik dari 5 ke 6 (bukan 4→5), `Ketidakhadiran` memakai `sesiKey` agar konsisten dengan sesi pengganti GAP-05, dan backup skema 5 tetap diterima.

## 26 Desember 2026

### GAP-05 Dieksekusi — Pindah/Batal Satu Pertemuan, Libur, dan Libur Rentang Tanggal
- **Data dan skema:** `AppDatabase.VERSION = 5` dengan entitas baru `PengecualianSesi` (prefix ID `PNC`; `jenis` Libur/Batal/Pindah, field pengganti opsional, `riwayat_perubahan`) dan kolom `Presensi.sesiKey` (default `reguler`) dengan kunci unik `(jadwal_id, tanggal, sesi_key)`. Sesuai keputusan #14, tanpa migrasi data lama: database versi sebelumnya dibuat ulang lewat `fallbackToDestructiveMigration()`, dan backup CSV dengan skema di bawah 5 ditolak dengan pesan jelas.
- **Domain:** `PengecualianLogic.kt` (baru) berisi validasi Pindah/override, occurrence efektif (tanggal dikecualikan, sesi pengganti, rapel dua sesi di hari pola sama), `effectiveLastEndedOccurrence`, `nextRemindersWithExceptions`, validasi jadwal/tutor pengganti, riwayat perubahan, dan `occurrenceDatesInRange`.
- **Repository, ViewModel, pengingat:** `savePengecualian`, `savePengecualianBatch`, `deletePengecualian`, kunci edit/hapus pengecualian setelah ada Presensi (dan terkunci setelah masuk tagihan/honor), `savePresensi` dengan `sesiKey` dan penolakan presensi reguler pada tanggal dikecualikan, `deleteJadwal` soft-delete bila ada pengecualian. Pengingat memakai nama work `rem30:{jadwalId}:{tanggal}:p:{pengecualianId}` (dan `remEnd:...`) untuk sesi pengganti, melewati tanggal Libur/Batal, memakai jam/tutor pengganti, dan direkonsiliasi saat jadwal/pengecualian berubah.
- **UI:** layar baru `PengecualianScreen.kt` (**Atur Pengecualian** dan **Libur Rentang Tanggal** dengan cakupan Semua/Sebagian, filter Tutor, pilih semua jadwal tutor, dan pratinjau; rute `pengecualian_form` dan `libur_rentang`). Dashboard dan daftar Jadwal menampilkan sesi pengganti (isi presensi, kirim pengingat WA, **Pindah lagi / Batal**) dan menyembunyikan kemunculan yang dikecualikan; Detail Jadwal mendapat tombol **Atur Pengecualian**, bagian **Pengecualian & Sesi Pengganti**, dan riwayat perubahan; form Presensi menandai sesi pengganti dan menyimpan `sesiKey`.
- **CSV dan Asisten:** tabel baru `pengecualian_sesi.csv`, kolom `sesi_key` di `presensi.csv`, metadata skema 5, validasi/import pengecualian dan presensi per `sesi_key`, restore menghapus pengecualian sebelum jadwal; ringkasan Dashboard Asisten menghitung jadwal efektif dan sesi pengganti hari ini.
- **Tes dan verifikasi:** tambah 14 unit test di `PengecualianLogicTest.kt` dan sesuaikan `FakeDao` di `HelpLogicTest.kt`. Hasil: `./gradlew :app:compileDebugKotlin`, `:app:testDebugUnitTest` (71 test, 0 gagal), `:app:compileDebugAndroidTestKotlin`, dan `:app:assembleDebug` lulus; `diff -q FAQ.md app/src/main/assets/faq.md` identik. **Belum diverifikasi:** uji manual perangkat/emulator (matriks bagian 8 `GAP-05.md`), uji WorkManager nyata, uji database lama dibuat ulang di perangkat, ekspor/impor ZIP nyata, dan tampilan UI/wireframe di browser. Bukti screenshot belum diambil ulang untuk state baru.
- **Dokumen:** README (6.1, 6.7, 6.8, 6.12, 8.2, 8.3, 9, 13, 15), FAQ + `app/src/main/assets/faq.md` (versi 2.25, identik; 7.5–7.6, 7.17, 7.19–7.27, 8.2, 8.5, 8.9, 8.11–8.12, 12.1–12.3, 12.6, 16, 17, 18), TEST_CASES (JDW-27, JDW-36, JDW-38, DASH-19, PRE-03, JDW-55…JDW-65, PRE-26…PRE-28, DASH-36, WA-25, EXP-11, IMP-14, IMP-22, DEL-14, R-03, R-34, R-35, traceability, checklist), KASUS_NYATA bagian 7b (kasus 5.6 #1–#9; #10 tidak dicakup), `wireframe.html` (4 layar baru, belum dilihat di browser), `onboarding/PROMPT.md` (tabel/validasi CSV), `UIUX_REVIEW.md` (P-01/G1-3 sebagian selesai, sisa GAP-06), `PAIN_POINTS.md` (versi 1.4; PP-02, PP-04, PP-08 diperbarui; screenshot PP-08 perlu diambil ulang).
- **Penutupan rencana:** `GAP-05.md` dihapus setelah dieksekusi sesuai konvensi repo; tautannya di README bagian 15 dihapus. `wireframe-gap05.html` tetap ada sebagai wireframe pendamping.

### Aturan Review Screenshot untuk Pain Point
- README dan `PAIN_POINTS.md` kini mewajibkan review bukti screenshot setiap kali daftar pain point berubah; pain point baru harus memiliki folder `screenshots/PP-nn/`, README, dan screenshot PNG aktual sebelum dianggap lengkap.
- `DOKUMENTASI_SCREENSHOT.md` dan `screenshots/README.md` menjelaskan review untuk item yang ditambah/diubah/dihapus serta pembaruan indeks dan inventaris.
- Dokumentasi saja; tidak ada perubahan kode aplikasi dan tes tidak dijalankan.

## 25 Desember 2026

### Dashboard Accordion dengan Aksi Cepat Terbuka Default
- `DashboardScreen.kt`: **Aksi Cepat** kini memakai `AccordionCard` dan menjadi accordion pertama (indeks 0) yang terbuka secara default; **Jadwal Hari Ini** (1), **Perlu Ditindaklanjuti** (2), dan **Peringatan** (3) digeser agar tetap accordion eksklusif — hanya satu bagian terbuka dan header tertutup menampilkan ringkasan. Kartu **Belum ada data?** tetap tampil seperti semula saat database kosong.
- Dokumen: README 6.1 menjelaskan accordion Dashboard dan default **Aksi Cepat** terbuka; FAQ + `app/src/main/assets/faq.md` (versi 2.24, identik) menambahkan penjelasan accordion; `PAIN_POINTS.md` (versi 1.3) memperbarui PP-01; `TEST_CASES.md` memperbarui DASH-01 dan menambah DASH-35. `GAP_OPERASIONAL` ditinjau: tidak ada gap operasional yang berubah karena ini hanya perubahan tata letak UI.
- Verifikasi: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest` lulus (BUILD SUCCESSFUL, 1 menit 8 detik; hanya peringatan deprecated ikon lama di `MainActivity.kt`); uji manual tampilan accordion di perangkat belum dilakukan.

### Daftar Halaman Screenshot per Pain Point
- `PAIN_POINTS.md` (versi 1.2, 25 Desember 2026): tambah bagian **Halaman yang perlu di-screenshot** pada PP-01…PP-23 berisi halaman/layar, state yang perlu diambil (filter, banner, dialog, badge, notifikasi), dan nama menu/tombol persis untuk kebutuhan konten. Bagian **Cara Memakai Daftar Ini** diperbarui dengan panduan memakai daftar screenshot.
- Rapikan rujukan UI agar sesuai aplikasi: koreksi pembayaran tagihan memakai **Catat Pembayaran** dengan nominal negatif (bukan tombol terpisah) pada PP-07/PP-14, tombol koreksi honor **Kirim WA koreksi** pada PP-19, dan placeholder chat **Asisten Lespri** pada PP-23.
- README bagian 15: perbarui deskripsi `PAIN_POINTS.md`.
- Tidak ada perubahan kode aplikasi.

### Panduan Pitching ke Calon Klien
- Tambah `PANDUAN_PITCHING_CALON_KLIEN.md`: panduan internal pitching untuk pemilik/operator lespri, berisi inti pitch 30 detik, formula 5 langkah, aturan dan etika kontak, senjata pain → fitur, kumpulan greeting per channel/konteks (referral, cold WA, IG/TikTok DM, email, admin/koordinator, tutor dengan tim, telepon), lima target pasar dengan opsi jalur obrolan, cabang balasan umum, daftar pertanyaan kualifikasi/discovery/demo/penutup/disqualifikasi, alur demo 5–10 menit, follow-up, dan penanganan objection.
- Dokumen menegaskan batasan klaim: hanya menjual fitur yang ada di README/FAQ; fitur yang belum ada (multi-user/cloud, auto-send WA, batal/pindah sesi, izin/sakit/alpa, cuti, klasikal, paket kuota, laporan lengkap/PDF, import Excel otomatis) tidak boleh dijanjikan.
- README bagian 15: tambah tautan `PANDUAN_PITCHING_CALON_KLIEN.md`.
- Tidak ada perubahan kode aplikasi.

### Rencana Eksekusi GAP-05 dan GAP-06
- Tambah `PLAN_EKSEKUSI_GAP05.md`: rencana eksekusi GAP-05 (pindah/batal satu pertemuan dan libur) dalam gelombang A–E, mencakup tabel `PengecualianSesi` per `jadwalId + tanggal`, jenis **Libur/Batal/Pindah**, sesi pengganti sekali jalan, pencegahan dan penjadwalan ulang pengingat WorkManager, validasi Presensi/Ketidakhadiran, migrasi database, backup CSV `pengecualian_sesi.csv`, unit test, matriks uji manual, dan dokumentasi.
- Tambah `PLAN_EKSEKUSI_GAP06.md`: rencana eksekusi GAP-06 (status kehadiran izin/sakit/alpa) dalam gelombang A–E, mencakup tabel `Ketidakhadiran`, eksklusivitas satu status per kemunculan, integrasi Dashboard/Agenda/Detail Jadwal/Detail Murid/Form Kehadiran, aturan tagihan dan honor hanya dari Presensi, migrasi database, backup CSV `ketidakhadiran.csv`, unit test, matriks uji manual, dan dokumentasi.
- Keputusan produk yang masih perlu disetujui dicatat di bagian 2 masing-masing rencana; GAP-05 juga menunggu persetujuan membuka cakupan MVP. Tidak ada perubahan kode aplikasi; kedua rencana belum dieksekusi.
- `GAP_OPERASIONAL1.md` (versi 1.3, 25 Desember 2026): status GAP-06 menjadi **Rencana tersedia — belum dieksekusi** dengan tautan ke `PLAN_EKSEKUSI_GAP06.md` (tetap P1 setelah rencana GAP-02); status GAP-05 menjadi **Rencana tersedia — belum dieksekusi (menunggu persetujuan cakupan MVP)** dengan tautan ke `PLAN_EKSEKUSI_GAP05.md` dan dipindahkan ke awal band P2 sesuai aturan urutan kesiapan rencana.
- README bagian 15: tambah tautan `PLAN_EKSEKUSI_GAP05.md` dan `PLAN_EKSEKUSI_GAP06.md`.

### Rencana Eksekusi GAP-10 — Cuti/Pause Sementara Murid
- Tambah `PLAN_EKSEKUSI_GAP10.md`: rencana eksekusi GAP-10 dalam gelombang A–E, mencakup status murid **Cuti** dan tanggal kembali, penonaktifan sementara jadwal Aktif dengan penanda `nonaktifKarenaCuti`, reaktivasi hanya jadwal terdampak cuti, pengingat cuti berakhir di Dashboard dan notifikasi lokal, migrasi database `4 → 5`, backup CSV skema 5 dengan kompatibilitas backup lama, integrasi Asisten Lespri, unit test, matriks uji manual, dan dokumentasi.
- Keputusan produk yang masih perlu disetujui dicatat di bagian 2 rencana: cuti mulai saat aksi dijalankan, tanggal kembali wajib setelah hari ini dan dapat diubah selama cuti, transisi Cuti ke Nonaktif membersihkan data cuti, serta reaktivasi tetap lewat aksi pengguna (tidak otomatis oleh worker).
- `GAP_OPERASIONAL1.md` (versi 1.2, 25 Desember 2026): status GAP-10 menjadi **Rencana tersedia — belum dieksekusi** dengan tautan ke `PLAN_EKSEKUSI_GAP10.md`; GAP-10 dipindahkan ke awal band P3 agar sesuai aturan urutan kesiapan rencana.
- README bagian 15: tambah tautan `PLAN_EKSEKUSI_GAP10.md`.
- Tidak ada perubahan kode aplikasi; rencana belum dieksekusi.

### Urutkan GAP_OPERASIONAL1 Berdasarkan Prioritas & Dampak
- `GAP_OPERASIONAL1.md` (versi 1.1, 25 Desember 2026): tambah legenda **Prioritas** (P1–P4/Selesai) dan kriteria urutan (dampak harian → status kesiapan rencana → risiko data/keuangan → ID).
- Indeks dan detail gap diurutkan ulang secara global: **P1** (5) GAP-02, 06, 20, 24, 09; **P2** (6) GAP-03, 05, 12, 14, 15, 19; **P3** (7) GAP-11, 22, 07, 08, 10, 18, 21; **P4** (6) GAP-04, 13, 16, 17, 23, 25; **Selesai** (1) GAP-01 di bagian akhir.
- Tambah baris **Kategori** pada tiap detail agar kategori tetap terlihat setelah pengelompokan ulang; perbaiki tautan rencana sumber ke `PLAN_LES_KLASIKAL1.md` dan `PLAN_JADWAL_BEBERAPA_HARI1.md`.
- Tidak ada perubahan status/kasus gap maupun kode aplikasi.

### Eksekusi Jadwal Beberapa Hari Sekaligus (Opsi B)
- **A1** `RepoModels.kt`: tipe `JadwalDayValidation`, `JadwalBatchValidation`, `JadwalBatchResult`, `JadwalBatchSaveOutcome`. `Formatters.namaHariList`; `ScheduleLogic.uniqueValidDays`, `findBatchConflicts`, `unavailableDaysForTutor`.
- **A2** `LespriRepository.kt`: validasi satu input diekstrak ke `validateJadwalInput` (aturan/pesan `checkJadwal` lama tidak berubah); tambah `checkJadwalBatch`, `saveJadwalBatch` (all-or-nothing dalam satu transaksi, `created_at` sama, pengingat per record dengan try/catch), dan `getTutorOptionsForDays` (tutor harus lolos semua hari; alasan menyebut hari).
- **A3** `AppViewModel.kt`: `saveJadwalBatch` (callback selalu dipanggil sekali) dan `getTutorOptionsForDays`. API lama tidak berubah.
- **B1-B4** `JadwalScreens.kt`: form **Tambah Jadwal** memakai tujuh `FilterChip` hari (bantuan "Boleh pilih lebih dari satu hari"); form **Ubah** tetap satu DropdownField. Opsi tutor dimuat untuk semua hari terpilih (dengan info "Ketersediaan dicek untuk: ..."). Submit batch memakai `AlertBanner` error per hari ("Jadwal belum disimpan"), tombol **Simpan** nonaktif selama proses. Satu hari -> detail + "Jadwal disimpan."; banyak hari -> daftar Jadwal + "N jadwal disimpan (Senin, Rabu, Jumat).".
- **C1** `CoreLogicTest.kt`: `namaHariListUniqueSorted`, `uniqueValidDaysSorted`, `batchConflictsOnlyOnSameDay`, `unavailableDaysForTutorBatch`.
- **C2** Verifikasi: `./gradlew :app:compileDebugKotlin` dan `:app:testDebugUnitTest` lulus (exit 0; 35 tes di CoreLogicTest). `AppDatabase.VERSION` tetap 4; tidak ada perubahan entitas/DAO/CsvBackup untuk fitur ini. Uji manual 12 skenario di perangkat/emulator 360 dp **belum dilakukan**.
- **D1/D2** README (6.7, 6.15, 7.3, 14), FAQ + `app/src/main/assets/faq.md` (versi 2.23, identik; 7.1/7.2/7.4/7.9 + pertanyaan baru 7.18), wireframe (chip Senin/Rabu/Jumat, catatan batch), TEST_CASES (JDW-03/06/07, JDW-45–JDW-54, R-04/R-05), KASUS_NYATA (form Tambah/Ubah Jadwal), GAP-01. PAIN_POINTS ditinjau: tidak ada pain point berulang-input jadwal, jadi tidak diubah.
- **Opsi A** (tombol salin jadwal) tidak dikerjakan.

### Eksekusi Asisten Lespri Baca Data (Read-Only)

- Implementasi **kondisi data read-only**: `HelpModels`, `HelpReadOnlyDao` (hanya `SELECT`, tanpa perubahan skema/`AppDatabase.VERSION`), `HelpDataReader`, `HelpQueryPlanner`, `HelpContextBuilder`, penyambungan `HelpService`/`KiloAiProvider`/`FaqLogic`/`AppViewModel`, dan wiring di `HelpScreen`.
- Batas: whitelist topik, maksimal 10 baris/topik, 4.096 byte UTF-8, timeout 500 ms; FAQ-only fallback saat gagal/timeout/terlalu besar; satu retry FAQ-only bila percobaan dengan konteks data gagal; rate limit tetap 10 pertanyaan/10 menit.
- Data: nomor HP, alamat, rekening, nama wali, email, catatan/lokasi, database penuh, riwayat transaksi, dan template WhatsApp tidak dikirim; nama tanpa penyebutan memakai alias; nama ambigu meminta klarifikasi; angka dihitung di perangkat dengan `Billing`/`ScheduleLogic`/`Formats`.
- Prompt/validator: system prompt dua sumber (FAQ + kondisi data yang data tidak tepercaya), penolakan klaim aksi, footer dinamis **Sumber: Pusat Bantuan lespri** atau **Sumber: data lespri & Pusat Bantuan lespri**.
- Verifikasi: `./gradlew clean :app:compileDebugKotlin :app:testDebugUnitTest` lulus (57 tes: 35 CoreLogic + 20 HelpLogic + 2 HelpReadOnlyGuard); `./gradlew :app:compileDebugAndroidTestKotlin` lulus; `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.lespri.app.HelpReadOnlyIntegrationTest` lulus (6 skenario konteks, checksum/baris tabel, field sensitif, batas 4 KB/10 baris).
- Dokumen: README 6.16 dan bagian privasi/arahan diperbarui; FAQ.md dan aset `faq.md` versi 2.23; TEST_CASES CHAT-02/05/09/11 diperbarui dan CHAT-15…CHAT-23 ditambahkan; KASUS_NYATA dan wireframe diperbarui; rencana `PLAN_KILO_BACA_DB1.md` dan `PLAN_EKSEKUSI_KILO_BACA_DB1.md` dihapus setelah selesai.
- **Keterbatasan:** uji manual UI 12 skenario di perangkat belum dilakukan; verifikasi otomatis unit/instrumentasi di atas lulus. Pratinjau UI/chat otomatis tidak dijalankan.

### Koreksi Pembayaran Tagihan Bernilai Negatif Tanpa Syarat Alasan
- **Perilaku:** nominal pembayaran tagihan boleh negatif (dan positif) tanpa memeriksa alasan; hanya nominal `0` yang ditolak. Catatan tetap opsional dan bukan syarat simpan.
- **`LespriRepository.addPembayaranTagihan`:** parameter `koreksi` dihapus; dua validasi diganti satu (`nominal == 0` -> "Nominal pembayaran tidak boleh 0.").
- **`AppViewModel.addPembayaranTagihan`:** parameter `koreksi` dihapus; pesan snackbar tunggal "Pembayaran dicatat.".
- **`KeuanganScreens.kt` (Detail Tagihan):** dialog **Catat Pembayaran Koreksi** dan tombolnya dihapus; dialog **Catat Pembayaran** kini memakai `Formats.parseSignedRupiah`, label **Nominal (boleh negatif)**, dan catatan opsional. Teks bantuan audit diperbarui. Peringatan lebih bayar tidak berubah.
- **Dampak:** record negatif tanpa pembayaran sebelumnya membuat **Dibayar** negatif dan status tetap **Belum Bayar**; nilai ditampilkan apa adanya. Tidak ada kolom baru dan tidak ada migrasi database.
- **Dokumen:** README, FAQ + `app/src/main/assets/faq.md` (versi 2.22, identik), TEST_CASES (PAY-12, PAY-30-PAY-33, E2E-07), KASUS_NYATA, wireframe (layar koreksi digabung ke Catat Pembayaran), UIUX_REVIEW, dan `onboarding/PROMPT.md`.
- **Uji:** `CoreLogicTest` menambah `billingWithNegativePayment` dan `signedRupiahParsing`. Verifikasi: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest`; tampilan belum dicek di perangkat.

### Rencana Eksekusi Asisten Lespri Baca Data (Read-Only)
- Tambah `PLAN_EKSEKUSI_KILO_BACA_DB1.md`: rencana eksekusi `PLAN_KILO_BACA_DB1.md` dalam gelombang A–D, mencakup `HelpModels`, `HelpReadOnlyDao` (hanya `SELECT`), `HelpDataReader`, `HelpQueryPlanner`, `HelpContextBuilder`, perluasan provider `HelpAiProvider` dengan `dataContext`, system prompt + validator klaim aksi + footer dinamis, integrasi `HelpService` + wiring `AppViewModel`/`HelpScreen`, unit test, test instrumentasi read-only DB (checksum + jumlah baris), dan pembaruan README/FAQ/TEST_CASES/KASUS_NYATA/Privacy Policy/CHANGELOG.
- Dilengkapi keputusan desain (batas 4 KB/10 baris/timeout 500 ms, masking alias, jendela tanggal, retry fallback FAQ-only), matriks 12 skenario uji manual, dan kriteria selesai keseluruhan.
- README bagian 15: tambah tautan `PLAN_EKSEKUSI_KILO_BACA_DB1.md`.
- Tidak ada perubahan kode aplikasi; rencana belum dieksekusi.

### Eksekusi Perapian Section Info
- **K1/K2** `Common.kt`: komponen bersama `InfoNote` (varian `Neutral`/`Info`/`Warning`/`Error`, ikon + slot aksi), `SummaryBlock`, `SectionLabel`, `AlertBanner`, dan `ReminderCard`. Komponen lama tidak diubah.
- **B1/B2** `KeuanganScreens.kt`: ringkasan pembayaran di Detail Tagihan memakai `SummaryBlock`; catatan audit + **Catat pembayaran koreksi** dibungkus `InfoNote` bergaya peringatan dengan ikon kunci.
- **B3** `MuridScreens.kt`: ringkasan tagihan Detail Murid memakai `SummaryBlock`.
- **S1** `DashboardScreen.kt`: catatan pengingat WA di **Jadwal Hari Ini** memakai `InfoNote`, `HorizontalDivider` dihapus.
- **S2** `JadwalScreens.kt`: **Pengingat berikutnya** memakai `ReminderCard` (satu baris per pengingat), tanpa garis atas-bawah.
- **S3** `TutorScreens.kt`: catatan audit Riwayat Honor memakai `InfoNote` peringatan, `HorizontalDivider` dihapus.
- **B4** `JadwalScreens.kt`: catatan snapshot Form Presensi memakai `InfoNote` netral (hanya presensi baru).
- **B5** `JadwalScreens.kt`: teks kecil di bawah **Hapus Presensi** dihapus; penjelasan koreksi/bukan pembatalan dipindah ke dialog konfirmasi.
- **B6/B7/B8** `MasterScreens.kt`: catatan Export CSV jadi `InfoNote` peringatan + detail format yang bisa dilipat (**Lihat detail format**); catatan Import CSV jadi `InfoNote`; dialog Pratinjau Import dibagi dengan `SectionLabel` (**Ringkasan data**, **Potensi masalah**, **Penjelasan mode**) dan kontennya bisa digulir.
- **L1/L2/L3**: error pengingat WA, error nomor WA tagihan, dan info presensi terkunci memakai `AlertBanner`.
- **L4/L5** `KeuanganScreens.kt`: label filter status memakai `SectionLabel`; filter aktif dan total sisa piutang memakai `InfoNote` + `SummaryBlock`.
- **L8** `MasterScreens.kt`, `MuridScreens.kt`: teks bantuan nama Kelas/Murid memakai `InfoNote` netral.
- **L6 tidak dikerjakan**: ringkasan filter aktif menjadi chip hapus-satu-per-satu butuh keputusan produk dan kasus uji baru.
- Verifikasi: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest` lulus (exit 0). Tampilan 360 dp belum dicek di perangkat.

### FAQ: Tombol Isi Presensi Tidak Muncul
- FAQ 8.1 diperjelas: bila syarat presensi belum terpenuhi, tombol **disembunyikan**, bukan hanya nonaktif.
- FAQ 8.11 baru: empat alasan tombol isi presensi tidak muncul (jadwal Nonaktif, sesi belum berakhir, presensi sudah diisi, jadwal dibuat setelah sesi berakhir), plus syarat aktif tombol **Simpan Presensi** saat jam tidak valid.
- Baris troubleshooting diperbarui: "Tombol isi presensi tidak muncul atau nonaktif" dengan langkah perbaikannya.
- Dokumen: FAQ + `app/src/main/assets/faq.md` (versi 2.20, kedua file identik).
- Verifikasi: tidak ada perubahan kode; kedua file FAQ dicek identik dengan `diff`.

### Eksekusi Perbaikan Tampilan Tombol (B1–B17)
- **B0** `Common.kt`: komponen `DangerButton` dan `DangerOutlinedButton`, plus parameter `destructive` pada `ConfirmDialog` (warna error untuk tombol konfirmasi; default netral).
- **B1/B2** `KeuanganScreens.kt`: Detail Tagihan memakai satu aksi utama **Catat Pembayaran** lebar penuh; **Kirim tagihan WA**, **Bagikan teks tagihan**, dan **Catat pembayaran koreksi** jadi aksi sekunder lebar penuh satu per baris; label tidak lagi `maxLines = 1`.
- **B3/B17** `DashboardScreen.kt`: Aksi Cepat jadi satu tombol lebar penuh per baris; **Kelola** di kartu tindak lanjut memakai ikon panah dan tinggi minimal 48 dp.
- **B4/B5/B6/B7/B8/B9/B10/B15** `MasterScreens.kt`: tombol export/bagikan backup vertikal lebar penuh; area aksi Asisten Lespri bertumpuk (**Kirim** utama, **Buka FAQ** `TextButton`, **Batalkan** baris sendiri saat loading); **Ganti semua data dengan isi backup** dan dialog konfirmasinya bergaya error; dialog hapus Mapel/Jenjang/Kelas bergaya error; **Hapus** baris master bergaya error; **Reset Sekarang** bergaya error; field + **Tambah** master data jadi kolom lebar penuh.
- **B11** `JadwalScreens.kt`: **Hapus** jadwal dan **Hapus Presensi** bergaya error; dialog hapus presensi memakai `destructive = true`.
- **B12/B13/B14** `MuridScreens.kt`, `TutorScreens.kt`: **Ubah** lebar penuh lalu status + **Hapus** satu baris; aksi WA koreksi honor jadi `TextButton` ringkas per koreksi; **Bayar honor** tetap hanya tampil bila ada honor terutang.
- **B16** `Common.kt`: tombol teks **Kosongkan** di `DateField` diganti ikon ✕ 48 dp di sisi kanan field; klik area lain field tetap membuka pemilih tanggal.
- FAQ: kalimat filter tanggal diperbarui (ikon ✕, bukan tombol **Kosongkan**); versi 2.21, kedua file FAQ identik.
- Verifikasi: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest` lulus (exit 0). Tampilan 360 dp belum dicek di perangkat.

## 24 Desember 2026

### Halaman Daftar Jadwal: Label Belum Dimulai/Belum Selesai
- Daftar Jadwal kini menampilkan tombol presensi dengan label **Belum dimulai** (belum jam mulai), **Belum selesai** (sesi berjalan), **Isi Presensi**, dan **Sudah diisi** untuk jadwal Aktif hari ini, termasuk saat masuk dari tujuan Dashboard atau filter tanpa tutor; baris yang juga perlu **Atur Tutor** menampilkan kedua tombol.
- Dokumen: KASUS_NYATA, TEST_CASES (PRE-02c).
- Verifikasi: `compileDebugKotlin` dan `testDebugUnitTest` lulus. Tampilan belum dicek di perangkat.

### Detail Jadwal: Tombol Presensi Tersembunyi dan Pembatas Info Pengingat
- Detail Jadwal: tombol aksi presensi hanya ditampilkan bila bisa diisi — jadwal Aktif, ada sesi yang berakhir, dan belum ada presensi untuk sesi terakhir. Sebelumnya tombol tetap tampil nonaktif untuk **Belum ada sesi berakhir**, jadwal Nonaktif, atau presensi sudah ada.
- Info **Pengingat berikutnya** dibungkus `HorizontalDivider` di atas dan bawah (jarak 6 dp) agar lebih mudah terlihat.
- Dokumen: KASUS_NYATA, TEST_CASES (PRE-02d).
- Verifikasi: `compileDebugKotlin` dan `testDebugUnitTest` lulus. Tampilan belum dicek di perangkat.

### Label Tombol Presensi dan Pembatas Bagian Dashboard
- Dashboard dan daftar **Jadwal Hari Ini** membedakan label tombol presensi: **Belum dimulai** (belum jam mulai), **Belum selesai** (sesi berjalan), **Isi Presensi** (sesi selesai, belum ada presensi), dan **Sudah diisi** (presensi tersimpan); hanya **Isi Presensi** yang aktif dan membuka form.
- `ScheduleLogic.occurrenceStarted` baru; label dipakai di `DashboardScreen.kt` dan `JadwalScreens.kt`; tes `occurrenceStarted` ditambahkan.
- Dashboard: tambah `HorizontalDivider` antara baris jadwal terakhir dan catatan informatif bagian **Jadwal Hari Ini**.
- Dokumen: FAQ + `app/src/main/assets/faq.md`, KASUS_NYATA, TEST_CASES (PRE-02c).
- Verifikasi: `testDebugUnitTest` (CoreLogicTest) lulus. Tampilan belum dicek di perangkat.

### Rename Dokumen Contoh Penggunaan
- Dokumen contoh penggunaan tombol, dropdown, dan input diganti nama menjadi `KASUS_NYATA.md`; isi dan tabel kontrol tidak berubah.
- Semua tautan dan referensi diperbarui (README bagian 15, rencana, dan riwayat CHANGELOG).

### Dokumen Gap Operasional Bimbel Rumahan
- Tambah `GAP_OPERASIONAL.md`: 25 kasus operasional harian bimbel rumahan yang belum tercover lespri, dikelompokkan per jadwal/sesi, murid/data, penagihan, honor/biaya, serta dokumen/akses. Tiap gap memuat momen lazim, kondisi aplikasi saat ini, dampak, workaround manual, peluang solusi, dan status rencana.
- Status gap merujuk rencana yang ada (`PLAN_JADWAL_BEBERAPA_HARI.md`, `PLAN_LES_KLASIKAL.md`, `UIUX_REVIEW.md`) atau menandai di luar cakupan MVP/belum ada rencana. Ditambah kandidat di luar 25 kasus harian dan aturan pemeliharaan.
- README bagian 14 dan 15: tambah aturan pemeliharaan dan tautan `GAP_OPERASIONAL.md`; setiap perubahan aplikasi meninjau ulang dokumen ini pada commit yang sama.
- Tidak ada perubahan kode aplikasi; FAQ dan test case tidak berubah.

### Hapus Rekap Honor di Detail Tutor
- `TutorScreens.kt`: bagian **Rekap Honor** (Total pembayaran honor, Total honor sesi, Selisih bayar honor) dihapus dari detail tutor; tiap pembayaran tetap menampilkan selisih bayar dan info larangan hapus.
- Dokumen: README (deskripsi riwayat honor tutor).
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Tampilan belum dicek di perangkat.

### Tombol Konfirmasi Honor dan Pemisah Section di Detail Tutor
- `TutorScreens.kt`: tombol **Kirim konfirmasi honor WA** dan **Kirim konfirmasi honor WA (koreksi)** memakai `FilledTonalButton` (berlatar warna) dan lebar penuh; **Catat pembayaran koreksi honor** juga lebar penuh.
- `TutorScreens.kt`: pemisah (`HorizontalDivider`) dan jarak ditambahkan antara daftar pembayaran, informasi larangan hapus, dan **Rekap Honor**.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Tampilan belum dicek di perangkat.

### PAIN_POINTS: Langkah di Aplikasi per Pain Point
- `PAIN_POINTS.md` (versi 1.1): setiap PP-01…PP-23 mendapat bagian **Langkah di aplikasi** berisi langkah berurutan mulai dari navigasi menu (tab bawah, menu overflow ⋮, Dashboard, tombol aksi).

### Perubahan UX Lanjutan (24 Des)
- **Bentrok jadwal tidak dapat di-override**: dialog **Jadwal Bentrok** dan alasan override dihapus; `saveJadwal` menolak bentrok dengan pesan **Jadwal bentrok dengan jadwal lain pada hari dan jam yang sama. Ubah hari atau jam jadwal.** (`LespriRepository.kt`, `AppViewModel.kt`, `JadwalScreens.kt`, `TutorScreens.kt`).
- **Pengingat berikutnya** di detail jadwal menampilkan tanggal, jam, dan menit (`JadwalScreens.kt`).
- **Tombol Hapus filter** ditambahkan pada semua halaman berfilter: Murid, Tutor, Jadwal, Tagihan Murid, Buat Tagihan, Honor Tutor (`MuridScreens.kt`, `TutorScreens.kt`, `JadwalScreens.kt`, `KeuanganScreens.kt`).
- **Tombol Lihat Jadwal** di detail murid dihapus (`MuridScreens.kt`).
- Rencana baru: `PLAN_JADWAL_BEBERAPA_HARI.md` (jadwal beberapa hari sekaligus) dan `PLAN_LES_KLASIKAL.md` (1 tutor, 1 mapel, 1 waktu, beberapa murid).
- Dokumen: README, FAQ + `app/src/main/assets/faq.md` (versi 2.19, identik), TEST_CASES (MUR-09, MUR-10, JDW-10…12, 6.4), KASUS_NYATA, PAIN_POINTS.
- Verifikasi: `compileDebugKotlin` dan `testDebugUnitTest` lulus (JDK 21). Uji di perangkat belum dilakukan.

### Presensi Tidak Ditawarkan Sebelum Jadwal Dibuat
- `ScheduleLogic.kt`: helper `lastEndedOccurrenceSince` (kemunculan berakhir sejak `createdAt`).
- `JadwalScreens.kt`: detail jadwal dan default tanggal form presensi memakai kemunculan setelah `createdAt`, sehingga jadwal baru tidak menawarkan sesi sebelum dibuat.
- `LespriRepository.kt` (`savePresensi`): simpan presensi untuk tanggal sebelum jadwal dibuat ditolak dengan pesan **Presensi tidak dapat diisi untuk sesi sebelum jadwal dibuat.**
- `CoreLogicTest.kt`: tes `lastEndedOccurrenceSinceCreation`.
- Dokumen: README, FAQ + `app/src/main/assets/faq.md` (versi 2.18, identik), TEST_CASES (PRE-02b).
- Verifikasi: `compileDebugKotlin` dan `testDebugUnitTest` lulus (JDK 21). Uji di perangkat belum dilakukan.

### Tutor Tidak Cocok Tidak Dapat Dipilih
- `JadwalScreens.kt`: tombol tutor hanya aktif bila tutor cocok (semua syarat lolos); yang tidak cocok tampil nonaktif dengan alasan.
- `LespriRepository.kt` (`checkJadwal`): simpan jadwal dengan tutor yang tidak berkompetensi untuk mapel dan jenjang murid ditolak (**Tutor tidak berkompetensi untuk mapel dan jenjang murid ini.**).
- Dokumen: README, FAQ + `app/src/main/assets/faq.md` (versi 2.17, identik), TEST_CASES (ketentuan 23, TUT-16b, JDW-06), KASUS_NYATA.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Uji di perangkat belum dilakukan.

### Urutan dan Alasan Kecocokan di Pilihan Tutor
- `LespriRepository.kt` (`getTutorOptionsFor`), `AppViewModel.kt` (`getTutorOptions`), `RepoModels.kt` (`TutorOption.bisaDipilih`), `JadwalScreens.kt`: semua tutor tampil; yang cocok di atas; yang tidak cocok menampilkan satu alasan pertama sesuai urutan status, kompetensi, ketersediaan, jadwal. Tutor nonaktif atau tidak tersedia tetap disabled; hitung ulang saat hari, jam, murid, atau mapel berubah.
- Dokumen: README, FAQ + `app/src/main/assets/faq.md` (versi 2.16, identik), TEST_CASES (ketentuan 23, TUT-16, JDW-06), KASUS_NYATA, PAIN_POINTS.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Uji di perangkat belum dilakukan.

### Tombol Buat Tagihan di Detail Murid
- `MuridScreens.kt`: tombol **Buat Tagihan** hanya tampil bila ada Presensi murid yang belum ditagih (cek `presensiBelumDitagih`).
- Dokumen: README, FAQ + `app/src/main/assets/faq.md` (versi 2.15, identik), TEST_CASES (MUR-09), KASUS_NYATA.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Uji di perangkat belum dilakukan.

### Hapus Telepon Wali dari Murid
- Field **Telepon wali** dihapus dari form, detail, pencarian murid, dan pencarian global; **Nama wali** tetap ada.
- `Entities.kt` (`Murid`), `AppDatabase.kt` (versi 4 + `MIGRATION_3_4` membuat ulang tabel `murid` tanpa `teleponWali`), `LespriRepository.kt`, `AppViewModel.kt`, `CsvBackup.kt` (export tanpa `telepon_wali`; backup lama tetap bisa diimpor dan kolom itu diabaikan), `MuridScreens.kt`, `SearchScreen.kt`.
- Dokumen: README, FAQ + `app/src/main/assets/faq.md` (versi 2.14, identik), TEST_CASES (MUR-01, MUR-20, MUR-21, EXP-10), KASUS_NYATA.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Uji migrasi dan tampilan di perangkat belum dilakukan.

### Keyboard Telepon pada Kolom Telepon/WhatsApp
- `Common.kt` (`AppTextField`): parameter opsional `phone` memakai `KeyboardType.Phone`; tetap default bila tidak diisi.
- Kolom **Telepon/WhatsApp** (`MuridScreens.kt`) serta **Telepon** tutor (`TutorScreens.kt`) memakai `phone = true`.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Uji di perangkat belum dilakukan.

### Asisten Lespri Chatbot dan Floating Button Dashboard
- **Navigasi** `MainActivity.kt`: item **Bantuan** dihapus dari menu overflow `⋮`; floating button ikon chat **Asisten Lespri** ditambahkan di kanan bawah Dashboard (hanya tampil di Dashboard); judul layar `help` menjadi **Asisten Lespri**.
- **Chat** `MasterScreens.kt` (`HelpScreen`): tampilan percakapan gelembung kiri (bot) dan kanan (pengguna); greeting awal **Halo! Saya Asisten Lespri...** dengan tombol **Buka FAQ**; input bawah + **Kirim**; status **Mencari jawaban…**; tombol **Batalkan**; footer **Sumber: Pusat Bantuan lespri**; gelembung gagal dengan **Coba lagi** dan **Buka FAQ**; pesan offline dengan **Buka FAQ**; konfirmasi data pribadi tetap ada; riwayat hilang saat layar ditutup.
- **Prompt** `Faq.kt`: identitas Asisten Lespri yang membantu mengatasi masalah saat memakai aplikasi; teks penolakan aman disesuaikan.
- **Dokumen**: README bagian 1, 3, 5, 6.13, 6.16, 10, 11, 13, 14, 15; FAQ + `app/src/main/assets/faq.md` (versi 2.13, kedua file identik); TEST_CASES (CHAT-01…14, WA-10, SET-01, R-11, R-33); KASUS_NYATA; PAIN_POINTS (PP-22, PP-23); wireframe; `BANTUAN_CHATBOT_PLAN.md` dihapus setelah dieksekusi.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21); `testDebugUnitTest` lulus. Uji manual di perangkat belum dilakukan.

### Gelombang 1–5 Perbaikan UX (dikerjakan sebagian)
- **G1-1, G1-2** `DashboardScreen.kt`, `ScheduleLogic.kt`: tombol presensi menjadi **Sudah diisi** dan nonaktif bila presensi hari ini sudah ada; ringkasan "N sesi · M belum presensi"; badge **Sedang berlangsung** (helper `occurrenceOngoing`) dan **Terlewat**.
- **G2-1, G2-3** `KeuanganScreens.kt`: tombol **Pilih semua** / **Kosongkan pilihan** per kelompok murid di Buat Tagihan; dialog setelah terbit dengan **Lanjut ke murid berikutnya** dan **Selesai**.
- **G2-2** `KeuanganScreens.kt`: tombol **Pilih semua** / **Kosongkan pilihan** per kelompok tutor di Honor Tutor.
- **G2-4** `KeuanganScreens.kt`: total sisa piutang di atas daftar Tagihan Murid; tombol **Kirim WA** per baris belum lunas (aktif bila nomor valid).
- **G3-1, G3-2** `Common.kt` (`SearchableDropdownField`), `JadwalScreens.kt`, `KeuanganScreens.kt`: pemilih dengan kotak cari dipakai di filter/form Jadwal, Buat Tagihan, Tagihan Murid, dan Honor Tutor.
- **G3-3** `MainActivity.kt`, `SearchScreen.kt` (baru): ikon cari di TopBar Dashboard; layar **Pencarian** untuk murid, tutor, nomor invoice, dan mapel dengan batas 10 hasil + **Lihat semua**; hasil menaut ke detail atau Jadwal terfilter mapel.
- **G4-1** `Entities.kt`, `AppDatabase.kt` (versi 3 + `MIGRATION_2_3`), `LespriDao.kt`, `LespriRepository.kt`, `CsvBackup.kt`, `AppViewModel.kt`, `MuridScreens.kt`: field opsional `namaWali`/`teleponWali`; CSV kolom `nama_wali`/`telepon_wali` (backup lama tetap bisa diimpor); tombol **Telepon** dan **Kirim WA** di detail murid.
- **G3-4** `MuridScreens.kt`: pencarian murid mencakup nama/telepon wali dan nama mapel jadwal.
- **G4-4** `TutorScreens.kt`, `MuridScreens.kt`, `MasterScreens.kt`: dialog **Tambah Kompetensi** setelah tambah tutor; catatan contoh nama bebas di layar Kelas dan form Murid.
- **G4-5** `MuridScreens.kt`, `MasterScreens.kt`, `KeuanganScreens.kt`, `LespriRepository.kt`, `JadwalScreens.kt`, `TutorScreens.kt`, `FAQ.md` + `app/src/main/assets/faq.md`: label **Lihat Jadwal**; label Export-Import ramah (**Export Backup (ZIP)**, **Gabungkan data (tambahkan/perbarui)**, **Ganti semua data dengan isi backup**, **Data terarsip**); FAQ tanpa daftar dokumen internal pengembang; tombol **Buka Privacy Policy** tanpa URL mentah; tombol **Bagikan teks tagihan**.
- **G5-1** `MuridScreens.kt`, `TutorScreens.kt`, `JadwalScreens.kt`: filter dilipat di balik tombol **Filter (N)** dengan ringkasan filter aktif tetap terlihat.
- **G5-2** `Common.kt`: `DateField` menampilkan tanggal Indonesia (data tetap ISO); `TimeField` menampilkan contoh **Format 24 jam, mis. 15:30**.
- **G5-4** `LespriDao.kt`, `Entities.kt`, `AppViewModel.kt`, `MuridScreens.kt`, `Common.kt`: query ringkas `observeSisaTagihanMurid`; nominal **Tunggakan** merah di baris murid.
- **G5-6** `MasterScreens.kt`: penanda **Belum disimpan** dan tombol **Simpan semua** di Pesan WhatsApp.
- Belum dikerjakan: G1-4, G1-5, G5-3, G5-5, G5-7. Menunggu keputusan produk: G1-3, G2-5, G4-2, G4-3, G5-8.
- Dokumen: README bagian 6.1, 6.2, 6.3, 6.6, 6.9, 6.10, 6.11, 6.12, 6.13, 6.16, 9, 10, 15; FAQ + `app/src/main/assets/faq.md` (versi 2.12, kedua file identik); TEST_CASES (DASH-33/34, MUR-20/21/22, TUT-27, KLS-13, JDW-42/43/44, INV-22/23, PAY-29/30, HON-36, WA-24, EXP-09/10, SET-16, FND-22/23); KASUS_NYATA bagian 7; UIUX_REVIEW (digabung dengan UX_REVIEW, status diperbarui, `UX_REVIEW.md` dihapus; file `UX_FIX_PLAN.md` diubah nama menjadi `UIUX_REVIEW.md`); BANTUAN_CHATBOT_PLAN.md (rencana baru; nama bot **Asisten Lespri** dan draft greeting diperbarui; file rencana dihapus setelah dieksekusi); `PAIN_POINTS.md` belum ditinjau ulang.
- Verifikasi: `compileDebugKotlin` lulus (JDK 21). Uji manual di perangkat belum dilakukan.

### Gelombang 0 Perbaikan UX Cepat dan Bug Kecil
- **G0-1** `TutorScreens.kt`: subtitle ketersediaan tutor tidak lagi menampilkan ID internal; baris hanya menampilkan hari dan jam.
- **G0-2** `MasterScreens.kt`: pesan **Template tidak boleh kosong** hanya tampil saat isi template kosong.
- **G0-3** `JadwalScreens.kt`: tombol **Ganti Tutor** di detail jadwal dihapus; hanya ada satu tombol **Ubah** menuju form Ubah Jadwal.
- **G0-4** `TutorScreens.kt`: seksi **Jadwal Mendatang** hanya menampilkan jadwal **Aktif**.
- **G0-5** `TutorScreens.kt`: hapus kompetensi dan ketersediaan memakai `ConfirmDialog`.
- **G0-6** `MasterScreens.kt`: **Kembalikan default** template WA memakai `ConfirmDialog`.
- **G0-7** `DashboardScreen.kt`: tombol **Nonaktifkan** jadwal hari ini dipindah ke baris bawah kartu (terpisah dari tombol presensi) dan memakai `ConfirmDialog`.
- **G0-8** `MasterScreens.kt`: tombol **Coba lagi** hanya tampil pada kartu kegagalan Bantuan; tombol **Lihat FAQ** melakukan pencarian lokal dengan pertanyaan yang diketik dan nonaktif bila pertanyaan kosong.
- Dokumen: README bagian 6.1, 6.3, 6.7, 6.13, 6.16, dan 10; FAQ + `app/src/main/assets/faq.md` (versi 2.11); TEST_CASES (DASH-06, TUT-25, TUT-26, JDW-27, JDW-28, WA-16, WA-17, CHAT-08, CHAT-14); KASUS_NYATA; wireframe; UIUX_REVIEW papan status.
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
- Tambah `KASUS_NYATA.md`: contoh nyata pemakaian setiap tombol, dropdown, input, dan dialog per layar (Dashboard, Murid, Tutor, Jadwal, Presensi, Keuangan, Master, Bantuan, Pengaturan, Reset).
- Tautan ditambahkan di README bagian 15. Tidak ada perubahan kode untuk dokumen ini.

### Tombol Tambah Bulat di Kanan Bawah
- Tombol **Tambah** di kanan atas daftar Murid, daftar Tutor, dan layar Jadwal diganti menjadi tombol bulat **+** (floating action button) di kanan bawah layar. Komponen bersama baru `ScreenWithFab` di `ui/Common.kt`; dipakai `MuridScreens.kt`, `TutorScreens.kt`, `JadwalScreens.kt`.
- Tab **Tagihan Murid** di Keuangan mendapat tombol bulat **+** di kanan bawah yang membuka tab **Buat Tagihan** (`KeuanganScreens.kt`).
- `wireframe.html`: tombol **+** pada daftar Murid, Tutor, Jadwal, Tagihan Murid, dan Mata Pelajaran kini bisa diklik dan menuju layar form terkait; ditambah layar wireframe **Tutor - Tambah/Ubah**.
- Dokumen: README bagian 6.2, 6.3, 6.7, 6.10; FAQ + `app/src/main/assets/faq.md` (versi 2.8); TEST_CASES (FND-20).
- Verifikasi: `compileDebugKotlin` belum dijalankan (`JAVA_HOME` tidak disetel). Tampilan di perangkat/wireframe di browser belum dilihat.

### Rencana Eksekusi Perbaikan UX
- Tambah `UIUX_REVIEW.md` (dulu bernama `UX_FIX_PLAN.md`): 34 tugas dalam 6 gelombang (0–5) dari temuan `UX_REVIEW.md`, lengkap dengan file target, kriteria selesai, dokumen yang wajib ikut diubah, ketergantungan, dan papan status. Lima tugas ditandai butuh keputusan produk (status sesi Batal, tagihan massal, rekap bulanan, arsip/pulihkan, PIN).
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
- README bagian 6.12 mendapat bagian **Onboarding klien dari spreadsheet** (alur manual via agen AI, bukan fitur aplikasi).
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
