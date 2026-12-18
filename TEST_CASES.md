# Test Cases — lespri

Dokumen ini mendaftar **test case yang perlu dibuat dan dieksekusi** untuk aplikasi lespri. Cakupan mencakup alur operasional, keuangan, WhatsApp, backup/restore, import Excel berbantuan AI, pengaturan, aturan hapus data, serta **mitigasi risiko dan wayout** saat alur normal gagal.

Status dokumen: **backlog QA**. Setiap test case berstatus `TODO` sampai diimplementasikan sebagai test otomatis atau dijalankan manual.

## Acuan

- [README.md](README.md) — acuan produk utama.
- [KEUANGAN.md](KEUANGAN.md) — aturan tagihan, pembayaran, dan honor.
- [USER_JOURNEY.md](USER_JOURNEY.md) — alur end-to-end.
- [NAVIGATION.md](NAVIGATION.md) — navigasi dan penempatan layar.
- [INPUT_FIELDS.md](INPUT_FIELDS.md) — field wajib/opsional.
- [wireframe.html](wireframe.html) — low-fidelity wireframe.
- Keputusan review UI/UX terbaru pada bagian 1.3.

> Catatan: beberapa dokumen produk masih memuat struktur lama (misalnya **Pesan WhatsApp** di dalam **Pengaturan**, serta **Sheet/Range** dan **Pratinjau Pemetaan Kolom** pada Import Excel). Test case ini mengikuti **keputusan review terbaru** pada bagian 1.3. Dokumen produk perlu disinkronkan agar oracle pengujian tidak ambigu.

---

## 1. Ruang Lingkup

### 1.1 In scope

- Fondasi aplikasi: offline-first, tanpa login, data lokal, format Rupiah dan tanggal, ID, persistensi, migrasi database.
- Dashboard: aksi cepat, jadwal hari ini, tindak lanjut, peringatan, empty state, pengingat WA manual.
- Murid: daftar, pencarian, filter, tambah/ubah, detail, status, cascade jadwal, hapus hard/soft.
- Tutor: daftar, filter, tambah/ubah, detail, kompetensi, ketersediaan, pencocokan, assign, honor, hapus.
- Mata Pelajaran: katalog, tambah cepat dari form lain, hapus hard, larangan hapus jika masih dirujuk.
- Jadwal: pembuatan satu sesi, pemilihan hari/tanggal, konflik, ketersediaan tutor, lokasi, status, pengingat, ubah, ganti tutor, hapus.
- Presensi: input setelah sesi berakhir, satu Catatan bebas, efek ke tagihan dan honor.
- Keuangan: Buat Tagihan, Tagihan Murid, pembayaran/cicilan/koreksi, Honor Tutor, status turunan, WhatsApp transaksi.
- WhatsApp: pengingat 30 menit, pengingat akhir sesi, tagihan, konfirmasi pembayaran, konfirmasi honor, template, placeholder, pratinjau, restore default.
- Export-Import CSV: backup, restore, merge, validasi, rollback, metadata, soft delete.
- Import Excel (AI): onboarding, pemetaan otomatis, fallback, validasi, privasi, kegagalan AI.
- Pengaturan: versi aplikasi, privacy policy, reset data, dan menu **Pesan WhatsApp** sebagai item overflow terpisah.
- Hapus data: hard delete, soft delete, pengecualian Mata Pelajaran, larangan hapus transaksi.
- Non-fungsional: performa, reliabilitas, keamanan, privasi, aksesibilitas, kompatibilitas perangkat.

### 1.2 Out of scope

- Login, multi-user, role/permission, dan audit admin per akun.
- Sinkronisasi cloud, multi-perangkat realtime, dan server pusat.
- Akun murid/orang tua/tutor.
- Payment gateway, rekonsiliasi bank otomatis, dan metode pembayaran.
- WhatsApp otomatis (bot/API resmi); aplikasi hanya membuka `wa.me`.
- Jadwal berulang, frekuensi, atau periode berulang.
- Tagihan manual, jenis tagihan, jatuh tempo, diskon, penyesuaian, dan data wali.
- Rekap honor, approval, status Draft/Disetujui/Dibayar, bonus, potongan, dan period lock.
- Laporan laba-rugi, grafik, dan analitik keuangan.
- Penghapusan pembayaran tagihan/honor yang sudah tercatat.

### 1.3 Keputusan review terbaru yang menjadi oracle

| # | Keputusan | Dampak pengujian |
|---|---|---|
| 1 | **Aksi Cepat** berada di paling atas Dashboard. | Urutan komponen Dashboard. |
| 2 | Empty state **Belum ada data?** hanya muncul dari deteksi otomatis database kosong. | Tidak boleh muncul hanya karena satu daftar kosong. |
| 3 | **Jadwal Hari Ini** wajib menampilkan nama tutor. | Kolom/baris jadwal harus memuat tutor. |
| 4 | **Peringatan Dasar** wajib memiliki CTA. | Setiap peringatan punya aksi yang dapat dibuka. |
| 5 | Detail Murid memakai **Atur Tutor**, bukan **Atur Jadwal**. | Label dan tujuan aksi. |
| 6 | Form Tambah/Ubah Murid menyembunyikan input status. | Status hanya diubah lewat aksi eksplisit. |
| 7 | Daftar Tutor tidak memiliki filter domisili. | Filter hanya mapel, jenjang, dan status. |
| 8 | **Jadwal Cocok diAssign** berada di Detail Tutor, bukan layar terpisah. | Tidak ada menu/layar mandiri. |
| 9 | Field **Tanggal** jadwal memakai pemilihan hari, bukan input tanggal mentah. | Kontrol memilih hari; ringkasan menampilkan tanggal konkret yang akan disimpan. |
| 10 | **Lokasi Belajar** berupa teks bebas dan default alamat rumah murid. | Tidak ada preset Rumah murid/Lokasi lain. |
| 11 | Pembayaran yang sudah tercatat tidak dapat dihapus; koreksi lewat **pembayaran koreksi**. | Tidak ada aksi hapus; ada alur koreksi dan penjelasan alasan. |
| 12 | Urutan overflow: **Mata Pelajaran**, **Pesan WhatsApp**, **Export-Import Data**, **Pengaturan**. | Urutan menu dan penempatan. |
| 13 | Import Excel (AI) memiliki penjelasan onboarding. | Pengguna memahami fungsi, risiko, dan fallback. |
| 14 | Import Excel (AI) tidak menampilkan **Sheet / Range** dan **Pratinjau Pemetaan Kolom**. | Kedua kontrol/section tidak boleh ada. |
| 15 | **Pengaturan** hanya berisi versi aplikasi, privacy policy, dan reset data. | Preferensi lama tidak boleh muncul. |
| 16 | **Pesan WhatsApp** adalah item overflow terpisah, bukan submenu Pengaturan. | Menu dan layar mandiri. |
| 17 | Template WhatsApp mencakup pengingat, tagihan, konfirmasi pembayaran, dan konfirmasi honor. | Lima template wajib ada. |
| 18 | Tagihan hanya memuat murid; periode dari absen pertama/terakhir; `created_at` sebagai tanggal tagihan; total = subtotal; catatan opsional. | Tidak ada wali/jenis/jatuh tempo/diskon/penyesuaian. |
| 19 | Pembayaran hanya memuat tagihan, nominal, tanggal, dan catatan. | Tidak ada metode/referensi. |
| 20 | Honor Tutor per sesi; pilih tutor + rentang tanggal; centang sesi; tanpa rekap/approval/period lock. | Tidak ada status honor atau metode/referensi. |
| 21 | Presensi memakai satu **Catatan** bebas, hanya setelah sesi berakhir dan hanya untuk sesi yang terselenggara. | Tidak ada field materi/PR/evaluasi terpisah. |
| 22 | Jadwal bersifat satu sesi; ketersediaan tutor harus cocok hari dan jam. | Tidak ada jadwal berulang. |
| 23 | Tutor yang tidak tersedia tampil disabled dengan teks **Tidak tersedia pada waktu ini**. | Teks dan state disabled. |
| 24 | Edit yang membuat tutor tidak tersedia diblokir dengan pesan **Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.** | Pesan dan blokir simpan. |
| 25 | Dua pengingat: 30 menit sebelum mulai dan saat sesi selesai. | Penjadwalan dan isi pesan. |
| 26 | Dashboard menyediakan **Kirim pengingat WA** per jadwal aktif dengan tutor dan nomor valid. | Tombol, state, dan isi pesan. |
| 27 | Status Murid dan Jadwal hanya **Aktif/Nonaktif**; jadwal cascade dari murid, bukan sebaliknya. | Status dan cascade. |
| 28 | Soft delete untuk Murid, Tutor, KompetensiTutor, KetersediaanTutor, dan Jadwal; MataPelajaran tanpa `deleted_at`; transaksi tanpa soft delete. | Aturan hapus dan export. |
| 29 | Jenjang hasil seeder SD/SMP/SMA, tidak dikelola pengguna. | Tidak ada CRUD jenjang. |
| 30 | Aplikasi tidak pernah mengirim WhatsApp otomatis. | Semua aksi WA hanya membuka `wa.me`. |

---

## 2. Strategi Pengujian

### 2.1 Level pengujian

| Level | Fokus | Contoh |
|---|---|---|
| **Unit** | Rumus, validasi, normalisasi, format. | Total tagihan, sisa tagihan, honor, normalisasi nomor WA, format Rupiah/tanggal. |
| **Integrasi** | Relasi database, transaksi, constraint, cascade, soft delete. | Satu jadwal satu tagihan, satu jadwal satu honor, rollback import. |
| **UI** | State, label, urutan, disabled, empty state, pesan error. | Aksi Cepat di atas, tutor disabled, filter domisili hilang. |
| **E2E** | Alur pengelola dari data kosong sampai tutup bulan. | Murid → tutor → jadwal → presensi → tagihan → pembayaran → honor → backup. |
| **Manual perangkat** | Notifikasi, WorkManager, WhatsApp, SAF, izin Android. | Pengingat 30 menit, `wa.me`, export ke penyimpanan. |
| **Non-fungsional** | Performa, reliabilitas, keamanan, privasi, aksesibilitas. | 10.000 record, storage penuh, formula injection, TalkBack. |

### 2.2 Prioritas

| Prioritas | Arti | Aturan rilis |
|---|---|---|
| **P0** | Blocker: kehilangan data, uang salah, tidak bisa operasional, kebocoran data. | Wajib lulus 100%. |
| **P1** | Tinggi: alur utama terganggu atau aturan bisnis penting. | Wajib lulus; penyimpangan harus disetujui. |
| **P2** | Sedang: edge case, kenyamanan, performa non-kritis. | Boleh ditunda dengan catatan. |

### 2.3 Severity

| Severity | Arti |
|---|---|
| **S1** | Kehilangan data, duplikasi transaksi, salah hitung uang, data pribadi bocor. |
| **S2** | Alur utama gagal, pesan salah, status tidak konsisten. |
| **S3** | UI/label tidak sesuai, edge case terbatas. |
| **S4** | Kosmetik/kenyamanan. |

### 2.4 Matriks environment

| Dimensi | Variasi minimum |
|---|---|
| Perangkat | Low-end 2 GB RAM Android 10; mid-range Android 13; high-end Android 15. |
| Koneksi | Offline total; online stabil; online lambat/timeout; koneksi terputus di tengah import. |
| Izin notifikasi | Diberikan; ditolak; dicabut setelah diberikan. |
| WhatsApp | Terpasang; tidak terpasang; tidak login; offline. |
| Penyimpanan | Normal; < 100 MB; penuh saat export/reset/import. |
| Zona waktu | Asia/Jakarta; Asia/Makassar; zona berubah saat aplikasi berjalan; mendekati tengah malam. |
| Locale | `id-ID`; format angka/tanggal Indonesia. |
| Data | Kosong; minimal; satu bulan penuh; data besar; data soft-deleted; data import rusak. |
| Orientasi | Portrait; landscape/tablet untuk cek layout. |
| Aksesibilitas | Font scale 100%; 200%; TalkBack aktif. |

### 2.5 Dataset uji

| ID | Dataset | Isi |
|---|---|---|
| **DS-01** | Kosong | Hanya jenjang seeder SD/SMP/SMA. |
| **DS-02** | Minimal | 1 murid, 1 tutor, 1 mapel, 1 kompetensi, 1 ketersediaan, 1 jadwal. |
| **DS-03** | Bulan penuh | 10 murid, 5 tutor, 8 mapel, 40 jadwal, presensi, tagihan, pembayaran, honor. |
| **DS-04** | Edge jadwal | Jadwal bentrok, tutor tanpa kompetensi, tutor tanpa ketersediaan, jadwal tanpa tutor, jadwal nonaktif. |
| **DS-05** | Edge keuangan | Tagihan belum bayar, sebagian, lunas, lebih bayar, cicilan, pembayaran koreksi. |
| **DS-06** | Edge hapus | Murid/tutor/jadwal tanpa relasi dan dengan relasi; mapel dirujuk dan tidak. |
| **DS-07** | Nomor WA | `0812-3456-7890`, `+62 812 3456 7890`, `62812...`, kosong, huruf, terlalu pendek. |
| **DS-08** | Import CSV | Valid; duplikat ID; relasi rusak; versi lama; `deleted_at` tidak konsisten; formula injection. |
| **DS-09** | Import Excel | Header berantakan; sheet ganda; kolom campur; baris kosong; angka/tanggal campur; file besar. |
| **DS-10** | Perangkat | Storage rendah, notifikasi ditolak, WhatsApp tidak ada, timezone berubah. |

### 2.6 Entry dan exit criteria

**Entry criteria:**

- Build terpasang di environment uji.
- Database kosong dengan seeder jenjang berjalan.
- Dataset DS-01 sampai DS-10 tersedia.
- Nomor WhatsApp uji dan perangkat dengan WhatsApp tersedia.
- Izin notifikasi dapat diubah selama pengujian.
- Backup baseline dibuat sebelum skenario destruktif (reset/restore).

**Exit criteria:**

- 100% test case **P0** lulus.
- Test case **P1** lulus atau penyimpangan disetujui tertulis.
- Tidak ada open defect **S1/S2**.
- Regression suite dan E2E utama lulus.
- Mitigasi risiko dan wayout pada bagian 5–6 diverifikasi.
- Sign-off QA dan product owner.

---

## 3. Matriks Cakupan

| Modul | Test case | Risiko utama | Otomasi |
|---|---|---|---|
| Fondasi | FND-01…FND-15 | R-09, R-17, R-24 | Unit + integrasi |
| Dashboard | DASH-01…DASH-16 | R-02, R-06, R-08 | UI + E2E |
| Murid | MUR-01…MUR-18 | R-29, R-30 | UI + integrasi |
| Tutor | TUT-01…TUT-19 | R-01, R-05, R-08 | UI + integrasi |
| Mata Pelajaran | MAP-01…MAP-10 | R-30 | UI + integrasi |
| Jadwal | JDW-01…JDW-32 | R-01, R-04, R-05, R-15, R-17 | Unit + UI + manual |
| Presensi | PRE-01…PRE-13 | R-03, R-18 | UI + integrasi |
| Buat Tagihan | INV-01…INV-20 | R-06, R-18, R-27 | Unit + integrasi |
| Tagihan/Pembayaran | PAY-01…PAY-22 | R-06, R-07, R-18, R-26 | Unit + integrasi + UI |
| Honor Tutor | HON-01…HON-20 | R-08, R-18, R-26 | Unit + integrasi + UI |
| WhatsApp | WA-01…WA-23 | R-02, R-13, R-14, R-22 | Unit + manual |
| Export-Import CSV | EXP-01…EXP-08, IMP-01…IMP-20 | R-09, R-10, R-19, R-21 | Integrasi + manual |
| Import Excel AI | AI-01…AI-20 | R-11, R-12, R-19, R-22 | Integrasi + manual |
| Pengaturan/Reset | SET-01…SET-18 | R-22, R-23 | UI + integrasi + manual |
| Hapus Data | DEL-01…DEL-12 | R-20, R-30 | Integrasi |
| Non-fungsional | NFR-01…NFR-20 | R-09, R-15, R-16, R-22, R-25 | Non-fungsional |
| E2E Regression | E2E-01…E2E-12 | Semua | E2E |

---

## 4. Test Cases

> Format: **P** = prioritas, **Tipe** = level pengujian, **Risiko** = kode risiko pada bagian 5.

### 4.1 Fondasi dan Lintas Modul

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| FND-01 | Aplikasi dibuka tanpa login | Instal baru; buka aplikasi. | Langsung masuk **Dashboard**; tidak ada layar login/akun. | P0 | UI | — |
| FND-02 | Fitur inti berjalan offline | Aktifkan mode pesawat; buat murid, tutor, jadwal, presensi, tagihan, pembayaran, honor. | Semua fitur inti berhasil; tidak ada error jaringan. | P0 | E2E | R-09 |
| FND-03 | Import Excel AI butuh internet | Offline; buka Import Excel (AI). | Penjelasan bahwa fitur butuh internet; tersedia fallback CSV/manual; tidak ada data terkirim. | P0 | UI | R-11, R-22 |
| FND-04 | Jenjang seeder | Buka pilihan jenjang di Murid dan Kompetensi. | Hanya **SD, SMP, SMA**; tidak ada menu tambah/ubah/hapus jenjang. | P0 | UI | — |
| FND-05 | Format ID | Buat murid, tutor, tagihan. | ID mengikuti pola `MUR-0001`, `TUT-0001`, `INV-2026-0001`; tidak duplikat setelah restart. | P1 | Integrasi | R-18 |
| FND-06 | Rupiah integer | Input tarif `200000`, honor `150000`, pembayaran `50000`. | Disimpan sebagai integer; tampil `Rp200.000`; tidak ada desimal/float drift. | P0 | Unit | R-27 |
| FND-07 | Tanggal dan zona waktu | Buat jadwal tanggal tertentu; ubah timezone perangkat; buka ulang. | Tanggal tersimpan ISO 8601; tampilan mengikuti locale Indonesia; tidak bergeser tanpa alasan. | P1 | Integrasi | R-17 |
| FND-08 | Persistensi setelah restart | Isi data; force stop; buka ulang; restart perangkat. | Semua data tetap ada; tidak ada record hilang/duplikat. | P0 | Manual | R-09, R-24 |
| FND-09 | Soft-deleted tersembunyi global | Soft-delete murid/tutor/jadwal; buka daftar, pencarian, filter, picker, dashboard. | Record tidak muncul di semua surface aktif. | P0 | Integrasi | R-20 |
| FND-10 | Rollback transaksi saat gagal | Buat tagihan/pembayaran/honor dengan error di tengah transaksi. | Tidak ada record setengah jadi; database kembali ke kondisi sebelumnya. | P0 | Integrasi | R-24 |
| FND-11 | Upgrade/migrasi database | Instal versi lama berisi data; upgrade ke versi baru. | Data dan relasi tetap; migrasi berjalan sekali; tidak ada kehilangan kolom. | P0 | Migrasi | R-09 |
| FND-12 | Aksesibilitas dasar | Font scale 200%; TalkBack; navigasi keyboard. | Label terbaca; tombol dapat difokuskan; tidak ada teks terpotong fatal. | P2 | Manual | — |
| FND-13 | Locale Indonesia | Set locale `id-ID`; buka tanggal/angka. | Nama hari/bulan Indonesia; pemisah ribuan `Rp1.200.000`. | P1 | UI | R-17 |
| FND-14 | Tidak ada analitik di luar scope | Buka semua layar. | Tidak ada grafik/laporan laba-rugi yang tidak termasuk MVP. | P2 | UI | — |
| FND-15 | Back stack dan deep link | Buka detail dari dashboard, tekan back; buka tautan layar. | Kembali ke layar sebelumnya; tidak ada loop; state filter tidak hilang tanpa alasan. | P2 | UI | — |

### 4.2 Dashboard

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| DASH-01 | Urutan Aksi Cepat | Buka Dashboard dengan data. | **Aksi Cepat** tampil paling atas, di atas **Jadwal Hari Ini**. | P0 | UI | — |
| DASH-02 | Isi Jadwal Hari Ini | DS-02; buka Dashboard. | Setiap baris menampilkan jam, murid, **nama tutor**, mapel, dan status. | P0 | UI | R-02 |
| DASH-03 | Hanya jadwal hari ini | Buat jadwal kemarin, hari ini, besok. | Hanya jadwal tanggal hari ini yang tampil; jadwal nonaktif tidak tampil sebagai aktif. | P0 | UI | — |
| DASH-04 | Aksi presensi sebelum sesi berakhir | Jadwal hari ini belum selesai. | Aksi isi presensi tidak tersedia/disabled dengan alasan; tidak bisa membuka form presensi. | P0 | UI | R-03 |
| DASH-05 | Aksi presensi setelah sesi berakhir | Jadwal hari ini sudah lewat jam selesai. | Aksi isi presensi aktif dan membuka form presensi. | P0 | UI | R-03 |
| DASH-06 | Nonaktifkan jadwal dari Dashboard | Jadwal hari ini aktif. | Aksi nonaktifkan tersedia; setelah dikonfirmasi status menjadi **Nonaktif** dan hilang dari daftar aktif. | P1 | UI | R-03 |
| DASH-07 | Kirim pengingat WA valid | Jadwal aktif, tutor ada, nomor `0812-3456-7890`. | Tombol **Kirim pengingat WA** aktif; membuka `wa.me` dengan template 30 menit dan jam mulai terisi. | P0 | Manual | R-02, R-13 |
| DASH-08 | Pengingat WA disabled | Jadwal nonaktif; tutor kosong; nomor kosong/invalid. | Tombol disabled dan menampilkan alasan yang sesuai; tidak membuka WhatsApp. | P0 | UI | R-13 |
| DASH-09 | Pengingat manual tidak mengubah jadwal otomatis | Tekan **Kirim pengingat WA**. | Hanya membuka WhatsApp; jadwal pengingat otomatis dan data jadwal tidak berubah. | P1 | Manual | R-02 |
| DASH-10 | Tiga angka tindak lanjut | DS-03; buka Dashboard. | Tampil sesi belum ditagih, tagihan belum lunas, honor terutang; masing-masing menaut ke daftar kerja yang benar. | P0 | UI | R-06, R-08 |
| DASH-11 | Angka tindak lanjut dihitung ulang | Buat tagihan, catat pembayaran, bayar honor. | Angka berkurang/berubah sesuai aksi tanpa restart. | P0 | Integrasi | R-06, R-08 |
| DASH-12 | Peringatan jadwal lewat | Jadwal aktif 4 hari lalu tanpa presensi. | Muncul peringatan jadwal lewat >3 hari dan belum presensi. | P1 | UI | R-03 |
| DASH-13 | Peringatan backup | Backup terakhir >7 hari. | Muncul peringatan backup; jika backup baru, peringatan hilang. | P1 | UI | R-09 |
| DASH-14 | CTA peringatan | Klik setiap peringatan. | Setiap peringatan memiliki CTA yang membuka layar relevan (mis. jadwal atau export backup). | P0 | UI | R-03, R-09 |
| DASH-15 | Empty state otomatis | DS-01 (database kosong). | Muncul **Belum ada data?** dengan CTA **Impor dari Spreadsheet** dan tambah manual. | P0 | UI | — |
| DASH-16 | Empty state tidak muncul saat ada data | DS-02; kosongkan hanya satu daftar (mis. belum ada tagihan). | **Belum ada data?** tidak muncul; empty state spesifik daftar yang kosong boleh muncul. | P0 | UI | — |
| DASH-17 | Jadwal tanpa tutor | Jadwal hari ini tanpa tutor. | Tutor ditampilkan sebagai **Belum ada tutor**; tombol pengingat WA disabled. | P1 | UI | R-13 |
| DASH-18 | Refresh setelah import/reset/soft delete | Import data; reset; soft-delete. | Dashboard menghitung ulang dan tidak menampilkan data lama. | P0 | Integrasi | R-20 |

### 4.3 Murid

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| MUR-01 | Daftar dan pencarian | DS-03; buka Murid. | Menampilkan nama, jenjang, kelas, telepon, status; pencarian nama/telepon bekerja. | P1 | UI | — |
| MUR-02 | Filter | DS-03; filter status, jenjang, kelas. | Filter bekerja sendiri/kombinasi; hasil sesuai; reset filter mengembalikan semua. | P1 | UI | — |
| MUR-03 | Tambah murid minimal | Isi nama saja; simpan. | Murid tersimpan dengan status **Aktif**; langsung masuk detail. | P0 | UI | — |
| MUR-04 | Input status disembunyikan | Buka form Tambah/Ubah Murid. | Tidak ada field status; status tidak dapat diubah dari form ini. | P0 | UI | R-29 |
| MUR-05 | Ubah status lewat aksi eksplisit | Dari detail/daftar, nonaktifkan murid. | Status berubah **Nonaktif**; semua jadwal murid ikut **Nonaktif**. | P0 | Integrasi | R-29 |
| MUR-06 | Aktifkan kembali murid | Murid nonaktif; aktifkan. | Murid **Aktif**; jadwal tetap **Nonaktif** dan dapat diaktifkan manual. | P0 | Integrasi | R-29 |
| MUR-07 | Ubah data dan validasi | Kosongkan nama; simpan. | Validasi nama wajib; data lama tidak rusak. | P0 | UI | — |
| MUR-08 | Detail murid lengkap | Buka detail DS-03. | Menampilkan biodata, alamat, telepon, jadwal per mapel, jadwal mendatang, riwayat pertemuan/catatan, tagihan, pembayaran. | P1 | UI | — |
| MUR-09 | Aksi cepat detail murid | Buka detail murid. | Tombol **Buat Jadwal**, **Buat Tagihan**, dan **Atur Tutor**; tidak ada label **Atur Jadwal**. | P0 | UI | — |
| MUR-10 | Atur Tutor | Klik **Atur Tutor**. | Membuka alur pemilihan/penetapan tutor untuk murid, bukan form buat jadwal. | P1 | UI | R-01 |
| MUR-11 | Hapus murid tanpa relasi | Murid baru tanpa jadwal/tagihan; hapus. | Hard delete permanen; hilang dari database dan export. | P0 | Integrasi | R-30 |
| MUR-12 | Hapus murid dengan relasi | Murid memiliki jadwal/tagihan; hapus. | Soft delete (`deleted_at` terisi); hilang dari daftar/pencarian/picker; riwayat tetap. | P0 | Integrasi | R-30 |
| MUR-13 | Telepon invalid | Isi telepon `abc`; simpan; coba kirim WA. | Data boleh tersimpan; tombol WA disabled dengan alasan nomor tidak valid. | P1 | UI | R-13 |
| MUR-14 | Empty state murid | DS-01; buka Murid. | Empty state spesifik murid; tidak menampilkan data palsu. | P2 | UI | — |
| MUR-15 | Teks panjang/karakter khusus | Nama/catatan dengan emoji, `<script>`, `;`, newline. | Tersimpan dan tampil aman; tidak mengeksekusi script; tidak merusak CSV. | P1 | Keamanan | R-21 |
| MUR-16 | Field opsional kosong | Simpan murid tanpa jenjang/kelas/alamat/telepon. | Tersimpan; filter/daftar menangani nilai kosong; jadwal tetap bisa dibuat. | P1 | UI | — |
| MUR-17 | Soft-deleted tidak dapat dipilih | Soft-delete murid; buat jadwal/tagihan baru. | Murid tidak muncul di picker; tidak bisa dipilih. | P0 | Integrasi | R-20 |
| MUR-18 | Murid tanpa alamat | Murid tanpa alamat; buat jadwal. | Lokasi belajar default kosong atau meminta teks; tidak error; dapat diisi manual. | P2 | UI | — |

### 4.4 Tutor, Kompetensi, dan Ketersediaan

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| TUT-01 | Daftar dan pencarian tutor | DS-03; buka Tutor. | Menampilkan nama, telepon, domisili, status; pencarian nama/telepon bekerja. | P1 | UI | — |
| TUT-02 | Filter tanpa domisili | Buka filter Tutor. | Hanya **Mapel**, **Jenjang**, **Status**; tidak ada filter **Domisili**. | P0 | UI | — |
| TUT-03 | Tambah tutor minimal | Isi nama saja; simpan. | Tutor tersimpan dengan status **Aktif**; langsung masuk detail. | P0 | UI | — |
| TUT-04 | Ubah tutor dan validasi | Kosongkan nama; simpan. | Validasi nama wajib; data lama tidak rusak. | P0 | UI | — |
| TUT-05 | Detail tutor lengkap | Buka detail DS-03. | Menampilkan biodata, kompetensi, ketersediaan, jadwal mendatang, riwayat honor, dan tabel **Jadwal cocok diassign**. | P1 | UI | R-01 |
| TUT-06 | Tidak ada layar mandiri Jadwal Cocok | Buka overflow dan semua menu. | Tidak ada menu/layar terpisah **Jadwal Cocok diAssign**; hanya di detail tutor. | P0 | UI | — |
| TUT-07 | Bayar honor prefilled | Klik **Bayar Honor** di detail tutor. | Halaman Honor Tutor terbuka dengan tutor sudah terpilih. | P1 | UI | R-08 |
| TUT-08 | Tambah kompetensi | Tambah baris mapel + jenjang. | Tersimpan; tutor muncul sebagai kandidat untuk mapel/jenjang tersebut. | P0 | Integrasi | R-01 |
| TUT-09 | Kompetensi duplikat | Tambah mapel+jenjang yang sama dua kali. | Duplikat dicegah/ditolak dengan pesan; data tidak ganda. | P1 | Integrasi | R-19 |
| TUT-10 | Tambah mapel cepat dari kompetensi | Buka form kompetensi; **+ Tambah mata pelajaran**; isi nama baru. | Kembali ke form kompetensi; tutor dan mapel baru terpilih; isian lain tetap. | P0 | UI | — |
| TUT-11 | Mapel cepat nama sama | Ketik nama mapel yang sudah ada (beda kapital/spasi). | Mapel lama dipilih otomatis; tidak membuat duplikat. | P0 | UI | R-19 |
| TUT-12 | Batal tambah mapel cepat | Buka quick add; batal. | Kembali ke form asal; isian sebelumnya tidak berubah. | P1 | UI | — |
| TUT-13 | Ketersediaan valid | Tambah slot Senin 08:00–12:00. | Tersimpan; slot muncul di detail; jam selesai harus > jam mulai. | P0 | UI | R-05 |
| TUT-14 | Ketersediaan invalid | Jam selesai ≤ jam mulai. | Validasi menolak; tidak ada slot tersimpan. | P0 | UI | R-05 |
| TUT-15 | Tutor tanpa kompetensi | Tutor tanpa kompetensi; buat jadwal. | Tutor tidak muncul sebagai kandidat pencocokan; tetap ada di data master. | P1 | Integrasi | R-01 |
| TUT-16 | Tutor tanpa ketersediaan | Tutor tanpa slot; pilih tutor pada jadwal. | Tutor tampil disabled dengan **Tidak tersedia pada waktu ini**; tidak dapat dipilih. | P0 | UI | R-05 |
| TUT-17 | Nonaktifkan tutor | Tutor memiliki jadwal mendatang; nonaktifkan. | Tutor tidak muncul di rekomendasi/picker baru; jadwal lama tidak berubah status otomatis. | P1 | Integrasi | R-29 |
| TUT-18 | Hapus tutor tanpa relasi | Tutor baru tanpa relasi; hapus. | Hard delete permanen. | P0 | Integrasi | R-30 |
| TUT-19 | Hapus tutor dengan relasi | Tutor memiliki jadwal/honor; hapus. | Soft delete; riwayat honor/jadwal tetap; hilang dari picker/rekomendasi. | P0 | Integrasi | R-30 |
| TUT-20 | Soft-deleted tutor tersembunyi | Soft-delete tutor; buka picker dan rekomendasi. | Tutor tidak muncul di mana pun. | P0 | Integrasi | R-20 |
| TUT-21 | Normalisasi nomor WA | DS-07; buka pengingat/konfirmasi honor. | Nomor valid dinormalisasi ke `62...`; nomor invalid menonaktifkan tombol dengan alasan. | P1 | Unit | R-13 |
| TUT-22 | Skor domisili | Domisili tutor sama dengan alamat murid (beda kapital). | Skor kecocokan +20; jika tidak cocok tetap tampil dengan skor dasar 100. | P2 | Unit | R-01 |
| TUT-23 | Empty state tutor | DS-01; buka Tutor. | Empty state spesifik tutor. | P2 | UI | — |
| TUT-24 | Teks panjang/karakter khusus | Nama/domisili/catatan dengan emoji dan karakter CSV. | Tersimpan aman; tidak merusak export/import. | P1 | Keamanan | R-21 |

### 4.5 Mata Pelajaran

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| MAP-01 | Daftar dan pencarian | DS-03; buka Mata Pelajaran. | Menampilkan nama mapel; pencarian bekerja. | P1 | UI | — |
| MAP-02 | Tambah mapel minimal | Isi nama saja; simpan. | Tersimpan; tidak ada field status/jenjang. | P0 | UI | — |
| MAP-03 | Ubah mapel dan validasi | Kosongkan nama; simpan. | Validasi nama wajib; data lama tidak rusak. | P0 | UI | — |
| MAP-04 | Duplikat nama mapel | Tambah nama yang sama persis (beda kapital/spasi). | Duplikat dicegah/ditolak; tidak ada dua mapel identik. | P1 | Integrasi | R-19 |
| MAP-05 | Hapus mapel tanpa relasi | Mapel baru tanpa jadwal/kompetensi; hapus. | Hard delete permanen. | P0 | Integrasi | R-30 |
| MAP-06 | Hapus mapel yang dirujuk | Mapel dipakai jadwal/kompetensi; hapus. | Ditolak dengan pesan; mapel tetap ada; tidak ada soft delete. | P0 | Integrasi | R-30 |
| MAP-07 | Tidak ada `deleted_at` | Periksa model/export mapel. | Mapel tidak memiliki `deleted_at` dan tidak memiliki aksi soft delete. | P0 | Integrasi | R-30 |
| MAP-08 | Tambah mapel cepat dari jadwal | Buka form jadwal; **+ Tambah mata pelajaran**; simpan. | Kembali ke form jadwal; isian tetap; mapel baru terpilih. | P0 | UI | — |
| MAP-09 | Batal tambah mapel dari jadwal | Buka quick add; batal. | Form jadwal tetap seperti sebelumnya. | P1 | UI | — |
| MAP-10 | Empty state mapel | DS-01; buka Mata Pelajaran. | Empty state spesifik mapel. | P2 | UI | — |

### 4.6 Jadwal dan Ketersediaan

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| JDW-01 | Daftar, tampilan, dan filter | DS-03; buka Jadwal. | Tampilan harian/mingguan/daftar tersedia; filter tanggal, tutor, murid, mapel, status bekerja. | P1 | UI | — |
| JDW-02 | Buat jadwal satu sesi | DS-02; isi murid, mapel, hari/tanggal, jam, tarif, honor; simpan. | Tersimpan status **Aktif**; muncul di agenda, daftar, dan detail murid. | P0 | E2E | R-04 |
| JDW-03 | Pemilihan tanggal berbasis hari | Buka form jadwal; periksa kontrol tanggal. | Tidak ada input tanggal mentah; pengelola memilih hari; ringkasan menampilkan hari dan tanggal konkret yang akan disimpan. | P0 | UI | R-05 |
| JDW-04 | Validasi jam | Isi jam selesai ≤ jam mulai. | Ditolak dengan pesan; tidak tersimpan. | P0 | UI | — |
| JDW-05 | Tutor opsional | Buat jadwal tanpa tutor. | Tersimpan; detail menampilkan belum ada tutor; dapat diisi kemudian. | P0 | UI | R-01 |
| JDW-06 | Tutor tidak tersedia disabled | Tutor punya slot Senin 08:00–12:00; buat jadwal Selasa 08:00–09:00. | Tutor tampil disabled dengan teks **Tidak tersedia pada waktu ini**; tidak dapat dipilih. | P0 | UI | R-05 |
| JDW-07 | Hitung ulang saat waktu berubah | Pilih tutor tersedia; ubah tanggal/jam ke luar slot. | Status tutor berubah menjadi disabled; tidak dapat disimpan. | P0 | UI | R-05 |
| JDW-08 | Edit mismatch diblokir | Jadwal tersimpan dengan tutor; ubah jam ke luar slot; simpan. | Simpan ditolak dengan pesan **Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.** | P0 | UI | R-05 |
| JDW-09 | Ketersediaan tidak dapat di-override | Coba simpan jadwal dengan tutor tidak tersedia/override. | Tidak ada opsi override untuk ketersediaan; simpan tetap diblokir. | P0 | UI | R-05 |
| JDW-10 | Konflik dapat di-override dengan alasan | Tutor/murid bentrok; simpan. | Diblokir atau diminta alasan override; setelah alasan valid, tersimpan dan alasan tercatat. | P1 | UI | R-04 |
| JDW-11 | Tutor double booking | Dua jadwal tutor sama pada waktu tumpang tindih. | Jadwal kedua ditolak atau di-override dengan alasan; tidak ada bentrok diam-diam. | P0 | Integrasi | R-04 |
| JDW-12 | Murid double booking | Dua jadwal murid sama pada waktu tumpang tindih. | Jadwal kedua ditolak atau di-override dengan alasan. | P0 | Integrasi | R-04 |
| JDW-13 | Jadwal bersebelahan | Tutor sama: 08:00–09:00 dan 09:00–10:00. | Diizinkan; tidak dianggap bentrok. | P1 | Unit | R-04 |
| JDW-14 | Batas ketersediaan inklusif | Slot 08:00–12:00; jadwal 08:00–12:00. | Diizinkan karena `<=` dan `>=`. | P1 | Unit | R-05 |
| JDW-15 | Lokasi belajar teks bebas dan default alamat | Murid punya alamat; buka form jadwal. | Lokasi belajar berupa teks bebas, default alamat murid, dapat diubah; tidak ada preset Rumah murid/Lokasi lain. | P0 | UI | — |
| JDW-16 | Tidak ada jadwal berulang | Periksa form jadwal. | Tidak ada opsi frekuensi, sampai tanggal, atau jadwal berulang. | P0 | UI | — |
| JDW-17 | Status awal jadwal | Simpan jadwal baru. | Status **Aktif**; hanya **Aktif/Nonaktif** yang tersedia. | P0 | Integrasi | R-29 |
| JDW-18 | Nonaktifkan/aktifkan jadwal | Nonaktifkan jadwal; aktifkan kembali. | Nonaktif hilang dari agenda aktif; aktivasi hanya boleh jika murid **Aktif**; status murid tidak berubah. | P0 | Integrasi | R-29 |
| JDW-19 | Hapus jadwal tanpa relasi | Jadwal baru tanpa presensi/transaksi; hapus. | Hard delete permanen. | P0 | Integrasi | R-30 |
| JDW-20 | Hapus jadwal dengan relasi | Jadwal berpresensi/tagihan/honor; hapus. | Soft delete; riwayat presensi/transaksi tetap; hilang dari agenda/picker. | P0 | Integrasi | R-30 |
| JDW-21 | Penjadwalan dua pengingat | Jadwal aktif, tutor, nomor valid, mulai >30 menit lagi. | Dua pengingat dijadwalkan: 30 menit sebelum mulai dan saat selesai. | P0 | Integrasi | R-02 |
| JDW-22 | Jadwal dibuat <30 menit sebelum mulai | Jadwal mulai 10 menit lagi. | Pengingat 30 menit dilewati; pengingat akhir sesi tetap dijadwalkan. | P1 | Integrasi | R-02 |
| JDW-23 | Jadwal sudah lewat | Buat jadwal dengan waktu lampau. | Tidak ada pengingat yang dijadwalkan. | P1 | Integrasi | R-02 |
| JDW-24 | Reset pengingat saat perubahan | Ubah jadwal, ganti tutor, nonaktifkan, atau hapus. | Pengingat lama dibatalkan dan dijadwalkan ulang sesuai perubahan. | P0 | Integrasi | R-02 |
| JDW-25 | Izin notifikasi ditolak | Tolak izin notifikasi; buat jadwal. | Tidak ada notifikasi; dashboard tetap menyediakan **Kirim pengingat WA**; ada penjelasan. | P1 | Manual | R-15 |
| JDW-26 | Zona waktu berubah | Ubah timezone perangkat setelah jadwal dibuat. | Pengingat mengikuti waktu lokal perangkat; tidak dobel/hilang tanpa alasan. | P2 | Manual | R-17 |
| JDW-27 | Aksi detail jadwal | Buka detail jadwal. | Aksi presensi (setelah selesai), ubah, aktif/nonaktif, ganti tutor tersedia sesuai state. | P1 | UI | — |
| JDW-28 | Ganti tutor jadwal mendatang | Jadwal mendatang; ganti tutor. | Tutor baru tersimpan; jadwal lama dengan presensi tetap pada tutor lama; honor mengikuti tutor tercatat. | P0 | Integrasi | R-08 |
| JDW-29 | Murid nonaktif | Murid nonaktif; coba buat jadwal baru. | Ditolak atau jadwal nonaktif sesuai aturan; tidak ada jadwal aktif untuk murid nonaktif. | P0 | Integrasi | R-29 |
| JDW-30 | Tutor sama, murid berbeda | Tutor sama, murid berbeda, waktu sama. | Bentrok terdeteksi. | P0 | Integrasi | R-04 |
| JDW-31 | Empty state jadwal | DS-01; buka Jadwal. | Empty state spesifik jadwal. | P2 | UI | — |
| JDW-32 | Performa daftar besar | 1.000 jadwal. | Daftar/filter tetap responsif; tidak crash. | P2 | Non-fungsional | R-25 |

### 4.7 Presensi dan Catatan Pertemuan

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| PRE-01 | Sebelum sesi berakhir | Buka detail jadwal sebelum jam selesai. | Aksi isi presensi tidak tersedia/disabled; form tidak dapat dibuka. | P0 | UI | R-03 |
| PRE-02 | Setelah sesi berakhir | Buka detail setelah jam selesai. | Aksi tersedia; form presensi terbuka. | P0 | UI | R-03 |
| PRE-03 | Hanya sesi terselenggara | Sesi tidak terselenggara. | Presensi tidak diisi; tidak ada status batal/tidak hadir; jadwal dapat dinonaktifkan. | P0 | UI | R-03 |
| PRE-04 | Prefill jam aktual | Buka form presensi. | Jam mulai/selesai aktual terisi dari jadwal dan dapat diubah. | P1 | UI | — |
| PRE-05 | Validasi jam aktual | Isi jam selesai ≤ jam mulai. | Ditolak dengan pesan; tidak tersimpan. | P1 | UI | — |
| PRE-06 | Satu Catatan bebas | Periksa form presensi. | Hanya satu field **Catatan**; tidak ada field materi/PR/evaluasi terpisah. | P0 | UI | — |
| PRE-07 | Simpan presensi | Isi dan simpan. | Sesi dianggap terlaksana; masuk kandidat tagihan dan honor; status jadwal tetap. | P0 | E2E | R-18 |
| PRE-08 | Status jadwal tidak berubah | Bandingkan sebelum/sesudah presensi. | Status tetap **Aktif/Nonaktif**. | P0 | Integrasi | R-29 |
| PRE-09 | Presensi ganda | Coba simpan presensi kedua untuk jadwal sama. | Dicegah; satu presensi per jadwal. | P0 | Integrasi | R-18 |
| PRE-10 | Presensi jadwal nonaktif | Jadwal nonaktif dan sudah selesai. | Mengikuti aturan sesi terselenggara; status tidak berubah; jika dipersyaratkan aktif, ada penjelasan. | P1 | UI | R-03 |
| PRE-11 | Efek ke dashboard | Simpan presensi. | Angka belum ditagih dan honor terutang bertambah; daftar tagihan/honor memuat sesi. | P0 | Integrasi | R-18 |
| PRE-12 | Riwayat setelah soft delete | Soft-delete jadwal berpresensi. | Presensi dan catatan tetap tersimpan; tidak muncul di agenda aktif. | P1 | Integrasi | R-30 |
| PRE-13 | Catatan karakter khusus | Catatan dengan `<script>`, emoji, newline. | Tampil aman; tidak dieksekusi; CSV valid. | P1 | Keamanan | R-21 |

### 4.8 Keuangan — Buat Tagihan

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| INV-01 | Pilih murid | Buka Buat Tagihan; pilih murid. | Hanya sesi milik murid terpilih yang tampil. | P0 | UI | — |
| INV-02 | Tanpa murid | Buka tanpa memilih murid. | Daftar kosong; tombol terbitkan disabled; ada arahan memilih murid. | P0 | UI | — |
| INV-03 | Filter opsional | Isi/ubah Sejak dan Sampai. | Hanya menyaring tampilan; tidak tersimpan; kosong berarti semua sesi. | P1 | UI | — |
| INV-04 | Tidak ada sesi | Murid tanpa presensi pada rentang. | Empty state menjelaskan belum ada sesi terlaksana siap ditagih dan presensi harus diisi dulu; tidak dapat terbit. | P0 | UI | R-03 |
| INV-05 | Pilih satu/beberapa sesi | Centang sesi tarif Rp200.000 dan Rp250.000. | Subtotal Rp450.000; total Rp450.000; tanpa diskon. | P0 | Unit | R-27 |
| INV-06 | Periode dari absen | Sesi tanggal 15 dan 17. | Periode 15–17; bukan tanggal pembuatan. | P0 | Integrasi | — |
| INV-07 | Nomor dan tanggal otomatis | Terbitkan tagihan. | Nomor invoice otomatis; `created_at` menjadi tanggal tagihan; status awal derived **Belum Bayar**. | P0 | Integrasi | R-18 |
| INV-08 | Satu jadwal satu tagihan | Buat tagihan dari sesi; buka Buat Tagihan lagi. | Sesi hilang dari daftar meski tagihan belum lunas; tidak dapat ditagih ulang. | P0 | Integrasi | R-18 |
| INV-09 | Tidak mencampur murid | Pilih sesi murid A; coba masukkan murid B. | Tidak bisa; satu tagihan hanya untuk satu murid. | P0 | UI | — |
| INV-10 | Field terlarang tidak ada | Periksa form/detail. | Tidak ada wali, jenis tagihan, jatuh tempo, diskon, penyesuaian, atau baris manual. | P0 | UI | — |
| INV-11 | Catatan opsional | Terbitkan dengan dan tanpa catatan. | Keduanya valid; catatan tampil di detail. | P1 | UI | — |
| INV-12 | Tarif berubah setelah tagihan | Ubah tarif jadwal setelah tagihan terbit. | Tagihan lama tidak berubah; tarif baru hanya untuk jadwal baru. | P0 | Integrasi | R-27 |
| INV-13 | Detail rincian | Buka detail tagihan. | Baris per sesi: tanggal, mapel, tutor, tarif, subtotal. | P0 | UI | — |
| INV-14 | Double submit | Tekan terbitkan dua kali cepat. | Hanya satu tagihan; tidak ada sesi ganda. | P0 | Integrasi | R-26 |
| INV-15 | Jadwal soft-deleted | Soft-delete jadwal setelah ditagih. | Tagihan dan detail tetap utuh; riwayat tetap. | P1 | Integrasi | R-30 |
| INV-16 | Satu sesi | Tagihan berisi satu sesi. | Periode awal = akhir; total = tarif. | P1 | Unit | — |
| INV-17 | Urutan nomor | Buat beberapa tagihan; restart; buat lagi. | Nomor unik dan berurutan; tidak reset tanpa Reset Data. | P1 | Integrasi | R-18 |
| INV-18 | Banyak sesi | 100 sesi dalam satu tagihan. | Total benar; UI tetap responsif. | P2 | Non-fungsional | R-25 |
| INV-19 | Kirim tagihan WA | Tagihan murid bernomor valid. | Tombol **Kirim tagihan WA** membuka `wa.me` dengan template tagihan terisi; status tidak berubah. | P1 | Manual | R-13 |
| INV-20 | Export/import/reset | Export, restore, reset. | Tagihan dan detail konsisten; reset menghapus transaksi. | P1 | Integrasi | R-09 |

### 4.9 Keuangan — Tagihan Murid dan Pembayaran

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| PAY-01 | Daftar tagihan | DS-05; buka Tagihan Murid. | Menampilkan nomor, murid, periode, total, status turunan. | P0 | UI | — |
| PAY-02 | Tidak ada pembuatan tagihan di Tagihan Murid | Buka Tagihan Murid. | Tidak ada aksi membuat tagihan baru; pembuatan hanya dari **Buat Tagihan**. | P0 | UI | — |
| PAY-03 | Filter belum lunas | Aktifkan filter. | Hanya **Belum Bayar/Sebagian**; Lunas tidak tampil. | P1 | UI | — |
| PAY-04 | Detail tagihan | Buka detail. | Rincian sesi, total, sisa, riwayat pembayaran, tombol WA. | P0 | UI | — |
| PAY-05 | Form pembayaran | Buka catat pembayaran. | Field: tagihan, nominal, tanggal, catatan; tidak ada metode/referensi. | P0 | UI | — |
| PAY-06 | Prefill sisa | Buka form. | Nominal awal = sisa tagihan; dapat diubah. | P1 | UI | — |
| PAY-07 | Pembayaran sebagian | Bayar Rp200.000 dari Rp450.000. | Status **Sebagian**; sisa Rp250.000. | P0 | Unit | R-06 |
| PAY-08 | Pembayaran lunas | Bayar Rp450.000. | Status **Lunas**; sisa Rp0. | P0 | Unit | R-06 |
| PAY-09 | Lebih bayar | Bayar Rp500.000 dari Rp450.000. | Status **Lunas**; sisa Rp0; tidak ada saldo negatif yang membingungkan. | P1 | Unit | R-06 |
| PAY-10 | Cicilan | Bayar Rp100.000, Rp150.000, Rp200.000. | Status **Sebagian → Lunas**; total pembayaran benar. | P0 | Integrasi | R-06 |
| PAY-11 | Tidak ada aksi hapus | Buka riwayat pembayaran. | Tidak ada aksi hapus; *help text* menjelaskan pembayaran tidak dapat dihapus. | P0 | UI | R-07 |
| PAY-12 | Pembayaran koreksi | Salah input; catat pembayaran koreksi. | Record koreksi baru tersimpan; record asli tetap; status dihitung ulang. | P0 | Integrasi | R-07 |
| PAY-13 | Koreksi mengubah status | Koreksi membuat kondisi lunas kembali sebagian. | Status kembali **Sebagian**; sisa benar; audit trail lengkap. | P0 | Integrasi | R-07 |
| PAY-14 | Penjelasan alasan tidak dapat dihapus | Buka bantuan/help text. | Menjelaskan audit trail, akuntabilitas, dan wayout koreksi; bukan sekadar larangan. | P1 | UI | R-07 |
| PAY-15 | WA tagihan | Klik **Kirim tagihan WA**. | `wa.me` murid dengan template tagihan exact; status tidak berubah. | P1 | Manual | R-13 |
| PAY-16 | WA konfirmasi pembayaran | Klik **Kirim konfirmasi pembayaran WA** pada record. | Template exact; `{sisa_tagihan}` sesuai setelah pembayaran; data tidak berubah. | P1 | Manual | R-13 |
| PAY-17 | Sisa Rp0 | Kirim konfirmasi setelah lunas/lebih bayar. | `{sisa_tagihan}` = `Rp0`. | P1 | Unit | — |
| PAY-18 | Nomor invalid | Murid tanpa nomor valid. | Tombol tagihan/konfirmasi disabled dengan alasan. | P1 | UI | R-13 |
| PAY-19 | Tanggal bayar | Isi tanggal lampau/akan datang. | Tersimpan sesuai input; default hari ini; tidak mengubah status selain nominal. | P2 | UI | R-17 |
| PAY-20 | Konkurensi | Dua pembayaran simultan pada tagihan sama. | Keduanya tercatat atau salah satu ditolak dengan aman; total tidak korup. | P0 | Integrasi | R-26 |
| PAY-21 | Status tidak tersimpan | Periksa database. | Tidak ada kolom status tagihan; status dihitung dari record pembayaran. | P0 | Integrasi | — |
| PAY-22 | Riwayat murid | Buka detail murid. | Tagihan dan riwayat pembayaran murid tampil; koreksi ikut tampil. | P1 | UI | R-07 |
| PAY-23 | Karakter khusus | Catatan pembayaran dengan newline/emoji/karakter CSV. | Tersimpan aman; export valid. | P1 | Keamanan | R-21 |
| PAY-24 | Export/import/reset | Export, restore, reset. | Pembayaran dan koreksi konsisten; reset menghapus. | P1 | Integrasi | R-09 |

### 4.10 Keuangan — Honor Tutor

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| HON-01 | Pilih tutor dan filter | Buka Honor Tutor. | Pilih tutor; filter tanggal default bulan berjalan; filter tidak tersimpan. | P1 | UI | — |
| HON-02 | Hanya sesi terlaksana belum dibayar | DS-03. | Hanya jadwal berpresensi milik tutor dalam rentang yang belum punya detail honor. | P0 | Integrasi | R-08 |
| HON-03 | Isi baris | Lihat daftar. | Checkbox, tanggal, jam, murid, mapel, honor. | P1 | UI | — |
| HON-04 | Pilih subset | Centang 2 dari 5 sesi. | Total = jumlah honor terpilih; tidak harus semua. | P0 | Unit | R-08 |
| HON-05 | Rekening tampil | Buka layar pembayaran. | Rekening tutor tampil. | P1 | UI | — |
| HON-06 | Simpan pembayaran honor | Isi tanggal; konfirmasi. | Satu `PembayaranHonor` + detail per sesi; total benar. | P0 | Integrasi | R-08 |
| HON-07 | Sesi hilang dari daftar | Setelah bayar. | Sesi terpilih hilang dari belum dibayar; muncul di riwayat honor. | P0 | Integrasi | R-08 |
| HON-08 | Satu sesi satu honor | Coba bayar sesi yang sudah dibayar. | Dicegah; tidak ada pembayaran ganda. | P0 | Integrasi | R-18 |
| HON-09 | Tidak ada rekap/approval | Periksa layar. | Tidak ada rekap, Draft/Disetujui/Dibayar, bonus, potongan, atau period lock. | P0 | UI | — |
| HON-10 | Tidak ada metode/referensi | Form pembayaran honor. | Hanya tanggal; tidak ada metode/referensi. | P0 | UI | — |
| HON-11 | Tidak dapat dihapus | Riwayat honor. | Tidak ada aksi hapus; pembayaran final. | P0 | UI | R-08 |
| HON-12 | WA konfirmasi honor | Klik **Kirim konfirmasi honor WA**. | Template exact; placeholder terisi; data tidak berubah. | P1 | Manual | R-13 |
| HON-13 | Nomor tutor invalid | Tutor tanpa nomor valid. | Tombol konfirmasi honor disabled dengan alasan. | P1 | UI | R-13 |
| HON-14 | Independen dari pembayaran murid | Tagihan murid belum lunas; bayar honor. | Honor tetap bisa dibayar; tidak terblokir piutang. | P0 | Integrasi | R-06, R-08 |
| HON-15 | Prefilled tutor | Buka dari detail tutor. | Tutor sudah terpilih. | P1 | UI | — |
| HON-16 | Empty state honor | Tutor tanpa sesi belum dibayar. | Empty state; tidak bisa bayar. | P2 | UI | — |
| HON-17 | Konkurensi | Dua pembayaran honor simultan untuk sesi sama. | Satu berhasil, satu ditolak; tidak ada honor ganda. | P0 | Integrasi | R-26 |
| HON-18 | Honor nol | Sesi dengan honor 0. | Dapat dibayar atau ditolak dengan aturan jelas; total tidak negatif. | P2 | Unit | R-27 |
| HON-19 | Riwayat setelah soft delete | Soft-delete tutor/jadwal. | Riwayat honor tetap utuh; tidak muncul di daftar aktif. | P1 | Integrasi | R-30 |
| HON-20 | Data besar | 500 sesi. | Filter/centang/total responsif; tidak crash. | P2 | Non-fungsional | R-25 |

### 4.11 WhatsApp — Pengingat, Template, dan Pengiriman Manual

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| WA-01 | Template pengingat 30 menit | Buka Pesan WhatsApp. | Default exact: `halo kak {nama_tutor}, jangan lupa hari ini jam {jam:menit} ada jadwal mengajar {nama_murid} di {lokasi}`. | P0 | UI | R-02 |
| WA-02 | Template pengingat akhir sesi | Buka Pesan WhatsApp. | Default exact: `halo kak {nama_tutor}, setelah selesai sesi, jangan lupa absen sesuai format`. | P0 | UI | R-02 |
| WA-03 | Placeholder lokasi | Jadwal lokasi teks bebas/alamat murid. | `{lokasi}` terisi teks lokasi; jika memakai alamat murid, alamat yang terisi. | P1 | Unit | — |
| WA-04 | Format jam | Jadwal 15:30. | `{jam:menit}` = `15:30` format 24 jam. | P1 | Unit | — |
| WA-05 | Normalisasi nomor | DS-07. | Hanya digit; `08...`/`+62...` menjadi `62...`; invalid ditolak. | P0 | Unit | R-13 |
| WA-06 | URL encoding | Pesan berisi spasi, newline, `&`, emoji. | `wa.me` URL valid; pesan tidak terpotong. | P1 | Unit | R-13 |
| WA-07 | Tidak auto-send | Simpan jadwal/tagihan/pembayaran. | Tidak ada pesan terkirim otomatis; hanya tautan saat tombol ditekan. | P0 | Manual | R-14 |
| WA-08 | Salin pesan | Notifikasi tanpa WhatsApp. | Aksi **Salin pesan** menyalin teks yang sudah dirender. | P1 | Manual | R-14 |
| WA-09 | Aksi notifikasi | Buka notifikasi pengingat. | Aksi **Chat tutor** membuka `wa.me`; **Salin pesan** tersedia. | P1 | Manual | R-02 |
| WA-10 | Urutan overflow | Buka menu ⋮. | Urutan exact: **Mata Pelajaran**, **Pesan WhatsApp**, **Export-Import Data**, **Pengaturan**. | P0 | UI | — |
| WA-11 | Pesan WhatsApp top-level | Klik menu. | Layar mandiri **Pesan WhatsApp**, bukan submenu Pengaturan. | P0 | UI | — |
| WA-12 | Lima template | Buka layar. | Ada pengingat 30 menit, pengingat akhir sesi, tagihan, konfirmasi pembayaran, konfirmasi honor. | P0 | UI | — |
| WA-13 | Template tagihan | Periksa default. | Exact: `halo kak, tagihan les {nama_murid} periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah terbit. Nomor tagihan: {nomor_invoice}. Terima kasih.` | P0 | UI | — |
| WA-14 | Template konfirmasi pembayaran | Periksa default. | Exact: `halo kak, pembayaran tagihan {nama_murid} nomor {nomor_invoice} sebesar {nominal} sudah kami terima pada {tanggal_bayar}. Sisa tagihan: {sisa_tagihan}. Terima kasih.` | P0 | UI | — |
| WA-15 | Template konfirmasi honor | Periksa default. | Exact: `halo kak {nama_tutor}, honor mengajar {jumlah_sesi} sesi periode {tanggal_awal} sampai {tanggal_akhir} sebesar {total} sudah kami bayarkan pada {tanggal_bayar}. Terima kasih.` | P0 | UI | — |
| WA-16 | Pratinjau/placeholder/restore | Tiap template. | Pratinjau data contoh; info **Placeholder tersedia**; **Kembalikan default** bekerja per template. | P1 | UI | — |
| WA-17 | Template kosong | Kosongkan template; simpan. | Ditolak; template tidak boleh kosong. | P0 | UI | — |
| WA-18 | Persistensi template | Ubah; restart; export/import; reset. | Perubahan bertahan; ikut CSV; reset mengembalikan default. | P1 | Integrasi | R-09 |
| WA-19 | Placeholder tidak dikenal | Tulis `{foo}`. | Ditampilkan apa adanya atau ditolak sesuai aturan; tidak crash. | P2 | Unit | — |
| WA-20 | WhatsApp tidak terpasang | Klik tombol WA. | Ada pesan error/arahan; opsi salin pesan tetap tersedia. | P1 | Manual | R-14 |
| WA-21 | Offline | Klik tombol WA tanpa internet. | WhatsApp terbuka atau error jelas; tidak ada data berubah; salin pesan tersedia. | P1 | Manual | R-14 |
| WA-22 | Karakter khusus | Template dengan emoji/newline/`&`. | Ter-render dan ter-encode benar. | P2 | Unit | R-13 |
| WA-23 | Berlaku untuk pesan belum dikirim | Ubah template; kirim pengingat berikutnya. | Pesan berikutnya memakai template baru; pesan yang sudah terkirim tidak berubah. | P1 | Integrasi | — |

### 4.12 Export-Import Data (CSV)

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| EXP-01 | Export arsip lengkap | Buka Export-Import Data; export. | Menghasilkan satu arsip berisi CSV per entitas: murid, tutor, kompetensi, ketersediaan, mapel, jadwal, presensi, tagihan, detail, pembayaran, honor, detail honor, pengaturan. | P0 | Integrasi | R-09 |
| EXP-02 | Kolom `deleted_at` | Periksa CSV hasil export. | Murid, tutor, kompetensi, ketersediaan, jadwal punya `deleted_at`; MataPelajaran tidak punya `deleted_at`. | P0 | Integrasi | R-30 |
| EXP-03 | Jenjang tidak diekspor | Periksa arsip. | Tidak ada CSV jenjang; data SD/SMP/SMA berasal dari seeder. | P1 | Integrasi | — |
| EXP-04 | Soft-deleted ikut, hard-deleted tidak | DS-06; export. | Record soft-deleted ada dengan `deleted_at`; record tanpa relasi yang sudah di-hard delete tidak ada. | P0 | Integrasi | R-30 |
| EXP-05 | `metadata.csv` | Buka metadata hasil export. | Memuat versi skema, versi aplikasi, waktu export, jumlah baris, checksum, jumlah soft-deleted. | P1 | Integrasi | R-09 |
| EXP-06 | Format CSV | Periksa file dengan editor teks. | UTF-8; pemisah koma; tanggal ISO 8601; Rupiah integer tanpa desimal; teks di-escape benar. | P0 | Integrasi | R-21 |
| EXP-07 | Tidak ada kredensial admin | Periksa arsip. | Tidak ada kredensial admin/API key. | P0 | Keamanan | R-22 |
| EXP-08 | Simpan/bagikan via SAF | Export; pilih lokasi; bagikan. | File tersimpan/dibagikan tanpa izin storage berlebihan; tidak ada file setengah jadi. | P1 | Manual | R-16 |
| IMP-01 | Pratinjau import | Pilih file backup; buka pratinjau. | Menampilkan jumlah data, versi, dan potensi masalah sebelum konfirmasi. | P0 | UI | R-10 |
| IMP-02 | Validasi skema/versi | Import file kolom hilang atau versi salah. | Ditolak/diperingatkan; tidak menulis database. | P0 | Integrasi | R-10 |
| IMP-03 | Validasi nilai wajib/format | Import file tanggal/angka salah. | Baris invalid dilaporkan; tidak ada data invalid tersimpan. | P0 | Integrasi | R-10 |
| IMP-04 | Duplikasi ID | Import file dengan ID ganda. | Ditolak/dilaporkan; tidak ada duplikat. | P0 | Integrasi | R-19 |
| IMP-05 | Integritas relasi | Import jadwal dengan murid/mapel tidak valid. | Ditolak; rollback penuh. | P0 | Integrasi | R-30 |
| IMP-06 | Nilai status tidak dikenal | Import status `Batal` atau nilai acak. | Ditolak dengan pesan validasi. | P1 | Integrasi | R-10 |
| IMP-07 | `deleted_at` konsisten | Import record soft-deleted beserta relasinya. | Nilai `deleted_at` dipertahankan; record tetap tersembunyi dari daftar aktif. | P0 | Integrasi | R-20 |
| IMP-08 | Mode Gabung | Import data baru dan ID sama. | Data baru ditambah; data sama dilewati/diperbarui sesuai pilihan; tidak menggandakan. | P1 | Integrasi | R-19 |
| IMP-09 | Mode Restore | Import restore penuh. | Database diganti setelah konfirmasi dan backup otomatis. | P0 | Integrasi | R-09 |
| IMP-10 | Rollback saat gagal | Putuskan proses/error di tengah import. | Database kembali ke kondisi sebelum import; tidak ada data setengah masuk. | P0 | Integrasi | R-24 |
| IMP-11 | Ringkasan hasil/error | Selesaikan import valid dan invalid. | Ringkasan berhasil/gagal dan file laporan error tersedia. | P1 | UI | R-10 |
| IMP-12 | Hitung ulang setelah import | Import lalu buka Dashboard. | Dashboard dan relasi dihitung ulang; angka sesuai data hasil import. | P0 | Integrasi | — |
| IMP-13 | File korup/terpotong | Import ZIP/CSV terpotong. | Error jelas; database tidak berubah; tidak crash. | P0 | Integrasi | R-10 |
| IMP-14 | Versi lama | Import backup versi skema lama. | Ditolak atau dimigrasikan sesuai kebijakan; ada peringatan; tidak merusak data. | P1 | Integrasi | R-10 |
| IMP-15 | Formula injection | Import sel berisi `=cmd`, `+`, `-`, `@`. | Disanitasi/di-escape; tidak dieksekusi saat dibuka di spreadsheet. | P0 | Keamanan | R-21 |
| IMP-16 | Backup besar | Import/export data ribuan baris. | Selesai tanpa OOM; progress terlihat; hasil valid. | P2 | Non-fungsional | R-25 |
| IMP-17 | Storage penuh | Import/export saat ruang tidak cukup. | Gagal dengan pesan jelas; database tidak korup; tidak ada file parsial. | P0 | Manual | R-16 |
| IMP-18 | Idempotensi | Import file yang sama dua kali. | Tidak menggandakan ID/data; hasil sesuai mode. | P0 | Integrasi | R-19 |
| IMP-19 | Konflik merge | Import data dengan ID sama tetapi isi beda. | Pilihan skip/update jelas; tidak ada overwrite diam-diam. | P1 | UI | R-19 |
| IMP-20 | Import setelah soft delete | Export setelah soft delete lalu restore. | Record soft-deleted tetap arsip; relasi utuh; tidak muncul lagi di daftar aktif. | P0 | Integrasi | R-20 |

### 4.13 Import Excel (AI)

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| AI-01 | Onboarding explanation | Buka Import Excel (AI). | Ada penjelasan fungsi, kegunaan untuk onboarding, data yang dikirim ke AI, sifat opsional, dan fallback manual/CSV. | P0 | UI | R-22 |
| AI-02 | Jenis file | Pilih `.xlsx`, `.xls`, `.csv`; lalu file tidak didukung. | Tiga format didukung; file lain ditolak dengan pesan jelas. | P0 | UI | R-10 |
| AI-03 | Tidak ada Sheet/Range | Periksa layar. | Field **Sheet / Range** tidak ada. | P0 | UI | — |
| AI-04 | Tidak ada Pratinjau Pemetaan Kolom | Periksa layar. | Section **Pratinjau Pemetaan Kolom** tidak ada. | P0 | UI | — |
| AI-05 | Header berantakan | Import file dengan header variatif. | AI memetakan kolom ke field aplikasi; hasil pratinjau valid/gagal tampil. | P1 | Integrasi | R-12 |
| AI-06 | Urutan dan fallback provider | Simulasikan kilo.ai gagal/timeout. | Sistem mencoba **duck.ai**; hasil tetap diproses atau masuk fallback. | P1 | Integrasi | R-11 |
| AI-07 | Kedua provider tidak tersedia | Matikan jaringan/blokir provider. | Ada opsi pemetaan manual atau arahkan ke CSV; import tetap dapat diselesaikan tanpa AI. | P0 | Integrasi | R-11 |
| AI-08 | Tidak menulis sebelum konfirmasi | Jalankan AI mapping. | Tidak ada data ditulis ke database sebelum pengguna melihat hasil dan mengonfirmasi. | P0 | Integrasi | R-12 |
| AI-09 | Persetujuan dan data terkirim | Periksa alur sebelum kirim. | Hanya file/isi yang dipilih dikirim setelah persetujuan; tidak ada pengiriman otomatis. | P0 | UI | R-22 |
| AI-10 | Normalisasi data | File dengan jenjang `sd`, mapel beda kapital, tanggal/angka campur. | Jenjang dinormalisasi ke SD/SMP/SMA; mapel dicocokkan nama; tanggal/angka mengikuti format aplikasi; duplikat murid/tutor terdeteksi. | P1 | Integrasi | R-12 |
| AI-11 | Mode onboarding Gabung | Import data yang sudah ada. | Data baru ditambah; data cocok dapat dilewati/diperbarui setelah konfirmasi; restore penuh hanya lewat CSV. | P0 | Integrasi | R-19 |
| AI-12 | Transaksi dan ringkasan | Selesaikan import valid/invalid. | Import satu transaksi; ringkasan berhasil/gagal dan laporan error tersedia. | P0 | Integrasi | R-24 |
| AI-13 | Formula injection | File berisi sel formula berbahaya. | Sel disanitasi; tidak dieksekusi; import aman. | P0 | Keamanan | R-21 |
| AI-14 | File besar/timeout/cancel | Import file besar; batalkan/tunggu timeout. | Progress/error jelas; tidak ada data setengah masuk; dapat diulang. | P1 | Manual | R-11 |
| AI-15 | Offline | Tanpa internet; buka Import Excel AI. | Penjelasan kebutuhan internet dan fallback; tidak ada permintaan jaringan yang menggantung. | P0 | UI | R-11 |
| AI-16 | Data AI tidak valid | Simulasikan respons AI salah/aneh. | Validasi ulang menolak baris invalid; pengguna dapat koreksi/batal; tidak ada data invalid tersimpan. | P0 | Integrasi | R-12 |
| AI-17 | Idempotensi | Import file sama dua kali. | Duplikat dicegah/dideteksi; tidak menggandakan murid/tutor/jadwal. | P1 | Integrasi | R-19 |
| AI-18 | Sebagian baris invalid | File campuran valid/invalid. | Baris valid dapat diimpor; baris invalid dilaporkan untuk dikoreksi; pengguna memilih lanjut/batal. | P1 | UI | R-12 |
| AI-19 | Koneksi putus di tengah import | Putus internet setelah AI mapping. | Proses gagal aman/rollback; data sebelumnya tidak rusak; dapat diulang. | P0 | Integrasi | R-24 |
| AI-20 | Privasi dan no auto-send | Periksa kebijakan dan aksi. | Data hanya dikirim setelah persetujuan; tidak ada pengiriman otomatis ke layanan lain; ada peringatan data pribadi. | P0 | UI | R-22 |

### 4.14 Pengaturan, Privacy Policy, dan Reset Data

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| SET-01 | Urutan overflow | Buka menu ⋮. | Exact: **Mata Pelajaran**, **Pesan WhatsApp**, **Export-Import Data**, **Pengaturan**. | P0 | UI | — |
| SET-02 | Isi Pengaturan | Buka Pengaturan. | Hanya: versi aplikasi, privacy policy, reset data. | P0 | UI | — |
| SET-03 | Preferensi lama tidak ada | Periksa Pengaturan. | Tidak ada pengingat backup, format tanggal, mata uang, atau template WhatsApp di dalam Pengaturan. | P0 | UI | — |
| SET-04 | Privacy policy URL | Klik privacy policy. | Membuka `https://susantohenri.github.io/privacy-policy`. | P0 | Manual | R-22 |
| SET-05 | Privacy policy offline/error | Buka privacy policy saat offline. | Ada pesan error yang jelas; aplikasi tidak crash. | P2 | Manual | R-14 |
| SET-06 | Versi aplikasi/skema | Buka info versi. | Menampilkan versi aplikasi dan skema database. | P1 | UI | — |
| SET-07 | Reset backup otomatis | Mulai Reset Data. | Sistem mengekspor backup CSV lengkap lebih dulu; tombol lanjut menunggu backup tersedia. | P0 | Integrasi | R-23 |
| SET-08 | Konfirmasi ganda | Lanjut reset. | Ada peringatan hapus permanen dan konfirmasi ganda/ketik `RESET`. | P0 | UI | R-23 |
| SET-09 | Batal reset | Batalkan di tengah alur. | Tidak ada data terhapus; preferensi tidak berubah. | P0 | UI | — |
| SET-10 | Reset hard delete semua | Konfirmasi reset. | Semua data dan record soft-deleted dihapus; transaksi ikut terhapus. | P0 | Integrasi | R-23 |
| SET-11 | Reset seeder/default | Setelah reset, buka aplikasi. | Jenjang SD/SMP/SMA diisi ulang; pengaturan/template kembali default; nomor urut ID direset. | P0 | Integrasi | — |
| SET-12 | Backup gagal saat reset | Simulasikan storage penuh/export gagal. | Reset diblokir; data tidak dihapus; ada pesan error. | P0 | Integrasi | R-16 |
| SET-13 | Kondisi setelah reset | Selesai reset. | Dashboard kosong menampilkan empty state; tidak ada data lama. | P0 | UI | R-23 |
| SET-14 | Reset data kosong | Reset saat database kosong. | Tetap meminta konfirmasi; selesai tanpa error. | P2 | UI | — |
| SET-15 | Peringatan tidak dapat dibatalkan | Baca layar konfirmasi. | Menjelaskan reset tidak dapat dibatalkan dan backup diperlukan. | P1 | UI | R-23 |

### 4.15 Hapus Data (Hard Delete, Soft Delete, Transaksi)

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| DEL-01 | Hard delete tanpa relasi | Murid/tutor/kompetensi/ketersediaan/jadwal tanpa relasi; hapus. | Record hilang permanen dari database dan export. | P0 | Integrasi | R-30 |
| DEL-02 | Soft delete dengan relasi | Record yang masih dirujuk; hapus. | `deleted_at` terisi; record tetap ada untuk relasi historis. | P0 | Integrasi | R-30 |
| DEL-03 | MataPelajaran tanpa `deleted_at` | Periksa model dan aksi hapus. | Tidak ada field/aksi soft delete; mapel dirujuk tidak dapat dihapus. | P0 | Integrasi | R-30 |
| DEL-04 | Transaksi tanpa aksi hapus | Buka presensi, tagihan, pembayaran, honor. | Tidak ada aksi hapus pengguna; mengikuti aturan transaksi masing-masing. | P0 | UI | R-07 |
| DEL-05 | Relasi historis utuh | Soft-delete murid/tutor/jadwal yang bertransaksi. | Tagihan, pembayaran, presensi, dan honor tetap terhubung dan dapat dilihat. | P0 | Integrasi | R-30 |
| DEL-06 | Tersembunyi dari surface aktif | Soft-delete record; buka daftar, filter, picker, dashboard, rekomendasi. | Record tidak muncul di semua surface aktif. | P0 | Integrasi | R-20 |
| DEL-07 | Import mempertahankan `deleted_at` | Export/import record soft-deleted. | Record tetap soft-deleted dan tidak kembali aktif. | P0 | Integrasi | R-20 |
| DEL-08 | Reset menghapus arsip | Reset data setelah soft delete. | Record soft-deleted ikut terhapus permanen. | P0 | Integrasi | R-23 |
| DEL-09 | Konfirmasi hapus | Tekan hapus pada record. | Ada konfirmasi; hapus tidak terjadi tanpa persetujuan pengguna. | P1 | UI | — |
| DEL-10 | Soft delete tidak mengubah status | Soft-delete record berstatus Aktif. | Nilai `status` tidak berubah. | P1 | Integrasi | R-29 |
| DEL-11 | Kompetensi/ketersediaan soft delete | Hapus kompetensi/ketersediaan yang masih berelasi. | Soft delete; tidak muncul di pencocokan; relasi historis tetap. | P0 | Integrasi | R-30 |
| DEL-12 | Export menyertakan soft-deleted | Export setelah soft delete. | Record soft-deleted ada di CSV dengan `deleted_at`. | P0 | Integrasi | R-09 |
| DEL-13 | Record tanpa relasi tidak ikut export | Export setelah hard delete. | Record tidak ada di CSV. | P1 | Integrasi | — |

### 4.16 Non-Fungsional

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| NFR-01 | Cold start | DS-03; buka aplikasi dari keadaan tertutup. | Dashboard tampil dalam waktu wajar tanpa ANR. | P1 | Non-fungsional | R-25 |
| NFR-02 | Scroll daftar besar | 1.000 murid/jadwal; scroll dan filter. | Responsif; tidak frame drop berat; memori stabil. | P2 | Non-fungsional | R-25 |
| NFR-03 | Ribuan record | 10.000 record campuran. | Database dan UI tetap berfungsi; tidak OOM. | P2 | Non-fungsional | R-25 |
| NFR-04 | Reliabilitas WorkManager | Jadwal dibuat; aplikasi ditutup; tunggu pengingat. | Pengingat muncul sesuai jadwal jika izin dan batasan baterai mengizinkan. | P1 | Manual | R-15 |
| NFR-05 | Izin notifikasi Android 13+ | Tolak lalu beri izin. | Tanpa izin tidak ada notifikasi; setelah izin pengingat berikutnya berjalan. | P1 | Manual | R-15 |
| NFR-06 | Storage rendah | Sisa ruang <100 MB; export/import/reset. | Error jelas; tidak ada korupsi data. | P1 | Manual | R-16 |
| NFR-07 | Batas tanggal | 23:59, 00:00, akhir bulan, tahun kabisat. | Tanggal tersimpan dan ditampilkan benar; pengingat tidak dobel. | P1 | Unit | R-17 |
| NFR-08 | Format locale | Semua tampilan nominal/tanggal. | Rupiah tanpa desimal; tanggal Indonesia; tidak ada `NaN`/format asing. | P1 | UI | R-17 |
| NFR-09 | Aksesibilitas | Font scale 200%, TalkBack, tombol kecil. | Target sentuh cukup; label terbaca; alur utama dapat digunakan. | P2 | Manual | — |
| NFR-10 | Offline inti | Mode pesawat untuk seluruh alur inti. | Tidak ada fitur inti yang memblokir karena jaringan. | P0 | E2E | R-09 |
| NFR-11 | Formula injection CSV/Excel | Buka file hasil export/import berisi formula. | Formula dinetralkan; tidak dieksekusi. | P0 | Keamanan | R-21 |
| NFR-12 | SQL injection/XSS | Isi field dengan `' OR 1=1`, `<script>`. | Tidak dieksekusi; data tersimpan sebagai teks aman. | P0 | Keamanan | R-21 |
| NFR-13 | Privasi data lokal | Pantau jaringan saat fitur inti. | Tidak ada pengiriman data tanpa aksi pengguna; AI/WA hanya setelah aksi eksplisit. | P0 | Keamanan | R-22 |
| NFR-14 | App kill/restart | Force stop di tengah pengisian. | Data yang sudah disimpan tetap; draft/form tidak mengklaim tersimpan. | P0 | Manual | R-24 |
| NFR-15 | Reboot perangkat | Reboot setelah jadwal dibuat. | Pengingat dijadwalkan ulang oleh sistem; tidak hilang permanen. | P1 | Manual | R-15 |
| NFR-16 | Doze/battery optimization | Biarkan perangkat idle. | Pengingat dapat tertunda sedikit; ada manual reminder di Dashboard sebagai wayout. | P1 | Manual | R-15 |
| NFR-17 | WhatsApp tidak terpasang | Semua tombol WA. | Error/arahan jelas; salin pesan tetap bisa. | P1 | Manual | R-14 |
| NFR-18 | Tablet/landscape | Buka layar utama di tablet/landscape. | Tidak ada layout rusak fatal; tombol dapat dijangkau. | P2 | Manual | — |
| NFR-19 | Dampak baterai | Pantau aplikasi satu hari dengan pengingat. | Tidak ada drain berlebihan; WorkManager sesuai. | P2 | Non-fungsional | R-15 |
| NFR-20 | Ukuran/kecepatan backup | Export DS-03 dan data besar. | Backup selesai wajar; ukuran dan checksum valid. | P2 | Non-fungsional | R-25 |

### 4.17 E2E Regression

| ID | Skenario | Langkah/Data | Expected | P | Tipe | Risiko |
|---|---|---|---|---|---|---|
| E2E-01 | Satu bulan penuh | DS-03; registrasi murid → tutor → mapel → jadwal → presensi → tagihan → cicilan → honor → backup. | Seluruh siklus selesai tanpa spreadsheet; tidak ada tagihan/honor ganda. | P0 | E2E | R-06, R-08 |
| E2E-02 | Onboarding Excel | Import Excel AI DS-09 → koreksi → simpan → buat jadwal dari data hasil import. | Data masuk tanpa duplikat; relasi valid; dapat langsung dipakai. | P0 | E2E | R-11, R-12 |
| E2E-03 | Restore ke perangkat baru | Export backup → instal baru → restore → buka Dashboard. | Semua data dan relasi sama; dashboard dihitung ulang; soft-deleted tetap arsip. | P0 | E2E | R-09, R-10 |
| E2E-04 | Soft delete dan riwayat | Buat transaksi → hapus murid/tutor/jadwal → lihat riwayat. | Record hilang dari daftar aktif; transaksi dan riwayat tetap; export menyertakan `deleted_at`. | P0 | E2E | R-30 |
| E2E-05 | Cascade status murid | Nonaktifkan murid → cek jadwal → aktifkan kembali. | Semua jadwal Nonaktif; tidak auto-aktif; dapat diaktifkan manual. | P0 | E2E | R-29 |
| E2E-06 | Reschedule dan tutor pengganti | Ubah jadwal → ganti tutor → cek pengingat dan honor. | Pengingat dijadwalkan ulang; jadwal berpresensi tetap pada tutor lama; honor sesuai tutor tercatat. | P0 | E2E | R-01, R-02, R-08 |
| E2E-07 | Koreksi pembayaran | Bayar → salah input → koreksi → kirim konfirmasi WA. | Record asli tetap; koreksi tercatat; status/sisa benar; pesan konfirmasi memakai sisa terbaru. | P0 | E2E | R-07 |
| E2E-08 | Siklus offline | Mode pesawat dari awal sampai backup. | Semua fitur inti berhasil; hanya AI yang tidak tersedia dengan fallback. | P0 | E2E | R-09 |
| E2E-09 | Reset lalu mulai baru | Backup → reset → buat data baru. | Data lama hilang; jenjang tersedia; ID mulai awal; empty state benar. | P0 | E2E | R-23 |
| E2E-10 | Konflik dan ketersediaan | Buat bentrok tutor/murid → override; ubah waktu tutor tidak tersedia → ditolak. | Bentrok dapat di-override dengan alasan; mismatch ketersediaan diblokir dengan pesan exact. | P0 | E2E | R-04, R-05 |
| E2E-11 | Semua template WA | Uji pengingat, tagihan, konfirmasi pembayaran, honor. | Semua tautan `wa.me` membuka pesan ter-render benar; tidak ada auto-send; template dapat diubah di **Pesan WhatsApp**. | P0 | E2E | R-13 |
| E2E-12 | Round-trip CSV | Export → hapus sebagian data → import merge/restore. | Relasi utuh; duplikat tidak muncul; dashboard sesuai data hasil import. | P0 | E2E | R-10, R-19 |

---

## 5. Risiko, Mitigasi, dan Wayout

Tabel ini menjawab: **apa risikonya, bagaimana produk memitigasi, dan apa yang dapat dilakukan pengelola (wayout) bila alur normal gagal.** Kode `R-xx` dipakai pada kolom Risiko di test case.

| ID | Risiko | Dampak | Mitigasi di produk | Wayout operasional | Test case |
|---|---|---|---|---|---|
| R-01 | Tutor berhalangan/tidak tersedia | Jadwal kosong, layanan terganggu | Cek ketersediaan saat memilih tutor; tutor tidak cocok disabled; jadwal boleh tanpa tutor; tabel jadwal cocok diassign; ganti tutor | Pilih tutor lain, ubah waktu jadwal, nonaktifkan jadwal lalu buat jadwal baru, atau koordinasi manual dengan tutor | TUT-15, TUT-16, JDW-05, JDW-06, JDW-28 |
| R-02 | Tutor lupa jadwal atau pengingat gagal | Sesi terlambat, presensi tidak tercatat | Dua pengingat WorkManager; aksi notifikasi **Chat tutor** dan **Salin pesan**; tombol **Kirim pengingat WA** di Dashboard | Buka Dashboard, tekan **Kirim pengingat WA**, atau salin pesan lalu kirim manual; cek izin notifikasi/battery optimization | JDW-21, JDW-22, JDW-23, DASH-07, WA-09 |
| R-03 | Sesi tidak terselenggara | Tagihan/honor tidak jelas | Presensi hanya untuk sesi terselenggara dan setelah sesi berakhir; tanpa presensi tidak ditagih dan tidak dihitung honor; tidak ada status batal | Jangan isi presensi; nonaktifkan jadwal; buat jadwal baru bila perlu reschedule | DASH-04, PRE-01, PRE-03, INV-04 |
| R-04 | Jadwal murid/tutor bentrok | Layanan gagal, tutor/murid tidak datang | Deteksi konflik otomatis; override hanya dengan alasan tercatat | Ubah waktu/tutor; jika darurat isi alasan override; batalkan jadwal kedua dengan nonaktif | JDW-10, JDW-11, JDW-12, JDW-30 |
| R-05 | Ketersediaan tutor tidak cocok | Jadwal tidak dapat dipenuhi | Validasi hari dan jam; tutor disabled **Tidak tersedia pada waktu ini**; edit mismatch diblokir dengan pesan exact; tidak dapat override | Ubah tanggal/jam jadwal atau pilih tutor lain; perbarui ketersediaan tutor bila jadwal rutin memang berubah | JDW-06, JDW-07, JDW-08, JDW-09 |
| R-06 | Pembayaran murid terlambat | Arus kas terganggu | Daftar tagihan belum lunas; cicilan; **Kirim tagihan WA**; **Kirim konfirmasi pembayaran WA** | Catat cicilan, kirim tagihan ulang lewat WA, follow-up manual; jangan hapus pembayaran | PAY-03, PAY-07, PAY-10, PAY-15, PAY-16 |
| R-07 | Salah input pembayaran | Saldo/status salah, sengketa | Pembayaran tidak dapat dihapus; koreksi lewat **pembayaran koreksi**; status dihitung ulang dari seluruh record; audit trail | Catat pembayaran koreksi, verifikasi sisa/status, kirim konfirmasi baru; jangan menghapus record asli | PAY-11, PAY-12, PAY-13, PAY-14 |
| R-08 | Sengketa atau salah honor | Kepercayaan tutor turun | Rincian sesi, pembayaran per sesi, rekening tampil, konfirmasi honor WA, pembayaran final | Verifikasi sebelum simpan; jika sudah terlanjur, tunjukkan riwayat + bukti WA, eskalasi/penyelesaian manual; usulkan fitur koreksi honor | HON-02, HON-06, HON-08, HON-11, HON-12 |
| R-09 | Data hilang/perangkat rusak | Operasional lumpuh | Export CSV lengkap, metadata/checksum, pengingat backup, restore tervalidasi | Restore backup terakhir ke perangkat baru; jika belum ada backup, input ulang dari catatan manual/WhatsApp | EXP-01, EXP-05, IMP-09, E2E-03 |
| R-10 | Backup/restore gagal atau korup | Data tidak dapat dipulihkan | Pratinjau, validasi skema/relasi, rollback transaksi, backup otomatis sebelum restore | Gunakan backup sebelumnya; cek versi/file; jangan restore paksa; perbaiki CSV secara manual lalu import ulang | IMP-01, IMP-02, IMP-10, IMP-13, IMP-14 |
| R-11 | Layanan AI gagal/timeout | Onboarding spreadsheet tertunda | Urutan kilo.ai → duck.ai; fallback manual mapping; fallback CSV; tidak butuh API key | Coba lagi saat jaringan stabil; gunakan pemetaan manual atau import CSV; input manual untuk data kecil | AI-06, AI-07, AI-14, AI-15 |
| R-12 | AI salah memetakan kolom | Data kotor/duplikat | AI hanya usulan; pratinjau hasil; validasi ulang; tidak menulis sebelum konfirmasi | Perbaiki baris di pratinjau, batalkan, atau petakan manual; jangan konfirmasi data invalid | AI-05, AI-08, AI-10, AI-16, AI-18 |
| R-13 | Nomor WhatsApp tidak valid | Pesan tidak terkirim | Normalisasi nomor; tombol WA disabled dengan alasan; placeholder nomor | Perbaiki nomor di data murid/tutor; salin pesan manual; kirim melalui WhatsApp dari perangkat lain | DASH-08, MUR-13, PAY-18, HON-13, WA-05 |
| R-14 | WhatsApp tidak terpasang/offline | Komunikasi gagal | Tidak auto-send; aksi **Salin pesan**; error jelas | Salin pesan lalu kirim manual via SMS/telepon/perangkat lain; cek koneksi | WA-08, WA-20, WA-21, NFR-17 |
| R-15 | Izin notifikasi ditolak/Doze/force-stop | Pengingat tidak muncul | Penjelasan izin; Dashboard tetap punya **Kirim pengingat WA**; WorkManager dijadwalkan ulang | Aktifkan izin notifikasi, matikan battery optimization, buka aplikasi, gunakan pengingat manual Dashboard | JDW-25, DASH-07, NFR-04, NFR-05, NFR-15 |
| R-16 | Storage penuh | Export/import/reset gagal | Validasi ruang dan error; transaksi rollback; tidak meninggalkan file parsial | Kosongkan ruang, simpan backup ke penyimpanan eksternal, coba lagi | EXP-08, IMP-17, SET-12, NFR-06 |
| R-17 | Zona waktu/tanggal berubah | Tanggal/tagihan/pengingat bergeser | Simpan ISO 8601; tampilan lokal; pengingat dijadwalkan ulang saat jadwal diubah | Periksa tanggal setelah perubahan zona; ubah jadwal/pengingat bila perlu; samakan timezone perangkat | FND-07, JDW-26, NFR-07, NFR-08 |
| R-18 | Duplikasi tagihan/honor | Piutang/honor ganda | Constraint satu jadwal satu tagihan dan satu honor; transaksi; idempotensi | Audit daftar; jangan hapus transaksi; untuk pembayaran gunakan koreksi; eskalasi honor | INV-08, INV-14, HON-08, HON-17 |
| R-19 | Duplikasi data saat import | Database ganda | Validasi ID, deteksi duplikat nama+telepon, pratinjau, mode Gabung | Pilih skip/update; bersihkan spreadsheet; import ulang; restore backup bila perlu | IMP-04, IMP-08, AI-11, E2E-12 |
| R-20 | Soft-deleted muncul kembali | Data arsip tercampur data aktif | Query hanya record aktif; export menyertakan `deleted_at`; import mempertahankan `deleted_at` | Import ulang dengan `deleted_at`; verifikasi export; jangan pakai arsip untuk transaksi baru | FND-09, IMP-07, IMP-20, DEL-07 |
| R-21 | Formula injection/file berbahaya | Eksekusi perintah di spreadsheet | Sanitasi sel CSV/Excel; validasi file | Tolak file mencurigakan; buka file hanya di lingkungan aman; gunakan CSV bersih | MUR-15, IMP-15, AI-13, NFR-11 |
| R-22 | Privasi data bocor | Data murid/tutor/keuangan terekspos | Data lokal; AI hanya setelah persetujuan; WA manual; tanpa auto-send; tanpa kredensial admin | Batalkan AI, gunakan CSV lokal/manual; simpan backup di lokasi aman; jangan bagikan file tanpa perlindungan | FND-03, EXP-07, AI-09, AI-20, SET-04 |
| R-23 | Reset data tidak sengaja | Data hilang permanen | Backup otomatis, konfirmasi ganda, ketik `RESET`, peringatan tidak dapat dibatalkan | Batalkan; jika sudah terjadi, restore backup otomatis/terakhir; tanpa backup data tidak dapat dipulihkan | SET-07, SET-08, SET-09, SET-15, E2E-09 |
| R-24 | Aplikasi crash saat transaksi | Data setengah masuk | Semua operasi transaksi dalam database transaction; rollback | Buka ulang aplikasi, verifikasi data, ulangi aksi; restore backup jika database rusak | FND-10, IMP-10, AI-19, NFR-14 |
| R-25 | Volume data besar | Aplikasi lambat | Indeks, transaksi, filter rentang, pemrosesan bertahap untuk import/export | Gunakan filter tanggal, export arsip, reset setelah backup untuk memulai periode baru | JDW-32, INV-18, HON-20, NFR-01, NFR-03 |
| R-26 | Konkurensi/double submit | Tagihan/pembayaran/honor ganda | Unique constraint, transaksi, idempotensi, tombol dinonaktifkan saat proses | Refresh daftar, verifikasi record, ulangi hanya jika belum tercatat; eskalasi bila ganda | INV-14, PAY-20, HON-17 |
| R-27 | Salah tarif/honor | Margin dan tagihan salah | Input tarif/honor saat buat jadwal; tagihan menyimpan snapshot; validasi nominal | Edit jadwal untuk masa depan; transaksi lama tidak berubah; koreksi pembayaran untuk murid; eskalasi honor | FND-06, INV-12, HON-18, PAY-12 |
| R-28 | Nama murid/tutor duplikat | Salah pilih data | Pencarian nama/telepon; detail menampilkan jenjang/kelas/domisili | Verifikasi telepon/kelas/domisili pada detail sebelum transaksi; tambahkan pembeda di catatan | MUR-01, MUR-08, TUT-01, TUT-05 |
| R-29 | Status/cascade tidak konsisten | Jadwal aktif untuk murid nonaktif | Status hanya Aktif/Nonaktif; nonaktif murid cascade ke jadwal; aktivasi jadwal butuh murid aktif | Nonaktifkan/aktifkan jadwal manual; cek daftar jadwal murid | MUR-04, MUR-05, MUR-06, JDW-18, JDW-29 |
| R-30 | Kehilangan relasi saat hapus | Riwayat/keuangan rusak | Hard delete hanya tanpa relasi; soft delete dengan relasi; mapel dirujuk diblokir; export menyertakan arsip | Restore backup/import; jangan edit database langsung; gunakan arsip untuk audit | DEL-01, DEL-02, DEL-05, DEL-11, MAP-06 |

---

## 6. Wayout Playbook

Langkah operasional yang dapat diuji dan dijadikan panduan bantuan saat alur normal gagal.

### 6.1 Pembayaran salah input — mengapa tidak dapat dihapus dan apa wayout-nya

**Alasan kebijakan:**

- **Audit trail:** setiap rupiah yang diterima harus memiliki jejak yang tidak hilang diam-diam.
- **Akuntabilitas:** konfirmasi pembayaran dapat sudah dikirim ke murid; menghapus record akan membuat riwayat dan pesan tidak cocok.
- **Status turunan:** status **Belum Bayar/Sebagian/Lunas** dihitung dari record pembayaran; menghapus record akan menulis ulang sejarah piutang.
- **Mencegah penyalahgunaan:** mencegah penghapusan pembayaran untuk menyembunyikan selisih kas.

**Wayout:**

1. Jangan mencari tombol hapus; buka tagihan dan riwayat pembayaran.
2. Pilih aksi **Catat pembayaran koreksi** (record baru).
3. Isi nominal koreksi sesuai kesalahan, tanggal, dan catatan alasan (mis. "koreksi salah input nominal").
4. Simpan; sistem menghitung ulang total pembayaran, sisa tagihan, dan status.
5. Verifikasi status dan sisa; jika perlu, kirim **Kirim konfirmasi pembayaran WA** untuk record koreksi.
6. Jika koreksi membuat lebih bayar, status **Lunas** dan sisa tampil `Rp0`; catat penyelesaian kelebihan secara manual.

> Test oracle: PAY-11, PAY-12, PAY-13, PAY-14. UI wajib memiliki teks bantuan yang menjelaskan alasan ini, bukan hanya kalimat larangan.

### 6.2 Honor tutor sudah dibayar tetapi salah

1. Pembayaran honor bersifat final dan tidak memiliki aksi hapus.
2. Verifikasi kesalahan dari riwayat honor, detail sesi, dan bukti **Kirim konfirmasi honor WA**.
3. Selesaikan selisih secara manual di luar aplikasi (mis. pembayaran/penyesuaian berikutnya) dengan catatan tertulis.
4. Jangan menghapus atau mengubah record lama; simpan bukti percakapan.
5. Catat kebutuhan fitur **koreksi pembayaran honor** sebagai umpan balik produk; MVP belum menyediakan alur koreksi honor.

### 6.3 Tutor tidak tersedia saat mengubah jadwal

1. Pesan yang muncul: **Tutor tidak tersedia pada waktu jadwal. Ubah waktu jadwal atau pilih tutor lain.**
2. Perbaiki dengan salah satu: ubah tanggal, jam mulai, atau jam selesai agar masuk slot ketersediaan; atau pilih tutor lain yang tidak disabled.
3. Ketersediaan tidak dapat di-override. Jika tutor benar-benar mengubah ketersediaan, perbarui data **Ketersediaan** tutor lalu ulangi.
4. Jika tidak ada tutor yang cocok, kosongkan tutor (jadwal boleh tanpa tutor) atau nonaktifkan jadwal dan buat ulang setelah menemukan tutor.

### 6.4 Jadwal bentrok

1. Sistem mendeteksi bentrok tutor atau murid.
2. Wayout utama: ubah waktu jadwal atau pilih tutor lain.
3. Jika kondisi darurat, isi **Alasan override konflik**; simpan; alasan tercatat.
4. Jika tidak memungkinkan, nonaktifkan salah satu jadwal dan buat jadwal pengganti.
5. Konflik tidak boleh diabaikan diam-diam; selalu ada jejak alasan.

### 6.5 Sesi tidak terselenggara

1. Jangan mengisi presensi.
2. Nonaktifkan jadwal agar tidak muncul di agenda aktif.
3. Sesi tidak masuk tagihan dan tidak dihitung honor.
4. Jika sesi dijadwalkan ulang, buat jadwal baru dengan waktu dan tutor yang sesuai.
5. Tidak ada status batal/tidak hadir; riwayat nonaktif adalah jejaknya.

### 6.6 Pengingat tidak muncul

1. Cek izin notifikasi Android dan battery optimization.
2. Buka Dashboard; pada **Jadwal Hari Ini** tekan **Kirim pengingat WA** untuk jadwal aktif dengan tutor dan nomor valid.
3. Atau buka notifikasi yang tertunda dan pilih **Salin pesan**/**Chat tutor**.
4. Pastikan aplikasi tidak di-force-stop dan perangkat tidak dalam Doze ekstrem.
5. Pengingat manual tidak mengubah jadwal pengingat otomatis.

### 6.7 Nomor WhatsApp invalid atau WhatsApp tidak terpasang

1. Tombol WA disabled dengan alasan; pengguna dapat memperbaiki nomor di data murid/tutor.
2. Normalisasi yang didukung: `0812-3456-7890`, `+62 812 3456 7890`, `62812...` menjadi `62812...`.
3. Jika WhatsApp tidak terpasang/offline, gunakan **Salin pesan** lalu kirim manual via SMS/telepon/perangkat lain.
4. Aplikasi tidak pernah mengirim pesan otomatis; pengiriman tetap keputusan pengelola.

### 6.8 Import Excel (AI) gagal

1. Jika kilo.ai gagal/timeout, sistem mencoba duck.ai.
2. Jika keduanya gagal, gunakan pemetaan kolom manual atau import CSV.
3. Jika AI menghasilkan data aneh, jangan konfirmasi; perbaiki baris di pratinjau atau batalkan.
4. File besar/terputus: ulangi; transaksi gagal di-rollback.
5. Untuk data kecil, input manual tetap dapat dilakukan.

### 6.9 Backup/restore gagal

1. Jangan menimpa backup terakhir yang baik.
2. Periksa ruang penyimpanan dan versi aplikasi/skema.
3. Gunakan backup sebelumnya atau perbaiki CSV di perangkat lain lalu import ulang.
4. Import berjalan dalam satu transaksi; jika gagal, database tidak berubah.
5. Untuk restore penuh, konfirmasi dan backup otomatis wajib tersedia.

### 6.10 Reset data tidak sengaja

1. Reset memerlukan backup otomatis, peringatan, konfirmasi ganda/ketik `RESET`.
2. Jika sudah terjadi, restore backup otomatis yang dibuat sebelum reset atau backup manual terakhir.
3. Tanpa backup, data tidak dapat dipulihkan.
4. Setelah reset, jenjang SD/SMP/SMA diisi ulang seeder; template/pengaturan kembali default.

### 6.11 Storage penuh

1. Export/import/reset menolak dengan error jelas; transaksi tidak boleh setengah jadi.
2. Kosongkan ruang atau pindahkan backup ke penyimpanan eksternal.
3. Ulangi aksi; jangan hapus database secara manual.

### 6.12 Duplikasi data saat import

1. Periksa pratinjau jumlah dan peringatan duplikat.
2. Pilih skip/update pada mode Gabung; jangan restore paksa.
3. Bersihkan ID duplikat di file; import ulang.
4. Jika terlanjur, gunakan backup sebelum import untuk restore; jangan hapus transaksi dengan edit manual.

### 6.13 Soft-deleted muncul kembali

1. Pastikan export/import mempertahankan `deleted_at`.
2. Periksa apakah record diimpor tanpa `deleted_at`; perbaiki file lalu import ulang.
3. Jangan mengaktifkan kembali record arsip untuk transaksi baru tanpa alasan.
4. Reset Data adalah hard delete seluruh data termasuk arsip; lakukan hanya setelah backup.

---

## 7. Otomasi dan Regression

### 7.1 Kandidat otomasi unit

- Rumus: subtotal tagihan, total, sisa piutang, status turunan (Belum Bayar/Sebagian/Lunas/lebih bayar), total honor, honor terutang.
- Normalisasi nomor WA dan pembentukan URL `wa.me` + encoding pesan.
- Render template dan placeholder: `{nama_tutor}`, `{nama_murid}`, `{lokasi}`, `{jam:menit}`, `{nomor_invoice}`, `{tanggal_awal}`, `{tanggal_akhir}`, `{total}`, `{nominal}`, `{tanggal_bayar}`, `{sisa_tagihan}`, `{jumlah_sesi}`.
- Format Rupiah integer dan tanggal Indonesia.
- Validasi jam selesai > jam mulai; ketersediaan inklusif; konflik interval.
- Validasi field wajib dan nama mapel mirip/sama persis.

### 7.2 Kandidat otomasi integrasi

- Unique constraint satu jadwal satu tagihan dan satu jadwal satu honor.
- Cascade status murid → jadwal; reaktivasi tidak auto-aktif.
- Soft delete dan filter record aktif; export menyertakan `deleted_at`.
- Rollback transaksi tagihan/pembayaran/honor/import/reset.
- Validasi import CSV: ID duplikat, relasi, status tidak dikenal, `deleted_at`.
- Tambah mapel cepat dari form kompetensi/jadwal; duplikat dicegah.

### 7.3 Kandidat otomasi UI

- Urutan **Aksi Cepat** di Dashboard.
- Nama tutor tampil di **Jadwal Hari Ini**.
- Empty state **Belum ada data?** hanya saat database kosong.
- Peringatan memiliki CTA.
- Label **Atur Tutor** di detail murid.
- Tidak ada input status di form murid; tidak ada filter domisili di daftar tutor.
- Tidak ada layar terpisah **Jadwal Cocok diAssign**.
- Terjemahan state disabled **Tidak tersedia pada waktu ini** dan pesan edit mismatch.

### 7.4 Wajib manual perangkat

- WorkManager: pengingat 30 menit dan akhir sesi; setelah reboot/Doze.
- Izin notifikasi Android 13+.
- Aksi notifikasi **Chat tutor** dan **Salin pesan**.
- Membuka `wa.me` dengan WhatsApp terpasang/tidak terpasang/offline.
- Export/import/reset via SAF dan storage penuh.
- Perangkat dengan memori rendah dan data besar.

### 7.5 Regression suite minimum

Jalankan setiap rilis:

1. Semua test case **P0**.
2. E2E-01 sampai E2E-12.
3. Setelah perubahan skema: FND-11, EXP-01 sampai IMP-20, SET-07 sampai SET-15.
4. Setelah perubahan UI/navigasi: DASH-01, DASH-14, MUR-04, MUR-09, TUT-02, TUT-06, WA-10, WA-11, SET-01, SET-02.
5. Setelah perubahan WhatsApp/template: WA-01 sampai WA-23, DASH-07, PAY-15 sampai PAY-17, HON-12.
6. Setelah perubahan keuangan: INV-01 sampai PAY-24, HON-01 sampai HON-20.

---

## 8. Traceability Aturan Bisnis

| Aturan/keputusan | Test case kunci |
|---|---|
| Aksi Cepat di atas Dashboard | DASH-01 |
| Empty state otomatis | DASH-15, DASH-16 |
| Jadwal Hari Ini menampilkan tutor | DASH-02, DASH-17 |
| Peringatan Dasar punya CTA | DASH-14 |
| Detail Murid memakai **Atur Tutor** | MUR-09, MUR-10 |
| Form Murid tanpa input status | MUR-04, MUR-05 |
| Daftar Tutor tanpa filter domisili | TUT-02 |
| Jadwal Cocok diAssign di Detail Tutor | TUT-05, TUT-06 |
| Tanggal jadwal memilih hari | JDW-03 |
| Lokasi belajar teks bebas default alamat | JDW-15 |
| Pembayaran tidak dapat dihapus + koreksi | PAY-11, PAY-12, PAY-13, PAY-14 |
| Overflow order | WA-10, SET-01 |
| Import Excel (AI) onboarding | AI-01 |
| Import Excel tanpa Sheet/Range dan pemetaan | AI-03, AI-04 |
| Pengaturan hanya versi/privacy/reset | SET-02, SET-03, SET-04 |
| Pesan WhatsApp top-level | WA-10, WA-11 |
| Lima template WhatsApp | WA-01, WA-02, WA-12, WA-13, WA-14, WA-15 |
| Tagihan: murid, periode absen, created_at, total=subtotal | INV-06, INV-07, INV-09, INV-10, INV-11 |
| Pembayaran: tagihan, nominal, tanggal, catatan | PAY-05, PAY-06 |
| Honor per sesi tanpa rekap/approval/lock | HON-01, HON-02, HON-09, HON-10, HON-11 |
| Presensi satu Catatan setelah sesi, hanya terselenggara | PRE-01, PRE-02, PRE-03, PRE-06 |
| Jadwal satu sesi, ketersediaan hari/jam | JDW-02, JDW-06, JDW-08, JDW-16 |
| Dua pengingat + manual Dashboard | JDW-21, JDW-22, JDW-23, DASH-07, WA-01, WA-02 |
| Status hanya Aktif/Nonaktif + cascade murid | MUR-04, MUR-05, MUR-06, JDW-17, JDW-18, JDW-29 |
| Soft delete entities dan pengecualian mapel | DEL-01 sampai DEL-13, MAP-07 |
| Jenjang seeder SD/SMP/SMA | FND-04, SET-11 |
| Tidak ada auto-send WhatsApp | WA-07, PAY-15, PAY-16, HON-12, DASH-09 |

---

## 9. Checklist Sign-off QA

- [ ] Semua test case **P0** dieksekusi dan lulus.
- [ ] Semua test case **P1** lulus atau penyimpangan disetujui tertulis.
- [ ] E2E-01 sampai E2E-12 lulus.
- [ ] Tidak ada open defect **S1/S2**.
- [ ] Risiko R-01 sampai R-30 dan wayout terkait sudah diverifikasi minimal satu kali.
- [ ] Backup baseline dipulihkan setelah skenario destruktif (reset/restore/hapus).
- [ ] Hasil manual perangkat (notifikasi, `wa.me`, SAF, storage penuh) dilampirkan.
- [ ] Regression suite minimum dijalankan untuk rilis.
- [ ] Dokumen produk yang masih memuat struktur lama sudah disinkronkan atau diberi catatan penyimpangan.
- [ ] Sign-off QA, product owner, dan engineering tercatat.

---

## 10. Dokumen Terkait

- [README.md](README.md)
- [KEUANGAN.md](KEUANGAN.md)
- [USER_JOURNEY.md](USER_JOURNEY.md)
- [NAVIGATION.md](NAVIGATION.md)
- [INPUT_FIELDS.md](INPUT_FIELDS.md)
- [PAIN_POINTS.md](PAIN_POINTS.md)
- [wireframe.html](wireframe.html)
